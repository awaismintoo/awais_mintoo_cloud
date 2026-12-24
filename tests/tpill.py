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
        await pg.add_init_script("window.__TX=[];var _f=CanvasRenderingContext2D.prototype.fillText;CanvasRenderingContext2D.prototype.fillText=function(t){try{if(window.__TX.length<20000)window.__TX.push(String(t))}catch(e){}return _f.apply(this,arguments)};"); await pg.add_init_script("try{localStorage.setItem('mintoosuite_agree',JSON.stringify({v:'1',t:Date.now()}));localStorage.setItem('mintoosuite_terms','1');localStorage.setItem('mintoosuite_permdone','1');localStorage.setItem('mintoosuite_age18',JSON.stringify({t:1,adult:1}));localStorage.setItem('mw_lim546',JSON.stringify({per:10}));localStorage.setItem('mintoosuite_tmode','pm')}catch(e){}")
        await pg.goto('file://'+sys.argv[1]); await pg.wait_for_timeout(7000); await pg.evaluate("var o=document.getElementById('mwmodeov'); o&&o.remove()")
        await pg.evaluate("var b=document.createElement('button');b.setAttribute('data-act','chart:BTCUSDT');document.body.appendChild(b);b.click()"); await pg.wait_for_timeout(6000)
        for v in ['LONG','SHORT']:
            await pg.evaluate("var p=document.querySelector('[data-fab545=\\'"+v+"\\']')||document.querySelector('[data-fab545]'); window.__pp=p?p.getAttribute('data-fab545'):'none'; p&&p.click()"); await pg.wait_for_timeout(3000)
            print('PILL', v, await pg.evaluate("window.__pp"), 'PICKER' if await pg.evaluate("/Tap a coin to add or remove it/.test(document.body.innerText)") else 'no-picker', 'FORM' if await pg.evaluate("!!document.getElementById('mwAsk')") else 'no-form', await pg.evaluate("(document.querySelector('.toast,#toast,.mwtoast')||{innerText:''}).innerText.slice(0,80)"))
            await pg.evaluate("var c=document.querySelector('#mwAsk [data-ak=no]'); c&&c.click(); [].forEach.call(document.querySelectorAll('button,span'),function(x){if(x.textContent.trim()==='Close'&&x.offsetParent)x.click()})"); await pg.wait_for_timeout(800)
        print('TBH', await pg.evaluate("Math.round(document.getElementById('mwtb').getBoundingClientRect().height)"), await pg.evaluate("[].map.call(document.querySelectorAll('#mwtb .c590'),function(e){var r=e.getBoundingClientRect();return Math.round(r.width)+'x'+Math.round(r.height)}).join(',')"))
        print('KILL', await pg.evaluate("(function(){var k=document.querySelector('.fab547[data-fab545=kill]');if(!k)return 'none';var r=k.getBoundingClientRect();return Math.round(r.left)+','+Math.round(r.top)})()"))
        print('CTRL', await pg.evaluate("document.querySelectorAll('#mwtb .c590').length"), await pg.evaluate("document.getElementById('mwtb').children[3]&&document.getElementById('mwtb').children[3].className"))
        await pg.evaluate("document.querySelector('#mwtb .c590o').click()"); await pg.wait_for_timeout(300)
        print('OPAC', await pg.evaluate("getComputedStyle(document.getElementById('mwtb').children[3]).opacity"))
        print('ERRS',errs[:5]); await b.close()
asyncio.run(main())
