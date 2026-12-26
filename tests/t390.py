"""3.9 checks: no jump when a trade opens or closes, the tested trend rule on gold and coins, signals no longer recommend, gold screens, practice robot."""
import asyncio,sys,os
src=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'t380.py')).read().split('\nasync def main():')[0];exec(src,globals())
# a Wednesday afternoon, 6 January 2027, 15:10 UTC
CLK="(()=>{var D=Date,o=D.UTC(2027,0,6,15,10)-D.now();function N(...a){return a.length?new D(...a):new D(D.now()+o)}N.prototype=D.prototype;N.now=()=>D.now()+o;N.UTC=D.UTC;N.parse=D.parse;window.Date=N})();"
G39='''(()=>{var k0=window.__kl350;window.__G=window.__G||4060;window.__kl350=(x,c,iv,n,end)=>{if(c!=='XAU'&&c!=='BTC')return Promise.reject(new Error('x'));if(window.__noK)return Promise.reject(new Error('blocked'));var S=iv==='1d'?864e5:36e5,e=Math.min(end||1e15,Date.now()),K=[],m=Math.min(n,iv==='1d'?200:1000),now=Date.now();
for(var i=m-1;i>=0;i--){var t=Math.floor(e/S)*S-i*S,a=(now-t)/36e5,b=iv==='1d'?4000-a/24*4:4000+5*Math.sin(t/36e5/3);if(iv!=='1d'&&a<=window.__brk+2)b=window.__G-3+(window.__brk+2-a)*.5;var c1=iv!=='1d'&&a<1?window.__G:b+1;K.push({t:t,o:b,h:Math.max(b,c1)+2,l:Math.min(b,c1)-2,c:c1,v:1e6,s:String(c1)})}return Promise.resolve(K)};
setInterval(()=>__n350('bybit:XAU='+window.__G+'@20;bitget:XAU='+(window.__G+.4)+'@20;bybit:BTC='+window.__G+'@20'),400)})()'''
async def main():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost']);o=b.new_context
    async def nc(**k): k.update(has_touch=True,is_mobile=True);return await o(**k)
    b.new_context=nc
    base="localStorage.setItem('mintoosuite_tmode','pm');localStorage.setItem('mw_pa670real','0');localStorage.setItem('mw_px804','{}');localStorage.setItem('mw_see361',JSON.stringify({v381:1,live:1,meter:1}));"
    # ---- 1. the chart does not move
    pg=await page(b,False,base);J=pg.evaluate;W=pg.wait_for_timeout;HIDE="setInterval(()=>['wtour','mwAgree','mwcoach','huPop','rcbanner','mwmodeov'].forEach(i=>{var e=document.getElementById(i);e&&e.remove()}),50)"
    await pg.set_viewport_size({'width':411,'height':866});await J(HIDE);await J(GEN)
    for w,h in ((411,866),(866,411)):
        await pg.set_viewport_size({'width':w,'height':h});await J("__openChart625('SOL','bn')");await W(4500)
        await J("(()=>{window.__Z=[];window.__zr=1;(function f(){if(!window.__zr)return;var r=document.getElementById('cv').getBoundingClientRect(),s=[r.top,r.height,r.width].map(Math.round).join();__Z[__Z.length-1]!==s&&__Z.push(s);requestAnimationFrame(f)})()})()")
        await J("__ptrade.quick({x:'binance',sym:'SOLUSDT',side:'SHORT',lev:5,margin:100,slPct:6,tpPct:20})");await W(2500);t=await J("[document.querySelector('#dk361 .tr').style.display,__ptrade.A().pos.length,document.querySelector('#dk361 .tr').innerText.includes('SHORT')]")
        await J("__ptrade.closeAll();0");await W(2500);z=await J("(window.__zr=0,__Z)");ck('the chart keeps its place and size when a trade opens and closes, %dx%d'%(w,h),len(z)==1 and t==['',1,True],[z,t])
    await pg.context.close()
    # ---- 2. the rule in the app
    pg=await page(b,False,CLK+base+"window.__brk=1;");J=pg.evaluate;W=pg.wait_for_timeout;await pg.set_viewport_size({'width':411,'height':866});await J(HIDE);await J(G39)
    await J("__tr39.load('XAU')");await W(800);await J("__tr39.load('BTC')");await W(800)
    s=await J("(()=>{var q=__tr39.st('XAU');return[q.ph,q.o&&q.o.g,q.o&&+(Math.abs(q.o.en-q.o.sl0)/q.r.a).toFixed(2),__tr39.side('XAUUSDT'),__recSide('XAUUSDT'),__recSide('DOGEUSDT'),__sigGet('BTCUSDT'),__chiefHead('XAUUSDT','LONG'),__chiefHead('ETHUSDT','LONG')]})()")
    ck('a fresh breakout is a BUY with a stop of 2 ATR, and only that is a recommendation',s[:2]==['go',1] and abs(s[2]-2)<.35 and s[3:]==['LONG','LONG','WAIT',None,True,False],s)
    await J("__mwK.it('gold')");await W(1500);t=await J("document.querySelector('#view [data-c39=XAU]').innerText");ck('the gold window shows price, entry, stop, size and time',all(x in t for x in('BUY','4,060','Stop-loss','Signal valid for','lot','Next big US news')),t[:300]);await pg.screenshot(path=os.environ.get('SH','/tmp')+'/g_gold.png')
    n=await J("(()=>{var a=__tr39.news(Date.UTC(2027,0,8,13,10)),b=__tr39.news(Date.UTC(2027,5,9,17,45)),c=__tr39.news(Date.UTC(2027,0,9));return[a.n,a.now,new Date(b.t).toISOString().slice(0,16),b.now,c.now]})()");ck('news days with New York summer time',n==['US jobs report',True,'2027-06-09T18:00',True,False],n)
    for win in('exness','exdesk','xgold','fxbots','ideas'):
        await J("__mwK.it('%s')"%win);await W(1500);t=await J("document.getElementById('view').innerText");await pg.screenshot(path=os.environ.get('SH','/tmp')+'/g_%s.png'%win)
        if win=='ideas': ck('Ideas lists the trend trades and folds the chart signals','Gold rule and big-coin trend' in t and 'information only' in t,t[:400])
        elif win=='exdesk': pass
        else: ck(win+' gives the same gold answer','BUY' in t and 'Stop-loss' in t,t[:300])
    # practice robot: opens in a small size, the stop follows
    await J("__mwK.it('xgold')");await W(800);await J("(()=>{var e=document.querySelector('[data-xg=\"tab:bot\"]');e&&e.click()})()");await W(500);await J("(()=>{var e=document.querySelector('[data-xg=\"bot:on\"]');e&&e.click()})()");await W(4000)
    t=await J("document.getElementById('view').innerText");ck('the practice robot opens the trade by the rule',"stop follows the price" in t or 'Opened BUY' in t,t[-700:])
    # too late: runs, not a recommendation
    await J("window.__brk=12;__tr39.load('XAU')");await W(900);s=await J("[__tr39.st('XAU').ph,__tr39.side('XAUUSDT')]");ck('an old breakout is no longer a recommendation',s==['run',''],s)
    await J("window.__brk=-9;window.__G=4001;__tr39.load('XAU')");await W(900);s=await J("(()=>{var q=__tr39.st('XAU');return[q.ph,q.r.hi>4000,q.r.u]})()");ck('no breakout is WAIT with the price it waits for',s==['wait',True,1],s)
    # the eye answers when the finger comes down
    await J("__mwK.it('safety')");await W(900);r=await J("(()=>{var a=document.querySelector('#view input[data-pw]'),b=a.parentNode.querySelector('.pweye'),t=()=>a.type,o=[t()];b.dispatchEvent(new PointerEvent('pointerdown',{bubbles:true}));o.push(t());b.click();o.push(t(),!!b.querySelector('svg'));return o})()");ck('the eye shows the password at once and the following click does not undo it',r==['password','text','text',True],r)
    r=await J("[__sched?1:0,__timers.length>500,MW_VERSION]");ck('version',r[2]=='3.10.0',r)
    er=[x for x in pg.errs if 'localStorage' not in x];ck('no page errors',not er,er[:3])
    print('t390: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []');await b.close()
asyncio.run(main())
