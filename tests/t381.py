"""3.8.1 checks: a planned trade lives on one exchange, the chart page scrolls with a finger, its size never changes."""
import asyncio,sys,os
src=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'t380.py')).read().split('\nasync def main():')[0];exec(src,globals())
# one coin (INIT) costs 20% more on Bybit; the other (AAA) is equal everywhere. Clear up trend so that the rules say go
NET='''(()=>{window.__PR={INIT:{bybit:.2075,binance:.1764,mexc:.172,okx:.1761},AAA:{bybit:1.0004,binance:1,mexc:.9998,okx:1.0001},BBB:{bybit:5}};window.__ASK=[];
window.__kl350=(x,c,iv,n,end)=>{__ASK.push(x+':'+c+':'+iv);var P=(__PR[c]||{})[x];if(!P)return Promise.reject(new Error('not listed'));var S={'1m':6e4,'3m':18e4,'5m':3e5,'15m':9e5,'1h':36e5}[iv]||9e5,N=Date.now(),e=Math.floor(N/S)*S,f=t=>P*(1-.0000022*Math.pow((N-t)/6e4,1.0)*1+.0009*Math.sin(t/9e5)),K=[];for(var i=n-1;i>=0;i--){var t=e-i*S,o=f(t),q=f(Math.min(t+S,N));K.push({t:t,o:o,h:Math.max(o,q)*1.004,l:Math.min(o,q)*.996,c:q,v:1e5,s:String(q)})}K[K.length-1].c=P;return Promise.resolve(K)};
var g0=window.__get350;window.__get350=u=>/depth|orderbook|books/.test(u)?Promise.reject(new Error('none')):g0(u);
setInterval(()=>{var s=[];Object.keys(__PR).forEach(c=>Object.keys(__PR[c]).forEach(x=>s.push(x+':'+c+'='+__PR[c][x]+'@20')));__n350(s.join(';'))},300)})()'''
# the same place: one or two pixels of rounding differ between machines and are not a jump
def NR(p,q): return all(abs(x-y)<=2 for x,y in zip(p,q))
async def main():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost']);o=b.new_context
    async def nc(**k): k.update(has_touch=True,is_mobile=True);return await o(**k)
    b.new_context=nc
    pg=await page(b,False,"localStorage.setItem('mintoosuite_tmode','pm');localStorage.setItem('mw_pa670real','0');localStorage.setItem('mw_px804','{}');localStorage.setItem('mw_zero350','1');localStorage.setItem('mw_ab',JSON.stringify({v:1,on:0,start:1000,eq:1000,cash:900,risk:1,lev:3,maxOpen:3,pos:[{id:'old1',x:'binance',sym:'INITUSDT',side:'LONG',mode:'TREND',entry:.207,qty:100,margin:7,sl:.2,R:.007,tier:1,best:.207,at:Date.now()-6e4,slip:0}],grid:{},hist:[{x:'binance',sym:'INITUSDT',side:'LONG',mode:'TREND',entry:.2,exit:.207,pl:1,r:1,at:Date.now()-9e5,end:Date.now()-6e5}],curve:[],day:'',dayStart:1000,peak:1000,halt:'',mode:{},consent:1,log:[],rulesV:'r535-20nov'}));")
    J=pg.evaluate;W=pg.wait_for_timeout;await pg.set_viewport_size({'width':411,'height':866});await J("setInterval(()=>['wtour','mwAgree','mwcoach','huPop','rcbanner','mwmodeov'].forEach(i=>{var e=document.getElementById(i);e&&e.remove()}),50)");await J(NET);await W(1200)
    r=await J("(()=>{var s=__abD();return[s.pos.map(p=>p.x),s.hist.map(p=>p.x)]})()");ck('older paper trades say Bybit, where they were priced',r==[['bybit'],['bybit']],r)
    r=await J("[__gap381('binance','INITUSDT'),__gap381('bybit','INITUSDT'),__gap381('mexc','AAAUSDT'),__gap381('bybit','BBBUSDT'),__own381('binance','BBBUSDT')]");ck('a price gap between exchanges is seen; one price alone is no gap; no price of another exchange',abs(r[0])>10 and r[1]>15 and abs(r[2])<.1 and r[3] is None and r[4]==0,r)
    r=await J("(async()=>{__ASK=[];var a=await __autobot.analyse('AAAUSDT','mexc');return[a.x,a.px,__ASK.every(q=>q.startsWith('mexc:')),__ASK.length]})()");ck('candles come from the exchange of the trade',r[0]=='mexc' and abs(r[1]-.9998)<.02 and r[2] and r[3]==3,r)
    T="""(sym,x)=>{var s=__abD(),n=s.pos.length;s.cash=1000;var a={sym:sym,x:x,px:__PR[sym.replace('USDT','')][x]||1,side:'LONG',adx:40,at5:.01*(__PR[sym.replace('USDT','')][x]||1),at15:.02,hi:1,lo:.9,why:'test'};var r=__abT.open(a,'TREND');return[s.pos.length-n,r&&r.x,r&&r.entry,s.log[0].m]}"""
    r=await J("("+T+")('INITUSDT','binance')");ck('INIT is not traded while the exchanges disagree, with the reason',r[0]==0 and '% above' in r[3] or '% below' in r[3],r)
    r=await J("("+T+")('BBBUSDT','binance')");ck('no own price, no trade',r[0]==0 and 'no live price from Binance' in r[3],r)
    r=await J("("+T+")('AAAUSDT','mexc')");ck('a trade opens at the price of its own exchange',r[0]==1 and r[1]=='mexc' and .9998<=r[2]<1.004,r)
    await J("__PR.AAA.bybit=1.2;__PR.AAA.binance=1.2;0");await W(5500);r=await J("__abD().pos.filter(p=>p.sym==='AAAUSDT').map(p=>[p.best,p.sl<p.entry])");ck('a jump on another exchange does not touch it',len(r)==1 and r[0][0]<1.01 and r[0][1],r)
    await J("__PR.AAA.mexc=.97;0");await W(9000);r=await J("(()=>{var h=__abD().hist[0]||{};return[h.sym,h.x,h.exit,h.why,__abD().pos.length,__abD().log.slice(0,4).map(l=>l.m)]})()");ck('it closes at the price of its own exchange',r[0]=='AAAUSDT' and r[1]=='mexc' and .96<r[2]<1 and 'stop' in r[3],r)
    # a whole round of the scanner, asked of the ticked exchange only
    async def tk(rt):await rt.fulfill(status=200,content_type='application/json',headers={'access-control-allow-origin':'*'},body='{"retCode":0,"result":{"list":[{"symbol":"AAAUSDT","lastPrice":"1","bid1Price":"1","ask1Price":"1","turnover24h":"9e7","price24hPcnt":"0.01","fundingRate":"0.0001"},{"symbol":"INITUSDT","lastPrice":"0.2075","bid1Price":"0.2075","ask1Price":"0.2075","turnover24h":"9e7","price24hPcnt":"0.1","fundingRate":"0.0001"}]}}')
    await pg.context.route('**/v5/market/tickers?category=linear',tk);await J("__PR.AAA={binance:1,mexc:1,bybit:1};__ASK=[];(()=>{var s=__abD();s.halt='';s.on=1;s.lastAt=0;s.pos.length=0;__autobot.scan()})();0")
    for i in range(30):
        await W(500)
        if await J("__abD().lastAt>0"):break
    r=await J("(()=>{var s=__abD();return[s.last.map(x=>x.s).sort(),[...new Set(__ASK.filter(q=>/:(15m)$/.test(q)).map(q=>q.split(':')[0]))],s.note]})()");await J("__abD().on=0;__abD().lastAt=0;0");ck('a round of the scanner reads the candles of the chosen exchange',r[0]==['AAAUSDT','INITUSDT'] and r[1]==['binance'],r)
    # the chart page and the finger
    await J(GEN);await J("__openChart625('SOL','bn')");await W(2500);c=await pg.context.new_cdp_session(pg)
    async def sw(y0,y1,ms,x=200):
        T2=lambda t,y:c.send('Input.dispatchTouchEvent',{'type':t,'touchPoints':[] if t=='touchEnd' else [{'x':x,'y':y}]});n=max(2,ms//16);await T2('touchStart',y0)
        for i in range(1,n+1):await T2('touchMove',y0+(y1-y0)*i/n);await W(10)
        await T2('touchEnd',0);await W(700)
    H="(()=>{var g=document.getElementById('cv').getBoundingClientRect();return[scrollY,Math.round(g.height),Math.round(document.getElementById('dk361').getBoundingClientRect().top-g.bottom)]})()"
    a=await J(H);await sw(600,300,300);d=await J(H);await sw(300,600,300);e=await J(H);ck('a swipe on the candles scrolls the page, the chart keeps its size',d[0]>a[0]+150 and abs(e[0]-a[0])<150 and a[1]==d[1]==e[1] and 0<=a[2]<4,[a,d,e])
    await J("__openChart625('SOL','bn')");await W(1500);b1=await J(H);await sw(500,300,300,385);d=await J(H);ck('also on the prices at the right border',NR(b1,a) and d[0]>a[0]+80,[a,b1,d])
    await J("__openChart625('SOL','bn')");await W(1500);await J("document.getElementById('pb361').click();document.querySelector('#pm361 [data-c361=page]').click()");await W(2500);d=await J(H);await J("document.getElementById('pb361').click();document.querySelector('#pm361 [data-c361=page]').click()");await W(2500);e=await J(H);ck('Page down goes to the details and back',d[0]>a[0]+500 and NR(e,a),[d,e])
    await J("document.querySelector('.ar381').click()");await W(1200);r=await J("[getComputedStyle(document.querySelector('#view .cpbar')).display,getComputedStyle(document.getElementById('up381')).display]");d=await J(H);o=await J("(()=>{var a=document.getElementById('up381').getBoundingClientRect(),b=document.getElementById('pb361').getBoundingClientRect();return a.top>=b.bottom||b.top>=a.bottom})()");await J("document.getElementById('up381').click()");await W(1200);e=await J(H);ck('the arrow folds Long / Short away, the chart gets the room, and back',o and r==['none','flex'] and d[1]>a[1]+30 and 0<=d[2]<4 and NR(e,a),[r,d,e,a])
    # a chart always opens with its price on the screen, whatever happened before; Reset brings everything back
    await J("__mintoo.cx.vp=2.5;__mintoo.cx.vz=6;drawChart();0");await W(1800);r=await J("JSON.parse(localStorage.mw_zoom361)");ck('a shift up or down is never saved',r['p']==0 and r['v']==1,r)
    await J("__openChart625('BTC','bn')");await W(1500);r=await J("[__mintoo.cx.vp,__mintoo.cx.vz]");ck('the next chart opens straight',r==[0,1],r)
    await J("__openChart625('SOL','bn')");await W(1500);a=await J(H);await sw(600,300,300);await J("document.querySelector('#view [data-r25=more]').click();__mintoo.cx.vp=2.5;__mintoo.cx.n=200;__mintoo.cx.off=60;document.querySelector('#view [data-r25=reset]').click()");await W(1500);r=await J("[__mintoo.cx.vp,__mintoo.cx.vz,__mintoo.cx.n,__mintoo.cx.off,document.querySelectorAll('#view .r25open').length]");e=await J(H);ck('Reset puts all back',r==[0,1,45,0,0] and NR(e,a),[r,a,e])
    # a tap on the pill opens a paper trade and the live box
    await J("__openChart625('SOL','bn')");await W(1500);q=await J("(()=>{var r=document.getElementById('fab547_LS').getBoundingClientRect();return[r.left+18,r.top+r.height/2]})()");await pg.touchscreen.tap(*q);await W(2500);r=await J("[__ptrade.A().pos.length,getComputedStyle(document.getElementById('live548')).display,document.getElementById('live548').textContent.includes('SOL')]");ck('a tap on the pill opens the trade and shows the live box',r==[1,'block',True],r);await J("__ptrade.closeAll();0");await W(1500)
    # the meter is folded; its box closes with the cross and with Back
    r=await J("(async()=>{var h=document.documentElement.classList,z=ms=>new Promise(r=>setTimeout(r,ms)),v=()=>{var e=document.getElementById('mb382');return!!e&&getComputedStyle(e).display!=='none'},o=[h.contains('nm361')];document.querySelector('.mp381').click();await z(400);o.push(h.contains('nm361'));document.querySelector('.mp381').click();await z(300);document.querySelector('#m361 .ii').click();await z(200);o.push(v());document.querySelector('#mb382 u').click();await z(200);o.push(v());document.querySelector('#m361 .ii').click();await z(200);o.push(__mwBackStep(),v());document.getElementById('pb361').click();o.push(h.contains('pm361'));document.querySelector('#pm361 .tp381 u').click();o.push(h.contains('pm361'));return o})()");ck('move meter on, folds and comes back, every box has a cross',r==[False,True,True,False,True,False,True,False],r)
    # two fingers: zoom, and the page stays
    await J("__openChart625('SOL','bn')");await W(1500);a=await J("[scrollY,__mintoo.cx.n]")
    tp=lambda t,d:c.send('Input.dispatchTouchEvent',{'type':t,'touchPoints':[] if t=='touchEnd' else [{'x':200-d,'y':400-d,'id':1},{'x':200+d,'y':400+d+(d-40)/2,'id':2}]})
    await tp('touchStart',40)
    for i in range(1,13):await tp('touchMove',40+i*6);await W(16)
    await tp('touchEnd',0);await W(600);r=await J("[scrollY,__mintoo.cx.n]");ck('two fingers zoom, the page stays',r[0]==a[0] and r[1]<a[1],[a,r])
    # the M: a real long press marks text and takes the touch away unless the app stops it
    r=await J("""(async()=>{var E=new TextEncoder,js=E.encode("(function(A,b){return{run:function(){A.open('OPEN38','ok')}}})"),n=new Uint8Array(4+js.length+300);new DataView(n.buffer).setUint32(0,js.length,true);n.set(js,4);var k=await crypto.subtle.importKey('raw',E.encode('ABCDEFGHIJKLMNOP'),'PBKDF2',false,['deriveKey']);k=await crypto.subtle.deriveKey({name:'PBKDF2',hash:'SHA-256',salt:E.encode('mintoo38'),iterations:200000},k,{name:'AES-GCM',length:256},false,['encrypt']);var iv=crypto.getRandomValues(new Uint8Array(12)),d=new Uint8Array(await crypto.subtle.encrypt({name:'AES-GCM',iv:iv},k,n)),f=new Uint8Array(12+d.length);f.set(iv);f.set(d,12);return btoa(String.fromCharCode.apply(0,f))})()""")
    import base64;F=base64.b64decode(r)
    async def tw(rt):await rt.fulfill(status=200,body=F,content_type='application/octet-stream')
    await pg.context.route('**/twin.dat',tw);await J("__openChart625('SOL','bn')");await W(1500)
    m=await J("(()=>{var r=document.querySelector('#nb648 .lg649').getBoundingClientRect();return[r.left+r.width/2,r.top+r.height/2]})()")
    async def hold(ms):
        await c.send('Input.dispatchTouchEvent',{'type':'touchStart','touchPoints':[{'x':m[0],'y':m[1]}]});await W(ms//2);await c.send('Input.dispatchTouchEvent',{'type':'touchMove','touchPoints':[{'x':m[0]+4,'y':m[1]+3}]});await W(ms//2);await c.send('Input.dispatchTouchEvent',{'type':'touchEnd','touchPoints':[]});await W(400)
    r=await J("(()=>{var e=new Event('touchstart',{bubbles:true,cancelable:true});e.touches=[{clientX:9,clientY:9}];document.querySelector('#nb648 .lg649').dispatchEvent(e);window.dispatchEvent(new Event('touchcancel'));return[e.defaultPrevented,getComputedStyle(document.querySelector('header.nav')).userSelect,getComputedStyle(document.querySelector('header.nav b')||document.querySelector('header.nav')).userSelect]})()");ck('Android can not mark text at the M',r==[True,'none','none'],r)
    await hold(3400);r=await J("[(document.querySelector('#p38 .hd38 b')||{}).textContent,getSelection().toString(),__mintoo.win]");ck('holding the M asks for the code',r==['🔒 Private','','chart'],r)
    S="""([k,a,b])=>{var q=s=>document.querySelector('#p38 '+s);if(k!==null)q('.k').value=k;q('.a').value=a;if(b!==null)q('.c').value=b;q('[data-p38=go]').click()}"""
    await J("(()=>{var N=window.MintooNative=window.MintooNative||{};window.__mwTok=window.__mwTok||'t';window.__u='';N.put38=(t,v)=>{__u=v;return true};N.get38=t=>__u})()");await J(S,['ABCDEFGHIJKLMNOP','geheim1','geheim1']);await W(4000)
    r=await J("[document.querySelector('#p38 .hd38 b').textContent,!!document.querySelector('#p38 [data-l38]'),__u]");ck('it opens, with Lock now',r==['OPEN38',True,'ABCDEFGHIJKLMNOP'],r)
    # Android loaded the page again: the phone still has the key
    await J("__p38.shut();(()=>{var u=__u;__v38.lock();__u=u})()");await hold(3400);await W(2500);r=await J("document.querySelector('#p38 .hd38 b').textContent");ck('after a reload by Android no code is asked',r=='OPEN38',r)
    # really closed: the phone wiped it, also when the page itself was still alive
    await J("__p38.shut();__u=''");await hold(3400);r=await J("document.querySelector('#p38 .hd38 b').textContent");ck('after a real close the code is asked again',r=='🔒 Private',r)
    await J(S,[None,'geheim1',None]);await W(4000);await J("document.querySelector('#p38 [data-l38]').click()");r=await J("[document.querySelectorAll('#p38').length,__u]");ck('Lock now locks at once',r==[0,''],r)
    # seven taps on the version
    await J("__mwK.it('overview')");await W(800);r=await J("""(async()=>{var i=document.querySelector('#sheetMenu .mwmh i');if(!i)return'no version chip';for(var n=0;n<7;n++){i.dispatchEvent(new MouseEvent('click',{bubbles:true,cancelable:true}));await new Promise(r=>setTimeout(r,120))}return[i.textContent,localStorage.mw_owner]})()""");ck('seven taps on Version switch the owner mode on',r[1]=='1' and r[0].startswith('Version '),r)
    ck('no page errors',not pg.errs,pg.errs[:3])
    print('t381: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []');await b.close()
asyncio.run(main())
