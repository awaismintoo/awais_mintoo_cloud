# MintooSuite Architecture

MintooSuite, developed by Muhammad Awais in collaboration with Claude by Anthropic.

Version 3.6.0 (24 December 2026). This document describes how the web app and the Android app are put together, where data comes from, how trading and alerts flow, and the safety rules the code enforces.

## 1. Overview

```
                 +-------------------------------------------------------------+
                 |                   Android app (com.mintoosuite.terminal)    |
                 |                                                             |
  Exchanges  --->|  LiveFeed (5 WebSocket feeds) -> NativeAlerts              |
  (REST/WS)      |        |                                                    |
                 |        v                                                    |
                 |  PumpAlert -> notification / alarm sound / lock-screen card |
                 |                                                             |
                 |  BotService (foreground)   BootReceiver   UpdateReceiver    |
                 |  Widgets (Bot, Gold, Prayer, Qibla, Remind, Life, Tool...)  |
                 |        ^                                                    |
                 |        | Bridge ("MintooNative", token-checked)             |
                 |        v                                                    |
                 |  WebHolder: WebView via WebViewAssetLoader                  |
                 |  https://appassets.androidplatform.net/assets/index.html    |
                 |        |                                                    |
                 +--------|----------------------------------------------------+
                          v
                 +-------------------------------------------------------------+
                 |  Single-page web app (index.html)                           |
                 |  base app + replacement pairs + ordered modules             |
                 |  state S, VIEWS{}, gotoWin()/renderView()                   |
                 |  paper engine | real trading (signed REST) | MSAATB         |
                 +-------------------------------------------------------------+
                          |
                          v
     Binance, MEXC, Bybit, Bitget, OKX public + private APIs; news, weather,
     prayer, maps, PSX and price feeds; Firebase (listings, reviews)
```

The same `index.html` is served as a website (GitHub Pages) and packaged inside the Android app. Native-only capabilities (Keystore secrets, background scanning, alarms, widgets, biometrics, VPN in the full flavor) are reached through the bridge and degrade gracefully in a browser.

## 2. Web app structure

The web app is one HTML file with inline scripts. It is produced by a deterministic build step rather than edited in place:

1. **Base app**: `awais_mintoo_cloud/index.html`. Windows are functions registered in `VIEWS`; navigation goes through `gotoWin(id)` and `renderView()`; persistent state lives in the object `S` and in `localStorage`.
2. **Replacement pairs**: `patch.py` applies exact `old -> new` substitutions to the base. Each anchor must match the expected number of times (usually once) or the build aborts. Additional pairs come from `r683.json` and from the `r681_old.txt` / `r681_new.txt` pair.
3. **Ordered modules**: `zz_*.js` and the lettered core modules (`a_core.js`, `b_city.js`, ...) are concatenated in the order listed in `patch.py` and injected before `</body>`. Later modules may wrap or override functions defined earlier, so order is significant.

Why this layout:

- Changes to the base are surgical and verifiable: a missing or duplicated anchor fails the build instead of silently producing a wrong page.
- New windows and features ship as self-contained modules that register into `VIEWS`, `PF_APP` (help/search entries) and shared hooks without touching unrelated screens.
- The readable combined build (`w494/index.html`) is the single source used for testing; the minified page is derived from it.

### Module conventions

- A module registers windows with `VIEWS[id] = function (el) { ... }` and adds its entry to the window list used by More, search and the menu.
- Help and search text is added with `PF_APP.push([keywords, title, text, target])`. Every user-visible feature has an entry; MSAATB AI, the help panel, the glossary and the search index read from the same list.
- Cross-module hooks are exposed on `window` (for example `__abHand`, `__closeReal`, `__dockClose`, `__stopAll`, `__abPanicItem`). A module checks for a hook before using it, so modules can be removed independently.
- Layout rule: tiles, thumbnails, media and placeholders reserve fixed sizes so windows do not shift while data loads; no banners that appear and disappear.

## 3. State and navigation

| Concern | Mechanism |
|---|---|
| Global state | `S` object (current window, selected coin/exchange, settings), mirrored to `localStorage` |
| Sensitive keys | `localStorage` writes matching `^mintoosuite_(tk|ts|ccKey|x_...)$` are intercepted; in the Android app the value goes to the Keystore and the page stores only `enc:1` or a handle `@k:...` |
| Navigation | `gotoWin(id)` pushes history and calls `renderView()`; direct links via `?w=<window>` |
| Home | Any window can be set as the home screen; the logo always returns Home |
| Search | One index across windows, help entries and trusted sites; built lazily on first use |
| Offline | Service worker caches the shell; many windows keep last data with a "Last updated" line |

## 4. Market data sources

All five exchanges are first-class. Public endpoints are used for prices and charts; private endpoints only when the user has connected keys.

| Exchange | Public data used | Notes |
|---|---|---|
| Binance | `api.binance.com/api/v3` (spot), `fapi.binance.com/fapi/v1` (USDT-M futures: ticker, klines, depth, premium index, open interest), `dapi` (coin-M) | Primary chart and signal source; also gold (XAUUSDT) |
| MEXC | `api.mexc.com` spot and `contract` tickers/klines | Coins listed only on MEXC appear in Markets |
| Bybit | `api.bybit.com/v5/market/*` (linear) | |
| Bitget | `api.bitget.com/api/v2/mix/market/*` (USDT-FUTURES) | Passphrase required for private calls |
| OKX | `www.okx.com/api/v5/market/*` (SWAP) | Passphrase required for private calls |

Live prices use one shared connection per exchange where WebSockets are available, with REST polling as fallback. Other feeds: gold/forex (exchange data, central-bank rates, optional Twelve Data key), PSX, news (direct, then public relay services without API keys), weather (MET Norway / Open-Meteo via an hourly data job), prayer times computed offline, maps from OpenStreetMap services.

## 5. Trading paths

```
  Idea / chart / alert
          |
          v
   +--------------+     +-------------------------+     +-------------------+
   |  Paper       |     |  Real (by hand)         |     |  MSAATB           |
   |  local sim   |     |  signed REST, user keys |     |  paper or real    |
   +--------------+     +-------------------------+     +-------------------+
```

- **Paper**: simulated fills with bid/ask, slippage and fees; every trade has a stop-loss (user or automatic) plus a wider safety stop placed before liquidation. Daily loss lock at -3%.
- **Real with keys**: orders are signed and sent to the chosen exchange. In the Android app signing happens natively (`secMac` on the bridge) and the secret never returns to the page. Stops are placed on the exchange.
- **MSAATB** (MintooSuite Auto AI Trading & Business Bot): the single bot. Regime switching (grid in sideways markets, trend on breakouts using ADX and Bollinger width on 15m, side from 5m, timing from 1m/3m), 1% risk, three-tier stop (initial, break-even at +1R, trailing from +2R), daily loss stop, drawdown stop, 4-hour pause on a coin after a loss. It can also manage exits of trades the user opened by hand (guardian). Real money is locked until the paper record passes a strict pass mark and a PIN is set. Older bots (Practice, Real, Paper, Grid) are retired into it; retired bots appear in Panic stop only while they still hold trades.

Trading level: Simple (leverage capped, stop-loss always on) or Pro.

## 6. Safety rules

These are enforced in code and covered by the quality gate:

1. **Real money unlock**: real trading stays locked until the user types `I ACCEPT THE RISK` and taps Unlock. Stops on the exchange, the kill switch and the daily loss limit remain active after unlocking.
2. **Kill switch scope**: the kill switch closes paper trades, real trades on every exchange and other bots according to the scope chosen once in the Trading control centre. It never closes MSAATB trades; MSAATB has its own Stop control in the trade box and its window.
3. **Keys are trade-only**: API keys must have withdrawal permission off. The app never requests or uses withdrawal endpoints, and the native layer blocks withdrawal calls. Withdrawals are always done by the user on the exchange.
4. **Secrets**: stored with the Android Keystore (AES-256). Backups exclude secrets unless the user opts in with a password; on restore to a new phone the secret must be entered again.
5. **Recommendation guards**: WAIT guards and pass marks are not relaxed to show more trades; recommendations carry a validity timer.
6. **Calm-down break**: a timed break covers every real-money and bot screen after losses.
7. **Parent controls / kids mode**: disable trading and ads personalisation; PIN lockout grows (1 min to 24 h) and is timed with the app clock.

## 7. Alerts pipeline

```
 NativeAlerts (background)                    Web app (foreground)
 scan tickers: Binance, MEXC,                 live prices, Signal feed,
 Bybit, Bitget, OKX                           price/indicator alerts
        |                                             |
        +------------------> rule match <------------+
                                 |
         +-----------------------+------------------------+
         v                       v                        v
   in-app card            system notification       lock-screen card
   (Alert centre)         (PumpAlert)               (PumpActivity, full-screen intent)
                                 |
                                 v
                           alarm sound
```

- **Pump / dump detection**: NativeAlerts reads USDT perpetual tickers from all five exchanges, keeps a short price history per symbol and raises an alert when the move and volume thresholds are met. Alerts have a 30-minute validity and an up/down/stalled status.
- **In-app card**: shown in Alert centre and as a card in the current window; tapping opens the coin.
- **Notification**: posted by PumpAlert with Stop and Open actions.
- **Lock-screen card**: full-screen intent (`USE_FULL_SCREEN_INTENT`) opens `PumpActivity` over the lock screen when enabled.
- **Sound rules**: "Loud" uses the alarm audio stream (`USAGE_ALARM`); otherwise the notification stream, which respects silent mode. Quiet hours suppress sound. Stop ends ringing and clears the card. Alert scoreboard reports 7-day accuracy.

## 8. Android app

Package `com.mintoosuite.terminal`, Java 17, flavors `full` (includes VPN) and `play` (no VPN, Play billing).

| Component | Role |
|---|---|
| `MainActivity` | Hosts the WebView, handles deep links from notifications (`mw_t`, `mw_b`, `mw_k`), permissions |
| `WebHolder` | Single WebView loaded through `WebViewAssetLoader` at `https://appassets.androidplatform.net/assets/index.html` |
| `Bridge` | `@JavascriptInterface` exposed as `MintooNative`. Every method takes a session token (`window.__mwTok`) and refuses calls without it. Covers Keystore secrets (`secSet`, `secGet`, `secMac`), service control, widgets, biometrics, app lock, permissions, TTS/speech, translation, billing, analytics and crash opt-in |
| `BotService` | Foreground service keeping MSAATB and alert scanning alive; status in an ongoing notification |
| `NativeAlerts` / `AlertWorker` | Background ticker scan for pump/dump alerts on all five exchanges |
| `PumpAlert` | Notification, alarm sound, lock-screen `PumpActivity` |
| `BootReceiver` | Restarts the service after boot and after package replace |
| `UpdateReceiver` | Handles `com.mintoosuite.terminal.PREPARE_UPDATE`: stops the service and closes the app cleanly before an update is installed |
| `RemAlarm` | Exact alarms for reminders and prayer times |
| Widgets | `BotWidget`, `GoldWidget`, `MwWidget`, `PrayerWidget`, `QiblaWidget`, `RemindWidget`, `LifeWidget`, `PlaceWidget`, `ToolWidget` |
| Helpers | `Guard`, `CrashHelper`, `AdsHelper`, `BillingHelper`, `PushHelper`, `TranslateHelper`, `TtsHelper`, `VpnHelper`, `NativeChart`, `NativeList`, `Overlay`, `Media` |

## 9. Update and install flow

```
 Termux installer
   1. back up project (tar.gz in ~/mintoo_backups)
   2. write files from embedded payload, verify BUILD marker
   3. commit and push to GitHub
   4. dispatch "Build signed Android app" workflow
          -> quality gate -> signed APK + AAB -> GitHub release
   5. poll releases, download app-release.apk, validate size/zip
   6. broadcast PREPARE_UPDATE (app closes cleanly)
   7. open the package installer
   8. reopen the app
```

If the quality gate or build fails, the installer stops and the installed app is left unchanged. See BUILD.md for details.

## 10. Known technical debt

- **Layered modules**: many windows are defined in the base and then wrapped or overridden by one or more later modules, and some behaviour is set by replacement pairs. This makes reading a single window's behaviour harder and makes module order load-bearing.
- **Anchor-based patches**: replacement pairs depend on exact text in the base; refactoring the base requires updating anchors.
- **Single large page**: one HTML file with large inline scripts; startup is managed by lazy loading of the search index and idle-time background checks.

**Plan**: consolidate each window into one module (base code plus its overrides merged) the next time that window is changed, and remove the corresponding replacement pairs. No big-bang rewrite; behaviour must stay identical, verified by the quality gate.

## Added in 3.5.0

- `LiveFeed.java` + `WsLite.java`: one thread per exchange (Binance `/market` streams, MEXC, Bybit, Bitget, OKX). REST seed, then WebSocket; list reads every 5 s as fallback and on mobile data. It detects moves (4% in 1 min, 7% in 3 min, 10% in 5 min) and early starts, and keeps a price map.
- Page hand-over: `liveSnap` gives every price in one call when the page becomes visible; `__n350` pushes open trades and the chart coin.
- `core350` script: price map, one signal entrance (`__sig350`), doubts to size (`__doubt350`), coverage list (`__cov350`), paper simulator (`__sim350`), proof (`__proof350`), exchange stop hand-off (`__stop350`), clock offset.
- Stops: `__autobot.mv` changes the stop order on the trade's own exchange and reads it back before the app shows it as moved.
- `hz350` script: parents are marked by the page (`data-hz`) in place of CSS `:has()`, which made the browser restyle the page after every change.
- `ui350` script: Alerts, Profile & Accounts, floating button choices. Window decorators run once at open time (`__sched.kick`).
- Tests: `tests/t350.py`, `tests/noname.sh`.

## Added in 3.6.0

- One owner for chart candles and price: `core350` (`__one360`, `kick`, `step`, `__more360`, `__age360`). Older feeds return at once while it is active.
- Alert landing: `tap360` sets `__land360`; every helper that restores a scroll position gives way for 4 seconds.
- `paint352` reuses a part only for the same kind of part, and drops fold marks when its heading changes.
- `spike360`: pump rule. `real360`: real money box, paper equity, reset, messages. `gear360`: layer list. `logo360`: logos from the assets. `tour360`: places. `unlock360`: unlock dates. `pane360`: split screen. `res360`: results. `head360`: header and shared styles.
