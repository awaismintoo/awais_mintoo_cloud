"""3.8 checks: order book answers, pump memory, break-even to the cent, own trades on the chart, dragging the stop with a finger, warnings, practice, three times, the private lock."""
import asyncio,sys,os
src=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'t360.py')).read().split('\nasync def main():')[0];exec(src,globals())
GEN='''(()=>{var now=Date.now(),rn=s=>{var x=Math.sin(s*12.9898)*43758.5453;return x-Math.floor(x)};window.__P=0;
var p1=t=>{var m=(now-t)/6e4,b=20+.25*Math.sin(m/40)+.12*Math.sin(m/7);if(m<9)b*=1+Math.min(.11,.045+(9-m)*.016)-(m<3?.02:0);var h=Math.floor(m/60);if(h%61===30){var u=m%60;b*=1+.09*Math.exp(-Math.pow((u-30)/14,2))}return b};
window.__kl350=(x,c,iv,n,end)=>{if(c==='NONE')return Promise.reject(new Error('x'));var S={'1m':6e4,'5m':3e5,'15m':9e5,'1h':36e5,'4h':144e5,'1d':864e5}[iv]||9e5,e=Math.min(end||now,Date.now()),K=[];for(var i=n-1;i>=0;i--){var t=Math.floor(e/S)*S-i*S,q=[];for(var j=0;j<=10;j++)q.push(p1(t+S*j/10)*(1+.0012*(rn(t/6e4+j)-.5)));K.push({t:t,o:q[0],h:Math.max(...q),l:Math.min(...q),c:q[10],v:8e4*S/6e4,s:String(q[10])})}return Promise.resolve(K)};
var g0=window.__get350;window.__get350=u=>{if(/fapi.*depth/.test(u)){var b=[],a=[];for(var i=0;i<200;i++){b.push([String(100-.01-i*.01),'10']);a.push([String(100+.01+i*.01),'5'])}return Promise.resolve({bids:b,asks:a})}return g0(u)};
setInterval(()=>__n350('binance:SOL='+(window.__P||p1(Date.now())).toFixed(4)+'@20'),300)})()'''
async def main():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost']);o=b.new_context
    async def nc(**k): k.update(has_touch=True,is_mobile=True);return await o(**k)
    b.new_context=nc
    pg=await page(b,False,"localStorage.setItem('mintoosuite_tmode','pm');localStorage.setItem('mw_pa670real','0');localStorage.setItem('mw_px804','{}');localStorage.setItem('mw_see361',JSON.stringify({v381:1,live:0,meter:1}));")
    J=pg.evaluate;W=pg.wait_for_timeout;await pg.set_viewport_size({'width':411,'height':866});await J("setInterval(()=>['wtour','mwAgree','mwcoach','huPop','rcbanner','mwmodeov'].forEach(i=>{var e=document.getElementById(i);e&&e.remove()}),50)");await J(GEN)
    # sums
    r=await J("""(()=>{var L=[];for(var i=1;i<200;i++)L.push([100-i*.01,10]);var A=[];for(i=1;i<200;i++)A.push([100+i*.01,5]);var o={b:L,a:A},w=__out38.within(o,-1,1),k=__out38.walk(o,-1,2000),z=__out38.walk(o,1,1e9);return[w.v,w.all,k.pc,k.part,z.part<1]})()""")
    ck('order book: money within 1% and the cost of leaving',98000<r[0]<100600 and r[1]==0 and abs(r[2]-.015)<.002 and r[3]>.999 and r[4],r)
    r=await J("""(()=>{var o=[{x:'binance',s:'SOLUSDT',en:20,q:25,g:1,at:Date.now()-1e3},{x:'mexc',s:'QQQUSDT',en:.0123,q:4e4,g:-1,at:Date.now()-1e3}];return o.map(t=>{var p=__even38(t),f=__sim350.fee(t.x,t.s.replace('USDT',''));return((p-t.en)*t.g-(p+t.en)*f)*t.q})})()""");ck('at the break-even price the result is zero to the cent',all(abs(x)<.005 for x in r),r)
    r=await J("""(()=>{var K=[],i;for(i=0;i<200;i++)K.push({t:i*36e5,o:1,h:1.005,l:.995,c:1});K[50]={t:50*36e5,o:1,h:1.1,l:1,c:1.09};K[51]={t:51*36e5,o:1.09,h:1.2,l:1.08,c:1.1};for(i=52;i<80;i++)K[i].c=1.02;K[120]={t:120*36e5,o:1,h:1,l:.9,c:.92};var m=__mem38(K);return[m.m.length,m.m[0].g,+m.m[0].pk.toFixed(1),m.m[0].ph,+m.m[0].h4.toFixed(1),m.m[1].g,+m.m[1].pk.toFixed(1)]})()""");ck('pump memory finds the moves and their size',r==[2,1,20.0,1,2.0,-1,10.0],r)
    # the chart
    await J("__openChart625('SOL','bn')");await W(3500);await J("__ptrade.quick({x:'binance',sym:'SOLUSDT',side:'LONG',lev:5,margin:100,slPct:6,tpPct:20})");await W(2000)
    r=await J("(()=>{var g=document.getElementById('sg38'),l=document.getElementById('live548');return[g&&getComputedStyle(g).display,l?getComputedStyle(l).display:'none',__ptrade.A().pos[0].sl]})()");ck('handle on the stop line; the live box stays hidden when it is switched off',r[0]=='flex' and r[1]=='none',r)
    q=await J("(()=>{var r=document.getElementById('sg38').getBoundingClientRect();return[r.left+26,r.top+22]})()")
    # a finger pulls the stop 60 px up
    c=await pg.context.new_cdp_session(pg);T=lambda t,y:c.send('Input.dispatchTouchEvent',{'type':t,'touchPoints':[] if t=='touchEnd' else [{'x':q[0],'y':y}]})
    n0=await J("__mintoo.cx.n+'|'+__mintoo.cx.off+'|'+scrollY");await T('touchStart',q[1])
    for i in range(1,13):await T('touchMove',q[1]-5*i);await W(16)
    m=await J("(()=>{var l=document.getElementById('sl38');return[getComputedStyle(l).display,l.textContent]})()");await T('touchEnd',0);await W(600)
    a=await J("(()=>{var p=__ptrade.A().pos[0],r=document.getElementById('sg38').getBoundingClientRect();return[p.sl,p.entry,r.top+22,localStorage.length>0&&Object.keys(localStorage).some(k=>{try{var j=JSON.parse(localStorage[k]);return j&&j.pos&&j.pos[0]&&j.pos[0].sl===p.sl}catch(e){return false}})]})()")
    ck('a finger moves the stop, the chart itself stays',m[0]=='block' and 'risks' in m[1] and a[0]>r[2]+.05 and a[0]<a[1] and abs(a[2]-(q[1]-60))<8 and a[3] and n0==await J("__mintoo.cx.n+'|'+__mintoo.cx.off+'|'+scrollY"),[m,r[2],a,q,n0])
    r=await J("(()=>{var o=__rows360().find(x=>x.w==='hand');__stop38(o,999);var a=__ptrade.A().pos[0].sl,p=__px350('binance','SOL',2e4);__stop38(o,.001);var b=__ptrade.A().pos[0].sl;__stop38(o,o.en*.95);return[a<p&&a>p*.99,b>o.en*.8,b]})()");ck('a stop can not be put past the price nor behind the liquidation',r[0] and r[1],r)
    # warnings: near the stop, costs covered, half gone
    r=await J("""(()=>{var v=[],R=window.__rows360,X=window.__px350,p=0,o={w:'hand',s:'WRNUSDT',x:'binance',g:1,en:100,q:5,sl:94,at:Date.now()-5e3};navigator.vibrate=x=>{v.push(x);return true};window.__rows360=()=>[o];window.__px350=(x,s)=>p;window.__w38=[];[95,95,100.5,101,103,101,101].forEach(q=>{p=q;__watch38()});window.__rows360=R;window.__px350=X;return[__w38.map(x=>x[1]),v.length]})()""");ck('warnings come once each, with vibration',len(r[0])==3 and 'stop is near' in r[0][0] and 'covered its costs' in r[0][1] and 'half of the profit' in r[0][2] and r[1]==3,r)
    await J("__ptrade.closeAll();0");await W(4000)
    r=await J("""(()=>{var c=document.createElement('canvas');c.width=400;c.height=300;var x=c.getContext('2d'),n=Date.now(),s=[];for(var i=0;i<60;i++)s.push({t:n-(59-i)*6e4,o:20,h:20.1,l:19.9,c:20});var t=__tr360().find(q=>q.end);if(!t)return'no closed trade';t.at=n-40*6e4;t.end=n-20*6e4;var cnt=0,f=x.arc;x.arc=function(){cnt++;return f.apply(x,arguments)};__drawn361(x,{W:360,T:0,A:280,x:i=>i*6,y:p=>140-(p-20)*30,s:s,P:0,L:60,sym:'SOLUSDT',ex:'binance',o:{},L9:{},dark:0});return cnt})()""");ck('a closed trade is drawn on the candles',r==1,r)
    # the windows
    await J("document.getElementById('pb361').click()");await W(300);r=await J("[...document.querySelectorAll('#pm361 [data-c361^=x38]')].map(e=>e.textContent)");ck('the + menu has all eight',len(r)==8,r)
    await J("document.querySelector('#pm361 [data-c361=\"x38:out\"]').click()");await W(1500);r=await J("[document.querySelector('#p38 .bd38').textContent,document.querySelectorAll('#p38').length]");ck('Can I get out shows the book',"Can leave within 1%" in r[0] and r[1]==1,r)
    await J("__mwBackStep()");r=await J("document.getElementById('p38')?1:0");ck('Back closes it',r==0,r)
    await J("__act38('x38:mem')");await W(1200);r=await J("document.querySelector('#p38 .bd38').textContent");ck('Pump memory',"pumps in" in r and "after 4 hours" in r,r[:200])
    await J("__act38('x38:three')");await W(1500);r=await J("[...document.querySelectorAll('#p38 .hd38~* b, #p38 .all')].map(e=>e.textContent)");ck('Three time frames',len(r)==4 and '…' not in r,r)
    await J("__act38('x38:prac')");await W(2500);r=await J("""(async()=>{var z=ms=>new Promise(r=>setTimeout(r,ms)),c=k=>document.querySelector('#p38 [data-p38="'+k+'"]').click();c('fast');c('fast');c('long');await z(900);var a=document.querySelector('#p38 .a').textContent;c('exit');var b=document.querySelector('#p38 .a').textContent;for(var i=0;i<200&&!/Your result/.test(document.querySelector('#p38 .f').textContent);i++)await z(120);return[a,b,document.querySelector('#p38 .f').textContent,JSON.parse(localStorage.mw_pr38).n,__ptrade.A().pos.length]})()""");ck('practice: long, close, result, no trade opened',r[0].startswith('Long') and r[1].startswith('No trade') and 'Your result' in r[2] and r[3]==1 and r[4]==0,r)
    await J("__p38.shut()")
    # the lock, with a file made here for the test
    r=await J("""(async()=>{var E=new TextEncoder,js=E.encode("(function(A,b){return{run:function(){A.open('OPEN38','ok '+b.byteLength)}}})"),n=new Uint8Array(4+js.length+300);new DataView(n.buffer).setUint32(0,js.length,true);n.set(js,4);var k=await crypto.subtle.importKey('raw',E.encode('ABCDEFGHIJKLMNOP'),'PBKDF2',false,['deriveKey']);k=await crypto.subtle.deriveKey({name:'PBKDF2',hash:'SHA-256',salt:E.encode('mintoo38'),iterations:200000},k,{name:'AES-GCM',length:256},false,['encrypt']);var iv=crypto.getRandomValues(new Uint8Array(12)),d=new Uint8Array(await crypto.subtle.encrypt({name:'AES-GCM',iv:iv},k,n)),f=new Uint8Array(12+d.length);f.set(iv);f.set(d,12);return btoa(String.fromCharCode.apply(0,f))})()""")
    import base64;F=base64.b64decode(r)
    async def h(rt):await rt.fulfill(status=200,body=F,content_type='application/octet-stream')
    await pg.context.route('**/twin.dat',h);await J("__mwK.it('overview')");await W(1200)
    m=await J("(()=>{var r=document.querySelector('#nb648 .lg649').getBoundingClientRect();return[r.left+r.width/2,r.top+r.height/2]})()");T2=lambda t:c.send('Input.dispatchTouchEvent',{'type':t,'touchPoints':[] if t=='touchEnd' else [{'x':m[0],'y':m[1]}]})
    await T2('touchStart');await W(3300);await T2('touchEnd');await W(500);r=await J("[document.querySelector('#p38 .hd38 b').textContent,__mintoo.win]");ck('holding the M for 3 seconds asks for the code and does not open the profile',r==['🔒 Private','overview'],r)
    S="""([k,a,b])=>{var q=s=>document.querySelector('#p38 '+s);if(k!==null)q('.k').value=k;q('.a').value=a;if(b!==null)q('.c').value=b;q('[data-p38=go]').click()}"""
    await J(S,['ABCD-EFGH-IJKL-MNOQ','geheim1','geheim1']);await W(2500);w=await J("document.querySelector('#p38 .m').textContent");await J(S,['abcd-efgh-ijkl-mnop','geheim1','geheim1']);await W(4000);r=await J("document.querySelector('#p38 .hd38').textContent");ck('wrong key refused, right key opens','not right' in w and 'OPEN38ok 300' in r,[w,r])
    r=await J("Object.keys(localStorage).map(k=>localStorage[k]).filter(v=>/geheim1|ABCDEFGHIJKLMNOP/.test(v)).length");ck('neither code nor key is stored readable',r==0,r)
    await J("__p38.shut();__v38.lock();__v38.ask()");await W(300);await J(S,[None,'geheim2',None]);await W(2500);w=await J("document.querySelector('#p38 .m').textContent");await J(S,[None,'geheim1',None]);await W(4000);r=await J("document.querySelector('#p38 .hd38').textContent");ck('after closing only his code opens it',w=='That is not the code.' and 'OPEN38' in r,[w,r])
    await J("__p38.shut()");await pg.touchscreen.tap(*m);await W(1500);r=await J("__mintoo.win");ck('a normal tap on the M still opens the profile',r!='overview',r)
    ck('no page errors',not pg.errs,pg.errs[:3])
    print('t380: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []');await b.close()
asyncio.run(main())
