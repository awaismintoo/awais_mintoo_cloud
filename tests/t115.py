import asyncio,sys,os,json
from playwright.async_api import async_playwright
INIT0=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'menu636.py')).read().split('INIT="')[1].split('"\n')[0]
async def m():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost']);pg=await b.new_page(viewport={'width':400,'height':860})
    errs=[];pg.on('pageerror',lambda e:errs.append(str(e)[:150]))
    await pg.route('http*://**',lambda r: r.abort())
    await pg.add_init_script(INIT0+";localStorage.setItem('mw_wtour','done');localStorage.setItem('mintoosuite_ts','SECRETXYZ');window.__cfgs=[];window.__docs=[];window.MintooNative={pumpCfg:function(t,j){window.__cfgs.push(j)},saveDoc:function(t,n,m,c){window.__docs.push([n,c]);return true},svcState:function(){return 'on'}};")
    await pg.goto('file://'+sys.argv[1]);await pg.wait_for_timeout(8000)
    full=await pg.evaluate("(function(){var c=window.__cfgs.map(function(j){try{return JSON.parse(j).full}catch(e){return null}});return JSON.stringify(c.slice(-2))})()")
    b64=await pg.evaluate("window.__mwExportB64()")
    import base64
    txt=base64.b64decode(b64).decode('utf-8') if b64 else ''
    await pg.evaluate("window.__mwExport()")
    doc=await pg.evaluate("JSON.stringify(window.__docs.map(function(d){return [d[0], d[1].length, d[1].indexOf('SECRETXYZ')>=0, d[1].indexOf('Skipped pump')>=0]}))")
    print('full',full,'doc',doc,'b64len',len(txt),'Skipped' in txt,'SECRETXYZ' in txt)
    ok=full.endswith('true]') and len(txt)>200 and 'Skipped pump' in txt and 'SECRETXYZ' not in txt
    print('t115:', 'ok' if ok else 'BAD', 'ERR', errs[:5])
    await b.close()
asyncio.run(m())
