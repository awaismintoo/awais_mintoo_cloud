import sys,asyncio
from playwright.async_api import async_playwright
async def m():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost']); pg=await b.new_page(viewport={'width':400,'height':860}); E=[]; pg.on('pageerror',lambda e:E.append(str(e)[:200]))
    await pg.goto('file://'+sys.argv[1]); await pg.wait_for_timeout(5000)
    await pg.evaluate("setInterval(function(){['mwAgree','mwMode','mwmodeov'].forEach(function(i){var a=document.getElementById(i);a&&a.remove()});var q=document.getElementById('sheetTerms');q&&q.classList.remove('open')},200);localStorage.setItem('mintoosuite_hold',JSON.stringify([{sym:'BTCUSDT',qty:0.01,entry:90000,tp:0,sl:0,ex:'MEXC',at:1}]));__S().tick.BTCUSDT={p:95000,chg:2,q:1e9};__S().tick.SOLUSDT={p:200,chg:8,q:5e8}")
    await pg.evaluate("__go('hold')"); await pg.wait_for_timeout(2000)
    print(await pg.evaluate("document.querySelector('.h625').innerText.slice(0,400)"))
    await pg.screenshot(path='/tmp/hold.png'); print('ERR',E); await b.close()
asyncio.run(m())
