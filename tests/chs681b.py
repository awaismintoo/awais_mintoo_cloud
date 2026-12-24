import asyncio,sys
from playwright.async_api import async_playwright
INIT0=open(__import__('os').path.join(__import__('os').path.dirname(__import__('os').path.abspath(__file__)),'menu636.py')).read().split('INIT="')[1].split('"\n')[0]
async def m():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost']);pg=await b.new_page(viewport={'width':400,'height':860})
    errs=[];pg.on('pageerror',lambda e:errs.append(str(e)[:150]))
    await pg.route('http*://**',lambda r: r.abort())
    await pg.add_init_script(INIT0+r''';(function(){window.__IH=[];var d=Object.getOwnPropertyDescriptor(Element.prototype,'innerHTML');Object.defineProperty(Element.prototype,'innerHTML',{get:d.get,set:function(v){if(this.id==='view'||(this.querySelector&&this.querySelector('#cv')))window.__IH.push((this.id||this.className)+' '+(new Error().stack||'').split('\n').slice(2,6).join(' | ').replace(/file:\/\/\/tmp\/hook.html/g,''));return d.set.call(this,v)},configurable:true})})();''');await pg.goto('file://'+sys.argv[1]);await pg.wait_for_timeout(6000)
    await pg.click('text=All in one');await pg.wait_for_timeout(1000)
    await pg.evaluate("window.__openChart625('BTCUSDT','bn')");await pg.wait_for_timeout(3000)
    await pg.evaluate("window.__cv=document.getElementById('cv');window.__cv.__m=1;window.__tf=document.querySelector('[data-act=\"tf:15m\"]')")
    print('mark',await pg.evaluate("[document.getElementById('view').__mwWin, __S().win, !!document.getElementById('view').firstChild]"));await pg.evaluate('window.__IH=[]');await pg.wait_for_timeout(8000)
    for x in (await pg.evaluate('__IH'))[:5]: print('IH',x[:500])
    print('canvas kept',await pg.evaluate("document.getElementById('cv')===window.__cv"))
    await pg.evaluate("document.querySelector('[data-act=\"tf:5m\"]').click()");await pg.wait_for_timeout(1500)
    print('tf switch ok',await pg.evaluate("[__S().chart.tf, (document.querySelector('[data-act=\"tf:5m\"]')||{}).className]"))
    el=await pg.query_selector('.cpbar >> text=Long'); await pg.evaluate('(e)=>e.click()', el); await pg.wait_for_timeout(1500)
    print('trade box', await pg.evaluate("document.body.innerText.toLowerCase().indexOf('open paper')>=0||(window.__ptrade&&window.__ptrade.A().pos.length>0)||/opened|No live price|Open a coin/.test(document.body.innerText)"),'ERR',errs)
    await b.close()
asyncio.run(m())
