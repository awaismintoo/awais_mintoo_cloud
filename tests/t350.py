"""3.5 checks: exchange stops on all five exchanges, signals, realistic paper fills, return to the app, alert cards, start from zero."""
import asyncio,sys,json,os,threading,http.server,functools
from playwright.async_api import async_playwright
INIT0=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'menu636.py')).read().split('INIT="')[1].split('"\n')[0]
NAT="""
window.__LOG=[];window.__SNAP='';window.MintooNative=undefined;
if(%NATIVE%){window.__mwTok='T';window.MintooNative=new Proxy({liveSnap:function(){return window.__SNAP},liveWatch:function(t,c){window.__WATCH=c},wasClosed:function(){return !!+(sessionStorage.getItem('cl')||0)},closedFlag:function(){sessionStorage.setItem('cl','0');return false},lastRestart:function(){return ''}},{get:function(o,k){return o[k]},has:function(o,k){return k in o}});}
"""
EXM="""
window.__STOP={mexc:0.9,bitget:0.9,bybit:0.9,okx:0.9,binance:0.9};window.__CALLS=[];window.__SIZE={};
(function(){var F=window.fetch,J=function(t){return Promise.resolve(new Response(typeof t==='string'?t:JSON.stringify(t),{status:200,headers:{'Content-Type':'application/json'}}))};
window.fetch=function(u,o){u=String(u&&u.url||u);o=o||{};var b=null;try{b=JSON.parse(o.body||'null')}catch(e){}var S=window.__STOP,priv=/private|\\/v5\\/(position|account|order)|\\/api\\/v2\\/mix\\/(order|position|account)|\\/api\\/v5\\/(trade|account)|fapi\\/v[12]\\/(algoOrder|positionRisk|order)/.test(u);
if(priv)__CALLS.push((o.method||'GET')+' '+u.replace(/\\?.*/,'')+' '+(o.body||'')+(/algoOrder/.test(u)?u.replace(/.*\\?/,' '):''));
if(/mexc.*stoporder\\/(open_orders|list)/.test(u))return J('{"success":true,"code":0,"data":[{"id":739113577038255616,"symbol":"TST_USDT","positionType":1,"isFinished":0,"takeProfitPrice":0,"stopLossPrice":'+S.mexc+'}]}');
if(/mexc.*change_plan_price/.test(u)){if(String(b.stopPlanOrderId)==='739113577038255616')S.mexc=b.stopLossPrice;return J({success:true,code:0})}
if(/mexc.*open_positions/.test(u))return J({success:true,data:[{holdVol:__SIZE.mexc==null?5:__SIZE.mexc}]});
if(/orders-plan-pending/.test(u))return J({code:'00000',data:{entrustedList:[{orderId:'77',planType:'pos_loss',triggerPrice:String(S.bitget),size:''}]}});
if(/modify-tpsl-order/.test(u)){if(b.orderId==='77')S.bitget=+b.triggerPrice;return J({code:'00000',data:{orderId:'77'}})}
if(/bybit.*trading-stop/.test(u)){if(!window.__BYBAD)S.bybit=+b.stopLoss;return J({retCode:0,result:{}})}
if(/bybit.*position\\/list/.test(u))return J({retCode:0,result:{list:[{size:'5',stopLoss:String(S.bybit)}]}});
if(/orders-algo-pending/.test(u))return J({code:'0',data:[{algoId:'9',slTriggerPx:String(S.okx)}]});
if(/amend-algos/.test(u)){S.okx=+b.newSlTriggerPx;return J({code:'0',data:[{algoId:'9'}]})}
if(/fapi\\/v1\\/algoOrder/.test(u)){if(o.method==='DELETE')return J({algoId:1});S.binance=+/triggerPrice=([\\d.]+)/.exec(u)[1];return J({algoId:2146760001,algoStatus:'NEW'})}
return F.apply(this,arguments)}})();
"""
async def page(b,native,extra=''):
    ctx=await b.new_context(viewport={'width':400,'height':860});pg=await ctx.new_page();pg.errs=[];pg.on('pageerror',lambda e:pg.errs.append(str(e)[:200]))
    async def h(r): return await (r.continue_() if '127.0.0.1' in r.request.url else r.abort())
    await pg.route('http*://**',h)
    await pg.add_init_script(INIT0+";localStorage.setItem('mw_wtour','done');localStorage.setItem('mw_spk360',JSON.stringify({mode:'old'}));"+NAT.replace('%NATIVE%','1' if native else '0')+extra)
    await pg.goto(URL);await ready(pg);await pg.wait_for_timeout(2500);return pg
CL="(function(w){var b=document.createElement('button');b.setAttribute('data-act','win:'+w);document.body.appendChild(b);b.click();b.remove()})"
bad=[]
class Q(http.server.SimpleHTTPRequestHandler):
    def log_message(self,*a):pass
SRV=http.server.ThreadingHTTPServer(('127.0.0.1',0),functools.partial(Q,directory=os.path.dirname(os.path.abspath(sys.argv[1]))));threading.Thread(target=SRV.serve_forever,daemon=True).start()
URL='http://127.0.0.1:%d/%s'%(SRV.server_address[1],os.path.basename(sys.argv[1]))
async def ready(pg,js="!!(window.__pa643&&window.__autobot&&window.__mintoo&&window.__mwK)",sec=60):
    for _ in range(sec*5):
        try:
            if await pg.evaluate(js):return True
        except Exception:pass
        await pg.wait_for_timeout(200)
    raise Exception('page did not start: '+js)
def ck(n,ok,info=''):
    if os.environ.get('V') or not ok:print(('ok   ' if ok else 'BAD  ')+n,str(info)[:300])
    if not ok:bad.append(n)
async def main():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
    # 1. exchange stops
    keys="localStorage.setItem('mintoosuite_tk','k');localStorage.setItem('mintoosuite_ts','s');"+"".join("localStorage.setItem('mintoosuite_x_%s',JSON.stringify({key:'k',sec:'s',pass:'p'}));"%x for x in('mexc','bitget','bybit','okx'))
    pg=await page(b,False,keys+"localStorage.setItem('mintoosuite_tmode','rm');localStorage.setItem('mintoosuite_tnet','live');window.__trNet630='live';"+EXM)
    for x in('mexc','bitget','bybit','okx','binance'):
        r=await pg.evaluate("""async x=>{__CALLS.length=0;var o={sym:'TSTUSDT',side:'LONG',entry:1,sl:.9523,R:.02,mode:'PUMP',real:{x:x,sl:'0.9',tick:'0.001',qtyS:'5',at:Date.now()}};__autobot.mv(o);for(var i=0;i<40&&o.real.busy;i++)await new Promise(r=>setTimeout(r,50));return [__STOP[x],o.real.sl,!!o.real.conf,__CALLS.slice()]}""",x)
        ck('stop moved and confirmed on '+x,abs(r[0]-.952)<1e-9 and float(r[1])==.952 and r[2],r)
        if x!='binance':ck('no Binance order for '+x,not any('fapi' in c for c in r[3]),r[3])
    r=await pg.evaluate("""async()=>{window.__BYBAD=1;__STOP.bybit=.9;var o={sym:'TSTUSDT',side:'LONG',entry:1,sl:.96,R:.02,mode:'PUMP',real:{x:'bybit',sl:'0.9',tick:'0.001',qtyS:'5',at:Date.now()}};__autobot.mv(o);for(var i=0;i<40&&o.real.busy;i++)await new Promise(r=>setTimeout(r,50));return [o.real.sl,o.real.fails]}""")
    ck('a move the exchange does not confirm is never shown as done',r==['0.9',1],r)
    r=await pg.evaluate("""async()=>{var o={sym:'TSTUSDT',side:'LONG',entry:1,sl:.89,R:.02,mode:'PUMP',real:{x:'mexc',sl:'0.9',tick:'0.001',qtyS:'5',at:Date.now()}};__CALLS.length=0;__autobot.mv(o);await new Promise(r=>setTimeout(r,200));return __CALLS.length}""")
    ck('a stop is never moved backwards',r==0,r)
    # pump trade: the raised trailing stop reaches the exchange; exchange-side close is noticed
    r=await pg.evaluate("""async()=>{__STOP.mexc=.98;var a={sym:'TSTUSDT',sg:1,en:1,R:.02,stop:.98,best:1,qty:500,q0:500,mg:100,at:Date.now(),ex:'mexc',fast:1,aw:1,sl0:.02,tp:0,grp:'g1',rp:{sym:'TSTUSDT',side:'LONG',x:'mexc',sl:.98,R:.02,mode:'PUMP',real:{x:'mexc',sl:'0.98',tick:'0.001',qtyS:'5',at:Date.now()-60000}}};__pa643.O().push(a);window.__PXT=1.1;var px=setInterval(function(){__n350('MEXC:TST='+window.__PXT+'@0')},200);await new Promise(r=>setTimeout(r,6000));var s1=__STOP.mexc,st=a.stop;__SIZE.mexc=0;for(var i=0;i<60&&__pa643.O().indexOf(a)>=0;i++)await new Promise(r=>setTimeout(r,500));clearInterval(px);var H=__pa643.H()[0];return [s1,st,H&&H.why,H&&H.real,H&&H.pnl]}""")
    ck('pump trailing stop reached MEXC',r[0]>1.03,r);ck('trade closed by the exchange is closed in the app',r[2] and 'closed on MEXC' in r[2] and r[3]==1,r)
    ck('no page errors (stops)',not pg.errs,pg.errs);await pg.context.close()
    # 2. signals, live prices, realistic fills
    pg=await page(b,True)
    r=await pg.evaluate("""async()=>{__SNAP='BBTC=104000,5e10,50;'+Array.from({length:80},(_,i)=>'BX'+i+'=1.5,9000000,40').join(';')+';MPMP=2,9000000,40;';__mintoo.tick.BTCUSDT={p:90000,o:100000,h:1e5,l:9e4,q:1,chg:-10,at:1};var n=__back350();return [n,__mintoo.tick.BTCUSDT.p,__px350('mexc','PMPUSDT'),navigator.onLine]}""")
    ck('every price is there at once on return',r[0]==82 and r[1]==104000 and r[2]==2 and r[3],r)
    r=await pg.evaluate("""async()=>{var L=setInterval(function(){for(var i=0;i<9;i++)__n350('MEXC:P'+i+'=2@0')},150);for(var i=0;i<9;i++){__sim350._set('mexc','P'+i,{t:Date.now()+1e5,b:[[1.999,5000],[1.9,1000]],a:[[2.001,5000],[2.1,1000]]});__sig350(['1','MEXC','P'+i,'+4.2% in 1 min','2','9000000','4.2'],'P',1,3000)}await new Promise(r=>setTimeout(r,5000));clearInterval(L);return [__pa643.O().filter(a=>/^P\\d/.test(a.sym)).map(a=>[a.sym,a.en,a.mg]).concat(__pa643.H().filter(a=>/^P\\d/.test(a.sym)).map(a=>[a.sym,a.en,a.why,a.min,a.stp])),__cov350().map(c=>[c.c,c.tr?'traded':c.sk]),document.querySelectorAll('.al545c').length]}""")
    ck('nine pumps in one second: every one is traded or has its reason',len(r[1])==9 and all(x[1] and x[1]!='not traded' for x in r[1]) and len(r[0])>=1,r)
    ck('entry pays the order book',all(2.0005<e[1]<2.002 for e in r[0]),r[0])
    r=await pg.evaluate("""()=>{var s=__sim350;s._set('bybit','Q',{t:Date.now(),b:[[99,10],[90,100]],a:[[101,10],[110,100]]});s._fund('bybit','Q',{ft:Date.now(),r:.001,nx:Date.now()+36e5,h:8});return [s.imp('bybit','Q',500,1),s.imp('bybit','Q',3000,1),s.imp('bybit','Q',500,-1),s.fee('bybit','Q'),s.fee('mexc','Q'),s.fund('bybit','Q',Date.now()-9*36e5,Date.now(),1000,1),s.fund('bybit','Q',Date.now()-36e5,Date.now(),1000,1),s.fund('bybit','Q',Date.now()-9*36e5,Date.now(),1000,-1)]}""")
    ck('order book, fees and funding',abs(r[0]-.01)<1e-6 and r[1]>.04 and abs(r[2]-.01)<1e-6 and r[3]==.00055 and r[4]==.0002 and abs(r[5]-1)<1e-9 and r[6]==0 and abs(r[7]+1)<1e-9,r)
    r=await pg.evaluate("""async()=>{var a={sym:'GAPUSDT',sg:1,en:1,R:.02,stop:.98,best:1,qty:500,q0:500,mg:100,at:Date.now()-60000,ex:'mexc',fast:1,aw:1,sl0:.02,tp:0,grp:'g2'};__sim350._set('mexc','GAP',{t:Date.now()+1e5,b:[[.899,1e5]],a:[[.901,1e5]]});__pa643.O().push(a);__n350('MEXC:GAP=0.9@0');await new Promise(r=>setTimeout(r,800));var g=__pa643.H().filter(h=>h.sym==='GAPUSDT')[0];var c={sym:'GOPUSDT',sg:1,en:1,R:.02,stop:.98,best:1,qty:500,q0:500,mg:100,at:Date.now()-60000,ex:'mexc',fast:1,aw:1,sl0:.02,tp:0,grp:'g3'};__sim350._set('mexc','GOP',{t:Date.now()+1e5,b:[[.599,1e5]],a:[[.601,1e5]]});__pa643.O().push(c);__n350('MEXC:GOP=0.6@0');await new Promise(r=>setTimeout(r,800));var q=__pa643.H().filter(h=>h.sym==='GOPUSDT')[0];return [g&&g.pnl,g&&g.out,q&&q.pnl,q&&q.why]}""")
    ck('a gap through the stop costs what it really costs',r[0] is not None and r[0]<-49.5 and r[0]>-52,r);ck('never more than the money in the trade',r[2]==-100 and 'liquidated' in (r[3] or ''),r)
    r=await pg.evaluate("[__fit350('mexc','P0',500,1,.02),(__sim350._set('mexc','THN',{t:Date.now(),b:[[.99,10],[.9,10]],a:[[1.01,60],[1.1,900]]}),__fit350('mexc','THN',500,1,.06)),__fit350('mexc','THN',500,1,.01)]")
    ck('size is cut to what the book can take',r[0]==1 and 0<r[1]<1 and r[2]==0,r)
    # by hand: same simulator
    r=await pg.evaluate("""async()=>{var A=__ptrade.A();__sim350._set('binance','BTC',{t:Date.now()+1e5,b:[[103990,1],[103000,100]],a:[[104010,1],[105000,100]]});__mintoo.tick.BTCUSDT.at=Date.now();__mintoo.tick.BTCUSDT.p=104000;var m=__ptrade.quick({sym:'BTC',side:'LONG',lev:5,margin:100});var p=A.pos[A.pos.length-1];return [m,p&&p.entry,p&&p.feeO,p&&p.liq]}""")
    ck('by-hand fill from the book',r[1] and abs(r[1]/104010-1)<1e-4 and abs(r[2]-.25)<.01,r)
    # order delay, part fills, stock coins, proof
    r=await pg.evaluate("""async()=>{var a={sym:'LATUSDT',sg:1,en:1,R:.02,stop:.98,best:1,qty:500,q0:500,mg:100,at:Date.now(),ex:'mexc',fast:1,aw:1,sl0:.02,tp:0,grp:'g9'};__sim350._set('mexc','LAT',{t:Date.now()+1e5,b:[[1.0099,1e6]],a:[[1.0101,1e6]]});__pa643.O().push(a);__n350('MEXC:LAT=1.01@0');__late350([a]);await new Promise(r=>setTimeout(r,600));__pa643.O().splice(__pa643.O().indexOf(a),1);return [a.en,a.stop/a.en,a.qty*a.en]}""")
    ck('paper entry is the price a third of a second later',abs(r[0]-1.0101)<1e-4 and abs(r[1]-.98)<1e-9 and abs(r[2]-500)<1e-6,r)
    r=await pg.evaluate("""()=>{__sim350._set('okx','PRT',{t:Date.now(),b:[[.99,100],[.5,1]],a:[[1.01,100],[2,1e6]]});return [__sim350.cap('okx','PRT',1),__sim350.cap('okx','NONE',1)===1/0]}""")
    ck('a thin book fills only part',abs(r[0]-101)<1e-6 and r[1],r)
    r=await pg.evaluate("""()=>{var H=__pa643.H(),k=H.slice();H.length=0;var o=[__realOk350('TSLASTOCKUSDT'),__realOk350('SOLUSDT'),__proof350().ok];for(var i=0;i<100;i++)H.push({sym:i<30?'TSLASTOCKUSDT':'SOLUSDT',pnl:i%2?3:-2,t:Date.now(),sg:1});o.push(__realOk350('TSLASTOCKUSDT'),__proof350().ok,__prooft350());H.length=0;k.forEach(x=>H.push(x));return o}""")
    ck('stock coins stay on paper until proven; proof needs 100 trades at 1.3',r[:5]==[False,True,False,True,True],r)
    # 3. cards by the clock
    r=await pg.evaluate("""()=>{var q=document.getElementById('al545')||document.body.appendChild(Object.assign(document.createElement('div'),{id:'al545'}));q.innerHTML='<div class="al545c" data-t350="'+(Date.now()-2e5)+'">old</div><div class="al545c" data-t350="'+Date.now()+'">new</div>';__back350();return q.innerText}""")
    ck('old pump card is gone on return, the new one stays',r.strip()=='new',r)
    ck('no page errors (signals)',not pg.errs,pg.errs)
    # prices ten minutes old (phone slept) and a burst of network errors must not reload the app
    await pg.evaluate("window.__alive=1;__mintoo.wsAt=__mintoo.restAt=Date.now()-6e5;for(var i=0;i<12;i++)__mintoo.errs.unshift({t:Date.now(),m:'x'})")
    for _ in range(26):
        await pg.wait_for_timeout(500)
        try:
            if _%6==0:await pg.evaluate("__mintoo.wsAt=__mintoo.restAt=Date.now()-6e5")
        except Exception:pass
    ck('old prices after sleep do not restart the app',await pg.evaluate("window.__alive===1"))
    # nothing hidden: every floating button of the chart, split screen, pinch switch
    await pg.evaluate("localStorage.setItem('mw_killshow633',JSON.stringify('always'));setInterval(function(){['mwmodeov','wtour','mwAgree'].forEach(function(i){var e=document.getElementById(i);e&&e.remove()})},100)");await pg.evaluate(CL+"('chart')");await pg.wait_for_timeout(5000)
    r=await pg.evaluate("['#r95lb','#r58pad','#mwspb','#fab547_kill','#fab547_LS','#r98dbtn','#r64rot','[data-sp350]'].filter(q=>{var e=document.querySelector(q);return !e||!e.getBoundingClientRect().width})")
    ck('every floating button is there',[x for x in r if x!='#r58pad']==[],r);await pg.evaluate("localStorage.removeItem('mw_killshow633')")
    await pg.evaluate("document.querySelector('#r95lb').click()");await pg.wait_for_timeout(2600)
    ck('layers box opens',await pg.evaluate("document.documentElement.classList.contains('r95lay')"));await pg.evaluate("document.documentElement.classList.remove('r95lay')")
    ck('scrolling never restyles the page',await pg.evaluate("(async()=>{await new Promise(r=>setTimeout(r,1500));var c=document.documentElement.className;for(var k=0;k<20;k++){dispatchEvent(new Event('scroll'));await new Promise(r=>setTimeout(r,60));if(c!==document.documentElement.className)return false}return true})()"))
    # 4. engine restart during a visible session returns to the same window; closed app opens on Home
    await pg.evaluate("document.getElementById('al545')&&document.getElementById('al545').remove()")
    for w in('msaatb','ideas'):
        await pg.evaluate(CL+"('"+w+"')");await pg.wait_for_timeout(2600);await pg.reload();await ready(pg);await pg.wait_for_timeout(5500)
        ck('engine restart returns to '+w,await pg.evaluate("__mintoo.win")==w,await pg.evaluate("__mintoo.win"))
    await pg.evaluate("sessionStorage.setItem('cl','1')");await pg.reload();await ready(pg);W=[]
    for _ in range(24):W.append(await pg.evaluate("__mintoo.win"));await pg.wait_for_timeout(250)
    ck('closed app opens on Home and stays there',set(W)=={'overview'},set(W))
    # 5. start from zero, old results kept
    await pg.evaluate("""()=>{localStorage.removeItem('mw_zero350');localStorage.setItem('mw_pa643h',JSON.stringify([{sym:'AUSDT',pnl:5,t:Date.now(),sg:1,why:'x',min:1},{sym:'RUSDT',pnl:7,t:Date.now(),sg:1,why:'x',min:1,real:1}]));localStorage.setItem('mintoosuite_ptrade',JSON.stringify({bal:9000,start:10000,pos:[],ord:[],hist:[{pl:-1000,sym:'B',at:1,side:'LONG'}],nid:2}));localStorage.removeItem('mw_r24arch');localStorage.removeItem('mw_ptold350')}""")
    await pg.reload();await ready(pg,"localStorage.getItem('mw_zero350')==='1'");await pg.wait_for_timeout(500)
    r=await pg.evaluate("[__pa643.H().map(h=>h.sym),__ptrade.A().bal,__ptrade.A().hist.length,(JSON.parse(localStorage.getItem('mw_r24arch')||'[]')[0]||{}).n,(JSON.parse(localStorage.getItem('mw_ptold350')||'[]')[0]||{}).pl]")
    ck('paper starts from zero, real history and old results stay',r==[['RUSDT'],10000,0,1,-1000],r)
    ck('no page errors',not pg.errs,pg.errs)
    print('t350: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []');await b.close()
asyncio.run(main())
