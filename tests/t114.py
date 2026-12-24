import asyncio,sys,os,json
from playwright.async_api import async_playwright
INIT0=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'menu636.py')).read().split('INIT="')[1].split('"\n')[0]
async def m():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost']);pg=await b.new_page(viewport={'width':400,'height':860})
    errs=[];pg.on('pageerror',lambda e:errs.append(str(e)[:150]))
    await pg.route('http*://**',lambda r: r.abort())
    await pg.add_init_script(INIT0+";localStorage.setItem('mw_wtour','done');localStorage.setItem('mw_spk360',JSON.stringify({mode:'old'}));")
    await pg.goto('file://'+sys.argv[1]);await pg.wait_for_timeout(6000)
    await pg.evaluate("window.__openChart625&&window.__openChart625('BTCUSDT','bn')")
    await pg.wait_for_timeout(2500)
    await pg.evaluate("""(function(){var S=window.__S;var k=[],p=100,t=Date.now()-200*60000;for(var i=0;i<200;i++){var o=p;p=p*(1+(Math.sin(i/7)*0.004));k.push({t:t+i*60000,o:o,h:Math.max(o,p)*1.002,l:Math.min(o,p)*0.998,c:p,v:1000});}S.chart.k=k;})()""")
    await pg.wait_for_timeout(1500)
    px="(function(){var c=document.getElementById('cv');if(!c)return -1;var d=c.getContext('2d').getImageData(1,1,1,1).data;return d[0]+d[1]+d[2]})()"
    light=await pg.evaluate(px)
    await pg.evaluate("document.getElementById('cp654').dispatchEvent(new MouseEvent('click',{bubbles:true}))")
    await pg.wait_for_timeout(1500)
    dark=await pg.evaluate(px)
    feed=await pg.evaluate("typeof window.__pa643alert")
    await pg.evaluate("window.__nn=0;window.nxReq=function(m,u){window.__nn++;var p=1+0.002*window.__nn;if(/mexc.*MXWATCH/.test(u))return Promise.resolve({t:JSON.stringify({data:{lastPrice:p}})});return Promise.reject(new Error('offline'));};var F=window.fetch;window.fetch=function(u,o){u=String(u&&u.url||u);if(/mexc.*MXWATCH/.test(u)){window.__nn++;return Promise.resolve(new Response(JSON.stringify({data:{lastPrice:1+0.002*window.__nn}}),{status:200,headers:{'Content-Type':'application/json'}}));}return F.apply(this,arguments);};window.__pa643alert(['1','MEXC futures','MXWATCH','watch',1]);1")
    mx=''
    for _ in range(30):
      await pg.wait_for_timeout(500)
      mx=await pg.evaluate("JSON.stringify((window.__pa643.O()||[]).filter(function(o){return o.sym==='MXWATCHUSDT'}).map(function(o){return o.ex}))")
      if 'mexc' in mx: break
    print('light',light,'dark',dark,'feed',feed,'mexc',mx, await pg.evaluate("JSON.stringify(window.__pa643.SK().slice(0,3))"))
    ok=light>600 and feed=='function' and 'mexc' in mx
    print('t114:', 'ok' if ok else 'BAD', 'ERR', errs[:5])
    await b.close()
asyncio.run(m())
