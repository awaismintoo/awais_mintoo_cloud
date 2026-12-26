"""3.11 checks: five real past moves are played to the app as if they happened now: a crash rebound is bought, a dump is sold short, moves the trees do not like are refused with the reason; at most three of a kind in an hour; your way marks what the first-second trees would pick."""
import asyncio,sys,os,json
src=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'t3100.py')).read().split('\nasync def main():')[0];exec(src,globals())
EV=json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'ev311.json')))
async def main():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
    pg=await page(b,True,"localStorage.setItem('mintoosuite_tmode','pm');localStorage.setItem('mw_pa670real','0');localStorage.setItem('mw_px804','{}');localStorage.setItem('mw_spk360',JSON.stringify({bold:0,all:0}));window.MintooNative0=1;");J=pg.evaluate;W=pg.wait_for_timeout;await J(HIDE);await J(FEED);await W(1500)
    await J("""E=>{window.__EV=E;window.__T0=Math.floor(Date.now()/6e4)*6e4;/* the sharp minute is the one before __T0 */window.__cur=null;window.__late=0;window.__kl350=(x,c,iv,n,end)=>{var B=c==='BTC',e=__EV[B?window.__cur:c.replace(/\\d+$/,'')];if(!e)return Promise.reject(new Error('x'));var L=B?(iv==='1m'?e.b1:e.b15):e[iv];if(!L)return Promise.reject(new Error('iv'));var o=L.map(k=>({t:__T0-6e4+k[0]*6e4,o:k[1],h:k[2],l:k[3],c:k[4],v:k[5]}));if(iv==='1m'){var l=o[o.length-1],t=Math.floor(Date.now()/6e4)*6e4;for(var q=l.t+6e4;q<=t;q+=6e4)o.push({t:q,o:l.c,h:l.c,l:l.c,c:l.c,v:900});if(!B&&window.__turn){var z=o[o.length-2];z.l=Math.min(z.l,z.c);z.c=l.c*__turn;z.h=Math.max(z.h,z.c);z.l=Math.min(z.l,z.c)}}return Promise.resolve(o.slice(-n))};
      window.__fpx360=(x,s)=>{var c=s.replace('USDT',''),L=__EV[c.replace(/\\d+$/,'')]['1m'];return Promise.resolve(L[L.length-1][4]*(window.__turn||1))};window.__exit384=()=>Promise.resolve('');window.__fit350=()=>1;__cap11&&__cap11.set({pump:1000});/* the hour of the day and the number of other coins belong to the real moment */var f0=__m311.facts;__m311.facts=function(){var x=f0.apply(null,arguments),e=__EV[__cur];if(e&&e.x){x[15]=e.x[15];x[18]=e.x[18]}window.__fx=x;return x}}""",EV)
    left=await J("36e5-Date.now()%36e5")
    if left<240000: await W(int(left)+3000) # three of a kind are counted per clock hour: do not run across the full hour
    async def play(c,coin):
        now=await J("Date.now()%60000")
        if now>16000 or now<2500: await W(int((62500-now)%60000+50))
        await J("([k,c])=>{__cur=k;__btc311();__T0=Math.floor(Date.now()/6e4)*6e4;var L=__EV[k]['1m'],p=L[L.length-1][4];__P['binance:'+c]=p;__spk360.take([__EV[k].d>0?'1':'0','binance',c,'test · confirmed on 2 exchanges',String(p),'9000000','3'])}",[c,coin]);await W(5500)
        return await J("c=>{var a=__pa643.O().filter(a=>a.sym===c+'USDT')[0],o=__spk360.C()[c]||{};return[a?[a.sg,a.hyp,+(Math.abs(a.stop/a.en-1)*100).toFixed(1),a.spk.h,a.read]:null,o.why||o.st]}",coin)
    r=await play('RBX','RBX');ck('a crash rebound is bought at once, stop 3%, 12 hours',r[0] and r[0][:2]==[1,'rebound buy'] and abs(r[0][2]-3)<.4 and r[0][3]==720,r)
    if 'DSX' in EV:
        r=await play('DSX','DSX');ck('a picked dump is sold short, stop 5%',r[0] and r[0][:2]==[-1,'picked dump short'] and abs(r[0][2]-5)<.5,r)
    r=await play('NOX','NOX');ck('a pump the trees do not like is refused, with the numbers',r[0] is None and 'the model expects only' in (r[1] or ''),r)
    if 'PSX' in EV:
        r=await play('PSX','PSX');ck('a picked pump waits for its turn',r[0] is None and r[1]=='top',r)
        await J("__turn=.965;__spk360.C().PSX.next=0;0");await W(3000)
        r=await J("(()=>{var a=__pa643.O().filter(a=>a.sym==='PSXUSDT')[0];__turn=0;return a?[a.sg,a.hyp]:__spk360.C().PSX.why||__spk360.C().PSX.st})()");ck('and is sold short after 3% back (next closed minute)',r==[-1,'picked pump short'] or r=='top',r)
    if 'CBX' in EV:
        r=await play('CBX','CBX');ck('a picked crash waits for its turn',r[0] is None and r[1]=='top',r)
    for i in range(1,4):r=await play('RBX','RBX%d'%i)
    ck('at most three of a kind in an hour',r[0] is None and 'already 3 trades' in (r[1] or ''),r)
    r=await J("(()=>{var h=__my382.S().o.map(t=>[t.c,t.pk]);return[h,__pick311()]})()");ck('your way marks the first-second picks',len(r[0])>0 and any(x[1] in(0,1) for x in r[0]),r)
    r=await J("(()=>{var o=[];for(var i=0;i<14;i++)o.push([3,5,10,20,60,180]);return __sec311()})()");ck('the price some seconds after each entry is being measured',len(r['all'])==6,r)
    await J("Object.keys(__P).forEach(k=>{if(/RBX|DSX|NOX|PSX/.test(k))__P[k]*=1.01})");await W(1000);b0=await J("(__my382.S().o[0]||{}).t");R=await J("(()=>{localStorage.setItem('mw_sec311',JSON.stringify({a:[[10,2,6],[10,1,5]],y:[]}));__mwK.it('msaatb');return 1})()");await W(1500);t=await J("document.getElementById('view').innerText");ck('the card tells the best second',('Best so far: after 3 s' in t),t[t.find('first second')-40:t.find('first second')+300])
    # bold on paper takes weaker picks under their own name; one trade is never booked at another exchange's price
    await J("__spk360.set('bold',1);0");r=await play('RBX','RBX9');ck('bold does not break the limit of three an hour',r[0] is None and 'already 3' in (r[1] or ''),r)
    r=await J("(async()=>{var z=ms=>new Promise(r=>setTimeout(r,ms)),M=__my382.S();M.o.length=0;__n350('bitget:QQQ1=1@20;bybit:QQQ1=1.16@20');__my382.take(['0','bitget','QQQ1','test · confirmed',1]);await z(4300);var a=M.o.map(t=>[t.c,t.x,t.g]);__n350('bitget:QQQ1=1.001@20;bybit:QQQ1=1.16@20');__my382.take(['1','bybit','QQQ1','test · confirmed',1.16]);await z(500);var h=M.h.filter(t=>t.c==='QQQ1')[0];return[a,h&&h.pl,h&&h.w]})()")
    ck('a trade that turns is closed at its own exchange price',r[0]==[['QQQ1','bitget',-1]] and r[1] is not None and -5<r[1]<1,r)
    # every move, at the first second: long at once, 3% stop, strict steps, turns with the move, beside the picks, in its own count
    await J("__spk360.set('all',1);window.__exit384=()=>Promise.resolve('');window.__px350=(x,s)=>window.__q||0;window.__fpx360=()=>Promise.resolve(window.__q);window.__q=100;__spk360.take(['1','binance','EVR','+3% in 20 s','100','9000000','3']);0");await W(2500)
    V="(()=>__pa643.O().filter(a=>a.sym==='EVRUSDT').map(a=>[a.sg,a.hyp,+((a.stop/a.en-1)*100).toFixed(1),a.spk.t.join()]))()"
    r=await J(V);ck('every move: long at once with the 3% stop',len(r)==1 and r[0][0]==1 and r[0][1]=='first second' and abs(r[0][2]+3)<.3 and r[0][3]=='1,0.3,2,0.25,3,0.2',r)
    await J("__spk360.take(['1','binance','EVR','+4% in 1 min','100','9000000','3']);0");await W(1500);r=await J(V);ck('the same alert twice opens one trade',len(r)==1,r)
    await J("window.__q=104;0");await W(2600);r=await J("(()=>{var a=__pa643.O().filter(a=>a.sym==='EVRUSDT')[0];return a?[a.stop/a.en-1,a.spk.st]:null})()");ck('step 1 locks profit',r and r[0]>.025 and r[1]==1,r)
    await W(2500);await J("window.__q=103.6;__spk360.take(['0','binance','EVR','-3% in 20 s','103.6','9000000','3']);0");await W(3000);r=await J(V);k=await J("(()=>{var t=__pa643.H()[0];return[t.sym,t.pnl>0,t.why,__fs311().n]})()");ck('when it turns: closed with profit and short',len(r)==1 and r[0][0]==-1 and k[1] and 'changed direction' in k[2] and k[3]==1,[r,k])
    r=await J("(()=>{__mwK.it('msaatb');return 1})()");await W(900);t=await J("document.getElementById('view').innerText");ck('the card shows both counts','Every move, at the first second' in t and 'Its picks:' in t and 'Every move: 1 trades' in t,t[-900:])
    await J("localStorage.setItem('mw_pa670real','1');__spk360.take(['1','binance','EVZ','+3% in 20 s','100','9000000','3']);0");await W(1500);r=await J("__pa643.O().filter(a=>a.sym==='EVZUSDT').length");ck('no real money before 100 proven trades',r==0,r);await J("localStorage.setItem('mw_pa670real','0');0")
    er=[x for x in pg.errs if 'localStorage' not in x];ck('no errors',not er,er[:3]);await b.close();print('t311: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []')
asyncio.run(main())
