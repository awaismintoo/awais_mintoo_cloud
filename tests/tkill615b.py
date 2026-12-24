import json, asyncio, sys
sys.path.insert(0,__import__('os').path.dirname(__import__('os').path.abspath(__file__)))
exec(open(__import__('os').path.join(__import__('os').path.dirname(__import__('os').path.abspath(__file__)),'look.py')).read().split('async def main')[0])
async def main():
    async with async_playwright() as pw:
        b=await pw.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--no-sandbox','--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
        pg=await b.new_page(viewport={'width':400,'height':860},has_touch=True,is_mobile=True); errs=[]
        pg.on('pageerror',lambda e: errs.append(str(e)[:300]))
        async def route(r):
            u=r.request.url
            if u.startswith('file:'): return await r.continue_()
            m=mock(u)
            if m is not None: return await r.fulfill(status=200,content_type='application/json',body=json.dumps(m),headers={'access-control-allow-origin':'*'})
            return await r.abort()
        await pg.route('**/*',route)
        await pg.add_init_script("window.__TX=[];var _f=CanvasRenderingContext2D.prototype.fillText;CanvasRenderingContext2D.prototype.fillText=function(t){try{if(window.__TX.length<20000)window.__TX.push(String(t))}catch(e){}return _f.apply(this,arguments)};"); await pg.add_init_script("try{localStorage.setItem('mintoosuite_agree',JSON.stringify({v:'1',t:Date.now()}));localStorage.setItem('mintoosuite_terms','1');localStorage.setItem('mintoosuite_permdone','1');localStorage.setItem('mintoosuite_age18',JSON.stringify({t:1,adult:1}));localStorage.setItem('mw_lim546',JSON.stringify({per:10}));localStorage.setItem('mintoosuite_tmode','pm')}catch(e){}")
        await pg.goto('file://'+sys.argv[1]); await pg.wait_for_timeout(7000); await pg.evaluate("var o=document.getElementById('mwmodeov'); o&&o.remove()")
        await pg.evaluate("localStorage.setItem('mw_sph556','420');(function(){var A=__ptrade.A(); A.pos.push({id:996,sym:'BTCUSDT',side:'LONG',lev:5,entry:100,qty:0.1,margin:2,sl:50,tp:200,at:Date.now(),feeO:0}); __ptrade.hist().unshift({sym:'ETHUSDT',side:'LONG',entry:1,exit:2,pl:25,at:Date.now()-60000,end:Date.now()-1000});})();var b=document.createElement('button');b.setAttribute('data-act','chart:BTCUSDT');document.body.appendChild(b);b.click()"); await pg.wait_for_timeout(4000)
        await pg.evaluate("window.__split&&window.__split.open()"); await pg.wait_for_timeout(1500)
        await pg.evaluate("(function(){var A=__ptrade.A(); for(var i=0;i<3;i++)A.pos.push({id:900+i,sym:'BTCUSDT',side:'LONG',lev:3,entry:100,qty:0.1,margin:2,sl:50,tp:200,at:Date.now(),feeO:0});})()"); await pg.wait_for_timeout(3000)
        cnt="__ptrade.A().pos.filter(function(p){return !p.closed}).length"
        print('OPEN0', await pg.evaluate(cnt))
        r=await pg.evaluate("(function(){var k=document.getElementById('fab547_kill');if(!k)return null;var r=k.getBoundingClientRect();return [r.left+r.width/2,r.top+r.height/2,k.innerText]})()")
        print('BTN', r)
        await pg.evaluate("window.__mwPx=function(){return {p:101,t:Date.now()}};window.__dbg=[];var o=window.__oneKill615;window.__oneKill615=function(){var r;try{r=o()}catch(e){window.__dbg.push(String(e));throw e}window.__dbg.push(r);return r}"); await pg.wait_for_timeout(600); await pg.touchscreen.tap(r[0],r[1])
        await pg.wait_for_timeout(1500)
        seen=set()
        for k in range(40):
            v=await pg.evaluate("[!!(document.getElementById('pnc')&&getComputedStyle(document.getElementById('pnc')).opacity!=='0'), !!(document.getElementById('mwAsk')&&getComputedStyle(document.getElementById('mwAsk')).opacity!=='0'&&/Close this/.test(document.getElementById('mwAsk').innerText))]")
            seen.add(str(v)); await pg.wait_for_timeout(300)
        print('DBG', await pg.evaluate("[(document.querySelector('.toast,#toast,.tst')||{}).innerText, (window.__mwLogs||[]).length, typeof window.__oneKill615, typeof window.__panicOpen, JSON.stringify(window.__ksel551&&__ksel551()), (window.__lastItems||[]).length, document.getElementById('fab547_kill')&&document.getElementById('fab547_kill').style.display]")); print('DBG2', await pg.evaluate('JSON.stringify(window.__dbg)')); print('VISIBLE', seen, 'OPEN1', await pg.evaluate(cnt))
        print('ERRS',errs[:5]); await b.close()
asyncio.run(main())
