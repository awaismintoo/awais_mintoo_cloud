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
        await pg.evaluate("setInterval(function(){var t=__S.tick.BTCUSDT||(__S.tick.BTCUSDT={});t.p=50000;t.at=Date.now();t.q=1e9;},200)"); await pg.wait_for_timeout(500)
        bad=[]
        await pg.evaluate("window.__full352=Date.now();__go('autobot')"); await pg.wait_for_timeout(2500)
        if not await pg.evaluate("!!document.getElementById('r13card')"): bad.append('no MSAATB control card'); print('WIN', await pg.evaluate("document.documentElement.getAttribute('data-win')"), await pg.evaluate("typeof VIEWS!=='undefined' && !!(VIEWS.autobot&&VIEWS.autobot.__r13)"))
        n0=await pg.evaluate("window.__pa643.O().length")
        await pg.evaluate("window.__pump545(['1',0,'ZZTRUSDT',0,0])"); await pg.wait_for_timeout(2500)
        if await pg.evaluate("window.__pa643.O().length")!=n0: bad.append('trend move opened a pump trade')
        if not await pg.evaluate("JSON.parse(localStorage.getItem('mw_trend13')||'[]').some(function(x){return x.s==='ZZTRUSDT'})"): bad.append('trend not listed')
        await pg.evaluate("document.querySelector('[data-r13=\"bot:adv\"]').click()"); await pg.wait_for_timeout(500)
        if await pg.evaluate("JSON.parse(localStorage.getItem('mw_scan13')).bot.adv")!=0: bad.append('switch did not change')
        if await pg.evaluate("window.__scan13ok(['1','MEXC','AAA','+5%',1,1,1])"): bad.append('adv alert allowed while off')
        if await pg.evaluate("window.__scan13ok(['1','MEXC','AAA','watch',1])"): bad.append('2.10.1 one scanner: an alert was allowed while the scanner switch for MSAATB is off')
        await pg.evaluate("var k=document.querySelector('[data-r13k]');k.click();k=document.querySelector('[data-r13k]');k.click()"); await pg.wait_for_timeout(800)
        await pg.evaluate("window.__pa643.H().unshift({sym:'DETUSDT',sg:1,pnl:-5,r:-0.5,t:Date.now(),why:'stop',min:0.4,x:'bn',mfe:1.4,mae:-1.1,en:1.23,src:'adv',pol:'B'})")
        await pg.evaluate("var c=document.querySelector('[data-pa658]'); c&&c.click()"); await pg.wait_for_timeout(800)
        # 3.8.1: the newest trade shows its details at once, without a second tap
        dt=await pg.evaluate("(document.querySelector('.pa13d')||{textContent:''}).textContent")
        if 'What to learn' not in dt or '+1.4%' not in dt: bad.append('details: '+dt[:80])
        print('t13:', 'ok' if not bad else bad, 'ERR', errs[:3])
        await b.close()
asyncio.run(main())
