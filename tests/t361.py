"""3.6.0 checks from the owner's reports: alert opening without flicker, bar and tabs never lost, price of the right coin, layers draw, real box, reset, places."""
import json,random,os
g={'__file__':__file__};exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'t352.py')).read().split('async def main():')[0],g);globals().update({k:v for k,v in g.items() if not k.startswith('__')})
MOCK=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'mock361.js')).read()
bad=[]
def ck(n,ok,info=''):
    if not ok:bad.append(n);print('BAD  '+n,str(info)[:300])
HID="(()=>{Object.defineProperty(document,'hidden',{value:true,configurable:true});Object.defineProperty(document,'visibilityState',{value:'hidden',configurable:true});document.dispatchEvent(new Event('visibilitychange'))})()"
VIS="(()=>{Object.defineProperty(document,'hidden',{value:false,configurable:true});Object.defineProperty(document,'visibilityState',{value:'visible',configurable:true});document.dispatchEvent(new Event('visibilitychange'));window.dispatchEvent(new Event('focus'));window.dispatchEvent(new Event('resize'))})()"
CHK="""(()=>{var e=[],V=s=>[...document.querySelectorAll('#view '+s)].filter(x=>x.offsetHeight>0),g=(document.getElementById('cv')||{closest(){}}).closest('.group');if(__mintoo.win!=='chart'||!g)return'no chart';var t=V('.m7row').find(x=>/1m/.test(x.textContent)),c=document.getElementById('ct652'),b=V('.cpbar')[0],T=x=>x.getBoundingClientRect().top;if(!t||[...t.children].filter(x=>x.offsetHeight>5).length<4)e.push('time row');else if(T(t)>T(g))e.push('time row under chart');if(!c||!c.offsetHeight)e.push('tabs');else if(T(c)>T(g))e.push('tabs under chart');if(!b||!['LONG','SHORT'].every(k=>{var x=b.querySelector('[data-xk="cpTrade:'+k+'"]');return x&&x.offsetHeight>20&&x.offsetWidth>60})||!/MSAATB/.test(b.innerText))e.push('bar');return e.join()})()"""
CLEAN="setInterval(function(){['mwmodeov','wtour','mwAgree','mwcoach','huPop'].forEach(function(i){var e=document.getElementById(i);e&&e.remove()});__n350('binance:BTC=100000@50;binance:ARPA=0.0075@50;mexc:ARPA=0.0075@50;binance:DOGE=0.1@50;binance:ETH=4000@50')},400);0"
async def main():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9'])
    # 1. alert from the background
    ex=NAT.replace('%NATIVE%','1').replace("lastRestart:","notifOpen:function(){var x=window.__NQ||'';window.__NQ='';return x},lastRestart:")
    ctx=await b.new_context(viewport={'width':360,'height':740},has_touch=True,is_mobile=True);pg=await ctx.new_page();er=[];pg.on('pageerror',lambda e:er.append(str(e)[:120]))
    async def h(r): return await (r.continue_() if '127.0.0.1' in r.request.url else r.abort())
    await pg.route('http*://**',h);await pg.add_init_script(INIT0+";localStorage.setItem('mw_wtour','done');localStorage.setItem('mintoosuite_tmode','pm');"+ex+MOCK);await pg.goto(URL);await ready(pg);J=pg.evaluate;await J(CLEAN);await pg.wait_for_timeout(2500)
    for frm,y,coin in (('chart',1072,'SOLC'),('news',400,'PEPE')):
        await J("__openChart625('BTC','bn')" if frm=='chart' else "__mwK.it('%s')"%frm);await pg.wait_for_timeout(5000);await J("window.scrollTo(0,%d)"%y);await pg.wait_for_timeout(1200);await J(HID);await pg.wait_for_timeout(1200)
        await J("window.__F=[];(function f(){__F.push([Math.round(performance.now()),__mintoo.chart.sym,Math.round(scrollY)]);__F.length<900&&requestAnimationFrame(f)})();window.__NQ=JSON.stringify({t:'PUMP',b:'+5.2%% in 1 min',k:'MEXC:%s'});0"%coin);await J(VIS);await pg.wait_for_timeout(4500);F=await J("__F");S=[f for i,f in enumerate(F) if i==0 or f[1:]!=F[i-1][1:]]
        ck('alert opens %s from %s without flicker'%(coin,frm),F[-1][1]==coin+'USDT' and len(S)<=7,[len(S),S[:9]]);ck('chart whole after alert',(await J(CHK))=='',await J(CHK))
    ck('no page errors (phone)',not er,er[:3]);await ctx.close()
    # 2. coins with different tiles; prices of the right coin
    pg=await page(b,False,"localStorage.setItem('mintoosuite_tmode','pm');"+MOCK);J=pg.evaluate;random.seed(4);await J(CLEAN)
    await J("""(()=>{var o=__mwK.le.chart;__mwK.le.chart=function(){var h=o.apply(this,arguments);if(!window.__cut)return h;var d=document.createElement('div');d.innerHTML=h;[...d.children].forEach((x,i)=>{if(x.querySelector('#cv,.cpbar')||x.matches('.cpbar,.m7row')||/Search any/.test(x.innerHTML))return;if(((i*7919+__cut*104729)%97)/97<.4)x.remove()});return d.innerHTML};window.__W=[];(function f(){try{var c=__mintoo.chart,s=c.sym.replace('USDT',''),P=__PX[s];if(__mintoo.win==='chart'&&P&&c.k&&c.k.length){var l=c.k[c.k.length-1];Math.abs(l.c/P-1)>.15&&__W.push(s+' '+l.c);var m=/C ([\\d.,]+)/.exec(document.getElementById('chartInfo').textContent);if(m&&Math.abs(+m[1].replace(/,/g,'')/P-1)>.3)__W.push('line '+s+' '+m[1])}}catch(e){}requestAnimationFrame(f)})()})()""")
    out={}
    for i in range(22):
        c,x=random.choice([('ARPA','bn'),('SOLC','mexc'),('PEPE','mexc'),('DOGE','okx'),('BTC','bybit'),('ETH','bn')]);await J("window.__cut=%d;__openChart625('%s','%s')"%(random.choice([0,1,2,3,4,5,6]),c,x));await pg.wait_for_timeout(900 if i%4==1 else 2300)
        if i%4!=1:
            r=await J(CHK)
            if r:out[r]=out.get(r,0)+1
    ck('time row, tabs and bar on every coin',not out,out);W=await J("__W.slice(0,5)");ck('price and candles of the right coin',not W,W)
    await J("window.__cut=0;__openChart625('PEPE','mexc')");await pg.wait_for_timeout(9000);A=await J("[__pxAge340('PEPEUSDT'),__mintoo.chart.srcx]");ck('a coin of MEXC keeps its price fresh',A[0]<9000 and A[1]=='mexc',A)
    # 3. chart layers draw
    ck('layer painter installed',await J("!!window.__r56m"));D=await J("""(async()=>{var c=document.getElementById('cv'),x=c.getContext('2d'),sl=m=>new Promise(r=>setTimeout(r,m)),o={};for(var k of ['vp','fvg','fade']){var n=0,f=x.fillRect;var cnt=async v=>{__r56set(k,v);await sl(500);var q=0;x.fillRect=function(){q++;return f.apply(x,arguments)};drawChart();delete x.fillRect;return q};var a=await cnt(0),b=await cnt(1);o[k]=b-a}return o})()""");ck('layers change the chart',D['vp']>5 and D['fade']>=1,D)
    await J("__r58set()");await pg.wait_for_timeout(300);ck('the gear opens the one box at its options',await J("document.documentElement.classList.contains('pm361')&&document.querySelectorAll('#pm361 [data-c361^=\"gl:\"]').length")==17);await J("document.documentElement.classList.remove('pm361')")
    # 4. real money box, reset
    await J("__mwK.it('msaatb')");await pg.wait_for_timeout(1500);await J("document.querySelector('[data-pr804=r]').click()");await pg.wait_for_timeout(300);ck('Real opens a clear box',await J("!!document.querySelector('#rl360 .rw')"));ck('still paper',await J("localStorage.mw_pa670real")!='1');await J("document.querySelector('[data-rl=no]').click()")
    await J("__ptrade.quick({sym:'BTCUSDT',side:'LONG',x:'binance'})");await pg.wait_for_timeout(900);n=await J("__ptrade.A().pos.length");await J("__zero360('all')");await J("document.querySelector('#rl360 [data-rl=yes]').click()");await pg.wait_for_timeout(500);ck('reset closes paper trades and starts from zero',await J("__ptrade.A().pos.length")==0 and await J("__pa643.O().length+__pa643.H().length")==0,n)
    # 5. places
    await J("__mwK.it('tourism')");await pg.wait_for_timeout(1300);await J("document.querySelector('[data-trgo=qMurree]').click()");await pg.wait_for_timeout(1200);ck('famous sights at once, offline',await J("document.querySelectorAll('.mwtr').length")>=6);await J("document.querySelector('[data-trgo=d0]').click()");await pg.wait_for_timeout(900);ck('place page has pictures or links',await J("document.querySelectorAll('#pcg360 img,#pcg360 a').length")>0);await J("document.querySelectorAll('#mwpc .pcx')[1].click()");await pg.wait_for_timeout(900);ck('closing returns to the list',await J("__mintoo.win")=='tourism')
    await J("__mwK.it('unlocks')");await pg.wait_for_timeout(800);ck('unlock window opens',await J("__mintoo.win")=='unlocks')
    ck('no page errors',not pg.errs,pg.errs[:3]);print('t361: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []');await b.close()
asyncio.run(main())
