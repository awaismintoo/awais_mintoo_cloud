import json, asyncio, sys
sys.path.insert(0,__import__('os').path.dirname(__import__('os').path.abspath(__file__)))
exec(open(__import__('os').path.join(__import__('os').path.dirname(__import__('os').path.abspath(__file__)),'look.py')).read().split('async def main')[0])
async def main():
    async with async_playwright() as pw:
        b=await pw.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--no-sandbox','--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
        pg=await b.new_page(viewport={'width':400,'height':860}); errs=[]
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
        await pg.evaluate("""(function(){var A=__ptrade.A(); A.pos.push({id:998,sym:'BTCUSDT',side:'LONG',lev:5,entry:60000,qty:0.001,margin:12,sl:50000,tp:90000,sl0:50000,be:0,sl2:0,liq:40000,at:Date.now(),feeO:0}); __ptrade.closeAll();})()""")
        await pg.wait_for_timeout(1500)
        await pg.evaluate("var b=document.createElement('button');b.setAttribute('data-act','win:overview');document.body.appendChild(b);b.click()"); await pg.wait_for_timeout(2500)
        print('HOME', await pg.evaluate("typeof __ptrade"), 'broken' if await pg.evaluate("/Something went wrong|undefined/.test(document.getElementById('view').innerText)") else 'ok')
        print('ERRS',errs[:5]); await b.close()
asyncio.run(main())
