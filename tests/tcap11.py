import asyncio,sys,json,os
from playwright.async_api import async_playwright
INIT0=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'menu636.py')).read().split('INIT="')[1].split('"\n')[0]
async def m():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost']);pg=await b.new_page(viewport={'width':400,'height':860})
    errs=[];pg.on('pageerror',lambda e:errs.append(str(e)[:150]))
    await pg.route('http*://**',lambda r: r.abort())
    await pg.add_init_script(INIT0+";localStorage.setItem('mw_wtour','done');var _d=new Date();localStorage.setItem('mw_myev',JSON.stringify([{n:'Shop meeting',d:_d.getFullYear()+'-'+('0'+(_d.getMonth()+1)).slice(-2)+'-'+('0'+_d.getDate()).slice(-2)}]));localStorage.setItem('mw_rem',JSON.stringify([{n:'Electricity',amt:5400,due:Date.now()-864e5},{n:'Gas',amt:1200,due:Date.now()+2*864e5}]));")
    await pg.goto('file://'+sys.argv[1]);await pg.wait_for_timeout(7000)
    R={}
    R['cap']=await pg.evaluate("""(function(){var C=window.__cap11;if(!C)return 'MISSING';var c=C.cfg();var o=[c.pump,c.plan,c.mine,c.risk,c.lev,c.lmin,c.lmax,c.day].join(',');
      var a={mode:'PUMP',entry:100,sl:99};var b={mode:'TREND',entry:100,sl:97};var d={mode:'TREND',entry:100,sl:99.5};var e={mode:'PUMP',entry:100,sl:80};
      return o+' | lev '+[C.lev(a)+':'+a.levWhy,C.lev(b)+':'+b.levWhy,C.lev(d)+':'+d.levWhy,C.lev(e)+':'+e.levWhy].join(' / ')+' | why '+JSON.stringify(C.why(a))+' | val '+C.val('pump')+','+C.val('plan');})()""")
    R['liqsafe']=await pg.evaluate("""(function(){var C=window.__cap11,bad=0;for(var sp=0.2;sp<12;sp+=0.1){var p={mode:'TREND',entry:100,sl:100-sp};var l=C.lev(p);if(sp*l>30.0001)bad++;}return bad;})()""")
    R['ovr']=await pg.evaluate("(function(){var C=window.__cap11;var a=window.__modeWhy11('GRID');C.set({ovr:{GRID:1}});var b=window.__modeWhy11('GRID');C.set({ovr:null});return JSON.stringify([!!a,b])})()")
    R['wall']=await pg.evaluate("(function(){var C=window.__cap11;C.set({mine:100});var w=[C.wall(250,{}),C.wall(80,{}),C.risk()];C.set({mine:0});return JSON.stringify(w);})()")
    R['mode']=await pg.evaluate("window.__modeWhy11?window.__modeWhy11('TREND')+' | '+window.__modeWhy11('PUMP'):'MISSING'")
    R['ov']=await pg.evaluate("JSON.stringify(window.__msaOverview11?window.__msaOverview11():'MISSING')")
    R['ask']=await pg.evaluate("(function(){var a=window.__babaAsk&&window.__babaAsk('what is due');return a&&a.title})()")
    await pg.evaluate("var a=document.createElement('span');a.setAttribute('data-act','win:rx630');document.body.appendChild(a);a.click();a.remove();")
    await pg.wait_for_timeout(1500)
    R['page']=await pg.evaluate("(function(){var t=document.body.textContent;return ['My capital','Pump & dump pot','Mine (Money wall)','Risk per trade','Default leverage','Daily loss limit'].map(function(s){return s+':'+(t.indexOf(s)>=0)}).join(' ')})()")
    await pg.evaluate("document.getElementById('cap11_pump').value='250';document.querySelector('[data-cap11=save]').click()")
    await pg.wait_for_timeout(600)
    R['saved']=await pg.evaluate("window.__cap11.cfg().pump")
    await pg.evaluate("window.__full352=Date.now();var a=document.createElement('span');a.setAttribute('data-act','win:autobot');document.body.appendChild(a);a.click();a.remove();")
    await pg.wait_for_timeout(1500)
    R['ab']=await pg.evaluate("(function(){var t=document.body.textContent;return ['MSAATB money','Planned','MSAATB paused','Trades today'].map(function(s){return s+':'+(t.indexOf(s)>=0)}).join(' ')})()")
    await pg.evaluate("var a=document.createElement('span');a.setAttribute('data-act','chart:BTCUSDT');document.body.appendChild(a);a.click();a.remove()")
    await pg.wait_for_timeout(2500)
    await pg.evaluate("localStorage.setItem('mw_cpro654','0');document.documentElement.classList.remove('cpro654');document.getElementById('cp654')&&document.getElementById('cp654').dispatchEvent(new MouseEvent('click',{bubbles:true}))")
    await pg.wait_for_timeout(800)
    R['pro']=await pg.evaluate("(function(){var c=document.getElementById('cv');return [document.documentElement.classList.contains('cpro654'),c&&getComputedStyle(c).backgroundColor,c&&getComputedStyle(c).filter,document.getElementById('cp654')&&document.getElementById('cp654').textContent]})()")
    ok=(R['cap'].startswith('200,100,0,2,5,2,10,6') and R['liqsafe']==0 and R['wall']=='[150,0,2]' and R['ask']=='MSAATB overview' and 'false' not in R['page'] and R['saved']==250 and 'false' not in R['ab'] and 'of 30 paper trades' in R['mode'] and R['ovr']=='[true,""]')
    if not ok: print(json.dumps(R))
    print('cap11:', 'ok' if ok else 'BAD', 'ERR', errs[:5])
    await b.close()
asyncio.run(m())
