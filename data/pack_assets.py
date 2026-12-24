"""MintooSuite 3.6.0: puts the coin logos and the Pakistan place pictures INSIDE the app, so they show at once and without internet.
Usage: pack_assets.py <media folder> <assets folder>. Every step may fail without stopping the build; the app then uses its online sources."""
import io, json, os, re, sys, time
import requests
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fetch_photos as fp
M, A = sys.argv[1], sys.argv[2]
END = time.time() + int(os.environ.get('TIME_BUDGET', '420'))
UA = {'User-Agent': 'MintooSuiteBuild/3.6 (+https://github.com/awaismintoo/awais_mintoo_cloud)'}

def webp(data, out, side, q):
    im = Image.open(io.BytesIO(data)); im.load(); im = im.convert('RGBA' if im.mode in ('RGBA', 'LA', 'P') else 'RGB'); im.thumbnail((side, side), Image.LANCZOS)
    os.makedirs(os.path.dirname(out), exist_ok=True); im.save(out, 'WEBP', quality=q, method=6); return im.size

def logos():
    n = []
    d = os.path.join(M, 'logos')
    for f in sorted(os.listdir(d)) if os.path.isdir(d) else []:
        s = f[:-4]
        if f.endswith('.png') and re.fullmatch(r'[A-Z0-9]{1,20}', s):
            try:
                webp(open(os.path.join(d, f), 'rb').read(), os.path.join(A, 'logos', s + '.webp'), 72, 82); n.append(s)
            except Exception as e:
                print('logo', s, e)
    return n

EX = {'binance': 'binance.com', 'mexc': 'mexc.com', 'bybit': 'bybit.com', 'bitget': 'bitget.com', 'okx': 'okx.com'}
def exchanges():
    n = []
    for x, dom in EX.items():
        for u in ('https://www.google.com/s2/favicons?sz=128&domain=' + dom, 'https://icons.duckduckgo.com/ip3/www.' + dom + '.ico', 'https://www.' + dom + '/favicon.ico'):
            try:
                r = requests.get(u, headers=UA, timeout=15)
                if r.ok and len(r.content) > 300 and Image.open(io.BytesIO(r.content)).size[0] >= 32:
                    webp(r.content, os.path.join(A, 'logos', '_' + x + '.webp'), 96, 90); n.append('_' + x); break
            except Exception as e:
                print('exchange', x, str(e)[:80])
    return n

def places():
    Q = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'places_q.json'), encoding='utf-8'))
    ip = os.path.join(M, 'ph', 'index.json'); I = json.load(open(ip, encoding='utf-8')) if os.path.exists(ip) else {}
    out = {}
    BAD = re.compile(r'\b(map|logo|flag|diagram|plan|portrait|coat of arms|stamp|book|sign|board|chart|graph|people|man|woman|girl|boy|minister|president|general (?!post))\b', re.I)
    def api(par):
        r = requests.get('https://commons.wikimedia.org/w/api.php', params=dict({'action': 'query', 'format': 'json', 'prop': 'imageinfo', 'iiprop': 'url|extmetadata|size', 'iiurlwidth': 640}, **par), headers=UA, timeout=25)
        p = (r.json().get('query') or {}).get('pages') or {}; o = []
        for x in sorted(p.values(), key=lambda a: a.get('index', 0)):
            ii = (x.get('imageinfo') or [{}])[0]; m = ii.get('extmetadata') or {}; u = ii.get('thumburl'); lic = fp.strip((m.get('LicenseShortName') or {}).get('value')); ti = x.get('title', '')
            if u and lic and re.search(r'\.(jpe?g|png|webp)$', ti, re.I) and not BAD.search(re.sub(r'[_-]', ' ', ti)) and fp.safe(ti) and (ii.get('width') or 0) >= 500 and (ii.get('width') or 0) >= (ii.get('height') or 0) * .8:
                o.append({'u': u, 'page': ii.get('descriptionurl'), 'a': fp.strip((m.get('Artist') or {}).get('value')) or 'Wikimedia Commons', 'l': lic})
        return o
    def find(s):
        if s.startswith('file:'): return api({'titles': 'File:' + s[5:]})
        if s.startswith('cat:'): return api({'generator': 'categorymembers', 'gcmtitle': 'Category:' + s[4:], 'gcmtype': 'file', 'gcmlimit': 40})
        return fp.commons(s, 'pk')
    order = sorted(Q, key=lambda n: (0 if n.startswith('area ') else 1))
    for name in order:
        q = Q[name]; qs = q if isinstance(q, list) else [q]; k = fp.norm(name); L = []; seen = set(); per = 8 if name.startswith('area ') else 4
        for x in (I.get(k) or [])[:2]:
            try:
                f = 'ph/' + os.path.basename(x['f']).rsplit('.', 1)[0] + '.webp'; webp(open(os.path.join(M, x['f']), 'rb').read(), os.path.join(A, f), 420, 72); L.append({'f': f, 'a': x.get('a', ''), 'l': x.get('l', ''), 'page': x.get('page', '')}); seen.add(x.get('page', ''))
            except Exception as e:
                print('place file', name, str(e)[:80])
        for s in qs:
            if len(L) >= per or time.time() > END: break
            try:
                for x in find(s):
                    if len(L) >= per or time.time() > END: break
                    if x['page'] in seen: continue
                    seen.add(x['page']); r = requests.get(x['u'], headers=UA, timeout=20)
                    if r.ok and len(r.content) > 3000:
                        f = 'ph/p_' + re.sub(r'\W+', '_', k) + '_%d.webp' % len(L); webp(r.content, os.path.join(A, f), 420, 72); L.append({'f': f, 'a': x['a'][:60], 'l': x['l'], 'page': x['page']})
            except Exception as e:
                print('place', name, s, str(e)[:80])
        if L:
            out[k] = L
        else:
            print('no picture:', name)
    return out, len(Q)

L = P = None
try: L = logos()
except Exception as e: print('logos failed', e); L = []
if False: L += exchanges()

try: P, total = places()
except Exception as e: print('places failed', e); P, total = {}, 0
p = os.path.join(A, 'index.html'); h = open(p, encoding='utf8', errors='surrogateescape').read()
a, b = '/*LG360*/""', '/*PH360*/{}'
if h.count(a) == 1 and h.count(b) == 1:
    h = h.replace(a, json.dumps(','.join(L))).replace(b, json.dumps(P, ensure_ascii=True, separators=(',', ':')).replace('</', '<\\/')); open(p, 'w', encoding='utf8', errors='surrogateescape').write(h)
print('inside the app: %d logos, %d of %d places with pictures' % (len(L), len(P), total))
