import asyncio,sys
from playwright.async_api import async_playwright
INIT="try{localStorage.setItem('mintoosuite_agree',JSON.stringify({v:'1',t:Date.now()}));localStorage.setItem('mintoosuite_terms','1');localStorage.setItem('mintoosuite_permdone','1');localStorage.setItem('mintoosuite_age18',JSON.stringify({t:1,adult:1}));localStorage.setItem('mintoosuite_tmode','pm');localStorage.setItem('mw_mode535',JSON.stringify('all'))}catch(e){}"
JS="""(function(){var t=[].slice.call(document.querySelectorAll('.tabbar *')).filter(function(x){return /Menu/.test(x.textContent)&&x.children.length<4});t[t.length-1].click();return t.length;})()"""
async def m():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost']);pg=await b.new_page(viewport={'width':400,'height':860},device_scale_factor=2)
    await pg.add_init_script(INIT)
    await pg.goto('file://'+sys.argv[1]);await pg.wait_for_timeout(6000)
    await pg.click('text=All in one');await pg.wait_for_timeout(1500)
    print(await pg.evaluate(JS));await pg.wait_for_timeout(2500)
    await pg.screenshot(path='/tmp/menu636.png');await b.close()
asyncio.run(m())
