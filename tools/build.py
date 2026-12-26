# SPDX-FileCopyrightText: 2026 JEOM UI contributors
# SPDX-License-Identifier: MIT
# 아이콘과 한글 비트맵을 웹·안드로이드용으로 굽습니다.
#   python3 tools/build.py                              아이콘만
#   python3 tools/build.py Galmuri11-Condensed.bdf      한글 비트맵까지 (npm 패키지 galmuri의 dist 폴더)
# 검증한 버전과 SHA-256은 THIRD_PARTY_NOTICES.md에 기록했습니다.
import re,json,base64,pathlib,sys,hashlib
R=pathlib.Path(__file__).parent.parent
# 확인한 원본만 변환합니다. 다른 버전으로 바꿀 때는 출처와 고지도 검토하세요.
BDF_SHA256 = "5c19d39413241e272810e115ee810feaea6c4b5684bfa3e17a98ef1cb3a7df63"
if len(sys.argv)>1:
    bdf = pathlib.Path(sys.argv[1]).read_bytes().replace(b"\r\n", b"\n")
    if hashlib.sha256(bdf).hexdigest() != BDF_SHA256:
        raise SystemExit("Expected galmuri@2.40.3 dist/Galmuri11-Condensed.bdf")
L=(R/'tools/icons.txt').read_text(encoding='utf-8').split('\n');I={}
for i in range(0,len(L)-9,10):
    rows=L[i+1:i+10]; assert all(len(r)==9 for r in rows),(L[i],rows)
    I[L[i]]=''.join('%03x'%int(r.replace('#','1').replace('.','0'),2) for r in rows)
p=R/'web/jeom.js';s=p.read_text(encoding='utf-8')
s=re.sub(r'/\*ICONS\*/\{.*?\}',lambda m:'/*ICONS*/'+json.dumps(I),s,flags=re.S);p.write_bytes(s.encode('utf-8'))
json.dump(I,open(R/'tools/icons.json','w'))
k=R/'android/jeom-ui/src/main/java/com/jeom/ui/DotCore.kt';t=k.read_text(encoding='utf-8')
t=re.sub(r'(val icons: Map<String, String> = mapOf\(\n).*?(\n    \))',lambda m:m[1]+'\n'.join('        "%s" to "%s",'%x for x in I.items())+m[2],t,flags=re.S);k.write_bytes(t.encode('utf-8'))
if len(sys.argv)>1:
    out=bytearray(11172*10)
    for g in bdf.decode('utf-8').split('STARTCHAR')[1:]:
        c=int(re.search(r'ENCODING (-?\d+)',g)[1])
        if not 0xAC00<=c<=0xD7A3: continue
        w,h,x,y=map(int,re.search(r'BBX (.*)',g)[1].split());rows=g.split('BITMAP\n')[1].split('\nENDCHAR')[0].split()
        for r,v in enumerate(rows):
            top=11-y-h+r;bits=int(v,16);n=len(v)*4
            for k in range(w):
                if bits>>(n-1-k)&1:
                    b=top*7+x+k;out[(c-0xAC00)*10+(b>>3)]|=128>>(b&7)
    ofl=(R/'LICENSES/OFL-1.1-Galmuri.txt').read_text(encoding='utf-8')
    head='/*!\nJEOM UI 도트 한글: 7x11 비트맵 11,172자\nSPDX-License-Identifier: OFL-1.1\n\nGalmuri11 Condensed 2.40.3 (https://github.com/quiple/galmuri)을 비트맵 데이터로 바꾼 수정본입니다.\n이 파일은 아래 SIL Open Font License를 따르며, JEOM UI의 MIT 라이선스가 적용되지 않습니다.\n\n'+ofl+'*/\n'
    (R/'web/jeom-hangul.js').write_bytes((head+"Jeom.useHangul('"+base64.b64encode(out).decode()+"');\n").encode("utf-8"))
    d=R/'android/jeom-ui/src/main/res/raw';d.mkdir(parents=True,exist_ok=True);(d/'jeom_hangul.bin').write_bytes(out)
print(len(I),'icons')
