import asyncio,sys,json,os
from playwright.async_api import async_playwright
INIT0=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'menu636.py')).read().split('INIT="')[1].split('"\n')[0]
async def m():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost']);pg=await b.new_page(viewport={'width':400,'height':860})
    errs=[];pg.on('pageerror',lambda e:errs.append(str(e)[:150]))
    async def h(route):
      return await route.abort()
    await pg.route('http*://**',h)
    await pg.add_init_script(INIT0+";localStorage.setItem('mw_wtour','done');")
    await pg.goto('file://'+sys.argv[1]);await pg.wait_for_timeout(7000)
    R={}
    R['quiet']=await pg.evaluate("""(function(){var q=window.__mwQuiet704;if(!q)return 'MISSING';localStorage.removeItem('mw_alert545');
      var a=[q('MSAATB idea: GOOGL/USDT LONG','x'),q('🚀 PUMPING BTC','x'),q('MSAATB opened LONG','x')];
      var c=JSON.parse(localStorage.getItem('mw_alert545')||'{}');c.idea='quiet';c.pop=0;localStorage.setItem('mw_alert545',JSON.stringify(c));
      a.push(q('MSAATB idea: X','y'),q('MSAATB closed','y'),q('DUMPING ETH','y'));c.idea='off';localStorage.setItem('mw_alert545',JSON.stringify(c));a.push(q('MSAATB pick: Z','y'));return JSON.stringify(a);})()""")
    R['e2e0']=await pg.evaluate("""(function(){if(typeof sendPush!=='function')return 'no sendPush (minified)';var L=[];window.MintooNative={notify:function(t,a,b){L.push('N:'+a)},notifyQuiet:function(t,a,b){L.push('Q:'+a)}};
      var c=JSON.parse(localStorage.getItem('mw_alert545')||'{}');c.idea='app';c.pop=1;localStorage.setItem('mw_alert545',JSON.stringify(c));
      sendPush('MSAATB idea: GOOGL/USDT LONG','b');sendPush('MSAATB trade opened','b');c.pop=0;c.idea='quiet';localStorage.setItem('mw_alert545',JSON.stringify(c));sendPush('MSAATB trade opened','b');sendPush('MSAATB idea: AAA','b');delete window.MintooNative;return JSON.stringify(L);})()""")
    R['rx']=await pg.evaluate("""(function(){var w=window.__rxWhy704;if(!w)return 'MISSING';var o=[];localStorage.setItem('mw_rx630','{}');o.push(w({x:'mexc'}));localStorage.setItem('mw_rx630',JSON.stringify({binance:1,bitget:1}));o.push(w({x:'mexc'}),w({x:'bitget'}),w({}));return JSON.stringify(o);})()""")
    await pg.evaluate("localStorage.removeItem('mw_alert545');var a=document.createElement('span');a.setAttribute('data-act','win:allset');document.body.appendChild(a);a.click();a.remove();")
    await pg.wait_for_timeout(1500)
    await pg.evaluate("[].forEach.call(document.querySelectorAll('.acc689'),function(g){g.classList.add('open')})")
    await pg.wait_for_timeout(1500)
    R['set']=await pg.evaluate("(function(){var t=document.body.textContent;return document.documentElement.getAttribute('data-win')+' '+['Floating box over other apps','Pop-up notifications','MSAATB ideas','In the app only'].map(function(s){return s+':'+(t.indexOf(s)>=0)}).join(' ')})()")
    ok=R['quiet']=='[2,0,0,1,1,0,2]' and R['rx'].count('ticked')==2 and R['rx'].endswith('"",""]') and 'false' not in R['set']
    print('quiet',R['quiet'],'rx',R['rx'].count('ticked'),'set',('ok' if 'false' not in R['set'] else R['set']))
    print('pop704:', 'ok' if ok else 'BAD', 'ERR', errs[:5])
    await b.close()
asyncio.run(m())
