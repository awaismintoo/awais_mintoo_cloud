s=open(__import__('sys').argv[1],encoding='utf-8').read()
a="        var FAILN = 0;"; assert a in s
s=s.replace(a,"        window.__S = function () { return S; }; window.__go = function (w, b) { gotoWin(w, b); }; window.__back = function () { return window.__mwBackStep && window.__mwBackStep(); };\n"+a,1)
b="        window.__abRealN = function () {"; assert s.count(b)==1
s=s.replace(b,"        window.__abT = { D: function () { return D; }, guardian: guardian, close: close, passInfo: passInfo, passedNow: passedNow, lossCool: lossCool, open: open, gStop: gStop, abStopAll: abStopAll, realClose: realClose, realSync: realSync };\n"+b,1)
open(__import__('sys').argv[2],'w',encoding='utf-8').write(s); print('hook ok')
