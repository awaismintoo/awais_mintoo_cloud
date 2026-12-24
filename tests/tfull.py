import json, asyncio, sys
sys.path.insert(0,__import__('os').path.dirname(__import__('os').path.abspath(__file__)))
exec(open(__import__('os').path.join(__import__('os').path.dirname(__import__('os').path.abspath(__file__)),'look.py')).read().split('async def main')[0])
LOG=[]
async def main():
    async with async_playwright() as pw:
        b=await pw.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--no-sandbox','--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
        pg=await b.new_page(viewport={'width':400,'height':860}); errs=[]
        pg.on('pageerror',lambda e: errs.append(str(e)[:200]))
        async def route(r):
            u=r.request.url
            if u.startswith('file:'): return await r.continue_()
            if 'binancefuture' in u:
                import urllib.parse as up
                pa=up.urlparse(u); q=dict(up.parse_qsl(pa.query)); LOG.append(r.request.method+' '+pa.path+' '+q.get('side','')+' '+q.get('type','')+' q='+q.get('quantity','')+(' @'+q['triggerPrice'] if 'triggerPrice' in q else '')+(' lev='+q['leverage'] if 'leverage' in q else '')+(' '+q['marginType'] if 'marginType' in q else ''))
                b={}
                if pa.path=='/fapi/v2/positionRisk': b=[{'positionAmt':'0'}]
                elif pa.path=='/fapi/v1/positionSide/dual': b={'dualSidePosition':False}
                elif 'balance' in pa.path: b=[{'asset':'USDT','availableBalance':'500','balance':'500','crossWalletBalance':'500'}]
                elif pa.path=='/fapi/v1/order': b={'executedQty':q.get('quantity'),'avgPrice':'100'}
                elif pa.path=='/fapi/v1/algoOrder' and r.request.method=='POST': b={'algoId': len(LOG)}
                return await r.fulfill(status=200,content_type='application/json',body=json.dumps(b),headers={'access-control-allow-origin':'*'})
            m=mock(u)
            if m is not None: return await r.fulfill(status=200,content_type='application/json',body=json.dumps(m),headers={'access-control-allow-origin':'*'})
            return await r.abort()
        await pg.route('**/*',route)
        await pg.add_init_script("try{localStorage.setItem('mintoosuite_agree',JSON.stringify({v:'1',t:Date.now()}));localStorage.setItem('mintoosuite_terms','1');localStorage.setItem('mintoosuite_permdone','1');localStorage.setItem('mintoosuite_age18',JSON.stringify({t:1,adult:1}));}catch(e){}")
        await pg.goto('file://'+sys.argv[1]); await pg.wait_for_timeout(6000)
        r=await pg.evaluate("""(async function(){
          var out=[], D=__abT.D(), S=__S(), A=window.__ptrade.A(), now=Date.now();
          D.gFull=1; A.pos.push({id:'h1', sym:'SOLUSDT', side:'LONG', entry:100, qty:1, notional:100, margin:20, lev:5, at:now, sl:0, tp:0, liq:80});
          S.tick=S.tick||{}; S.tick.SOLUSDT={p:100.2};
          __abT.guardian(); var g=D.g['pp:h1']; out.push('adopted stop='+(g&&g.sl.toFixed(2))+' still open='+A.pos.some(function(p){return p.id==='h1';}));
          g.view={r:'TREND', sd:'SHORT', at:Date.now()}; g.anAt=Date.now(); __abT.guardian(); await new Promise(r=>setTimeout(r,600));
          out.push('after trend against: closed='+!A.pos.some(function(p){return p.id==='h1';})+' why='+((A.hist||[])[0]||{}).why);
          D.gFull=0; A.pos.push({id:'h2', sym:'SOLUSDT', side:'LONG', entry:100, qty:1, notional:100, margin:20, lev:5, at:now, sl:0, tp:0, liq:80});
          __abT.guardian(); var g2=D.g['pp:h2']; g2.view={r:'TREND', sd:'SHORT', at:Date.now()}; g2.anAt=Date.now(); __abT.guardian(); await new Promise(r=>setTimeout(r,400));
          out.push('exits-only keeps it open='+A.pos.some(function(p){return p.id==='h2';}));
          return out.join(' | ');
        })()""")
        print(r); print('ERRS',errs[:3]); await b.close()
asyncio.run(main())
