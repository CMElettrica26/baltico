# Cambia nel manifest compilato android:autoVerify="true" in android:foregroundServiceType="location"
import sys,zipfile,struct,shutil
f=sys.argv[1];z=zipfile.ZipFile(f);m=bytearray(z.read('AndroidManifest.xml'))
p=8;idx=None;n=0
while p<len(m):
    t,h,s=struct.unpack_from('<HHI',m,p)
    if t==0x0180:
        for k in range((s-8)//4):
            if struct.unpack_from('<I',m,p+8+4*k)[0]==0x010104ee:idx=k;struct.pack_into('<I',m,p+8+4*k,0x01010599)
    if t==0x0102:
        st,sz,c=struct.unpack_from('<HHH',m,p+24)
        for a in range(c):
            q=p+16+st+a*sz
            if struct.unpack_from('<I',m,q+4)[0]==idx:struct.pack_into('<I',m,q+8,0xffffffff);m[q+15]=0x11;struct.pack_into('<I',m,q+16,8);n+=1
    p+=s
assert idx is not None and n==1,(idx,n)
o=zipfile.ZipFile(f+'.t','w')
for i in z.infolist():o.writestr(i,bytes(m) if i.filename=='AndroidManifest.xml' else z.read(i.filename),compress_type=i.compress_type)
o.close();shutil.move(f+'.t',f)
