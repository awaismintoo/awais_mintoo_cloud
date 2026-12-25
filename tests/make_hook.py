"""Prepare a test copy of the app: maps the app's test access point (window.__mwApp)
to the short names the checks use (__S, __go, __back, __abT). Works on the readable
and the minified (shipped) index.html."""
import sys
src, dst = sys.argv[1], sys.argv[2]
s = open(src, encoding='utf-8').read()
assert '__mwApp' in s, 'app has no test access point'
hook = ("<script>try{window.WebSocket=function(){throw new Error('offline test')};}catch(e){}</script>"
        "<script>(function(){var W=window;function A(){return W.__mwApp||{};}"
        "var SP=new Proxy(function(){return A().S&&A().S();},{get:function(t,k){var S=A().S&&A().S();return S?S[k]:undefined;},"
        "set:function(t,k,v){var S=A().S&&A().S();if(S){S[k]=v;}return true;}});"
        "Object.defineProperty(W,'__S',{configurable:true,get:function(){return SP;},set:function(){}});"
        "Object.defineProperty(W,'__go',{configurable:true,get:function(){return A().go;},set:function(){}});"
        "Object.defineProperty(W,'__back',{configurable:true,get:function(){return A().back;},set:function(){}});"
        "Object.defineProperty(W,'__abT',{configurable:true,get:function(){return A().abT;},set:function(){}});})();</script>")
i = s.find('<script')  # before the app's own scripts, so the names are reserved early
assert i > 0, 'no </body>'
s = s[:i] + hook + s[i:]
# the phone has the coin pictures inside the app: the test copy gets the list and small pictures too (faults with repeated pictures were invisible without them)
import os, base64
C = 'BTC,ETH,SOL,BNB,XRP,DOGE,ADA,LINK,LTC,CORE,CATI,AVAX,DOT,TRX,_binance,_mexc,_bybit,_bitget,_okx'
s = s.replace('/*LG360*/""', '/*LG360*/"' + C + '"')
d = os.path.join(os.path.dirname(os.path.abspath(dst)), 'logos'); os.makedirs(d, exist_ok=True)
for c in C.split(','):
    open(os.path.join(d, c + '.webp'), 'wb').write(base64.b64decode('UklGRj4AAABXRUJQVlA4IDIAAADQAQCdASoQABAAAUAmJaACdLoB+AADsAD+8JCj/4cp8OU+HKf8OU/9QZ8tD5aH63AAAA=='))
open(dst, 'w', encoding='utf-8').write(s)
print('hook ok')
