import json, sys, asyncio
from playwright.async_api import async_playwright
def mock(url):
    import os
    if os.environ.get('NONET'): return None
    if os.environ.get('KL') and '/klines' in url and 'XAUUSDT' not in url:
        import re, time, math
        iv={'1m':60,'3m':180,'5m':300,'15m':900,'30m':1800,'1h':3600,'4h':14400,'1d':86400}.get((re.search(r'interval=(\w+)',url) or [0,'15m'])[1],900)*1000
        n=int((re.search(r'limit=(\d+)',url) or [0,300])[1]); n=min(n,500); now=int(time.time()*1000)//iv*iv; rows=[]
        for i in range(n):
            t=now-(n-1-i)*iv; c=100+8*math.sin(i/9.0)+3*math.sin(i/2.3); o=100+8*math.sin((i-1)/9.0)+3*math.sin((i-1)/2.3)
            rows.append([t,str(o),str(max(o,c)+0.6),str(min(o,c)-0.6),str(c),'1000',t+iv-1,'100000',50,'500','50000','0'])
        return rows
    if 'fapi/v1/ticker/24hr?symbol=' in url and 'BTC' not in url:
        import re
        sy=re.search(r'symbol=(\w+)',url).group(1)
        px={'BTCUSDT':'104055.3','ETHUSDT':'3890.12','XAUUSDT':'2650.55'}.get(sy,'1.0')
        return {'symbol':sy,'lastPrice':px,'openPrice':px,'highPrice':px,'lowPrice':px,'quoteVolume':'1000000','priceChangePercent':'0.5'}
    if 'api.frankfurter.dev' in url:
        return [{'date':'2026-11-%02d'%d,'base':'USD','quote':'PKR','rate':277+d*0.1} for d in range(1,13)]+[{'date':'2026-11-%02d'%d,'base':'EUR','quote':'USD','rate':1.1+d*0.001} for d in range(1,13)]
    if 'data/events.json' in url:
        import time
        now=int(time.time()*1000)
        def L(k): return [{'t':f'{k} item {i}: Pak-China Expo car show at Lake View Park','u':'https://example.com/'+str(i),'d':now-i*86400000,'s':'Dawn'} for i in range(8)]
        return {'t':now,'c':{'Islamabad':{'events':L('Event'),'sports':L('PSL match'),'tourism':L('Hunza tourism')}}}
    if 'data/oil.json' in url:
        return {'t':0,'wti':[['2026-11-%02d'%d,60+d] for d in range(1,13)],'brent':[['2026-11-%02d'%d,64+d] for d in range(1,13)]}
    if 'mix/market/tickers?productType=usdt-futures' in url:
        return {'data':[{'symbol':s,'lastPr':'1.0','usdtVolume':'50000000'} for s in ['JCTUSDT','ARIAUSDT','BTCUSDT','ETHUSDT','SOLUSDT','XRPUSDT','DOGEUSDT','ADAUSDT','LINKUSDT','AVAXUSDT','DOTUSDT','LTCUSDT']]}
    if 'mix/market/candles' in url:
        import re, time
        sym=re.search(r'symbol=(\w+)',url).group(1); now=int(time.time()//86400*86400*1000)
        if sym=='JCTUSDT': seq=[1,1,1,-1,-1,-1,-1,-1,-1,-1]
        elif sym=='ARIAUSDT': seq=[1,1,-1,-1,-1,-1,1,1.5]
        else: seq=[1,-1,1,-1,1,-1,1,1]
        rows=[];p=10.0
        for i,d in enumerate(seq):
            o=p;c=p*(1+0.06*d);rows.append([str(now-(len(seq)-1-i)*86400000),str(o),str(max(o,c)),str(min(o,c)),str(c),'1','1']);p=c
        return {'data':rows}
    import datetime
    if 'generate_204' in url: return {}
    if 'raw.githubusercontent.com' in url and 'weather.json' in url:
        import datetime
        d0=datetime.date(2026,11,12); days=[(d0+datetime.timedelta(i)).isoformat() for i in range(9)]
        hrs=[(datetime.datetime(2026,11,12,22)+datetime.timedelta(hours=i)).strftime('%Y-%m-%dT%H:00') for i in range(48)]
        wx={"current":{"temperature_2m":18,"apparent_temperature":18,"relative_humidity_2m":55,"weather_code":0,"wind_speed_10m":7,"is_day":0},"hourly":{"time":hrs,"temperature_2m":[17]*48,"weather_code":[1]*48,"precipitation_probability":[0]*48},"daily":{"time":days,"weather_code":[0]*9,"temperature_2m_max":[24]*9,"temperature_2m_min":[11]*9,"sunrise":[d+"T06:36" for d in days],"sunset":[d+"T17:07" for d in days],"precipitation_probability_max":[0]*9,"uv_index_max":[4]*9}}
        return {"t":1794500000000,"cities":[{"n":"Islamabad","cc":"PK","la":33.68,"lo":73.05,"wx":wx},{"n":"Lahore","cc":"PK","la":31.55,"lo":74.34,"wx":wx}]}
    if 'raw.githubusercontent.com' in url and 'prices.json' in url:
        return {"t":1794500000000,"week":"05-11-2026","src":"https://www.pbs.gov.pk/x.pdf","items":[{"n":"Onions 1 Kg","p":210.44,"prev":166.62,"yago":80.09,"wow":26.3,"yoy":162.75},{"n":"Tomatoes 1 Kg","p":196.9,"prev":192,"yago":205.11,"wow":2.55,"yoy":-4},{"n":"Bananas (Kela) Local 1 Dozen","p":172.38,"prev":176.88,"yago":148.52,"wow":-2.54,"yoy":16.07},{"n":"Eggs Hen (Farm) 1 Dozen","p":257.48,"prev":254.51,"yago":355.57,"wow":1.17,"yoy":-27.59,"c":{"Islamabad":[250,259,270],"Rawalpindi":[240,255,262],"Lahore":[238,249,260],"Karachi":[255,268,280]}},{"n":"Chicken Farm Broiler (Live) 1 Kg","p":428.53,"prev":431.15,"yago":325.11,"wow":-0.61,"yoy":31.81,"c":{"Islamabad":[410,436,460]}}]}
    if 'fapi.binance.com' in url and 'XAUUSDT' in url:
        return [[1794400000000+i*3600000,"2650","2660","2640","2655","100"] for i in range(60)]
    if 'geocoding-api.open-meteo' in url:
        return {"results":[{"name":"Islamabad","admin1":"Islamabad","country":"Pakistan","latitude":33.72,"longitude":73.04,"country_code":"PK"}]}
    if 'air-quality-api' in url: return {"current":{"us_aqi":162,"pm2_5":70}}
    if 'cdn.jsdelivr.net/gh/fawazahmed0/hadith-api' in url:
        return {"metadata":{"name":"Sahih al Bukhari"},"hadiths":[{"hadithnumber":1,"text":"ارشاد فرمایا: اعمال کا دارومدار نیتوں پر ہے","grades":[]}]}
    if 'nominatim' in url and '/search' in url:
        return [{"display_name":"Islamabad, Islamabad Capital Territory, Pakistan","lat":"33.69","lon":"73.06","boundingbox":["33.6","33.8","72.9","73.2"],"address":{"country_code":"pk"}}]
    if 'api.open-meteo.com' in url:
        d0=datetime.date(2026,11,12); days=[(d0+datetime.timedelta(i)).isoformat() for i in range(16)]
        hrs=[(datetime.datetime(2026,11,12,0)+datetime.timedelta(hours=i)).strftime('%Y-%m-%dT%H:%M') for i in range(48)]
        return {"current":{"temperature_2m":22.4,"apparent_temperature":21,"relative_humidity_2m":40,"weather_code":2,"wind_speed_10m":8,"is_day":0},
          "hourly":{"time":hrs,"temperature_2m":[20]*48,"weather_code":[1]*48,"precipitation_probability":[10]*48},
          "daily":{"time":days,"weather_code":[0,1,2,3,61,0,0,0,0,0,0,0,0,0,0,95],"temperature_2m_max":[25]*16,"temperature_2m_min":[12]*16,"sunrise":[d+"T06:35" for d in days],"sunset":[d+"T17:05" for d in days],"precipitation_probability_max":[5]*16,"uv_index_max":[5]*16}}
    if 'aladhan' in url: return {"data":{"timings":{"Fajr":"05:10","Sunrise":"06:35","Dhuhr":"11:50","Asr":"15:10","Maghrib":"17:05","Isha":"18:30"}}}
    if 'applemarketingtools' in url: return {"feed":{"results":[{"id":"1","name":"Pasoori","artistName":"Ali Sethi","artworkUrl100":"https://x/100x100bb.jpg","releaseDate":"2022-02-07","genres":[{"name":"Pop"}],"url":"https://music.apple.com/x"}]}}
    if 'itunes.apple.com' in url: return {"results":[{"trackId":5,"trackName":"Song A","artistName":"Atif","artworkUrl100":"https://x/100x100bb.jpg","releaseDate":"2019-01-01","primaryGenreName":"Pop","trackTimeMillis":200000,"previewUrl":"https://x/p.m4a","trackViewUrl":"https://x","kind":"song"},{"trackId":6,"trackName":"Song B","artistName":"Abida","artworkUrl100":"https://x/100x100bb.jpg","releaseDate":"2024-01-01","primaryGenreName":"Sufi","kind":"song"}]}
    if 'advancedsearch' in url: return {"response":{"docs":[{"identifier":"film1","title":"Old Film","year":"1940","downloads":12345}]}}
    if 'archive.org/metadata' in url: return {"files":[{"name":"film1.mp4","size":"734003200","format":"MPEG4"}],"metadata":{"licenseurl":"https://creativecommons.org/publicdomain/mark/1.0/","description":"A film"}}
    if 'er-api' in url: return {"rates":{"PKR":280.5,"USD":1,"EUR":0.92,"INR":84,"AED":3.67}}
    if 'spot/market/tickers' in url and 'PAXG' in url: return {'data':[{'lastPr':'2650.5'}]}
    if 'bitget' in url and 'PAXG' in url: return {"data":[{"lastPr":"2650"}]}
    if 'date.nager' in url: return [{"date":"2026-12-25","name":"Christmas Day","localName":"Christmas"}]
    if 'overpass' in url: return {"elements":[{"type":"node","id":1,"lat":33.73,"lon":73.06,"tags":{"name":"Daman-e-Koh","tourism":"viewpoint"}}]}
    return None
async def main():
    html=sys.argv[1]; steps=sys.argv[2:]
    async with async_playwright() as p:
        b=await p.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--no-sandbox','--proxy-server=http://127.0.0.1:9','--proxy-bypass-list=127.0.0.1;localhost'])
        ctx=await b.new_context(viewport={'width':400,'height':860})
        pg=await ctx.new_page(); errs=[]
        pg.on('pageerror',lambda e: errs.append('PAGEERR '+str(e)))
        pg.on('console',lambda m: errs.append('LOG '+m.text) if ('p9' in m.text or 'TypeError' in m.text or 'ReferenceError' in m.text) else None)
        async def route(r):
            u=r.request.url
            if u.startswith('file:'): return await r.continue_()
            m=mock(u)
            if m is not None: return await r.fulfill(status=200,content_type='application/json',body=json.dumps(m),headers={'access-control-allow-origin':'*'})
            return await r.abort()
        await pg.route('**/*',route)
        import os
        if os.environ.get('FAKEOFF'): await pg.add_init_script("Object.defineProperty(Navigator.prototype,'onLine',{configurable:true,get:function(){return false}});")
        await pg.add_init_script("try{localStorage.setItem('mintoosuite_agree',JSON.stringify({v:'1',t:Date.now()}));localStorage.setItem('mintoosuite_terms','1');localStorage.setItem('mintoosuite_permdone','1');}catch(e){}")
        await pg.goto('file://'+html); await pg.wait_for_timeout(2500)
        await pg.evaluate("['m7gate','mwPerm'].forEach(function(i){var g=document.getElementById(i);if(g)g.remove();});document.querySelectorAll('.sheet.open').forEach(function(x){x.classList.remove('open')})")
        for tx in ['text=I trade already: show everything','text=Skip','text=I am 18 or older and I understand']:
            pass
        await pg.wait_for_timeout(1500)
        for tx in ['text=I trade already: show everything','text=Skip','text=I am 18 or older and I understand']:
            try: await pg.click(tx,timeout=1500)
            except Exception: pass
            await pg.wait_for_timeout(300)
        for s in steps:
            if s.startswith('wait:'): await pg.wait_for_timeout(int(s[5:])); continue
            if s.startswith('shot:'): await pg.screenshot(path=s[5:]); continue
            if s.startswith('full:'): await pg.screenshot(path=s[5:],full_page=True); continue
            if s.startswith('click:'):
                ok=await pg.evaluate("(function(s){var e=document.querySelector(s);if(!e)return false;e.click();return true;})("+json.dumps(s[6:])+")")
                if not ok: errs.append('CLICKFAIL '+s)
                await pg.wait_for_timeout(600); continue
            if s.startswith('fill:'):
                sel,val=s[5:].split('=',1); await pg.fill(sel,val); continue
            try: r=await pg.evaluate(s)
            except Exception as e: r='EVALERR '+str(e)[:300]
            if r is not None: print('EVAL:',str(r)[:1500])
            await pg.wait_for_timeout(400)
        for e in errs[:40]: print(e[:300])
        await b.close()
if __name__=="__main__": asyncio.run(main())
