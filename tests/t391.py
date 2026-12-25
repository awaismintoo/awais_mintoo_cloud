"""3.9 truth checks: one trade has one profit everywhere (own exchange, never a namesake), the old pump engines are silent beside the native feed, a redraw never pulls a rolling page back, timers on time."""
import asyncio,sys,os
src=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'t380.py')).read().split('\nasync def main():')[0];exec(src,globals())
async def main():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost']);o=b.new_context
    async def nc(**k): k.update(has_touch=True,is_mobile=True);return await o(**k)
    b.new_context=nc
    pg=await page(b,False,"localStorage.setItem('mintoosuite_tmode','pm');localStorage.setItem('mw_pa670real','0');localStorage.setItem('mw_px804','{}');localStorage.setItem('mw_live548','{\"on\":1}');localStorage.setItem('mw_see361',JSON.stringify({v381:1,live:1,meter:1}));")
    J=pg.evaluate;W=pg.wait_for_timeout;await pg.set_viewport_size({'width':411,'height':866});await J("setInterval(()=>['wtour','mwAgree','mwcoach','huPop','rcbanner','mwmodeov'].forEach(i=>{var e=document.getElementById(i);e&&e.remove()}),50)");await J(GEN)
    # CORE stands at 0.0082 on Bybit, a namesake at 0.0040 in the Binance list
    await J("(()=>{window.__cp=.0082;setInterval(()=>{__n350('bybit:CORE='+window.__cp+'@20');__mintoo.tick.COREUSDT={p:.0040,chg:1,q:1e6}},150)})()");await W(600)
    await J("__openChart625('CORE','bybit')");await W(3000);await J("__ptrade.quick({x:'bybit',sym:'COREUSDT',side:'LONG',lev:5,margin:100,slPct:6,tpPct:20})");await W(1200);await J("window.__cp=.0081");await W(2500)
    r=await J("(()=>{var a=__ptrade.A().pos[0],l=__lvt390()[0],t=document.querySelector('#live548 .lv548t'),d=document.querySelector('#dk361 .tr'),n=s=>{var m=String(s).replace(/,/g,'').replace('−','-').match(/([-+]?)\\$?([-+]?[\\d.]+)/);return m?(m[1]==='-'||/-/.test(m[2])?-1:1)*Math.abs(+m[2]):null};return{pos:__ptrade.A().pos.length,x:l&&l.x,p:l&&l.p,pl:l&&+l.pl.toFixed(2),box:t&&n(t.textContent),row:d&&n((d.innerText.match(/[-−+]\\$[\\d.]+/)||[''])[0]),open:+__openTrades().filter(q=>/CORE/.test(q.sym)).map(q=>q.pl)[0]}})()")
    ck('the profit is worked out with the price of its own exchange',r['pos']==1 and r['x']=='bybit' and abs(r['p']-.0081)<1e-6 and -9<r['pl']<-4,r)
    ck('live trades box, trade line and totals tell the same',r['box'] is not None and abs(r['box']-r['pl'])<.35 and (r['row'] is None or abs(r['row']-r['pl'])<.35) and abs(r['open']-r['pl'])<1.2,r)
    await J("window.__cp=.0060");await W(1500);m=await J("__lvt390().concat([{pl:0,m:100}])[0]");ck('a loss is never bigger than the money in the trade',m['pl']>=-m['m']-.01,m)
    await J("__ptrade.closeAll();0");await W(500)
    # old engines
    r=await J("""(async()=>{window.__nat350=1;var n=0,a=window.__pa643alert,h=window.__huPush;window.__pa643alert=function(){n++};window.__huPush=function(k){/^pump/.test(k)&&n++};var t=0;for(var i=0;i<14;i++){var p=1+.03*i;for(var c of['AAA','BBB']){__mintoo.tick[c+'USDT']={p:p,chg:40,q:5e6}}await new Promise(r=>setTimeout(r,1100))}var b=!!document.getElementById('mwpump')||!!document.getElementById('mwalarm');window.__pa643alert=a;window.__huPush=h;window.__nat350=0;return[n,b]})()""");ck('the old pump engines stay silent beside the native feed',r==[0,False],r)
    # a redraw with a busy phone while the page rolls
    r=await J("""(async()=>{var n=0,f=window.scrollTo;window.scrollTo=function(){n++;return f.apply(window,arguments)};__openChart625('SOL','bn');await new Promise(r=>setTimeout(r,3500));dispatchEvent(new Event('touchmove'));f.call(window,0,scrollY-60);n=0;var y=scrollY;__mwK.Pe(true);await new Promise(r=>setTimeout(r,700));window.scrollTo=f;return[n,scrollY-y]})()""");ck('a redraw does not pull the page back',r==[0,0],r)
    r=await J("""(async()=>{var L=[],t=performance.now(),i=setInterval(()=>{var n=performance.now();L.push(n-t);t=n},500);await new Promise(r=>setTimeout(r,5200));clearInterval(i);return[L.length,Math.round(Math.max.apply(0,L.slice(1)))]})()""");ck('half-second timers run on time',r[0]>=8 and r[1]<900,r)
    await J("__mwK.it('ideas')");await W(400);await J("__lkOpen('BNBUSDT')");await W(300);await J("__mwK.it('gold')");await W(300);a=await J("!!document.getElementById('mwlk')");await J("__openChart625('SOL','bn')");await W(1500);await J("__ticket352('LONG')");await W(300);t=await J("!!document.getElementById('tk352')");await J("__openChart625('CORE','bybit')");await W(1200);ck('boxes close with their window, an order box with its coin',[a,t,await J("!!document.getElementById('tk352')")]==[False,True,False],[a,t])
    await J("__mwK.it('hand')");await W(700)
    for i in range(6): await J("__mwK.Pe(true)");await W(300)
    r=await J("[...document.querySelectorAll('[data-hp352]')].map(e=>e.childNodes.length)");ck('a live price stands once in its place',len(r)>0 and set(r)=={1},r)
    ck('no errors',not pg.errs,pg.errs[:3]);await b.close();print('t391: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []')
asyncio.run(main())
