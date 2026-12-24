import json, asyncio, sys
sys.path.insert(0,__import__('os').path.dirname(__import__('os').path.abspath(__file__)))
from mock import mock
from playwright.async_api import async_playwright
ids=open(__import__('os').path.join(__import__('os').path.dirname(__import__('os').path.abspath(__file__)),'ids.txt')).read().split()
async def main():
    async with async_playwright() as pw:
        b=await pw.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--no-sandbox','--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
        pg=await b.new_page(viewport={'width':400,'height':860}); errs=[]
        pg.on('pageerror',lambda e: errs.append(str(e)[:160]))
        async def route(r):
            u=r.request.url
            if u.startswith('file:'): return await r.continue_()
            m=mock(u)
            if m is not None: return await r.fulfill(status=200,content_type='application/json',body=json.dumps(m),headers={'access-control-allow-origin':'*'})
            return await r.abort()
        await pg.route('**/*',route)
        await pg.add_init_script("try{localStorage.setItem('mintoosuite_agree',JSON.stringify({v:'1',t:Date.now()}));localStorage.setItem('mintoosuite_terms','1');localStorage.setItem('mintoosuite_permdone','1');}catch(e){}")
        await pg.goto('file://'+sys.argv[1]); await pg.wait_for_timeout(6000)
        await pg.evaluate("['m7gate','mwPerm'].forEach(function(i){var g=document.getElementById(i);if(g)g.remove();})")
        bad=[]; stuck=[]
        for w in ids:
            n0=len(errs)
            await pg.evaluate("(function(){var a=document.createElement('span');a.setAttribute('data-act','win:"+w+"');document.body.appendChild(a);a.click();a.remove();})();0")
            await pg.wait_for_timeout(900)
            r=await pg.evaluate("(function(){var v=document.getElementById('view');return [v.className, /This screen had a problem/.test(v.innerText), !!document.getElementById('mwghost'), (v.innerText||'').length]})()")
            if r[1]: bad.append(w)
            if 'mwst-h' in r[0] or r[2]: stuck.append(w)
            if r[3]<20: bad.append(w+':empty')
            if len(errs)>n0: bad.append(w+':'+errs[-1])
        print('BAD',bad); print('STUCK',stuck); print('ERRS',len(errs),errs[:5]); await b.close()
asyncio.run(main())
