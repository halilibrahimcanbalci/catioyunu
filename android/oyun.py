# Oyunun tek dosyalık web sürümünden, yazı tipleri gömülü uygulama sürümünü üretir.
import base64,sys,re
src,fdir,yon,out=sys.argv[1:5]
b=lambda p:base64.b64encode(open(p,'rb').read()).decode()
ext='U+0100-02BA,U+1E00-1E9F,U+20A0-20AB'
css=''
for ad,klas,ag in(('Dela Gothic One','dela-gothic-one',(400,)),('M PLUS Rounded 1c','m-plus-rounded-1c',(500,800))):
    for w in ag:
        for alt,ur in(('latin-ext',ext),('latin','U+0000-00FF,U+0131,U+0152-0153,U+2000-206F,U+20AC,U+2122,U+2212')):
            css+=f"@font-face{{font-family:'{ad}';font-weight:{w};src:url(data:font/woff2;base64,{b(f'{fdir}/fontsource-{klas}/files/{klas}-{alt}-{w}-normal.woff2')}) format('woff2');unicode-range:{ur}}}\n"
s=open(src,encoding='utf-8').read()
s,n=re.subn(r'<link rel="stylesheet" href="https://fonts[^>]*>\n','<style>\n'+css.replace('\\','')+'</style>\n',s);assert n==1
s=s.replace('<script>\n{','<script>window.YONETICI='+yon+'</script>\n<script>\n{',1)
assert 'https://' not in re.sub(r'http://www\.w3\.org\S*','',s).replace('data:','')
open(out,'w',encoding='utf-8').write(s)
