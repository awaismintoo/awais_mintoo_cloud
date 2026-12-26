"""3.10.1 checks, with a real finger where it matters: Menu pictures open their window, no tile holds the page, turning the phone, one box for the chart, B|S, MSAATB's three rules by what the coin did before, live prices for every open paper trade."""
import asyncio,sys,os,json
src=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'t3100.py')).read().split('\nasync def main():')[0];exec(src,globals())
ALL='all' in sys.argv
async def main():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
    base="localStorage.setItem('mintoosuite_tmode','pm');localStorage.setItem('mw_pa670real','0');localStorage.setItem('mw_px804','{}');"
    pg=await page(b,True,base);J=pg.evaluate;W=pg.wait_for_timeout;await pg.set_viewport_size({'width':411,'height':866});await J(HIDE);await J(FEED);await W(1500)
    c=await pg.context.new_cdp_session(pg)
    async def tap(x,y):
        await c.send('Input.dispatchTouchEvent',{'type':'touchStart','touchPoints':[{'x':x,'y':y}]});await W(60);await c.send('Input.dispatchTouchEvent',{'type':'touchEnd','touchPoints':[]})
    # ---- 1. the Menu, by finger on the picture
    await J("__mwK.it('overview')");await W(1500)
    async def menu():
        for _ in range(6):
            if await J("document.getElementById('sheetWin').classList.contains('open')"): return
            m=await J("(()=>{var e=[...document.querySelectorAll('nav *,button')].filter(e=>e.textContent.trim()==='Menu'&&e.offsetWidth)[0],r=e.getBoundingClientRect();return[r.left+r.width/2,r.top+r.height/2]})()")
            await tap(*m);await W(1100)
    await menu();await W(2500)
    T=await J("[...document.querySelectorAll('#sheetWin .tile[data-act^=\"win:\"]')].filter(e=>e.offsetWidth).map(e=>e.dataset.act.slice(4))");miss=[]
    for t in (T if ALL else T[::7]):
        await menu();q=None
        for _ in range(4):
            q=await J("t=>{var e=[...document.querySelectorAll('#sheetWin .tile')].filter(e=>e.dataset.act==='win:'+t&&e.offsetWidth)[0];if(!e)return null;e.scrollIntoView({block:'center'});var i=e.querySelector('svg,img')||e,r=i.getBoundingClientRect();return[r.left+r.width/2,r.top+r.height/2]}",t);await W(350)
        if not q: miss.append([t,'gone']);continue
        await J("window.__was=__mintoo.win");await tap(*q);await W(1100)
        if await J("document.getElementById('sheetWin').classList.contains('open')"): miss.append(t)
    ck('a finger on the picture of a Menu button opens its window (%d tried)'%len(T if ALL else T[::7]),len(T)>60 and not miss,miss)
    # ---- 2. no part of a page is locked against scrolling
    lock=[]
    for w in await J("Object.keys(__mwK.le)"):
        try:
            await J("w=>{__mwK.it(w)}",w);await W(320)
            r=await J("[...document.querySelectorAll('#view *,#mwcc *')].filter(e=>e.offsetHeight>40&&e.offsetWidth>120&&getComputedStyle(e).touchAction==='none'&&!/^(CANVAS|INPUT|IFRAME)$/.test(e.tagName)&&!/OpenStreetMap/.test(e.textContent)).map(e=>e.tagName+'.'+e.className+' '+e.textContent.trim().slice(0,30)).slice(0,3)")
            r and lock.append([w,r])
        except Exception as x: lock.append([w,str(x)[:80]])
    ck('no tile in any window stops the page from scrolling',not lock,lock[:8])
    # ---- 3. Home is final at the first paint
    await J("window.__ccAt=0;__mwK.it('hand')");await W(900)
    await J("""(()=>{window.__F=[];var l='';window.__ft=setInterval(()=>{var q=[...document.querySelectorAll('#mwcc .c2,#mwcc .q5 .c3')].filter(e=>e.offsetWidth).map(e=>(e.querySelector('b,span')||e).textContent.trim()+'/'+(e.querySelector('small')&&!/\\d|loading|yet/.test(e.querySelector('small').textContent)?e.querySelector('small').textContent:'')).join('|');if(q&&q!==l){l=q;__F.push(q)}},16);__mwK.it('overview')})()""");await W(7000);await J("window.__ccAt=0");await W(6500);F=await J("clearInterval(__ft),__F")
    ck('the Home buttons do not change their names',len(F)==1 and 'AI Signals' in F[0] and 'Strategy' in F[0],F)
    # ---- 4. turning the phone
    await J("""window.__K0=window.__kl350;window.__kl350=(x,c,iv,n,end)=>{if(c!=='SOL'&&c!=='BTC')return __K0(x,c,iv,n,end);var S={'1m':6e4,'5m':3e5,'15m':9e5,'1h':36e5,'4h':144e5,'1d':864e5}[iv]||6e4,N=end||Date.now(),K=[];for(var i=n-1;i>=0;i--){var t=Math.floor(N/S)*S-i*S,f=z=>200*(1+.02*Math.sin(z/7)+.01*Math.sin(z/2)),o=f(t/S-1),p=f(t/S);K.push({t:t,o:o,h:Math.max(o,p)*1.003,l:Math.min(o,p)*.997,c:p,v:1e5,q:1e7})}return Promise.resolve(K)};0""")
    await J("__P['binance:SOL']=200");await J("__openChart625('SOL','bn')");await W(4500)
    R="""n=>{window.__O=[];var t0=performance.now(),l='';var g=()=>{var e=document.getElementById('cv'),r=e&&e.getBoundingClientRect(),H=document.documentElement,s=r&&!H.classList.contains('r324rot')&&innerWidth===n?Math.round(r.top)+'':'';if(s&&s!==l){l=s;__O.push(s)}performance.now()-t0<4500&&requestAnimationFrame(g)};g()}"""
    m=[]
    for wd,h in((866,411),(411,866),(866,411),(411,866)):
        await J(R,wd);await pg.set_viewport_size({'width':wd,'height':h});await W(4800);m.append(await J("__O"))
    ck('after a turn the chart moves at most once',all(1<=len(x)<=2 for x in m),m)
    # ---- 5. one box for the chart
    await J("document.getElementById('pb361').click()");await W(700)
    L=await J("[...document.querySelectorAll('#pm361 span[data-c361]')].map(e=>e.textContent.trim())")
    ck('Chart tools holds every option once',all(any(k in x for x in L) for k in('MA','VWAP','UT Bot tags','MSAATB tags','BUY / SELL tags','Order blocks','Volume profile','Heikin-Ashi','MACD','Move meter','Crosshair')) and not any(k in ' '.join(L) for k in('Reset height','Reset chart','Draw tools','Layers')) and len(L)==len(set(L)),L)
    sw=await J("(async()=>{var o=[],f=t=>[...document.querySelectorAll('#pm361 span[data-c361]')].filter(e=>e.textContent.trim().indexOf(t)===0)[0];for(const t of['EMA','UT Bot tags','Trend channel','Typical move','BUY / SELL tags']){var a=f(t).classList.contains('on');f(t).click();await new Promise(r=>setTimeout(r,800));var x=f(t).classList.contains('on');f(t).click();await new Promise(r=>setTimeout(r,800));o.push(a!==x&&f(t).classList.contains('on')===a)}return o})()");ck('each option switches on and off, and the box stays open',all(sw),sw)
    await J("document.documentElement.classList.remove('pm361')")
    r=await J("(async()=>{var S=()=>[__my38(),(__kx.KX.ut||'on'),(__kx.KX.bs||'on')].join(),a=S();document.getElementById('tg310').click();await new Promise(r=>setTimeout(r,300));var b=S();document.getElementById('tg310').click();return[a,b,S(),getComputedStyle(document.getElementById('tg310')).backgroundColor,getComputedStyle(document.getElementById('gd640')).backgroundColor]})()")
    ck('B|S switches the trade tags only, without a box; the bulb has no circle',r[0]!=r[1] and r[0]==r[2] and r[0].split(',')[1:]==r[1].split(',')[1:] and r[3]=='rgba(0, 0, 0, 0)' and r[4]=='rgba(0, 0, 0, 0)',r)
    # ---- 6. MSAATB: what the coin did in the four hours before decides
    await J("""(()=>{window.__SC={};var K1=window.__kl350;window.__kl350=(x,c,iv,n,end)=>{var s=__SC[c];if(!s)return K1(x,c,iv,n,end);var S=iv==='1h'?36e5:6e4,N=Date.now(),o=[],z=Math.floor(N/6e4)*6e4;for(var i=n-1;i>=0;i--){var t=Math.floor(N/S)*S-i*S,f=q=>{var m=(z-q)/6e4;return m<1?s.b*s.mv:m>=600?(s.d||s.a):m>=240?s.a:s.b+(s.a-s.b)*Math.min(1,(m-1)/239)};if(iv==='1h'){var a=f(t),d=f(Math.min(z-6e4,t+S));o.push({t:t,o:a,h:Math.max(a,d),l:Math.min(a,d),c:d,v:6e4})}else{var a=f(t),d=f(t+S);o.push({t:t,o:a,h:Math.max(a,d)*1.0002,l:Math.min(a,d)*.9998,c:d,v:t===z-6e4||t===z-12e4&&0?6e4:900})}}return Promise.resolve(o)};window.__fpx360=(x,s)=>Promise.resolve(__SC[s.replace('USDT','')]?__SC[s.replace('USDT','')].b*__SC[s.replace('USDT','')].mv:1);window.__exit384=()=>Promise.resolve('');window.__fit350=()=>1;__cap11&&__cap11.set({pump:1000})})()""")
    # the three alerts in one minute, 4 to 11 seconds after a candle has closed (the rule takes a candle that closed at most 15 s before)
    now=await J("Date.now()%60000")
    if now>9000 or now<4000: await W(int((64500-now)%60000+100))
    await J("L=>L.forEach(([c,a,b,mv,u,d])=>{__SC[c]={a:a,b:b,mv:mv,d:d};__P['binance:'+c]=b*mv;__spk360.take([u?'1':'0','binance',c,'test · confirmed on 2 exchanges',String(b*mv),'9000000','3'])})",[['AAL',1.2,1.0,1.03,1],['BBL',1.0,1.25,1.05,1],['CCL',1.0,1.25,.965,0],['DDL',1.0,1.02,.965,0,.85]]);await W(12000)
    async def got(co):return await J("c=>{var a=__pa643.O().filter(a=>a.sym===c+'USDT')[0],o=__spk360.C()[c];return[a?[a.sg,a.hyp,+(Math.abs(a.stop/a.en-1)*100).toFixed(1)]:null,o&&o.why]}",co)
    r=await got('AAL');ck('a pump after a fall of 17% is bought, stop 3%',r[0] and r[0][0]==1 and r[0][1]=='rebound long' and abs(r[0][2]-3)<.4,r)
    r=await got('BBL');ck('a pump in a climbing coin is not sold short',r[0] is None and 'does not short a climbing coin' in (r[1] or ''),r)
    r=await got('CCL');ck('a dump after a climb is sold short',r[0] and r[0][0]==-1 and 'dump short' in r[0][1],r)
    r=await got('DDL');ck('a dump without a climb before is left alone',r[0] is None and 'had not climbed before' in (r[1] or ''),r)
    # ---- 7. every open paper trade has a live price in the background
    r=await J("(async()=>{__my382.S().o.push({c:'WWZ',x:'bybit',g:1,en:1,st:.9,b:1,t:Date.now(),l:Date.now(),k:0,w:'',v:1,n:1});await new Promise(r=>setTimeout(r,2600));return String(window.__WATCH)})()");ck('the coins of the paper records are on the live list','Bybit:WWZ' in r,r[:300])
    # ---- 7b. the daily limit and its override
    r=await J("(async()=>{var z=ms=>new Promise(r=>setTimeout(r,ms)),t=()=>(document.querySelector('#view .st352')||{parentNode:{}}).parentNode.textContent||'';__mwK.it('msaatb');await z(1500);var a=t();localStorage.setItem('mw_r47log',JSON.stringify([{t:Date.now(),a:'limit',w:'daily loss limit reached: -20.00 USD (limit 18 USD)'}]));__mwK.Pe(!0);await z(2500);var b=t(),u=document.querySelector('#view [data-bd352=ovr]');u&&u.click();await z(2500);return[a,b,!!u,t()]})()")
    ck('the daily limit is in sight, Override goes on with one tap on paper','Daily loss limit' in r[0] and 'Override' in r[1] and 'Stopped for today' in r[1] and r[2] and 'Stopped for today' not in r[3],[x[:200] if isinstance(x,str) else x for x in r])
    # ---- 8. plans are honest, the AI too
    r=await J("(async()=>{var q=await __ask310('are hourly plans good?');var h=__mwK.le.morning();return[q&&q.html.indexOf('0.77')>0,h.indexOf('no recommendation')>0]})()");ck('hourly and day plans say what they earned in the test',r==[True,True],r)
    er=[x for x in pg.errs if 'localStorage' not in x];ck('no errors',not er,er[:3]);await b.close();print('t3101: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []')
asyncio.run(main())
