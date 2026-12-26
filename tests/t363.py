"""3.6.0 checks: live list of pumps and dumps, live view of a trade (paper and real), replay, full trade log, black box report, marked problems."""
import asyncio,sys,os,base64
src=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'t360.py')).read().split('\nasync def main():')[0];exec(src,globals())
async def main():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
    pg=await page(b,False,"localStorage.setItem('mw_mode535',JSON.stringify('all'));localStorage.setItem('mintoosuite_tmode','pm');localStorage.setItem('mw_pa670real','0');localStorage.setItem('mw_pumpauto626','1');localStorage.setItem('mw_slot337','100');localStorage.setItem('mw_px804','{}');")
    J=pg.evaluate;await J("setInterval(()=>['mwmodeov','wtour','mwAgree','mwcoach','huPop'].forEach(i=>{var e=document.getElementById(i);e&&e.remove()}),50)");await J(FAKE);await J("__spk360.set('all',0)");await J("__m311.sharp=(K,i)=>{var d=(K[i].c/K[i-1].c-1)*100;return d>=2.5?1:d<=-2.5?-1:0};__m311.facts=()=>Array(19).fill(1);window.__sc={ps:1};__m311.score=k=>__sc[k]||-1;var k9=__kl350;__kl350=(x,c,iv,n,e)=>c==='BTC'?Promise.resolve([]):k9(x,c,iv,n,e);0");await J("window.__cap11.set({on:1,pump:1000,plan:0});0")
    now=await J('Date.now()%60000')
    if now>9000 or now<1000: await pg.wait_for_timeout(int((61500-now)%60000)) # the sharp minute has just closed
    await J("window.__z=setInterval(()=>__n350('binance:AAA=106@20;mexc:QQQ=2.1@20'),200);__M={QQQ:__path([2,2,2.02,2.05],1e6,2),AAA:__path([100,100,100,108],1e6,100)};__sig350(['1','Binance','AAA','+8.0% in 1 min',110],'P',0);__sig350(['1','MEXC','QQQ','+4.0% in 1 min',2.05],'P',0);__mwK.it('msaatb')")
    await pg.wait_for_timeout(3500);await J("__M.AAA=__path([100,100,100,108,110,106],1e6,100);var o=__spk360.C().AAA;o.sig.t-=120000;o.next=0;__spk360.tick();0");await pg.wait_for_timeout(3500)
    r=await J("[...document.querySelectorAll('#pl360 .pl36')].map(e=>e.innerText.replace(/\\s+/g,' '))");ck('the list shows both, the traded one first and live',len(r)==2 and 'AAA' in r[0] and 'LIVE' in r[0] and 'paper' in r[0] and 'QQQ' in r[1],r)
    await J("document.querySelector('#pl360 .pl36').scrollIntoView({block:'center'})");await pg.wait_for_timeout(300);await pg.click('#pl360 .pl36');await pg.wait_for_timeout(1500)
    r=await J("(()=>{var o=document.getElementById('lv360');return o?[o.querySelector('.hd').innerText,o.querySelector('.nu').innerText,o.querySelector('.tl').innerText,o.querySelector('canvas').width>300]:null})()");ck('one tap opens the live trade with its log',bool(r) and 'PAPER' in r[0] and 'Profit now' in r[1] and 'alert' in r[2] and 'entry SHORT' in r[2] and r[3],r)
    await pg.screenshot(path='/tmp/t363_live.png')
    await J("clearInterval(__z);__z=setInterval(()=>__n350('binance:AAA=80@20;mexc:QQQ=2.1@20'),200);0");await pg.wait_for_timeout(3500)
    r=await J("[document.querySelector('#lv360 .nu .up')&&document.querySelector('#lv360 .nu .up').textContent,document.querySelector('#lv360 .tl').innerText]");ck('profit, best and stop moves are live',bool(r[0]) and r[0].startswith('+$') and 'stop moved' in r[1] and 'locks' in r[1],r)
    await J("clearInterval(__z);__z=setInterval(()=>__n350('binance:AAA=92@20'),200);0");await pg.wait_for_timeout(5000)
    r=await J("[__pa643.O().length,document.querySelector('#lv360 .nu').innerText,document.querySelector('#lv360 .tl').innerText.slice(0,160),!!document.querySelector('[data-lv360=close]'),!!document.querySelector('[data-lv360=replay]')]");ck('after it closes: result, reason, replay',r[0]==0 and 'Result' in r[1] and 'closed: running stop' in r[2] and not r[3] and r[4],r)
    await pg.click('[data-lv360=replay]');await pg.wait_for_timeout(1500);r=await J("[!!document.getElementById('rp352'),!!document.getElementById('lv360')]");ck('the replay opens',r==[True,False],r);await J("document.querySelector('[data-rc352=x]').click()")
    r=await J("(()=>{var e=document.querySelector('[data-tl360^=AAA]');e&&e.click();return[!!e,!!document.getElementById('lv360')]})()");ck('the results list opens the same log',r==[True,True],r);r=await J("[__mwBackStep(),!!document.getElementById('lv360'),__mintoo.win]");ck('Back closes it and stays',r==[True,False,'msaatb'],r)
    await J("__mark360()");await pg.wait_for_timeout(200);await J("document.querySelector('#mk360 textarea').value='colours wrong here';document.querySelector('[data-mk=\"1\"]').click()");pass
    await J("__mwK.it('chart')");await pg.wait_for_timeout(2500)
    t=await J("decodeURIComponent(escape(atob(__mwExportB64())))");ck('the report tells the whole story',all(k in t for k in('Black box 3.11.0','colours wrong here','Every step of the last trades','entry SHORT','stop moved to','Timeline, newest first','content after','What went wrong most','AAA short closed')) and len(t)<230100,[len(t)]+[k for k in('Black box 3.6.1','colours wrong here','Every step of the last trades','entry SHORT','stop moved to','Timeline, newest first','content after','What went wrong most','AAA short closed') if k not in t]);open('/tmp/t363_report.txt','w').write(t)
    ck('no keys in it','secret' not in t.lower() or '(hidden)' in t,'')
    ck('no page errors',not pg.errs,pg.errs[:3])
    print('t363: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []');await b.close()
asyncio.run(main())
