import math, random, os
random.seed(26)
F='datapack/data/mcr/function/'
B=F+'big/'
os.makedirs(B,exist_ok=True)
for f in os.listdir(B): os.remove(B+f)

A_=60; R=80           # straight half-length, end radius: 280 x 160 stadium
DEPTH=8; AIR=72
def hx(dz): return A_+int(math.sqrt(R*R-dz*dz))
def w(name,lines): open(B+name+'.mcfunction','w').write("\n".join(lines)+"\n")

# ---------- row commands ----------
air=[];floor=[]
for z in range(-R,R+1):
    h=hx(z)
    air.append(f"fill ~{-h-1} ~ ~{z} ~{h+1} ~{AIR} ~{z} air")
    floor.append(f"fill ~{-h} ~-8 ~{z} ~{h} ~-5 ~{z} deepslate")
    floor.append(f"fill ~{-h} ~-4 ~{z} ~{h} ~-2 ~{z} blackstone")
    floor.append(f"fill ~{-h} ~-1 ~{z} ~{h} ~-1 ~{z} polished_blackstone")
    floor.append(f"fill ~{-h} ~ ~{z} ~{h} ~6 ~{z} air replace #mcr:clutter")

# ---------- spikes and skulls ----------
cmds=[]
def box(x1,y1,z1,x2,y2,z2,blk):
    cmds.append(f"fill ~{min(x1,x2)} ~{y1} ~{min(z1,z2)} ~{max(x1,x2)} ~{y2} ~{max(z1,z2)} {blk}")

skulls=[]  # (cx,cz,face,scale)  face = direction the front looks
skulls.append((A_+R-6,0,'-x',2)); skulls.append((-(A_+R-6),0,'+x',2))
for sx in (-62,62):
    skulls.append((sx,R-8,'-z',1)); skulls.append((sx,-(R-8),'+z',1))

def skull(cx,cz,face,k):
    def tr(u,v,wd):
        if face=='-x': return (cx-wd,v,cz+u)
        if face=='+x': return (cx+wd,v,cz+u)
        if face=='-z': return (cx+u,v,cz-wd)
        return (cx+u,v,cz+wd)
    def sk(u1,u2,v1,v2,w1,w2,blk):
        a=tr(u1*k-(0 if u1>=0 else 0),v1*k,w1*k); b=tr((u2+1)*k-1,(v2+1)*k-1,(w2+1)*k-1)
        # u ranges are inclusive in local units; scale to blocks
        box(a[0],a[1],a[2],b[0],b[1],b[2],blk)
    # local geometry (units of k blocks)
    sk(-7,7,0,7,1,15,'bone_block')
    sk(-9,9,8,10,0,16,'bone_block')
    sk(-10,10,11,17,0,17,'bone_block')
    sk(-8,8,18,19,1,16,'bone_block')
    sk(-6,6,20,20,2,15,'bone_block')
    sk(-3,3,21,21,4,13,'bone_block')
    # eyes
    for (u1,u2) in ((-8,-3),(3,8)):
        sk(u1,u2,11,16,12,17,'air')
        sk(u1,u2,12,15,11,11,'glowstone')
    sk(-1,1,7,10,14,17,'air')
    # teeth gaps
    for u in (-5,-3,-1,1,3,5):
        sk(u,u,0,4,13,16,'air')

for s in skulls: skull(*s)

def perim(r=R-12,n=20,m=34,ph=0.5):
    pts=[]
    # straight runs
    for i in range(n):
        x=-A_+ (2*A_)*(i+ph)/n
        pts.append((x,-r)); pts.append((x,r))
    # semicircles
    for i in range(m):
        t=math.pi*(i+ph)/m
        pts.append((A_+r*math.sin(t),-r*math.cos(t)))
        pts.append((-A_-r*math.sin(t),-r*math.cos(t)))
    return pts
def near_skull(x,z):
    for (cx,cz,face,k) in skulls:
        if face in ('-x','+x'):
            dx = (cx-x) if face=='-x' else (x-cx)   # positive in front of the skull
            if -8<=dx<=18*k+6 and abs(z-cz)<10*k+8: return True
        else:
            dz = (cz-z) if face=='-z' else (z-cz)
            if -8<=dz<=18*k+6 and abs(x-cx)<10*k+8: return True
    return False
n=0
rings=[(p,0) for p in perim()]+[(p,1) for p in perim(R-3,26,44,0.0)]
for ((x,z),ring) in rings:
    x=int(round(x)); z=int(round(z))
    if near_skull(x,z): continue
    n+=1
    big = (n%5==0) and ring==0
    if ring==1:
        Rr=random.randint(3,4); H=random.randint(14,22)
    else:
        Rr = random.randint(6,8) if big else random.randint(4,6)
        H  = random.randint(36,46) if big else random.randint(18,30)
    # stepped cone: group layers by radius
    cur=None; start=0
    for k in range(H+1):
        rad=int(round(Rr*(1-k/(H+1))))
        if rad!=cur:
            if cur is not None and cur>=0:
                blk='blackstone' if start<5 else 'bone_block'
                box(x-cur,start,z-cur,x+cur,k-1,z+cur,blk)
            cur=rad; start=k
    blk='bone_block'
    box(x-cur,start,z-cur,x+cur,H,z+cur,blk)
print("spikes",n,"cmds",len(cmds))

# ---------- chain of steps ----------
def steps(prefix,lines,per):
    names=[]
    for i in range(0,len(lines),per):
        names.append(f"{prefix}{i//per+1}")
        w(names[-1]+"_do",lines[i:i+per])
    return names
sa=steps('a',air,60)
sf=steps('f',floor,100)
ss=steps('s',cmds,90)
allsteps=sa+sf+ss
for i,nm in enumerate(allsteps):
    nxt=allsteps[i+1] if i+1<len(allsteps) else None
    L=[f"execute at @e[type=marker,tag=mcr_bigc,limit=1] align xyz run function mcr:big/{nm}_do"]
    L.append(f"schedule function mcr:big/{nxt} 3t" if nxt else "function mcr:big_done")
    w(nm,L)
print(sa[0],sf[0],ss[0],len(allsteps),"steps")
open('/home/claude/gen/first.txt','w').write(sa[0]+" "+sf[0])
