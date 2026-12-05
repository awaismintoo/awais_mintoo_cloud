import asyncio,sys
from playwright.async_api import async_playwright
INIT0=open(__import__('os').path.join(__import__('os').path.dirname(__import__('os').path.abspath(__file__)),'menu636.py')).read().split('INIT="')[1].split('"\n')[0]
async def m():
  async with async_playwright() as p:
    b=await p.chromium.launch();pg=await b.new_page(viewport={'width':400,'height':860},has_touch=True,is_mobile=True)
    errs=[];pg.on('pageerror',lambda e:errs.append(str(e)[:150]))
    await pg.route('http*://**',lambda r: r.abort())
    await pg.add_init_script(INIT0+";localStorage.setItem('mw_wtour','done')");await pg.goto('file://'+sys.argv[1]);await pg.wait_for_timeout(6000)
    await pg.click('text=All in one');await pg.wait_for_timeout(1000)
    await pg.evaluate("__S().tick['BTCUSDT']={p:50000,chg:1}");await pg.evaluate("window.__openChart625('BTCUSDT','bn')");await pg.wait_for_timeout(3000)
    n0=await pg.evaluate("((window.__ptrade&&window.__ptrade.A().pos)||[]).length")
    r=await pg.evaluate("(function(){var e=document.querySelector('[data-fab545=\"SHORT\"]');var b=e.getBoundingClientRect();return [b.left+b.width/2,b.top+b.height/2]})()");print('pill at',r);await pg.touchscreen.tap(r[0],r[1]);await pg.wait_for_timeout(6000)
    n1=await pg.evaluate("((window.__ptrade&&window.__ptrade.A().pos)||[]).length")
    print('one tap -> trades opened:',n1-n0,'ERR',errs)
    await b.close()
asyncio.run(m())
