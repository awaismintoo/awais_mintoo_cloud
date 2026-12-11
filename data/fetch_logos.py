"""MintooSuite 2.1: official coin logos mirrored next to the app's photos.

Phones on some networks cannot reach the logo sites, so every coin traded on
Binance, MEXC, Bitget, Bybit and OKX futures gets its official logo copied into
media/logos/<SYMBOL>.png plus media/logos/index.json (the list of symbols that
have a logo). Sources, in order: CoinGecko (official project images, by market
cap so the real coin wins a shared ticker), the cryptocurrency-icons set, and
Binance's own logo CDN. Existing logos are kept; a run only fills the gaps.
"""
import json, os, re, sys, time
import requests

OUT = os.path.join(sys.argv[1] if len(sys.argv) > 1 else 'media', 'logos')
os.makedirs(OUT, exist_ok=True)
S = requests.Session(); S.headers['User-Agent'] = 'MintooSuite-logos/1.0'
BUDGET = time.time() + int(os.environ.get('TIME_BUDGET', '1500'))


def get(u, **k):
    try:
        r = S.get(u, timeout=20, **k)
        if r.ok:
            return r
    except Exception:
        pass
    return None


def clean(s):
    s = s.upper()
    s = re.sub(r'[-_]?USDT.*$|[-_]?SWAP$|PERP$', '', s)
    return re.sub(r'^1000+|^1M', '', s)


def symbols():
    out = set()
    r = get('https://fapi.binance.com/fapi/v1/exchangeInfo')
    if r:
        out |= {clean(x['symbol']) for x in r.json().get('symbols', []) if x.get('quoteAsset') == 'USDT'}
    r = get('https://contract.mexc.com/api/v1/contract/detail')
    if r:
        out |= {clean(x['symbol']) for x in r.json().get('data', []) if x.get('symbol', '').endswith('_USDT')}
    r = get('https://api.bitget.com/api/v2/mix/market/contracts?productType=USDT-FUTURES')
    if r:
        out |= {clean(x['symbol']) for x in r.json().get('data', [])}
    r = get('https://api.bybit.com/v5/market/instruments-info?category=linear&limit=1000')
    if r:
        out |= {clean(x['symbol']) for x in r.json().get('result', {}).get('list', []) if x.get('symbol', '').endswith('USDT')}
    r = get('https://www.okx.com/api/v5/public/instruments?instType=SWAP')
    if r:
        out |= {clean(x['instId']) for x in r.json().get('data', []) if x.get('instId', '').endswith('-USDT-SWAP')}
    return sorted(x for x in out if re.fullmatch(r'[A-Z0-9]{1,15}', x))


IDS = {}
CH = {'ethereum': 'ETH', 'binance-smart-chain': 'BSC', 'solana': 'SOL', 'base': 'BASE', 'arbitrum-one': 'ARB', 'polygon-pos': 'POL', 'avalanche': 'AVAX', 'tron': 'TRX', 'the-open-network': 'TON', 'optimistic-ethereum': 'OP', 'sui': 'SUI', 'aptos': 'APT', 'near-protocol': 'NEAR', 'cosmos': 'ATOM', 'linea': 'LINEA', 'zksync': 'ZK', 'mantle': 'MNT', 'blast': 'BLAST', 'sonic': 'S', 'hyperevm': 'HYPE'}


def chains():
    """symbol -> network tag shown on the coin card: ETH / BSC / SOL … or 'own' for a coin with its own chain"""
    r = get('https://api.coingecko.com/api/v3/coins/list', params={'include_platform': 'true'})
    if not r:
        return {}
    by = {c['id']: c for c in r.json()}
    out = {}
    for s, cid in IDS.items():
        c = by.get(cid)
        if not c:
            continue
        pl = [k for k, v in (c.get('platforms') or {}).items() if k and v]
        tag = 'own'
        for k in ['ethereum', 'binance-smart-chain', 'solana', 'base', 'arbitrum-one', 'tron', 'the-open-network', 'polygon-pos', 'avalanche', 'sui', 'aptos'] + pl:
            if k in pl:
                tag = CH.get(k, k.split('-')[0][:6].upper()); break
        out[s] = tag
    return out


def gecko_map():
    m = {}
    for page in range(1, 9):
        r = get('https://api.coingecko.com/api/v3/coins/markets', params={'vs_currency': 'usd', 'order': 'market_cap_desc', 'per_page': 250, 'page': page})
        if not r:
            time.sleep(20); r = get('https://api.coingecko.com/api/v3/coins/markets', params={'vs_currency': 'usd', 'order': 'market_cap_desc', 'per_page': 250, 'page': page})
        if not r:
            break
        for c in r.json():
            s = str(c.get('symbol', '')).upper()
            if s and s not in m and c.get('image'):
                m[s] = c['image'].replace('/large/', '/small/'); IDS[s] = c.get('id')
        time.sleep(6)
    return m


def binance_map():
    """Binance's own asset list: the official logos Binance shows next to each coin"""
    m = {}
    r = get('https://www.binance.com/bapi/asset/v2/public/asset/asset/get-all-asset')
    if r:
        try:
            for a in r.json().get('data') or []:
                u = a.get('logoUrl') or a.get('fullLogoUrl')
                if a.get('assetCode') and u:
                    m[str(a['assetCode']).upper()] = u
        except Exception:
            pass
    return m


def save(sym, data):
    if data and len(data) > 300 and (data[:4] == b'\x89PNG' or data[:3] == b'\xff\xd8\xff' or data[:4] == b'RIFF'):
        with open(os.path.join(OUT, sym + '.png'), 'wb') as f:
            f.write(data)
        return True
    return False


def main():
    syms = symbols()
    have = {f[:-4] for f in os.listdir(OUT) if f.endswith('.png')}
    need = [s for s in syms if s not in have]
    print('coins', len(syms), 'already', len(have), 'to fetch', len(need))
    bm = binance_map()
    print('binance logos', len(bm))
    gm = gecko_map()
    got = 0
    for s in need:
        if time.time() > BUDGET:
            break
        urls = ([bm[s]] if s in bm else []) + ([gm[s]] if s in gm else []) + [
            'https://cdn.jsdelivr.net/gh/spothq/cryptocurrency-icons@master/128/color/' + s.lower() + '.png',
            'https://bin.bnbstatic.com/static/assets/logos/' + s + '.png']
        for u in urls:
            r = get(u)
            if r and save(s, r.content):
                got += 1
                break
        time.sleep(0.15)
    have = sorted(f[:-4] for f in os.listdir(OUT) if f.endswith('.png'))
    with open(os.path.join(OUT, 'index.json'), 'w') as f:
        json.dump({'t': int(time.time()), 'n': len(have), 'l': have}, f, separators=(',', ':'))
    try:
        ch = {} if True else chains()
        if ch:
            with open(os.path.join(OUT, 'chains.json'), 'w') as f:
                json.dump(ch, f, separators=(',', ':'))
            print('chains', len(ch))
    except Exception as e:
        print('chains failed', e)
    print('new logos', got, 'total', len(have))


if __name__ == '__main__':
    main()
