import json, asyncio, sys
sys.path.insert(0,__import__('os').path.dirname(__import__('os').path.abspath(__file__)))
from mock import mock
from playwright.async_api import async_playwright
def act(a): return "(function(){var x=document.createElement('span');x.setAttribute('data-"+a[0]+"','"+a[1]+"');document.body.appendChild(x);x.click();x.remove();})();0"
async def main():
    async with async_playwright() as pw:
        b=await pw.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--no-sandbox','--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
        pg=await b.new_page(viewport={'width':400,'height':860})
        errs=[]; pg.on('pageerror',lambda e: errs.append(str(e)[:200]))
        async def route(r):
            u=r.request.url
            if u.startswith('file:'): return await r.continue_()
            m=mock(u)
            if m is not None: return await r.fulfill(status=200,content_type='application/json',body=json.dumps(m),headers={'access-control-allow-origin':'*'})
            return await r.abort()
        await pg.route('**/*',route)
        await pg.add_init_script("try{localStorage.setItem('mintoosuite_agree',JSON.stringify({v:'1',t:Date.now()}));localStorage.setItem('mintoosuite_terms','1');localStorage.setItem('mintoosuite_permdone','1');localStorage.setItem('mw_theme_mode','%s');}catch(e){}"%sys.argv[3])
        await pg.goto('file://'+sys.argv[1]); await pg.wait_for_timeout(5000)
        for k in range(6):
            for t in ['I am 18 or older','I trade already','Show everything','Done','Got it']:
                await pg.evaluate("(function(){var L=[].slice.call(document.querySelectorAll('button,a,span,div')).filter(function(e){return e.offsetParent&&e.textContent.trim().indexOf('%s')>=0&&e.textContent.trim().length<40&&e.children.length<3});if(L.length)L[L.length-1].click()})();0"%t); await pg.wait_for_timeout(300)
        await pg.evaluate("[].forEach.call(document.querySelectorAll('#m7gate,.tmod'),function(g){g.remove()});0")
        for w in sys.argv[2].split(','):
            await pg.evaluate(act(('act','win:'+w))); await pg.wait_for_timeout(2000)
            await pg.evaluate("[].forEach.call(document.querySelectorAll('.tmod'),function(g){g.remove()});0")
            for y in range(int(sys.argv[4]) if len(sys.argv)>4 else 1):
                await pg.evaluate("(function(){var g=[].slice.call(document.querySelectorAll(\".group\")).filter(function(e){return /Find near you/.test(e.textContent)})[0];if(g)g.scrollIntoView();else window.scrollTo(0,%d)})()"%(y*760)); await pg.wait_for_timeout(400)
                await pg.screenshot(path='/tmp/lk_%s_%d.png'%(w,y))
        print('ERRS',errs[:3]); await b.close()
asyncio.run(main())
