"""3.5.2 checks: two trading windows, order box, chart candles of the right coin, drawing, pinch, painter, no endless loops."""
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
    await pg.add_init_script(INIT0+";localStorage.setItem('mw_wtour','done');"+NAT.replace('%NATIVE%','1' if native else '0')+extra)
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
    pg=await page(b,False,"localStorage.setItem('mintoosuite_tmode','pm');localStorage.setItem('mw_pa670real','0');window.__KL=[];(function(){var F=window.fetch;window.fetch=function(u,o){u=String(u&&u.url||u);var m=/kline|candle/i.test(u)&&/(BTC|ETH|SOL)[-_]?USDT/.exec(u);if(!m)return F.apply(this,arguments);__KL.push(u);var P={BTC:100000,ETH:4000,SOL:200}[m[1]],n=300,iv=/interval=1h|60m/.test(u)?36e5:9e5,now=Math.floor(Date.now()/iv)*iv,R=[];for(var i=0;i<n;i++){var o1=P*(1+Math.sin(i/9)*.01),c=P*(1+Math.sin((i+1)/9)*.01);R.push([now-(n-1-i)*iv,String(o1),String(Math.max(o1,c)*1.002),String(Math.min(o1,c)*.998),String(c),'500',now-(n-1-i)*iv+iv-1,String(500*c),100,'250',String(250*c),'0'])}return new Promise(function(d){setTimeout(function(){d(new Response(JSON.stringify(/binance/.test(u)?R:[]),{status:200,headers:{'Content-Type':'application/json'}}))},m[1]==='ETH'?500:60)})}})();")
    J=pg.evaluate
    await J("setInterval(function(){__n350('binance:BTC=100000@50;binance:SOL=200@50;okx:ETH=4000@50;mexc:PEPE=0.00001@50');['mwmodeov','wtour','mwAgree','mwcoach'].forEach(function(i){var e=document.getElementById(i);e&&e.remove()})},200)")
    # two trading windows
    r=[]
    for w in('tpro','ptrade','xtrade','trade','hub','autobot'):
        await J("__mwK.it('"+w+"')");await pg.wait_for_timeout(120);r.append(await J("__mintoo.win"))
    ck('every old trading window leads to By hand or MSAATB',r==['hand']*5+['msaatb'],r)
    await J("__mwK.it('hand')");await pg.wait_for_timeout(900)
    r=await J("[document.querySelectorAll('.x352').length,document.querySelectorAll('[data-pr804]').length,document.querySelectorAll('.c352').length]")
    ck('By hand: 5 exchanges, paper and real, coins',r[0]==5 and r[1]==2 and r[2]>=4,r)
    # paper order on the exchange it was tapped on
    await J("document.querySelector('[data-ho352=\"LONG|ETH|okx\"]').click()");await pg.wait_for_timeout(900)
    r=await J("[document.querySelectorAll('#tk352 input[type=range]').length,/PAPER/.test(document.getElementById('tk352').innerText),/OKX/.test(document.getElementById('tk352').innerText)]")
    ck('order box: four sliders, says Paper and the exchange',r==[4,True,True],r)
    await J("document.querySelector('[data-tk352=go]').click()");await pg.wait_for_timeout(1500)
    r=await J("__ptrade.A().pos.map(p=>[p.sym,p.side,p.x,Math.abs(p.entry/4000-1)<.01,p.sl>0&&p.sl<p.entry,p.tp>p.entry])")
    ck('paper trade opens on OKX with stop and target',r==[['ETHUSDT','LONG','okx',True,True,True]],r)
    await J("__n350('okx:ETH=4040@0');document.querySelector('[data-hx2352]').click()");await pg.wait_for_timeout(900)
    ck('paper trade closes',await J("__ptrade.A().pos.length")==0)
    # two exchanges, two prices: a trade only listens to its own exchange
    r=await J("""async()=>{var z=setInterval(function(){__n350('okx:DGE=90@0;binance:DGE=99@0')},100);await new Promise(d=>setTimeout(d,250));__ptrade.quick({x:'okx',sym:'DGEUSDT',side:'SHORT',lev:5,margin:50,slPct:3,tpPct:6});__ptrade.quick({x:'binance',sym:'DGEUSDT',side:'LONG',lev:5,margin:50,slPct:3,tpPct:6});await new Promise(d=>setTimeout(d,3500));var o=__ptrade.A().pos.map(p=>[p.x,p.side,Math.round(p.entry)]);clearInterval(z);__ptrade.closeAll();return o}""")
    ck('each paper trade keeps the price of its own exchange',sorted(r)==[['binance','LONG',99],['okx','SHORT',90]],r)
    r=await J("""async()=>{__n350('mexc:OLDX=5@60000');__ticket352('LONG','OLDXUSDT','mexc');await new Promise(d=>setTimeout(d,300));var o=[document.querySelector('#tk352 .go').classList.contains('off'),__ptrade.A().pos.length];document.querySelector('[data-tk352=go]').click();await new Promise(d=>setTimeout(d,300));o.push(__ptrade.A().pos.length);document.querySelector('[data-tk352=x]')&&document.querySelector('[data-tk352=x]').click();return o}""")
    ck('no order on an old price',r[0] is True and r[1]==r[2],r)
    r=await J("""async()=>{var n=__nx329(),k=n.x='bybit',s=[];n.mk='fut';['okx','bitget','mexc','bybit'].forEach(x=>__pos352(x).catch(()=>0));for(var i=0;i<10;i++){s.push(n.x);await new Promise(d=>setTimeout(d,50))}return s.every(x=>x===k)}""")
    ck('reading positions never changes the order form',r is True)
    # real money never without a key and a confirmation
    await J("localStorage.setItem('mintoosuite_tmode','rm');window.__ORD=0;(function(){var f=window.fetch;window.fetch=function(u,o){if(o&&/POST/i.test(o.method||'')&&/order/i.test(String(u&&u.url||u)))__ORD++;return f.apply(this,arguments)}})();__ticket352('LONG','BTCUSDT','binance')");await pg.wait_for_timeout(600)
    r=await J("/REAL/.test(document.getElementById('tk352').innerText)");await J("document.querySelector('[data-tk352=go]').click()");await pg.wait_for_timeout(1200)
    ck('real mode says REAL and sends nothing without a key',r and await J("__ORD")==0,[r,await J("__ORD")])
    await J("(function(){var x=document.querySelector('[data-tk352=x]');x&&x.click()})();localStorage.setItem('mintoosuite_tmode','pm')")
    # MSAATB window
    await J("__mwK.it('msaatb')");await pg.wait_for_timeout(700);await J("(document.querySelector('[data-bd352=stop]')||{click(){}}).click()");await pg.wait_for_timeout(400)
    r=[await J("[localStorage.getItem('mw_pumpauto626'),__abD().on]")];await J("document.querySelector('[data-bd352=start]').click()");await pg.wait_for_timeout(400);r.append(await J("[localStorage.getItem('mw_pumpauto626'),__abD().on]"))
    ck('MSAATB stops and starts as a whole',r==[['0',0],['1',1]],r)
    # chart: right coin, at once
    await J("__openChart625('BTC','bn')");await pg.wait_for_timeout(1500);await J("__openChart625('ETH','bn')");bad1=[]
    for _ in range(14):
        c=await J("(function(){var c=__mintoo.chart,k=c.k||[];return [c.sym,k.length?+k[k.length-1].c:0]})()");await pg.wait_for_timeout(100)
        if c[1]>9000:bad1.append(c)
    ck('never another coin in the chart',not bad1,bad1[:2]);ck('candles of the new coin are there',await J("__mintoo.chart.k.length>50&&__mintoo.chart.k[60].c<9000"))
    n=await J("__KL.length");await pg.wait_for_timeout(5000);n2=await J("__KL.length");ck('no flood of candle requests',n2-n<60,[n,n2])
    # drawing and layers
    r=await J("(function(){return [!!document.getElementById('r98dbtn'),!!document.getElementById('r98dt')]})()");ck('pencil there, old bar gone',r==[True,False],r)
    # painter keeps what did not change
    await J("__mwK.it('hand')");await pg.wait_for_timeout(700)
    r=await J("(async function(){var q=document.getElementById('hq352');q.__k=1;q.focus();q.value='SO';q.dispatchEvent(new Event('input',{bubbles:true}));__mwK.Pe(!0);await new Promise(function(d){setTimeout(d,300)});var z=document.getElementById('hq352');return [z.__k===1,z.value,document.activeElement===z,document.querySelectorAll('.c352').length]})()")
    ck('typing survives a refresh',r==[True,'SO',True,1],r)
    # no window repaints itself for ever
    await J("window.__c=0;new (window.__mwNativeMO||MutationObserver)(function(L){__c+=L.length}).observe(document.getElementById('view'),{childList:!0,subtree:!0});0");r=[]
    for w in('market','hand','msaatb','overview','ideas'):
        await J("__mwK.it('"+w+"')");await pg.wait_for_timeout(2600);await J("__c=0");await pg.wait_for_timeout(1500);c=await J("__c")
        if c>400:r.append([w,c])
    ck('no endless repaint',not r,r)
    ck('no floating button over an open box',await J("(async function(){__ticket352('SHORT','SOLUSDT','binance');await new Promise(function(d){setTimeout(d,700)});var o=document.documentElement.classList.contains('tk352on');document.querySelector('[data-tk352=x]').click();return o})()"))
    ck('no page errors',not pg.errs,pg.errs)
    print('t352: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []');await b.close()
asyncio.run(main())
