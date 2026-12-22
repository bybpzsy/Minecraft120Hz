import struct as S
from pathlib import Path
p=lambda *v:S.pack('<'+'I'*len(v),*v)
u16=lambda *v:S.pack('<'+'H'*len(v),*v)
strings=[]
def idx(s):
 if s not in strings:strings.append(s)
 return strings.index(s)
# Reserve Android attributes first for resource map.
attrs={'versionCode':0x0101021b,'versionName':0x0101021c,'minSdkVersion':0x0101020c,'targetSdkVersion':0x01010270,'label':0x01010001,'hasCode':0x0101000c,'name':0x01010003,'value':0x01010024,'allowBackup':0x01010280}
for s in attrs:idx(s)
ns=idx('http://schemas.android.com/apk/res/android');prefix=idx('android')
def chunk(t,hs,data):return u16(t,hs)+p(8+len(data))+data
nodes=[]
nodes.append(chunk(0x100,16,p(1,0xffffffff,prefix,ns)))
def attr(n,v,typ=3,android=True):
 ni=idx(n);raw=idx(str(v)) if typ==3 else 0xffffffff
 data=raw if typ==3 else int(v)
 return p(ns if android else 0xffffffff,ni,raw)+u16(8)+bytes([0,typ])+p(data)
def start(tag,aa):
 ti=idx(tag);nodes.append(chunk(0x102,16,p(1,0xffffffff,0xffffffff,ti)+u16(20,20,len(aa),0,0,0)+b''.join(aa)))
def end(tag):nodes.append(chunk(0x103,16,p(1,0xffffffff,0xffffffff,idx(tag))))
start('manifest',[attr('package','cn.dafeiyu.levi120',android=False),attr('versionCode',2,16),attr('versionName','1.1.0')])
start('uses-sdk',[attr('minSdkVersion',23,16),attr('targetSdkVersion',28,16)]);end('uses-sdk')
start('application',[attr('label','大肥鱼 · Minecraft 120Hz'),attr('hasCode',1,18),attr('allowBackup',0,18)])
for key,value,typ in [('xposedmodule',1,18),('xposeddescription','支持原版 Minecraft 和 LeviLauncher 的高刷请求；需 LSPosed，不保证实际120FPS，不改游戏文件',3),('xposedminversion',82,16)]:
 start('meta-data',[attr('name',key),attr('value',value,typ)]);end('meta-data')
end('application');end('manifest');nodes.append(chunk(0x101,16,p(1,0xffffffff,prefix,ns)))
# UTF-16 string pool, supports Chinese without external Android build binaries.
data=b'';offsets=[]
for s in strings:
 offsets.append(len(data));b=s.encode('utf-16le');data+=u16(len(b)//2)+b+b'\0\0'
data+=b'\0'*((-len(data))%4)
sp=chunk(1,28,p(len(strings),0,0,28+4*len(strings),0)+p(*offsets)+data)
rm=chunk(0x180,8,p(*attrs.values()))
body=sp+rm+b''.join(nodes)
Path('AndroidManifest.xml').write_bytes(u16(3,8)+p(8+len(body))+body)
print('binary manifest',8+len(body),'strings',len(strings))
