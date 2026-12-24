import asyncio,sys,json
from playwright.async_api import async_playwright
INIT0=open(__import__('os').path.join(__import__('os').path.dirname(__import__('os').path.abspath(__file__)),'menu636.py')).read().split('INIT="')[1].split('"\n')[0]
N={'n':0}
async def m():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost']);pg=await b.new_page(viewport={'width':400,'height':860})
    import os
    if os.environ.get('SLOW'):
      cdp=await pg.context.new_cdp_session(pg);await cdp.send('Emulation.setCPUThrottlingRate',{'rate':int(os.environ['SLOW'])})
    errs=[];pg.on('pageerror',lambda e:errs.append(str(e)[:150]))
    async def h(route):
      u=route.request.url;N['n']+=1
      if 'mexc' in u or 'bitget' in u: print('ROUTE',u[:90]);px=1.0+0.002*N['n']
      if 'contract.mexc.com/api/v1/contract/ticker' in u and 'MXONLY' in u: return await route.fulfill(status=200,content_type='application/json',headers={'Access-Control-Allow-Origin':'*'},body=json.dumps({'data':{'lastPrice':px}}))
      if 'api.bitget.com/api/v2/mix/market/ticker' in u and 'BGONLY' in u: return await route.fulfill(status=200,content_type='application/json',headers={'Access-Control-Allow-Origin':'*'},body=json.dumps({'data':[{'lastPr':str(px)}]}))
      if '127.0.0.1:8769' in u: return await route.continue_()
      return await route.abort()
    await pg.route('http*://**',h)
    await pg.add_init_script(INIT0+";localStorage.setItem('mw_wtour','done');localStorage.setItem('mw_spk360',JSON.stringify({mode:'old'}));"+"window.__nn=0;(function(){var F=window.fetch;window.fetch=function(u,o){u=String(u&&u.url||u);window.__nn++;var p=window.__drop?0.9:1+0.002*window.__nn;var R=function(x){return Promise.resolve(new Response(JSON.stringify(x),{status:200,headers:{'Content-Type':'application/json'}}));};if(/contract.mexc.com.*MXONLY/.test(u))return R({data:{lastPrice:p}});if(/bitget.com.api.v2.mix.*BGONLY/.test(u))return R({data:[{lastPr:String(p)}]});return F.apply(this,arguments);};})();");await pg.goto('file://'+sys.argv[1]);await pg.wait_for_timeout(6000 if not __import__('os').environ.get('SLOW') else 15000)
    await pg.evaluate("window.__nn=0;window.nxReq=function(m,u){window.__nn++;var p=1+0.002*window.__nn;if(/contract.mexc.com.*MXONLY/.test(u))return Promise.resolve({t:JSON.stringify({data:{lastPrice:p}})});if(/api.bitget.com\\/api\\/v2\\/mix.*BGONLY/.test(u))return Promise.resolve({t:JSON.stringify({data:[{lastPr:String(p)}]})});return Promise.reject(new Error('offline'));};1")
    await pg.evaluate("window.__pump545(['1','MEXC','MXONLYUSDT','x','1']);window.__pump545(['1','Bitget','BGONLYUSDT','x','1'])")
    for _ in range(60):
      await pg.wait_for_timeout(500)
      if await pg.evaluate("window.__pa643&&window.__pa643.O().length>=2"): break
    await pg.evaluate('window.__drop=1')
    for _ in range(80):
      await pg.wait_for_timeout(500)
      if await pg.evaluate("window.__pa643.O().length===0"): break
    H=await pg.evaluate("JSON.stringify(window.__pa643.H().slice(0,6).map(function(h){return h.x}))")
    print('closed',await pg.evaluate("JSON.stringify(window.__pa643.H().slice(0,2).map(function(h){return [h.sym,h.x,h.why,h.pnl,h.add,h.en,h.t,h.m]}))"))
    ok='mexc' in H and 'bitget' in H
    print('exchanges traded:', 'mexc+bitget' if ok else 'MISSING '+H, 'ERR', errs)
    #.map(function(o){return [o.sym,o.ex,o.stp]}))"), await pg.evaluate("JSON.stringify(window.__pa643.SK().slice(0,4).map(function(x){return x.sym+': '+x.why}))"),'ERR',errs)
    await b.close()
asyncio.run(m())
