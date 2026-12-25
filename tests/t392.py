"""3.9.1 checks: everything stays in its place: Markets list order, open chart boxes, bottom buttons, header with the moon, coin pictures once, one switch per floating button, no white flash."""
import asyncio,sys,os
src=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'t380.py')).read().split('\nasync def main():')[0];exec(src,globals())
FEED='''(()=>{var C=['BTC','ETH','SOL','BNB','XRP','DOGE','ADA','LINK','LTC','CORE','CATI','XAU'],B=[49380,1574,85,410,.9,.09,.35,11,70,.0081,.064,3646];for(var i=0;i<300;i++){C.push('T'+i);B.push(1+i*.01)}setInterval(()=>{var L=[];C.forEach((c,i)=>{var p=B[i]*(1+Math.random()*.004);['binance','mexc','bybit','bitget'].forEach(x=>Math.random()<.5&&L.push(x+':'+c+'='+p.toPrecision(7)+'@20'));__mintoo.tick[c+'USDT']={p:p,chg:(i%9)-3+Math.random()/9,q:1e8-i*1e5,h:p*1.1,l:p*.9,o:p}});__n350(L.join(';'))},500)})()'''
async def main():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
    pg=await page(b,False,"localStorage.setItem('mintoosuite_tmode','pm');localStorage.setItem('mw_coach625','0');")
    J=pg.evaluate;W=pg.wait_for_timeout;await pg.set_viewport_size({'width':411,'height':866});await J("setInterval(()=>['wtour','mwAgree','mwcoach','huPop','rcbanner','mwmodeov','mwMode'].forEach(i=>{var e=document.getElementById(i);e&&e.remove()}),50)");await J(GEN);await J(FEED);await W(3000)
    # a hidden note of an old version cannot keep the avatar away; Settings decides
    r=await J("(()=>{var v=()=>{var e=document.getElementById('co625');return !!(e&&e.offsetWidth&&getComputedStyle(e).visibility!=='hidden')},a=v();__set350('bot',0);var b=v();__set350('bot',1);return[a,b,v()]})()");await W(300);ck('avatar: one switch decides',r[1] is False and r[2] is True,r)
    r=await J("(()=>{var s=getComputedStyle(document.querySelector('#co625 .f632'));return[/webp/.test(s.backgroundImage),s.boxShadow,s.borderTopLeftRadius]})()");ck('avatar: real android without a circle',r==[True,'none','0px'],r)
    for i in range(6): await J("__mwK.Pe(true)");await W(250)
    r=await J("Math.max(0,...[...document.querySelectorAll('#view [data-cg],#view .cc,#mwcc .mp,#mwmk .c')].map(e=>e.querySelectorAll('img.mwcoin,svg.mwcoin').length))");ck('Home: one picture for each coin',r<=1,r)
    # Markets: other code fills the list itself, then the window is drawn
    await J("__mwK.it('market')");await W(1500)
    r=await J("""(()=>{var V=document.getElementById('view'),L=document.getElementById('m7list'),t=()=>[...document.getElementById('m7list').children].map(e=>/^Show more/.test(e.innerText)?'more':/^\\d+ markets/.test(e.innerText)?'count':'list').join(),R=L.innerHTML,D=document.createElement('div'),a=t();D.innerHTML=V.__rs352;var m=D.querySelector('#m7list');m.innerHTML='<div class="sk skb"></div><div class="sk skb"></div>';window.__paint352(V,D.innerHTML);document.getElementById('m7list').innerHTML=R;m.innerHTML=R.replace('USDT','USDT ');window.__paint352(V,D.innerHTML);return[a,t()]})()""")
    ck('Markets: list first, then Show more, then the number',r==['list,more,count']*2,r)
    r=await J("(()=>{var e=document.querySelector('#m7list .r16card');return e?[getComputedStyle(e).marginTop,/\\$/.test(e.querySelector('.r16rt').innerText)]:null})()");ck('Markets: rows without gaps, one price',r==['0px',False],r)
    # bottom buttons
    t=pg.locator('nav.tabbar .tab').nth(2);bx=await t.bounding_box();await pg.mouse.move(bx['x']+bx['width']/2,bx['y']+bx['height']/2);await pg.mouse.down()
    r=await J("(()=>{var s=getComputedStyle(document.querySelectorAll('nav.tabbar .tab')[2]);return[s.transform,s.filter,s.transitionDuration]})()");await pg.mouse.up();ck('bottom buttons: no shade and no shrinking',r[0]=='none' and r[1]=='none' and set(r[2].split(', '))=={'0s'},r)
    await J("__mwK.it('ideas')");await W(3500);r=await J("[document.querySelectorAll('.l390').length,[...document.querySelectorAll('.l390>*')].filter(e=>e.offsetWidth&&/mwmk|lkb|m7tag/.test(e.className)).length]");ck('trend rows stay clean',r[0]>=3 and r[1]==0,r)
    # chart: header and boxes
    await J("__openChart625('SOL','bn')");await W(3500)
    r=await J("(()=>{var g=i=>document.getElementById(i).getBoundingClientRect(),a=document.querySelector('#hc361 .pr').getBoundingClientRect(),s=g('mwsbtn'),m=g('r22th'),n=g('btnMenu');return[a.right<=s.left,s.right<=m.left,m.right<=n.left,m.width>30,n.right<=411,document.getElementById('lblMenu').offsetWidth]})()");ck('chart header: price, search, moon, three dots side by side',r==[True]*5+[0],r)
    C="(()=>{var c=document.getElementById('cv').getBoundingClientRect();return[Math.round(c.top),Math.round(c.bottom),document.getElementById('pm361').getBoundingClientRect().top]})()";c0=await J(C);await J("document.getElementById('pb361').click()");await W(600);c1=await J(C);ck('the whole chart stands above the open tools box',c1[0]==c0[0] and c1[1]<=c1[2] and c1[1]-c1[0]>200,[c0,c1]);q="(()=>{var r=document.getElementById('pm361').getBoundingClientRect();return[Math.round(r.top),Math.round(r.bottom)].join()})()";base=await J(q);mv=[]
    for k in('see:bs','see:hist','see:btn','sub:RSI','cs:hollow'):
      for i in range(2):
        await J("(k)=>{var e=document.querySelector('#pm361 span[data-c361=\"'+k+'\"]');e&&e.click()}",k);await W(650);v=await J(q);v!=base and mv.append((k,v))
    ck('an open chart box never moves',not mv and base!='0,0',[base,mv]);await J("document.documentElement.classList.remove('pm361')");await W(500);c2=await J(C);ck('and takes its place back afterwards',c2[:2]==c0[:2],[c0,c2])
    # sheets
    await J("__mwK.it('overview')");await W(800);r=await J("(async()=>{var n=0,s=1,f=()=>{if(getComputedStyle(document.getElementById('view')).visibility==='hidden')n++;s&&requestAnimationFrame(f)};f();document.getElementById('btnMenu').click();await new Promise(r=>setTimeout(r,900));s=0;var h=n;var x=document.querySelector('.sheet.open');return[h,!!x]})()");ck('Info opens without a white flash',r[0]==0,r)
    ck('no errors',not pg.errs,pg.errs[:3]);await b.close();print('t392: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []')
asyncio.run(main())
