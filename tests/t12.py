import json, asyncio, sys
sys.path.insert(0,__import__('os').path.dirname(__import__('os').path.abspath(__file__)))
exec(open(__import__('os').path.join(__import__('os').path.dirname(__import__('os').path.abspath(__file__)),'look.py')).read().split('async def main')[0])
async def main():
    async with async_playwright() as pw:
        b=await pw.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--no-sandbox','--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
        ctx=await b.new_context(viewport={'width':400,'height':860},has_touch=True,is_mobile=True)
        pg=await ctx.new_page(); errs=[]; bad=[]
        pg.on('pageerror',lambda e: errs.append(str(e)[:300]))
        async def route(r):
            u=r.request.url
            if u.startswith('file:'): return await r.continue_()
            m=mock(u)
            if m is not None: return await r.fulfill(status=200,content_type='application/json',body=json.dumps(m),headers={'access-control-allow-origin':'*'})
            return await r.abort()
        await pg.route('**/*',route)
        await pg.add_init_script("try{localStorage.setItem('mintoosuite_agree',JSON.stringify({v:'1',t:Date.now()}));localStorage.setItem('mintoosuite_terms','1');localStorage.setItem('mintoosuite_permdone','1');localStorage.setItem('mintoosuite_age18',JSON.stringify({t:1,adult:1}));localStorage.setItem('mw_lim546',JSON.stringify({per:10}));localStorage.setItem('mintoosuite_tmode','pm')}catch(e){}")
        await pg.goto('file://'+sys.argv[1]); await pg.wait_for_timeout(7000); await pg.evaluate("var o=document.getElementById('mwmodeov'); o&&o.remove()")
        await pg.evaluate("var b=document.createElement('button');b.setAttribute('data-act','chart:BTCUSDT');document.body.appendChild(b);b.click()"); await pg.wait_for_timeout(5000)
        await pg.evaluate("(function(){var T={o:49000,h:51000,l:48000,q:1e9,chg:2};Object.defineProperty(T,'p',{get:function(){return 50000},set:function(){}});Object.defineProperty(T,'at',{get:function(){return Date.now()},set:function(){}});Object.defineProperty(__S.tick,'BTCUSDT',{configurable:true,enumerable:true,get:function(){return T},set:function(){}})})()"); await pg.wait_for_timeout(500)
        n0=await pg.evaluate("window.__ptrade.A().pos.length+window.__ptrade.A().hist.length")
        box=await pg.evaluate("(function(){var p=document.querySelector('[data-fab545=LONG]');if(!p)return null;var r=p.getBoundingClientRect();return [r.left+r.width/2,r.top+r.height/2]})()")
        if not box: bad.append('no pill')
        else:
            for i in range(6): await pg.touchscreen.tap(box[0],box[1]); await pg.wait_for_timeout(120)
            await pg.wait_for_timeout(500)
            n1=await pg.evaluate("window.__ptrade.A().pos.length+window.__ptrade.A().hist.length")
            if n1-n0!=6: bad.append('6 taps opened %d'%(n1-n0)); print('LOG', await pg.evaluate("(window.__f592||[]).slice(-8)"), box, await pg.evaluate("localStorage.getItem('mintoosuite_tmode')"), await pg.evaluate("(function(){var e=document.elementFromPoint(%f,%f);return e&&e.outerHTML.slice(0,120)})()"%(box[0],box[1])))
            if await pg.evaluate("!!document.getElementById('mwAsk')"): bad.append('form opened')
        # price guard
        g=await pg.evaluate("[__mwPxGuard('ZZUSDT',1),__mwPxGuard('ZZUSDT',11),__mwPxGuard('ZZUSDT',11.2),__mwPxGuard('ZZUSDT',1.05)]")
        if g[1]!=1 or g[2]!=1 or g[3]!=1.05: bad.append('pxguard %s'%g)
        # chart keeps an unknown coin, no BTC swap
        await pg.evaluate("__S.chart.sym='QQQXUSDT'; __S.chart.k=[]"); await pg.wait_for_timeout(12000)
        if await pg.evaluate("__S.chart.sym")!='QQQXUSDT': bad.append('swapped to '+await pg.evaluate("__S.chart.sym"))
        # calm popup gone
        if await pg.evaluate("!!document.getElementById('mwcalm')"): bad.append('calm shown')
        # scroll guard: programmatic jump without a touch is reverted
        await pg.evaluate("__go('overview')"); await pg.wait_for_timeout(2500)
        await pg.evaluate("window.scrollTo(0,600)"); await pg.wait_for_timeout(200); await pg.evaluate("__mwAllowScroll12(10)"); 
        await pg.mouse.wheel(0,0); await pg.wait_for_timeout(3000)
        y0=await pg.evaluate("pageYOffset")
        await pg.evaluate("window.scrollTo(0,0)"); await pg.wait_for_timeout(600)
        y1=await pg.evaluate("pageYOffset")
        if y0>300 and y1<y0-150: bad.append('jump not stopped %d->%d'%(y0,y1))
        # markets: exchange buttons change the list
        await pg.evaluate("['ETHUSDT','SOLUSDT','XRPUSDT'].forEach(function(k,i){__S.tick[k]={p:10+i,q:5e7,at:Date.now(),chg:1}}); __S.mx=__S.mx||{}; __S.mx.fut=[{s:'MXONLY',p:1.5,q:2e6,c:12},{s:'ETH',p:3000,q:9e7,c:1}]; __S.mx.at=Date.now()")
        await pg.evaluate("__go('market')"); await pg.wait_for_timeout(2500)
        res={}
        for ex in ['all','binance','mexc']:
            await pg.evaluate("__S.xch='%s'; window.__u494&&window.__u494.again&&window.__u494.again()"%ex); await pg.wait_for_timeout(2500)
            res[ex]=await pg.evaluate("(function(){var R=[].filter.call(document.querySelectorAll('#m7list .m7r,#m7list .r16card'),function(r){return r.offsetParent!==null});return [R.length, R.filter(function(r){return /MEXC/.test((r.querySelector('.m7tag')||r.querySelector('.r16row .r16n')||{}).textContent||'')}).length]})()")
        if res['binance'][1]>0 or res['mexc'][0]==0: bad.append('binance list %s'%res['binance'])
        if res['mexc'][0]>0 and res['mexc'][1]!=res['mexc'][0]: bad.append('mexc list %s'%res['mexc'])
        print('MK',res)
        await pg.evaluate("__go('find')"); await pg.wait_for_timeout(1500)
        await pg.evaluate("var i=document.querySelector('[data-m7in=find]'); i.value='MXON'; i.dispatchEvent(new Event('input',{bubbles:true}))"); await pg.wait_for_timeout(1500)
        fs=await pg.evaluate("(document.getElementById('m7find')||{textContent:''}).textContent")
        if 'MXONLY' not in fs or 'MEXC' not in fs: bad.append('search MXON: '+fs[:120])
        print('t12:', 'ok' if not bad else bad, 'ERR', errs[:3])
        await b.close()
asyncio.run(main())
