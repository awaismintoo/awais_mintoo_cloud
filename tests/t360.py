"""3.6.0 checks: MSAATB pump rule (short after the spike turned), exits, sleeping phone, no chasing, grid and scalp off."""
import asyncio,sys,os
src=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'t352.py')).read().split('async def main():')[0];exec(src,globals())
# one-minute candles from a price path: minutes ago -> price
FAKE="""(function(){window.__M=null;var o=window.__kl350;window.__kl350=function(x,c,iv,n,end){var f=window.__M&&__M[c];if(!f)return Promise.reject(new Error('x'));var S={'1m':6e4,'5m':3e5,'15m':9e5,'1h':36e5}[iv],now=Math.floor(Date.now()/S)*S,K=[];for(var i=n-1;i>=0;i--){var t=now-i*S,k=iv==='1h'?{o:f.h||100,h:f.h||100,l:f.h||100,c:f.h||100,v:f.q||1e6}:f.m(t);K.push({t:t,o:k.o,h:k.h,l:k.l,c:k.c,v:k.v||1000,s:String(k.c)})}return Promise.resolve(K)};
window.__path=function(P,q,h){/* P: closed one-minute closes, the last one is the newest closed candle */var now=Math.floor(Date.now()/6e4)*6e4;return{q:q,h:h,m:function(t){var i=P.length-Math.round((now-t)/6e4),g=function(j){return j<0?P[0]:j>=P.length?P[P.length-1]:P[j]},o=g(i-1),c=g(i);return{o:o,c:c,h:Math.max(o,c),l:Math.min(o,c),v:Math.abs(c/o-1)>.05?9e5:2e4}}}}})()"""
async def main():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
    pg=await page(b,False,"localStorage.setItem('mintoosuite_tmode','pm');localStorage.setItem('mw_pa670real','0');localStorage.setItem('mw_pumpauto626','1');localStorage.setItem('mw_slot337','100');localStorage.setItem('mw_px804','{}');")
    J=pg.evaluate;await J(FAKE);await J("__spk360.set('all',0)");await J("__m311.sharp=(K,i)=>{var d=(K[i].c/K[i-1].c-1)*100;return d>=2.5?1:d<=-2.5?-1:0};__m311.facts=()=>Array(19).fill(1);window.__sc={ps:1};__m311.score=k=>__sc[k]||-1;__M0={};var k9=__kl350;__kl350=(x,c,iv,n,e)=>c==='BTC'?Promise.resolve([]):k9(x,c,iv,n,e);0");await J("window.__cap11.set({on:1,pump:1000,plan:0});0")
    # the pure rule
    r=await J("""(()=>{var k=(o,c,v)=>({o:o,c:c,h:Math.max(o,c),l:Math.min(o,c),v:v||500}),L=[100,100,100,107.5,109,108,105.6],K=L.map((c,i)=>Object.assign(k(i?L[i-1]:c,c),{t:i*6e4}));var f=__spk360t.find(K,0,1440*10,0),t=__spk360t.turn(K,f.t);var S=[100,100,103.5,105],K2=S.map((c,i)=>Object.assign(k(i?S[i-1]:c,c),{t:i*6e4}));return[f.i,t.top,t.e.c,__spk360t.find(K2,0,1440*10,0),!!__spk360t.find([k(100,100),k(100,105.5)].map((a,i)=>Object.assign(a,{t:i*6e4})),20,14400,0),!!__spk360t.find([k(100,100),k(100,105.5)].map((a,i)=>Object.assign(a,{t:i*6e4})),5,14400,0)]})()""")
    ck('the rule: sharp spike, top, 3% back; a slow pump is ignored',r==[3,109,105.6,None,True,True],r)
    # a pump alert alone opens nothing. a sharp minute counts when it closed at most 15 seconds before the alert
    async def sharp(c,path,px,down=0):
        now=await J("Date.now()%60000")
        if now>9000 or now<1000: await pg.wait_for_timeout(int((61500-now)%60000))
        await J("([c,q])=>{__M=__M||{};__M[c]=__path(q,1e6,100)}",[c,path]);await J(("__pa331in(['%s','Binance','%s','%s8.0%% in 1 min',%s])")%('0' if down else '1',c,'-' if down else '+',px));await pg.wait_for_timeout(2600)
    async def turned(c,path):
        await J("([c,q])=>{__M[c]=__path(q,1e6,100);__spk360.C()[c].next=0}",[c,path])
    A="__pa331in(['1','Binance','%s','+8.0%% in 1 min',%s])"
    await sharp('AAA',[100,100,100,108],'108')
    r=await J("[__pa643.O().length,(__spk360.C().AAA||{}).st,__pa643.SK()[0].why]");ck('a pump is not chased',r[0]==0 and r[1]=='top',r)
    # the turn opens one short, with the stop above the top
    await J("(()=>{var d=()=>{};window.__z=setInterval(()=>__n350('binance:AAA=106@20'),200)})()");await turned('AAA',[100,100,100,110,106]);await pg.wait_for_timeout(6500)
    r=await J("__pa643.O().map(a=>[a.sym,a.sg,Math.abs(a.en/106-1)<.02,Math.abs(a.stop/111.3-1)<.02,a.tp===0,a.mg*a.lev*a.stp<=5.3,a.lev*a.stp<=.33])");ck('the turn opens one short, stop 5% above, half risk',r==[['AAAUSDT',-1,True,True,True,True,True]],r)
    # the old stop tricks do not touch it: small profit, then back: still open with the same stop
    s0=await J("__pa643.O()[0].stop");await J("clearInterval(__z);__z=setInterval(()=>__n350('binance:AAA=103@20'),200);0");await pg.wait_for_timeout(2500);await J("__pa643.V()");await J("clearInterval(__z);__z=setInterval(()=>__n350('binance:AAA=105.5@20'),200);0");await pg.wait_for_timeout(2500);await J("__pa643.V()");await pg.wait_for_timeout(300)
    r=await J("__pa643.O().map(a=>a.stop)");ck('a normal move back does not close it',r==[s0],[r,s0])
    # no fixed target: the stop follows in three steps and the long fall is ridden
    await J("clearInterval(__z);__z=setInterval(()=>__n350('binance:AAA=70@20'),200);0");await pg.wait_for_timeout(2500);await J("__pa643.V()");await pg.wait_for_timeout(300);r=await J("__pa643.O().map(a=>[a.tier,a.stop<a.en,Math.round((a.stop-a.best)/a.R*100)/100])");ck('a long fall is ridden, stop in step 2 or 3 behind it',len(r)==1 and r[0][0]>=2 and r[0][1] and r[0][2] in(.8,.6),r);await J("clearInterval(__z);__z=setInterval(()=>__n350('binance:AAA=79.5@20'),200);0");await pg.wait_for_timeout(2500);await J("__pa643.V()");await pg.wait_for_timeout(500)
    r=await J("(()=>{var h=__pa643.H()[0]||{};return[__pa643.O().length,h.why,h.pnl>0,h.hyp]})()");ck('the running stop closes it with the profit',r[0]==0 and r[1].startswith('running stop, step') and r[2] and r[3]=='picked pump short',r)
    # stop: at the stop price, not at a wild price seen late
    await J("clearInterval(__z);__z=setInterval(()=>__n350('binance:BBB=106@20'),200);0");await sharp('BBB',[100,100,100,108],'108');await turned('BBB',[100,100,100,110,106]);await pg.wait_for_timeout(3200)
    r=await J("__pa643.O().length");await J("clearInterval(__z);__z=setInterval(()=>__n350('binance:BBB=112@20'),200);0");await pg.wait_for_timeout(3500);await J("__pa643.V()");await pg.wait_for_timeout(400)
    h=await J("(()=>{var h=__pa643.H()[0]||{};return[h.sym,h.why,Math.round(h.pnl*100)/100,h.out]})()");ck('a stop costs about the planned risk, not a wild price',r==1 and h[0]=='BBBUSDT' and h[1]=='stop' and -7<h[2]<-4,[r,h])
    # the phone slept: the candles decide
    await J("clearInterval(__z);__z=setInterval(()=>__n350('binance:CCC=106@20'),200);0");await sharp('CCC',[100,100,100,108],'108');await turned('CCC',[100,100,100,110,106]);await pg.wait_for_timeout(3200)
    await J("(()=>{var a=__pa643.O()[0];a.spk.last=Date.now()-6e5;a.at-=6e5;__M.CCC=__path([106,106,106,106,120,110,106,106],1e6,100)})()");await J("__pa643.V()");await pg.wait_for_timeout(700);await J("__pa643.V()");await pg.wait_for_timeout(500)
    h=await J("(()=>{var h=__pa643.H()[0]||{};return[__pa643.O().length,h.sym,h.why,h.pnl<0]})()");ck('after sleep the candles tell that the stop was hit',h==[0,'CCCUSDT','stop (while the phone slept)',True],h)
    # not these
    await J("clearInterval(__z);__M.DDD=__path([100,100,100,102,104],1e6,100);__pa331in(['0','Binance','EEE','-6.0% in 1 min',90]);0");await J(A%('DDD','104'));await pg.wait_for_timeout(800);await J("(()=>{var o=__spk360.C().DDD;o.t0-=9e5;o.next=0;__spk360.tick()})()");await pg.wait_for_timeout(700)
    r=await J("[__pa643.O().length,__pa643.SK().filter(s=>s.sym==='DDDUSDT')[0].why,__pa643.SK().filter(s=>s.sym==='EEEUSDT')[0].why]");ck('slow pumps and dumps are only watched, with the reason',r[0]==0 and 'no closed minute' in r[1] and 'waits for this minute' in r[2],r)
    await pg.wait_for_timeout(1500);r=await J("[__abD().gridOn,__abD().scalpOn]");ck('grid and scalp are off',r==[False,0],r)
    # the lab: notes every alert, replays it, builds styles, changes only with proof; a dump style goes long after the bounce
    r=await J("(()=>{var R0=Math.random,sd=5;Math.random=()=>(sd=sd*16807%2147483647)/2147483647;var T=__lab360t,E=[],s=7,rn=()=>(s=s*16807%2147483647)/2147483647;for(var i=0;i<120;i++){var K=[],p=100;for(var j=0;j<300;j++){var o=p;p=j<5?100:j===5?92:j===6?90:j<12?p*1.012:p*(1+(rn()<.62?.004:-.003));K.push([i*3e7+j*6e4,o,Math.max(o,p),Math.min(o,p),p,j===5?9e5:2e4])}E.push({t:i*3e7,u:0,n:1,i:5,K:K,r24:-8,q24:2e6})}var pop=null,b=null;for(var q=0;q<4;q++){var r=T.round(E,pop,null);pop=r.pop;b=r.best||b}var E2=E.map(e=>Object.assign({},e,{K:e.K.map((k,j)=>{var f=j<12?1:Math.pow(.997,j-11);return[k[0],k[1]*f,k[2]*f,k[3]*f*.997,k[4]*f,k[5]]})})),z=T.round(E.slice(0,70).concat(E2.slice(70)),null,null);return[b&&b.g.k,b&&b.all.pf>1.3,z.best&&z.best.g.k==='turn',__lab360.wait()>0,!!__lab360.style(1),__lab360.style(0),Math.random=R0].slice(0,6)})()");ck('the lab finds a style that earns, refuses one that stopped earning, starts with the tested dump rule',r[0] in('turn','ride') and r[1] and not r[2] and r[3] and r[4] and r[5]['dn']==1 and r[5]['st']==.05,r)
    await J("clearInterval(window.__z);__pa643.O().length=0;__sc={cb:1};__z=setInterval(()=>__n350('binance:FFF=93@20'),200);0");await sharp('FFF',[100,100,100,92],'92',1);await turned('FFF',[100,100,100,90,93]);await pg.wait_for_timeout(3500)
    r=await J("__pa643.O().map(a=>[a.sym,a.sg,a.hyp,Math.round(a.stop*10)/10])");ck('a picked crash is bought after the bounce, stop 2%',len(r)==1 and r[0]==['FFFUSDT',1,'crash buy',91.1],r)
    ck('no page errors',not pg.errs,pg.errs)
    print('t360: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []');await b.close()
asyncio.run(main())
