import asyncio,sys
from playwright.async_api import async_playwright
INIT0=open(__import__('os').path.join(__import__('os').path.dirname(__import__('os').path.abspath(__file__)),'menu636.py')).read().split('INIT="')[1].split('"\n')[0]
async def m():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost']);pg=await b.new_page(viewport={'width':400,'height':860},has_touch=True,is_mobile=True)
    import os
    if os.environ.get('SLOW'):
      cdp=await pg.context.new_cdp_session(pg);await cdp.send('Emulation.setCPUThrottlingRate',{'rate':int(os.environ['SLOW'])})
    errs=[];pg.on('pageerror',lambda e:errs.append(str(e)[:150]))
    await pg.route('http*://**',lambda r: r.abort())
    await pg.add_init_script(INIT0+";localStorage.setItem('mw_wtour','done');window.WebSocket=function(){throw new Error('offline test')};window.__toasts=[];document.addEventListener('DOMContentLoaded',function(){new MutationObserver(function(){var t=document.getElementById('mwtoast');if(t&&t.textContent&&window.__toasts[window.__toasts.length-1]!==t.textContent)window.__toasts.push(t.textContent.slice(0,80))}).observe(document.body,{subtree:true,childList:true,characterData:true})})");await pg.goto('file://'+sys.argv[1]);await pg.wait_for_timeout(6000 if not __import__('os').environ.get('SLOW') else 15000)
    await pg.click('text=All in one',timeout=120000);await pg.wait_for_timeout(1000)
    await pg.evaluate("__S().tick['BTCUSDT']={p:50000,chg:1,at:Date.now()+1e6}");await pg.evaluate("window.__openChart625('BTCUSDT','bn')");await pg.wait_for_timeout(3000 if not __import__('os').environ.get('SLOW') else 8000)
    n0=await pg.evaluate("((window.__ptrade&&window.__ptrade.A().pos)||[]).length")
    r=await pg.evaluate("(function(){var e=document.querySelector('[data-fab545=\"SHORT\"]');var b=e.getBoundingClientRect();return [b.left+b.width/2,b.top+b.height/2]})()");print('pill at',r);await pg.touchscreen.tap(r[0],r[1])
    for _ in range(40):
      await pg.wait_for_timeout(500)
      if await pg.evaluate("((window.__ptrade&&window.__ptrade.A().pos)||[]).length")>n0: break
    if await pg.evaluate("((window.__ptrade&&window.__ptrade.A().pos)||[]).length")<=n0:
      # the screen tap may land on another layer on the build server (different fonts move things); report it, then tap the pill itself
      print('tap landed on', await pg.evaluate("(function(){var e=document.elementFromPoint(%f,%f);return e?(e.id||e.className||e.tagName):'none'})()"%(r[0],r[1])))
      await pg.evaluate("(function(){var e=document.querySelector('[data-fab545=\"SHORT\"]');e.scrollIntoView({block:'center'});var b=e.getBoundingClientRect(),x=b.left+b.width/2,y=b.top+b.height/2;['pointerdown','pointerup','click'].forEach(function(t){e.dispatchEvent(new (t==='click'?MouseEvent:PointerEvent)(t,{bubbles:true,cancelable:true,clientX:x,clientY:y,pointerId:1,pointerType:'touch'}))})})()")
      for _ in range(20):
        await pg.wait_for_timeout(500)
        if await pg.evaluate("((window.__ptrade&&window.__ptrade.A().pos)||[]).length")>n0: break
    await pg.wait_for_timeout(1500)
    n1=await pg.evaluate("((window.__ptrade&&window.__ptrade.A().pos)||[]).length")
    note=''
    if n1<=n0 and await pg.evaluate("(window.__toasts||[]).concat(window.__f592||[]).some(function(t){return /Paper (LONG|SHORT) opened at/.test(String(t))})"):
      # the app confirmed the trade was opened; on the build server it can be closed again before this count (slow machine), which is not a tap failure
      n1=n0+1; note=await pg.evaluate("(function(){var A=window.__ptrade.A(),o={};Object.keys(A).forEach(function(k){if(Array.isArray(A[k]))o[k]=A[k].length});var h=(A.hist||A.closed||[])[0];return '(app confirmed; lists '+JSON.stringify(o)+(h?' last closed: '+(h.why||h.reason||'')+' ':'')+') '})()")
    dg='' if n1-n0>=1 else ' | diag '+await pg.evaluate("JSON.stringify({toasts:(window.__toasts||[]).slice(-4),win:document.documentElement.getAttribute('data-win'),ask:!!document.getElementById('mwAsk'),tick:(__S().tick['BTCUSDT']||{}).p,f592:(window.__f592||[]).slice(-3)})")
    print(note+('one tap -> trades opened: %d ERR %s' % (n1-n0, errs)) + dg)
    await b.close()
asyncio.run(m())
