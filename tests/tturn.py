# 3.11: after turning the phone and back the chart stands in its place, also when the page reused an old box; the tag of the open candle stays left of the prices; the new guide texts are there
import asyncio,sys,os
src=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'t3100.py')).read().split('\nasync def main():')[0];exec(src,globals())
M="(()=>{var c=document.getElementById('cv'),r=c?c.getBoundingClientRect():{top:-1,bottom:-1},t=document.querySelector('#view .cpbar'),q=t?t.getBoundingClientRect():{top:0,height:0};return[scrollY|0,Math.round(r.top),Math.round(r.bottom),innerHeight,document.documentElement.className.match(/r38land|land/)?'L':'P',document.documentElement.scrollHeight]})()"
async def main():
  bad=[];ck=lambda n,v,x='':(None if v else bad.append(n+' '+str(x)[:200]))
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
    for case in('fresh','stale'):
      pg=await page(b,case=='native',"localStorage.setItem('mintoosuite_tmode','pm');");J=pg.evaluate;W=pg.wait_for_timeout;await pg.set_viewport_size({'width':411,'height':866});await J(HIDE);await J(FEED)
      await J("""window.__K0=window.__kl350;window.__kl350=(x,c,iv,n,end)=>{var S={'1m':6e4,'5m':3e5,'15m':9e5,'1h':36e5,'4h':144e5,'1d':864e5}[iv]||9e5,o=[],e=end||Date.now();for(var i=Math.min(n,300);i>=0;i--){var t=Math.floor(e/S)*S-i*S,q=100+Math.sin(i/9)*3;o.push({t:t,o:q,h:q+1,l:q-1,c:q+.5,v:1e5,s:String(q+.5)})}return Promise.resolve(o)};0""");await W(800)
      await J("__openChart625('SOL','binance')");await W(3500)
      if case=='scrolled':await J("scrollBy(0,-60)");await W(1200)
      if case=='stale':await J("(()=>{var g=[...document.querySelectorAll('#view .group')].filter(x=>!x.querySelector('#cv'))[0];g.classList.add('mwhascv')})()");await W(1500);ck('meter in the chart box',await J("document.getElementById('m361').parentNode===document.getElementById('cv').closest('.group')"))
      if case=='top':await J("scrollTo(0,0)");await W(1200)
      o=[await J(M)]
      for w,h in((866,411),(411,866),(866,411),(411,866)):
        await pg.set_viewport_size({'width':w,'height':h});await W(500);a=await J(M);await W(3500);o+=[a,await J(M)]
      P=[q for q in o if q[3]>600];L=[q for q in o[1:] if q[3]<600]
      ck(case+' upright again',all(abs(q[1]-P[0][1])<=2 and abs(q[2]-P[0][2])<=2 for q in P),P);ck(case+' sideways',len(L)==4 and all(abs(q[1]-L[0][1])<=2 and q[2]<=q[3]+2 for q in L),L)
      if case=='fresh':
        x=await J("""(()=>{var r=document.createElement('canvas').getContext('2d'),n=0,K=[],o=window.CanvasRenderingContext2D.prototype.fillText,H=[];CanvasRenderingContext2D.prototype.fillText=function(t,x,y){/now\\?$/.test(t)&&H.push([t,x,this.measureText(t).width]);return o.apply(this,arguments)};var c=__mintoo.chart,k0=c.k,k=[],p=100,z=7;localStorage.setItem('mw_x_none','1');for(var i=0;i<300;i++){z=(z*16807)%2147483647;var r1=z/2147483647;z=(z*16807)%2147483647;var r2=z/2147483647,o1=p;p*=1+(r1-.5)*.03+(i%60<30?.004:-.004);k.push({t:k0[0].t+i*9e5,o:o1,c:p,h:Math.max(o1,p)*(1+r2*.006),l:Math.min(o1,p)*(1-r2*.006),v:1e5*(1+3*r2)})}var AW=0,cx=window.__cxOver;window.__cxOver=function(r,T){AW=T.aw;return cx.apply(this,arguments)};var g=__babaSig(k),t=0;for(var i=k.length-1;i>80&&t<4;i--)if(g.buy[i]||g.sell[i]){t++;for(var m of[i+1]){c.k=k.slice(0,m);window.drawChart()}}c.k=k0;window.drawChart();CanvasRenderingContext2D.prototype.fillText=o;var cv=document.getElementById('cv').getBoundingClientRect();window.__cxOver=cx;return{H:H,w:AW,n:g.buy.filter(Boolean).length,l:k.length}})()""")
        ck('tag drawn',len(x['H'])>0,x);ck('tag left of the prices',all(h[1]+h[2]/2<=x['w']-4 for h in x['H']),x)
        d=await J("window.__mwK.Me.map(function(e){return e[1]+' '+e[2]}).join('\\n')")
        for t in('How MSAATB trades a pump','Bold or Careful','Money for By hand','Is UT Bot enough?','First second and best second'):ck('help: '+t,t in d)
        ck('no old rule in the help','4 hours before' not in d and 'still up 10 %' not in d,d[max(0,d.find('4 hours before')-80):][:160])
      ck('no errors',not [e for e in pg.errs if 'localStorage' not in e],pg.errs[:3]);await pg.context.close()
    await b.close();print('tturn: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []')
asyncio.run(main())
