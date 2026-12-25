"""3.8.3 checks: the trade box leaves no layer behind, its button on the chart, the long hold of the M, one price in every view, the clock in the background, honest words."""
import asyncio,sys,os
src=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'t380.py')).read().split('\nasync def main():')[0];exec(src,globals())
async def main():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost']);o=b.new_context
    async def nc(**k): k.update(has_touch=True,is_mobile=True);return await o(**k)
    b.new_context=nc
    pg=await page(b,False,"(()=>{var S=window.setTimeout;window.setTimeout=function(f,m){var a=[].slice.call(arguments,2);return S.call(window,function(){if(window.__FZ){(window.__HOLD=window.__HOLD||[]).push(f);return}typeof f==='function'&&f.apply(window,a)},m)}})();localStorage.setItem('mintoosuite_tmode','pm');localStorage.setItem('mw_pa670real','0');localStorage.setItem('mw_px804','{}');")
    J=pg.evaluate;W=pg.wait_for_timeout;await pg.set_viewport_size({'width':411,'height':800});await J("setInterval(()=>['wtour','mwAgree','mwcoach','huPop','rcbanner','mwmodeov','al545'].forEach(i=>{var e=document.getElementById(i);e&&e.remove()}),50)");await J(GEN)
    D="(()=>{var r=document.getElementById('dk361').getBoundingClientRect();return Math.round(r.height)})()"
    await J("__openChart625('SOL','bn')");await W(3000);h=[await J(D)];r=await J("getComputedStyle(document.getElementById('mwspb')).visibility")
    await J("__spUser622=1;document.getElementById('mwspb').click()");await W(4500);h.append(await J(D));s=await J("getComputedStyle(document.getElementById('mwsp')).display");await J("document.querySelector('#mwsp [data-sp=x]').click()");await W(2500);h.append(await J(D));await J("__openChart625('ETH','bn')");await W(3000);h.append(await J(D))
    ck('the trade box leaves no layer over the chart',s=='flex' and max(h)<60 and min(h)==max(h),h);ck('its button shows on the chart',r=='visible',r)
    await J("(()=>{var o=JSON.parse(localStorage.mw_fl350||'{}')||{};var t=document.createElement('i');t.setAttribute('data-fl350','box');document.body.appendChild(t);t.click();t.remove()})()");await W(600);r=await J("getComputedStyle(document.getElementById('mwspb')).display+getComputedStyle(document.getElementById('mwspb')).visibility");await J("(()=>{var t=document.createElement('i');t.setAttribute('data-fl350','box');document.body.appendChild(t);t.click();t.remove()})()");ck('and goes away without the tick','none' in r or 'hidden' in r,r)
    await J("document.getElementById('dk361').style.setProperty('top','96px','important')");await W(1500);r=await J(D);ck('a stretched bar is put right by itself',r<60,r)
    # Heikin-Ashi: one price
    await J("(()=>{localStorage.setItem('mw_ha340','1');var f=CanvasRenderingContext2D.prototype.fillText;window.__TX=[];CanvasRenderingContext2D.prototype.fillText=function(t){this.canvas.id==='cv'&&(__TX.push(String(t)),__TX.length>400&&__TX.splice(0,200));return f.apply(this,arguments)}})()");await J("__TX.length=0;drawChart();0")
    r=await J("(()=>{var h=document.querySelector('#hc361 .pr b').textContent,K=__mintoo.chart.k,l=K[K.length-1],a=(l.o+l.h+l.l+l.c)/4;return[h,__TX.filter(t=>t===h).length>=1,Math.abs(a-l.c)/l.c>1e-4&&__TX.includes(a.toFixed(4))]})()");ck('the tag shows the real price in the Heikin-Ashi view',r[1] and not r[2],r);await J("localStorage.setItem('mw_ha340','0')")
    # the M
    await J("__go('overview')");await W(2500);await J("localStorage.setItem('mw_s38',JSON.stringify({s:'AAAA',i:'AAAA',d:'AAAA'}))");c=await pg.context.new_cdp_session(pg);L=[]
    for rd in (0,1):
        q=await J("(()=>{var r=document.querySelector('#nb648 .lg649').getBoundingClientRect();return[r.left+r.width/2,r.top+r.height/2]})()");await c.send('Input.dispatchTouchEvent',{'type':'touchStart','touchPoints':[{'x':q[0],'y':q[1]}]});await W(3300)
        if rd: await J("(()=>{var m=document.querySelector('#nb648 .lg649');m.replaceWith(m.cloneNode(true))})()")
        await W(700);await c.send('Input.dispatchTouchEvent',{'type':'touchEnd','touchPoints':[]});await W(1200);L.append([await J("__mintoo.win"),await J("!!document.getElementById('p38')")]);await J("(()=>{var p=document.getElementById('p38');p&&p.remove()})()")
    ck('lifting the finger after the long hold does nothing',L==[['overview',True]]*2,L)
    q=await J("(()=>{var r=document.querySelector('#nb648 .lg649').getBoundingClientRect();return[r.left+r.width/2,r.top+r.height/2]})()");await W(1000);await pg.touchscreen.tap(*q);await W(1500);r=await J("__mintoo.win");ck('a short tap still opens Profile',r=='me',r)
    # the clock in the background
    await J("(()=>{Object.defineProperty(document,'hidden',{configurable:true,get:()=>!!window.__HD});window.__HD=1;__my382._set({on:1,o:[],h:[]});window.__CNT=0;setInterval(()=>__CNT++,1000)})()");await W(1300);await J("window.__FZ=1;0");await W(400)
    await J("window.__C0=__CNT;__n350('bybit:DEF=2@20');__sig350(['1','Bybit','DEF','+3.1% in 1 min · confirmed on 3 exchanges','2','5000000','3.1'],'P',0,1000,'12x 2/2');__sig350(['1','MEXC','NOPE','+4.1% in 1 min · only on MEXC so far','2','5000000','4.1'],'B',0,1000,'2x 0/2');0")
    for i in range(9):
        await J("__n350('bybit:DEF=%f@20');__beat383()"%(2*(1+.012*i) if i<7 else 2.02));await W(1000)
    r=await J("[__CNT-__C0>=5,__my382.S().h.concat(__my382.S().o).some(t=>t.c==='DEF'),__my382.S().h.concat(__my382.S().o).some(t=>t.c==='NOPE')]");ck('with the clock stopped the beats keep trading; an unconfirmed move is not taken',r==[True,True,False],r)
    await J("window.__FZ=0;window.__HD=0;(window.__HOLD||[]).splice(0).forEach(f=>{try{f()}catch(e){}});0");await W(800)
    t=await J("__rep360()");ck('the report holds the three records, the alerts and the background',all(x in t for x in('Your way (strict 3 steps)','Out at every halt','Pills and kill','Were the pump and dump signals real','In the background')),t[:80])
    ck('no page errors',not pg.errs,pg.errs[:3])
    print('t383: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []');await b.close()
asyncio.run(main())
