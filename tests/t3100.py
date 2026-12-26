"""3.10 checks: the avatar stays where it is put, one box for tools and layers, the breakdown rule from candle to closed trade, its own money, older ways off, alerts put right and scored, no scroll box inside a tile, MSAATB AI answers what is asked, phones share the allowance."""
import asyncio,sys,os,json
src=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'t380.py')).read().split('\nasync def main():')[0];exec(src,globals())
HIDE="setInterval(()=>['wtour','mwAgree','mwcoach','huPop','rcbanner','mwmodeov'].forEach(i=>{var e=document.getElementById(i);e&&e.remove()}),50)"
FEED="window.__P={};window.__fd=setInterval(()=>__n350(Object.keys(__P).map(k=>k+'='+__P[k]+'@20').join(';')),300)"
async def main():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
    base="localStorage.setItem('mintoosuite_tmode','pm');localStorage.setItem('mw_pa670real','0');localStorage.setItem('mw_px804','{}');"
    pg=await page(b,False,base);J=pg.evaluate;W=pg.wait_for_timeout;await pg.set_viewport_size({'width':411,'height':866});await J(HIDE);await J(FEED)
    # ---- 1. the rule on made candles
    G='''(()=>{var H=36e5,t0=Math.floor((Date.now()+(__mintoo.skew||0))/H)*H,mk=(last,f)=>{var A=[],p=2;for(var i=0;i<1000;i++){var o=p;p=2-i*.0008+.012*Math.sin(i/5);A.push({t:t0-(1000-i)*H,o:o,h:Math.max(o,p)*1.004,l:Math.min(o,p)*.996,c:p,v:4e5})}var z=A[999],lo=Math.min(...A.slice(919,999).map(k=>k.l));z.c=lo*last;z.l=z.c*.998;if(f)f(A,lo);return A};
    window.__mk31=mk;var r=(a)=>{var q=__rule310(a);return[q.ok,q.why]};var up=mk(.995);up.forEach((k,i)=>{['o','h','l','c'].forEach(x=>{k[x]=4-k[x]});var h=k.h;k.h=k.l;k.l=h});
    return{hit:r(mk(.995)),above:r(mk(1.01)),old:r(mk(.995,(A,lo)=>{A[998].c=lo*.99;A[998].l=lo*.985})),late:r(mk(.93)),thin:r(mk(.995,A=>A.forEach(k=>k.v=1e4))),up:r(up),sl:(()=>{var q=__rule310(mk(.995));return (q.sl-q.c)/q.a})()}})()'''
    s=await J(G);ck('the breakdown rule: only a fresh close under the low of 80 hours, in a falling trend, with trade in it, not too late',s['hit'][0] and not any(s[k][0] for k in('above','old','late','thin','up')) and abs(s['sl']-3)<1e-9,s)
    # ---- 2. from signal to closed trade, on paper
    await J("__P['binance:ZZT']=1.2;__P['mexc:ZZT']=1.2");await W(900)
    await J("(()=>{window.__fpx360=()=>Promise.resolve(1.2);__p310.found('ZZT','binance',{t:Math.floor(Date.now()/36e5)*36e5-36e5,c:1.2,lo:1.21,sl:1.245,a:.015,ch:-2,q:9e6})})()");await W(1500)
    o=await J("(()=>{var a=__pa643.O().filter(a=>a.p310)[0];return a?{sg:a.sg,rk:a.rk,mg:a.mg,lev:a.lev,st:a.stop,hyp:a.hyp,n:__pa643.O().length,side:__recSide('ZZTUSDT'),two:__side310('BTCUSDT'),used:__cap11.valP('plan')}:null})()")
    ck('a breakdown opens one short with 1% of the planned money at risk and is a recommendation for one hour',o and o['sg']==-1 and .7<o['rk']<1.05 and o['lev']<=5 and o['side']=='SHORT' and o['two']=='',o)
    await J("__p310.found('ZZT','binance',{t:Math.floor(Date.now()/36e5)*36e5-36e5,c:1.19,lo:1.21,sl:1.245,a:.015,ch:-2,q:9e6})");ck('the same coin gives no second trade within 48 hours',await J("__pa643.O().filter(a=>a.p310).length")==1)
    v0=await J("[__cap11.valP('plan'),__cap11.valP('pump')]")
    # one hour later the price is 3 risks lower: the stop follows, once; back up = closed with profit in the planned pot
    await J("(()=>{__P['binance:ZZT']=1.08;__P['mexc:ZZT']=1.08})()")
    for _ in range(60):
        await W(200)
        if await J("(()=>{var a=__pa643.O().filter(a=>a.p310)[0];return !a||__px350('binance','ZZT')===1.08&&a.best<=1.0801})()"): break
    await J("(()=>{var a=__pa643.O().filter(a=>a.p310)[0];a&&(a.spk.hr-=1)})()");await W(3500);st=await J("__pa643.O().filter(a=>a.p310).map(a=>[a.stop,a.R,a.spk.hr])");why=await J("(()=>{var h=__pa643.H()[0]||{};return[h.why,h.min,h.out,h.en,h.t]})()")
    ck('the stop follows one risk behind the best price',st and st[0][0]<1.14 and st[0][0]>1.1,[st,why])
    await J("__P['binance:ZZT']=1.15;__P['mexc:ZZT']=1.15");await W(5000);h=await J("[__pa643.O().filter(a=>a.p310).length,(__pa643.H()[0]||{}).hyp,(__pa643.H()[0]||{}).pnl,__cap11.valP('plan'),__cap11.valP('pump')]")
    ck('it closes by its stop with a profit, and the money lands in the planned pot, not in the pump pot',h[0]==0 and 'breakdown' in str(h[1]) and h[2]>0 and h[3]>v0[0]+.5 and abs(h[4]-v0[1])<1e-6,[v0,h])
    ck('the older planned ways are off, and can only come back on paper',await J("[__old310(),(localStorage.setItem('mw_old310','1'),__old310()),(localStorage.setItem('mw_pa670real','1'),__old310()),(localStorage.setItem('mw_pa670real','0'),localStorage.setItem('mw_old310','0'),__old310())]")==[False,True,False,False])
    # ---- 3. pages
    for w,t in(('ideas','Breakdown trades'),('msaatb','Breakdown trades')):
        await J("(k)=>__mwK.it(k)",w);await W(1500);x=await J("document.getElementById('view').innerText");ck(w+' shows the planned rule',t in x and await J("document.querySelectorAll('#view [data-c310]').length")==1,x[:300])
    await J("__mwK.it('ideas')");await W(700);await J("document.querySelector('[data-p310=how]').click()");await W(300);x=await J("document.querySelector('[data-c310]').innerText");ck('the test is shown with its bad year','$0.99' in x and '55% won' in x and 'does not promise' in x,x)
    x=await J("document.querySelector('[data-c39]').innerText");ck('big coins are information',('no recommendation' in await J("document.querySelector('[data-c39]').textContent")),x[:300])
    # ---- 4. alerts
    await J("(()=>{var n=Date.now();__sig350(['1','Bitget','UNX','+3.0% in 1 min','1.5','900000','3'],'P',1,9e3,'60x s6 w1 $90k');__back310(['1','Bitget','UNX','1.42','48'])})()");await W(1800);c=await J("JSON.parse(localStorage.mw_cov350)[0]");ck('a move that came back is marked',c['c']=='UNX' and c['bk']==48,c)
    await J("(()=>{var L=JSON.parse(localStorage.mw_cov350);return 0})()");await J("__mwK.it('alertc')");await W(1200);x=await J("document.getElementById('view').innerText");ck('Alerts shows the score and what became of each alert','Score of the alerts that rang' in x and 'came back' in x,x[:700])
    # ---- 5. no scroll box inside the tiles of the MSAATB page
    await J("__mwK.it('autobot')");await W(1200);x=await J("[].filter.call(document.querySelectorAll('#view .dk631 *'),e=>/auto|scroll/.test(getComputedStyle(e).overflowY)).length");ck('no tile of the MSAATB page scrolls by itself',x==0,x)
    # ---- 6. the avatar stays, one box for tools and layers
    await J("__openChart625('SOL','bn')");await W(2500);r=await J("(async()=>{var R=i=>{var r=document.getElementById(i).getBoundingClientRect();return[r.left,r.top,r.right,r.bottom].map(Math.round).join()},cv=()=>{var r=document.getElementById('cv').getBoundingClientRect();return[r.top,r.bottom].map(Math.round).join()},c0=cv();document.getElementById('pb361').click();await new Promise(r=>setTimeout(r,500));return[c0,cv(),R('pm361'),getComputedStyle(document.getElementById('pm361')).height]})()")
    ck('Chart tools leaves the chart at its size, in a box of 390 px',r[0]==r[1] and r[3]=='390px',r)
    await pg.context.close()
    pg=await page(b,False,base+"localStorage.setItem('mw_pos627','{\"co625\":[210,30]}');localStorage.setItem('mw_r58fl','{\"co625\":[210,30]}');");J=pg.evaluate;W=pg.wait_for_timeout;await pg.set_viewport_size({'width':411,'height':866});await J(HIDE);await J(FEED);await W(2500)
    f="(()=>{var e=document.getElementById('co625'),r=e.getBoundingClientRect();return[Math.round(r.left),Math.round(r.top)]})()"
    q=await J("(()=>{var r=(document.querySelector('#co625 .f632')||document.getElementById('co625')).getBoundingClientRect();return[r.left+r.width/2,r.top+r.height/2]})()");await pg.mouse.move(*q);await pg.mouse.down();await pg.mouse.move(150,350,steps=8);await pg.mouse.move(180,420,steps=6);await pg.mouse.up();await W(400);a=await J(f);await W(5000);z=await J(f);ck('the avatar stays where he is put, also with an old saved place',max(abs(a[0]-z[0]),abs(a[1]-z[1]))<=2 and (abs(q[1]-420)>40)==(True) and abs(z[1]-a[1])<=2,[q,a,z])
    # ---- 7. MSAATB AI
    await J("Object.assign(__P,{'binance:BNB':702.5,'binance:BTC':104055.3,'mexc:BTC':104049})");
    for _ in range(60):
        await W(250)
        if await J("__px350('binance','BNB')>0&&__px350('binance','BTC')>0&&__px350('mexc','BTC')>0"): break
    async def ask(q):
        h=await J("async q=>{var r=__ask310(q);r=r&&await r;if(!r)return null;var d=document.createElement('div');d.innerHTML=r.html;return d.textContent}",q);return h
    A={q:await ask(q) for q in('tell me about binance','and mexc?','btc price','binance or mexc','is msaatb running?','what should i trade now','how does msaatb decide?','open binance api key step by step','what is macd','hello')}
    ck('"tell me about Binance" explains the exchange, not the coin BNB',A['tell me about binance'] and 'largest crypto exchange' in A['tell me about binance'] and 'In your app now' in A['tell me about binance'] and '702.5' in A['tell me about binance'],A['tell me about binance'])
    ck('follow-up, price on each exchange, comparison and state are answered','2018' in (A['and mexc?'] or '') and '104055.30' in (A['btc price'] or '') and '104049' in A['btc price'] and 'Fee' in (A['binance or mexc'] or '') and 'paper money' in (A['is msaatb running?'] or ''),[A[k] for k in('and mexc?','btc price','binance or mexc','is msaatb running?')])
    ck('a buy or sell answer comes from the tested rules only','No tested rule' in (A['what should i trade now'] or '') and 'WAIT' in A['btc price'],A['what should i trade now'])
    ck('how-to and trading words go to the guide as before',A['open binance api key step by step'] is None and A['what is macd'] is None,A)
    # ---- 8. phones on one internet
    r=await J("[__mwRL().budget,__mwRL().others,__crew310()]");ck('the allowance is watched',r[0]==1100 and r[2]==1,r)
    x=await J("(async()=>{var o=__mwRL;window.__mwRL=()=>Object.assign(o(),{others:60});await new Promise(r=>setTimeout(r,5300));window.__mwRL=o;return __crew310()})()");ck('other phones on the same internet are noticed by itself',x==4,x)
    # ---- 9. the chart: the line tells the truth, tags, Bots, crosshair
    await pg.context.close();pg=await page(b,False,base);J=pg.evaluate;W=pg.wait_for_timeout;await pg.set_viewport_size({'width':411,'height':866});await J(HIDE);await J(GEN.rsplit('setInterval(',1)[0]+'})()');await J(FEED);await J("__openChart625('SOL','bn')");await W(3000)
    await J("(()=>{window.__mv=setInterval(()=>{__P['binance:SOL']=+(20+Math.random()).toFixed(4)},400)})()");await W(3000);LN="[document.getElementById('ll382').className,document.documentElement.classList.contains('old310')]"
    q=await J(LN);await J("(()=>{clearInterval(__mv);delete __P['binance:SOL'];__P['binance:BTC']=100000;window.__k1=__kl350;window.__kl350=()=>Promise.reject(new Error('x'))})()");await W(10500);z=await J(LN);await W(17000);y=await J(LN);await J("(()=>{window.__kl350=__k1;__P['binance:SOL']=20.5})()");await W(1800);g=await J(LN)
    ck('the line follows the price of this chart, not the exchange',q==['g',False] and z==['o',True] and y==['r',True] and g==['g',False],[q,z,y,g])
    await J("(()=>{var o=drawChart;window.drawChart=()=>{};window.__od=o})()");await W(10500);z=await J(LN);await J("(()=>{window.drawChart=__od})()");await W(1500);g=await J(LN);ck('a chart that is not painted is not live',z[0]=='o' and g[0]=='g',[z,g])
    r=await J("(async()=>{var z=ms=>new Promise(r=>setTimeout(r,ms)),b=document.getElementById('tg310'),v=()=>[b.classList.contains('on'),(__kx.KX.ut||'on')!=='off',(__kx.KX.bs||'on')!=='off'].join(),o=[getComputedStyle(b).display,v()];b.click();await z(300);o.push(v());b.click();await z(300);o.push(v());return o})()");ck('the floating B|S button shows and hides the tags',r==['flex','true,true,true','false,true,true','true,true,true'],r)
    r=await J("(async()=>{var z=ms=>new Promise(r=>setTimeout(r,ms)),H=document.documentElement,c=k=>document.querySelector('#pm361 [data-c361=\"'+k+'\"]');document.getElementById('pb361').click();await z(200);c('bots').click();await z(200);var o=[H.classList.contains('pm361'),c('bots').classList.contains('on'),document.getElementById('pm361').innerText.indexOf('tested rules')>0];c('cross').click();await z(500);o.push(H.classList.contains('pm361'),c('cross').classList.contains('on'));var K=__mintoo.chart.k,s=__mintoo.cx.sel;o.push(s>K.length-45&&s<K.length-8);c('cross').click();await z(200);o.push(!c('cross').classList.contains('on'));return o})()");ck('Bots opens, the crosshair stands in the middle, both look pressed and the box stays',all(r),r)
    ck('no errors',not pg.errs,pg.errs[:3]);await b.close();print('t3100: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []')
asyncio.run(main())
