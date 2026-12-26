"""real money: after an order the app asks each exchange whether the stop-loss is really there. five pretend exchanges, with a stop and without one."""
import asyncio,os
src=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'t352.py')).read();exec(src[:src.index('async def main')],globals())
async def main():
  async with async_playwright() as p:
    b=await p.chromium.launch(args=['--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
    pg=await page(b,False,"localStorage.setItem('mintoosuite_tk','k');localStorage.setItem('mintoosuite_ts','s');['bybit','bitget','okx','mexc'].forEach(x=>localStorage.setItem('mintoosuite_x_'+x,JSON.stringify({key:'k',sec:'s',pass:'p'})));"+EXM+"window.__OFF={};(function(){var F=window.fetch;window.fetch=function(u,o){var s=String(u&&u.url||u),J=t=>Promise.resolve(new Response(JSON.stringify(t),{status:200}));if(/orders-algo-pending/.test(s)&&__OFF.okx)return J({code:'0',data:[]});if(/orders-plan-pending/.test(s)&&__OFF.bitget)return J({code:'00000',data:{entrustedList:null}});if(/stoporder/.test(s)&&__OFF.mexc)return J({success:true,code:0,data:[]});if(/position\\/list/.test(s)&&__OFF.bybit)return J({retCode:0,result:{list:[{size:'5',stopLoss:''}]}});return F.apply(this,arguments)}})();")
    J=pg.evaluate
    await J("""()=>{window.__trRealCall=(m,q,a)=>{window.__bn=[m,q,a];return Promise.resolve(__OFF.binance?[{symbol:'TSTUSDT',orderType:'TAKE_PROFIT_MARKET',triggerPrice:'2',algoStatus:'NEW'},{symbol:'TSTUSDT',orderType:'STOP_MARKET',triggerPrice:'0.9',algoStatus:'CANCELED'}]:[{symbol:'TSTUSDT',orderType:'STOP_MARKET',triggerPrice:'0.9',algoStatus:'NEW'}])}}""")
    r=await J("""async()=>{var o={};for(const x of['mexc','bitget','bybit','okx','binance']){o[x]=[];for(const off of[0,1]){__OFF[x]=off;try{o[x].push(await __hs310(x,{sym:'TSTUSDT',side:'LONG'}))}catch(e){o[x].push(String(e&&e.message||e).slice(0,90))}}}return o}""")
    for x,v in r.items():ck(x+': stop there = yes, no stop = no',v==[True,False],v)
    ck('Binance is asked at its own list of open stops',(await J("__bn"))[1]=='/fapi/v1/openAlgoOrders',await J("__bn"))
    await b.close();print('tstop: '+('ok' if not bad else 'BAD '+'; '.join(bad))+' ERR []')
asyncio.run(main())
