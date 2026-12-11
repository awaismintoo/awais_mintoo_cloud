## 1.4 (build 712)
## New
- Cleaner menu: 6 fixed groups (Start & help, Trading, Pakistan Business Hub, Lifestyle, Learn & study, Settings & account), Expand all / Collapse all, no "More" catch-all, no duplicates (merged screens open as tabs).
- Settings › 👁 Show or hide floating buttons: Pump TV, trade box button, Long/Short pills, B/S tags button, full-screen button, Kill button.
- Charts: Supertrend shading and indicator value legend (switch in the indicator row).
- Home: Analyst replaces the old signal feed; scanner and Command Centre tiles removed from Home.

## Fixed
- Minimise and come back (within 5 minutes): the same window, coin and scroll place return, even if Android restarted the app in the background. Close with Back and open again: Home.
- Chart page flickering / jumping while scrolling (a long finger flick is no longer pulled back).
- Long/Short pills show only on chart windows; tapping them fast no longer opens the keyboard.
- Pump TV hides itself when no pump is live.
- "No open trades" no longer repeats in the MSAATB lists.
- No more "Master kill switch: 0 of 0 closed" notifications.
- Real exchanges: a clear banner when an exchange is in TEST (practice) mode.
# Changelog

MintooSuite, developed by Muhammad Awais in collaboration with Claude by Anthropic.

Internal build numbers are listed for reference.

All notable changes to this project are documented in this file. The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [1.3.1] - 2026-12-11 (build 711)
### Added
- Pump trade details with MFE/MAE and advice.
### Fixed
- Planned trades: price guard in tk2, 1.5R loss cap.
- Live trades box excludes MSAATB unless its tab is chosen.

## [1.3] - 2026-12-11 (build 710)
### Added
- MSAATB control card: kill switch, Sharpe, max drawdown, self-chosen exit style (shadow exits A/B/D/E), scanner switches (hand / MSAATB / auto).
- Installer real download % and Ctrl+C cancel.
### Fixed
- Trend moves kept out of pump mode.
- Native 5-exchange scanner rule 4/7/10 + alive (gave back a third).
- Classic Binance pumps reach MSAATB.
- Install hang: BotService refuses restart for 10 min after PREPARE_UPDATE; guard timer reset.

## [1.2.2] - 2026-12-11 (build 709)
### Added
- Installer progress bar with percentage.
- 'also on' exchanges chip on charts.
### Fixed
- Background keep-alive (service started, streams kept open, instant reconnect).
- Native pump alerts forwarded to MSAATB in the background.
- Bybit/OKX listing check from real ticker lists.
- Chart re-centred after full screen.

## [1.2.1] - 2026-12-11 (build 708)
### Fixed
- Search across all 5 exchanges as you type.
- Other exchanges' price and % under each coin in Markets.
- Pump alerts: 4%/1 min, 7%/3 min, 10%/5 min, only while the move is alive.
- Floating buttons and live-trades box clamped below the top bar.

## [1.2] - 2026-12-11 (build 707)
### Fixed
- One-tap pills open one paper trade per tap at once; Kill closes paper trades at once.
- Price check stops wrong exit prices from another exchange (AZERO).
- Chart never swaps to BTC.
- Binance request limiter (main thread and scan workers) against IP bans.
- Scroll guard; same window and place after lock, minimise or restart.
- Markets exchange buttons build each exchange's own list.
- Pump pop-ups: first-tap Dismiss / Open chart; none for the coin on screen.
- Back keeps the trade box; Home always opens your home screen; avatar drag no longer opens its window.
### Removed
- Green PAPER pop-up/badge; take-a-break pop-up.
### Changed
- Baba renamed MSAATB everywhere.

## [1.1.6] - 2026-12-06

### Fixed
- ReportReceiver (broadcast result text, base64) replaces the Downloads hand-over; mw_report.sh decodes it. MainActivity mw_export removed. Build 706.

## [1.1.5] - 2026-12-06

### Fixed
- zz_alert545 push(): scanner-off branch sent full:false; now the user's setting. .nt-c fixed height in alert centre. Build 705.

### Added
- mw_export intent + window.__mwExport + mw_report.sh; installer keeps its log.

## [1.1.4] - 2026-12-06

### Fixed
- MEXC watch alerts feed MSAATB (window.__pa643alert from fire()); MEXC realAllowed block removed; Pro DK0 dark; bal581 exchange names, real cfg for Binance spot signing, wrap; menu scroll reset after 15 s away; skipped list in pump card; PumpActivity showWhenLocked/turnScreenOn, diag when full-screen alarm off. New t114 check. Build 704.

## [1.1.3] - 2026-12-06

### Fixed
- one683t accepts the app's 'Paper LONG/SHORT opened' confirmation (CI showed the trade opened, then not in the open list). Build 703.

## [1.1.2] - 2026-12-06

### Added
- Half-risk start option; per-strategy real-money override (own risk). Build 702.

### Changed
- 0.25% for 50 trades start removed. Tests run offline (WebSocket stub in make_hook and one683t); one683t prints a diagnosis line when it fails.

## [1.1.1] - 2026-12-06

### Fixed
- Gate one-tap check: reports what the tap hit and taps the button itself if another layer was on top on the build server (1.0.4/1.1 APK builds stopped there). Build 701.

## [1.1] - 2026-12-05

### Added
- My capital pots, Money wall, risk and leverage rules, daily loss limit per pot; MSAATB overview of all windows; combined MSAATB result line. Build 700.

### Fixed
- Pro dark chart drawn by the chart (no CSS filter); score cards labelled.

### Changed
- Planned trades: later trend exit, gap-risk and 12-hour trend filters, per-strategy real-money gate, slippage-aware real sizing.

## [1.0.4] - 2026-12-05

### Fixed
- Floating overlay box over other apps is off by default (Settings switch added). Build 699.

### Added
- Baba ideas display setting (off / in app / quiet notification); Pop-up notifications switch; quiet notification channel (Android).

### Changed
- Real exchanges selection is the single source for all MSAATB real orders; exchange chips in MSAATB replaced by a link.

## [1.0.3] - 2026-12-05

### Fixed
- MSAATB pump & dump trades on MEXC, Bitget, Bybit and OKX (prices from the alerting exchange for confirmation and management).
- Exchange shown on every pump & dump trade.
- Quality gate: tap check waits for the trade instead of a fixed 6 s.

### Changed
- Volatility-based stop (1-minute ATR, 0.6%–2.5%) for fast entries, same dollar risk.
- "Pump mode" renamed "Pump & dump mode".

## [1.0.2] - 2026-12-05

### Fixed
- Android builds: the automatic quality checks now run on the shipped (minified) app through a built-in test access point, use the standard Python setup on GitHub, and retry once; the Android app is produced again.

## [1.0.1] - 2026-12-05

### Changed
- Version shown as "MintooSuite 1.0.1".
- Error report moved into the Problem log.
- Credit line added in About.

### Fixed
- Unused "Photos and files" permission row removed from the permissions list.

### Removed
- Separate beta app option removed (one app only).

### Added
- Release notes, changelog, rollback command and engineering documentation.

## [1.0] - 2026-12-05

Summary of builds 693–695.

### Added
- Automatic quality gate on GitHub: tests run before every build, and no app is produced if any test fails.
- Version label "MintooSuite 1.0" shown in the app.
- One-tap error report in Settings › Problems & support.

### Changed
- Installer closes MintooSuite cleanly before an update (new update signal; the previous stop commands were ignored by Android), waits for installation, then reopens the app so bots and alerts resume as before.
- Bots that were stopped remain stopped after updates.
- Help and search titles cleaned: no build numbers or developer notes.
- Background notice now reads simply "MintooSuite".

### Fixed
- Pump alert sound stops when no pump notification remains (swiped one by one or cleared together).

## Builds 679–692 (05 Dec 2026)

### Added
- Pump and dump alerts on all five exchanges (Binance, MEXC, Bitget, Bybit, OKX), with the scanner off (proven rule) or on; the background check always runs.
- MSAATB pump mode: 1-second check, up to two additional entries, six coins at once, pumps and dumps.
- MSAATB real trades on MEXC, Bitget, Bybit, OKX and Binance, on the exchange that raised the alert.
- MSAATB trades the turn (switch in the pump card, on by default).
- Live P/L lists all five exchanges.
- Pump TV list of the day's pumps.
- "Display over other apps" permission (MintooSuite now listed in phone settings).
- Settings › Permissions with status and one-tap links to phone settings.
- Pump alerts resume automatically after an update or restart (bots stay off; no bot trades in alerts-only mode).
- Kill switch hint when only MSAATB trades are open.

### Changed
- MEXC spot pumps use the established rules; the separate MEXC spot check was later removed because it produced false pumps on low-quality coins.
- Pump TV waits 4 seconds and shows the confirmed direction; moves that do not continue are not shown.
- Pump TV placed below the header, reaches the top, shows coin names only and can be dragged from anywhere.
- Screens update only what changed (MSAATB, chart, spot, wallet, results); the chart keeps its drawing.
- Home shows seven buttons with final names (MSAATB, Reminders, Free library, Risk, News, Rates, Signal feed), updated in place.
- Chart layout: LIVE line, then Chart / Info / Data / Audit / Pro tabs, then the time row; the time row stays fixed while scrolling.
- Alert centre names MSAATB throughout; one MSAATB icon; MSAATB Home icon is a matching circle.
- LIVE/OFFLINE dot shown beside the logo; title dot removed.
- Round blue information button everywhere, drawn as an image beside the coin name.
- Settings reorganised into folding sections, with pop-up and price-chip switches; renamed "Settings".
- Kill switch counts only the user's own trades, appears at once and plays a sound on touch.
- Pump alarm and lock-screen card last up to 30 minutes unless the move fades or the alert is dismissed.
- Pump sound rings until the notification is swiped, the card is dismissed or the coin is opened (Android checks every second).
- Alerts-only notice is silent and minimised (no status-bar icon, no bot buttons).
- New-version tile removed from Home; a small note beside the build number replaces it.
- Duplicate "Market compare" tile renamed "Exchange hours".
- Pro switches on finger lift; pills beep only on a real tap, not a drag.

### Fixed
- One tap opens exactly one trade; chart Long/Short always opens the trade box.
- MSAATB trade list opens on tap without freezing and flags a bad-price XMR loss.
- Skipped list has a fixed height; Pump TV never covers the window name or live dot.
- A chart showing another coin's candles reloads the correct coin.
- No scroll bounce on Home; MSAATB spot card stays in place.
- MSAATB page no longer jumps near the bottom (height never shrinks while viewing).
- In-app sound stops when the app leaves the screen; the phone alert repeats until swiped; pump sound stops on opening (8 seconds maximum in the app).
- One click sound per tap; Kill also plays a sound.
- Currency chip opens its list; MEXC futures open the full chart; smaller volume gap.
- Trade box no longer jumps on tab switch or when the coach is shown.
- Pro button responds to taps; Back from "Why?" returns to the chart.
- Repeated Binance badges removed; crashing-coin chart no longer flickers.
- "Stop bots" keeps alerts running; lock-screen card opens directly.
- Performance cleanup in three steps: less background work on the MSAATB screen and chart, animations paused in the background, three hidden loops that re-styled the whole page removed, screen watchers no longer woken by unchanged values, header and navigation sizes written only on change, faster start on slow phones.

## Builds 626–678 (04 Dec 2026)

### Added
- Edge-to-edge layout under a fully transparent phone status bar (new Android app).
- One compact top row: back, live dot with window name, search, profile, menu.
- Real exchanges window: select exchanges, LIVE/TEST mode, live balances, minimums and MSAATB advice.
- Trades TV split screen: 12 live tiles, auto-added trades, extra coins, mini charts; linked with Split screen.
- MSAATB AI window with face, English/Urdu and speech switch; modern chat with bubbles, rounded input and suggestion chips.
- MSAATB face: glowing eyes, moving lips, blinking; resizable 45–170% by double-tap; reaches every corner.
- MSAATB speaks about the coin on screen in a bubble (English/Urdu, voice or text).
- MSAATB step-by-step guidance on charts (side, entry, stop, target, size, risk) and on business, deals, bills and lifestyle screens.
- Guidance (bulb) panel for each screen.
- MSAATB profit graph: equity line, win/loss bar, best/worst trade, profit factor.
- MSAATB desk panel: equity, today's P/L, open risk and per-strategy health.
- MSAATB desk benchmark: MSAATB versus holding Bitcoin versus the top five coins.
- MSAATB pump mode (paper card, then live engine v2): 3m/5m/15m confirmation, volume burst, late/fading move skip, order book check, ATR stop, break-even, trailing stop, time stop; rides the move until it halts or reverses.
- Pump mode reads live prices directly, checks open interest and the long/short crowd, and pays funding in paper like real futures.
- Pump mode circuit breaker, 5-second move confirmation and 90-minute coin cooldown; stop-fill guard.
- Real-money pump switch (two taps, requires MSAATB real money to be unlocked).
- Bullish/bearish early-candle engine feeding pump mode.
- Floating Pump TV with totals; resizable; hides when nothing is live.
- Price chip with a choice of 22 currencies (PKR, INR, AED, SAR, EUR and others); coin price in USD and rupees on charts.
- Binance-style chart tabs: Chart, Info, Data, Audit (live risk score); optional Pro dark chart style.
- Trade summary filters (coin, size, date, paper/real).
- Spot Buy/Sell with MSAATB advice in My spot holdings; spot trading guide for every exchange.
- Real Binance trades receive an exchange-side trailing stop and a backup stop (protected with the phone off).
- Pump-alerts permission card (full-screen alerts, exact alarms) with one-tap fix.
- Pump auto-trade paper benchmark (off by default).
- Master mute (by duration or hours), option to hide or fade dark popups, click sound with volume.
- Light mode with no screen timer faster than 0.3 seconds (automatic on 4 GB phones).
- Reset chart button.
- Draggable zoom, B/S tag switch, Recommended bar, trade box button and MSAATB avatar, each with show/hide (Look & mode › Floating buttons).
- Deals: online offers for any brand, typing suggestions, saved searches, suggestions by category, nationwide start, offline searches.
- DC rate lists per city: official page, saved photo with date, markets and online ordering.
- Wallet tabs; offline stories and cartoons.
- Markets real-time percentage bars and mini charts on every row.
- New Modern and Clean light looks.
- Manual real-money unlock.

### Changed
- Baba AI, Baba signals and Chief renamed MSAATB; MSAATB is the single guide (wandering Baba head removed).
- One design system (cards, buttons, chips, inputs, notes) in every window; calm flat cards, one font scale, one colour system for light and dark; glass top and bottom bars.
- MEXC, Bitget, Bybit and OKX use the same modern market list as Binance (old exchange page kept under "More").
- Market view for MEXC/Bitget shows only that exchange's coins and labels.
- Markets rows aligned with a green/red bar showing each coin's move.
- Modern Menu grid with neon section tabs, pinned search and close; calmer Home hero.
- Header revised: logo with MintooSuite name and live dot, centred window name, compact search.
- Strategies re-tune themselves; MSAATB assigns trades only to earning strategies.
- Every pump or dump MSAATB detects also raises an alert (card, Pump TV, phone), at most once per coin per 10 minutes.
- Alerts: one per coin per 3 minutes across exchanges, none for the coin on screen; one alert card per coin, at most one per 30 seconds; alerts only for coins above $10M daily volume; thin markets get a warning, not a block.
- Pump TV shows real pumps only; bullish/bearish signals come from MSAATB only.
- With the scanner off, only proven alerts are raised; alerts are independent of the scanner switch.
- Phone pump notification lasts until tapped (60 minutes) and lock-screen card 10 minutes.
- MSAATB pump trades send phone notifications on open and close.
- All bots stop before an update installs and resume afterwards; the background run and MSAATB restart automatically.
- Trade Pro and wallet notes fold to one line; trade box offers three looks and transparency.
- Grocery official prices converted to the app's pack size (Atta 10 kg had shown the 20 kg price).
- App returns to the last screen (within 30 minutes); prices refresh instantly on return.
- Backup password requires 8+ characters with capital, number and symbol.
- Click sound on by default and only on real taps.
- Windows look removed.

### Fixed
- Alert tap opens the coin's chart, centred, even from a closed app.
- Back remembers the previous coin and no longer opens a second chart window.
- Back that only closes a cover window no longer changes the screen.
- Alert sound stops on opening the app or after 20 seconds; lock-screen card closes by itself.
- No sounds from inside the app while in the background; background alerts reach the notification bar on older Android parts; no invisible sounds when notifications are blocked.
- No popups for paper MSAATB trades.
- OFFLINE shown correctly in airplane mode.
- Control-centre values no longer overwritten by trade forms.
- IESCO page no longer opens at start.
- Kill switch acts only on a short still tap (dragging is safe) and reports "No open trades" when empty.
- MSAATB window no longer jumps (autopilot card is now part of the window).
- Chart stuck on Loading reloads or explains after 9 seconds; full-width chart; one chart per coin.
- Moved zoom and B/S buttons stay in place and appear only on charts.
- News tapes scroll smoothly again.
- Coin details chart restored for MEXC/Bitget spot coins (e.g. FACT, EMYA).
- MSAATB paper stops fill like exchange stops (no more large single losses).
- Chart Reset crash fixed; charts open centred.
- My results hand-trade total matches the trade box; every hand trade counted (older than 3,000 kept as totals).
- Phone "Stop bots" stops bots again; "Stop other bots" keeps MSAATB running.
- Hang fixed: pump trade list loads 60 at a time and is always closable; all chart times (3m to 4h) restored.
- Old "WINDOWS / MENU" header flash during startup removed.
- Strip under the bottom bar matches the page colour (Android part).
- No colour flash when touching to scroll; MSAATB no longer speaks by itself.
- Help and search updated for the newest features.

## Builds 573–625 (28 Nov 2026)

### Added
- Real MEXC futures trading through the official api.mexc.com endpoint: open with stop and target, positions list, Kill closes MEXC positions, private live connection for instant fills.
- MSAATB autopilot with a daily real-money allowance: within it MSAATB opens trades by itself, above it MSAATB asks; stop-loss always on; every decision logged.
- MSAATB asks before every real order; real Binance spot for MSAATB spot holding.
- Problem recorder in the Log (taps, jumps, flicker, stale prices, errors, freezes); every closed paper trade logged and checked against History.
- All prices over one live connection (MEXC all tickers, Binance all mark prices) with a single-request fallback.
- Trading control centre shows Spot, Futures (USDT and USDC) and Funding for every exchange, and the dollar result of stop and target for two editable trade sizes ($50, $100).
- Exchange readiness indicator for real orders, with the reason when not ready.
- Bybit and OKX LIVE/TEST switches (testnet/demo keys) with clear mismatch messages.
- Own trades shown on every chart as B/S tags with results; "My trades" switch and adjustable transparency.
- Ideas › Wait for entry: waiting order with entry, stop, target, leverage and margin; opens at entry, managed by MSAATB, cancels after 4 hours or if the stop is hit first.
- One Kill settings panel (Home, Menu, control centre) with check boxes and Confirm.
- MSAATB Coach presenter on every screen (explains the screen in Urdu; show/hide in Look & mode); explains every refused trade.
- Spot holdings: total value, profit, sell plan, rising coins and gold.
- Bills checked every 6 hours with notifications; vehicle token tax estimate (Islamabad/Punjab FY 2026-27); Reference No / Customer ID tabs; 12 months of bills kept.
- Trade form: warning when the idea points the opposite way, weak-plan warning, live dollar line (position, stop, target, reward:risk).
- One 3D and 360° window with three tabs; speaking guide and talking presenter in 360° places.
- MintooSuite listed in phone Settings › App languages (English, Urdu).
- Exchange keys accessible from Profile › Connections.
- Deals board works offline from saved deals.
- Licence-code box restored in the phone app; Google Play payment shown only in the Google Play version.

### Changed
- Kill and Master kill switch close everything except MSAATB with one tap, close all exchanges at the same moment, finish in about a second, and also cancel trade taps still waiting.
- Long/Short pills trade in one tap from any screen; holding opens the full form (never without a stop); rapid taps are queued.
- Chart Long/Short trade in one tap and open the trade box on every chart; holding opens the Trade Pro ticket.
- Trade form keeps the user's control-centre values for Long and Short; the MSAATB plan is one swipe away.
- One-tap trades open with the largest allowed amount instead of refusing; refused trades show exchange limits and the exact reason.
- Trade box P/L follows the live price of every exchange and includes closing fees (matches History).
- MEXC futures moved to the new official API domain api.mexc.com (contract.mexc.com retired January 2026).
- Modern look app-wide (soft background, rounded cards, glass top bar, press effect) without changing sizes or positions.
- Older phones (4 GB / 4 cores) run screen helpers half as often; trading timers unchanged.
- Update buttons request the new APK through WhatsApp.
- Trade box always closed when the app opens on Home.
- Older wallets re-locked with 600,000 rounds on next unlock (same recovery words, fingerprint kept).
- Recommended and Linked bar folds into one button; fold arrow draggable and kept on screen.

### Removed
- Duplicate Exchange keys tile in the Menu.
- Trade box pull-to-refresh (it fired while scrolling); later restored with a clear long pull.

### Fixed
- Pump and dump alerts carry the exact exchange and coin (single-letter coins supported); tapping one opens that coin's chart from any window.
- Confirm bar tappable again; Back and outside taps close the trade form without opening what is underneath.
- Trade box no longer jumps between sizes, fits its content and keeps each list's position.
- Chart no longer jumps (fixed-height P/L and info lines); BUY/SELL tags only on finished candles.
- Long/Short pill no longer opens the coin picker; one-tap mode can no longer get stuck off.
- Stop and target boxes keep typed values; recommended stop and target are filled correctly.
- History "1 trades" display fixed.
- Phone Back closes 360° views and popups instead of closing the app; 360° launcher taps no longer fall through to Permissions.
- Trade details "Move so far" uses the same live price as the trade card.
- Mode LIVE stays LIVE after Save.
- Pasted keys remain when switching apps; connection test checks the real saved key.
- Opening another coin from a chart works again; the biggest pumps alert again.
- Urdu voice: tries several installed voice engines; download prompt at most once a day.
- 3D tour speaks on phones and no longer shows blank in full screen.
- IESCO bill: official page opens with the reference number (site now requires a picture code); no false "not found" for real bills.

## Builds 538–572 (27 Nov 2026)

### Added
- MSAATB Command Centre: state, open trades with advice, market mood, Bitcoin, weather, date, next prayer and reminder, best ideas, controls, Kill switch; Home tile.
- One-click Render deployment (paper money until keys are added).
- Alert centre: pump and dump alerts on Binance, MEXC, Bybit, Bitget and OKX from 1/3/5-minute moves, working with the app closed and phone locked; full-screen card and repeating sound; quiet hours.
- Alert scoreboard: every alert checked 15 minutes later against real prices (accuracy, average run).
- MSAATB spot holding (paper): buys coins in daily uptrends on Binance or MEXC spot, at most five, no leverage, stop −15%, trailing from +20%, partial profit at +50% and +100%.
- MSAATB pump/dump scalping (paper): 2.5%+ in 3 minutes, +1.5R target, 10-minute time stop.
- MSAATB learning: rests losing coins, pauses after three losses, rests methods that win under 3 of 10.
- MSAATB safety: each open trade priced from its own exchange every 3 seconds, alert if no price for 30 seconds, early loss cut, stop at most half-way to liquidation, trailing stop past +1.5R.
- Master kill switch closing Bitget, Bybit and OKX positions and orders when keys are saved.
- Trading control centre: default leverage, stop, target, margin, paper wallet, real balance per exchange.
- Trade form plans (Ideas plan, MSAATB plan, Standard), swipeable and editable.
- Daily loss limit, drawdown stop, per-trade and total money limits; over-limit popup.
- Four modes: Trading, Business, Lifestyle, All in one; Trading level Simple / Pro.
- Calendar with Hijri adjustment and multiple calendars (Bikrami, Shamsi, Chinese, Saka, Hebrew), holidays, moon phase, converter; events and reminders with alarms that ring with the app closed.
- Modern compass with heading, height, pressure, bubble level, sun direction, declination and Qibla vibration.
- Compare anything (offline catalogue of phones, cars, bikes); bills by reference number with printable copy and due-date reminder; Simple/Advanced calculator.
- Brands: order online, outlets near me, today's sale; Market hub search by brand name.
- Modern phone widgets with buttons (MSAATB Centre, Trades, Kill switch).
- 3D presenter with guided tour and voice; 360-degree 3D launcher; 360° places with real 360° photos, VR view and offline save.
- Tourism and sports hub (14 destinations, scores, grounds near me).
- Search with quick chips, recent searches, suggestions, spelling tolerance, live coins, places and brands.
- Storage & SD card window; "Today's offers"; pictures saved in Download/MintooSuite/Pictures.

### Changed
- Coin labels say Binance only when Binance lists the coin; MEXC and Bitget perpetuals carry their own exchange name.
- Charts load candles from MEXC, Bybit, Bitget or Gate instead of hanging on Loading.
- Home market heat tiles refresh every minute in place.
- One modern look everywhere; window bottom row folded into one small button.
- Kill switch works with one tap and never touches MSAATB.
- Pump/dump alerts restricted to fresh moves (2.5% in 1 minute, confirmed on 3 minutes); late alerts dropped.
- Top button is Menu again; Settings (top right) opens the single settings page.
- App name: "MintooSuite, Trading, Business and Lifestyle Suite".
- Listen buttons become Stop while reading; app reports missing Urdu/Arabic voices.
- Dark mode smooth on low-memory phones (heavy blur off).

### Fixed
- Build 540's installer could not save to GitHub, so the Android app was built from old code; every file is now saved.
- Real live prices for MEXC, Bybit and Bitget coins (P/L had stayed 0).
- Master stop and Kill switch close paper trades at the newest live price.
- Stop-loss fills at the stop on fast pumps, not liquidation; paper gaps never lose more than the margin.
- Home and other windows no longer break after Master stop.
- Alerts checked against the live price (no wrong-direction alerts).
- Duplicate Baba windows and repeated tiles shown once.
- Near me details and pictures fixed; Free library opens again.
- Binance testnet balance labelled TESTNET.
- News tapes keep moving with "Remove animations" switched on.

## Builds 536–537 (21 Nov 2026)

### Added
- MSAATB full control of manually opened trades (replaces stop/target, closes when analysis turns against the trade; manual close still possible).
- MSAATB package in Downloads/MSAATB: Exness MT5 EA, Python engine for Binance/OKX/Bitget/Bybit (MEXC added later), JavaScript library.
- 3D 360° virtual tour with presenter.
- Trade Hub rebuilt (copy-trading leaderboards, scorecard, notes); sector heat map on Home; Business Suite.
- Trade coach advice (what to take, wait for, avoid; when to hold, protect or close) and a study coach.
- CV builder (three designs, writer, save/print PDF).
- Bot duel: MSAATB versus grid, DCA and holding; MSAATB versus top bots table.

### Changed
- Encyclopedia answers for general questions; typing box always open.
- Details merged into Offline downloads.
- Faster news tape; off-screen tapes skipped; purchase check every 60 seconds.
- Large text sizes wrap without sideways scrolling; tighter Firestore rules.

### Fixed
- Trade box opens again.
- MSAATB start failure in a test build fixed before release.

## Builds 520–535 (up to 20 Nov 2026)

### Added
- Live turn-by-turn navigation with spoken directions (English, Urdu and more), alternative routes, closures, offline routing and saved routes.
- Dramas (official Pakistani channel episodes, news, classics, Turkish in Urdu); Indian, Turkish and Iranian dramas; series and seasons.
- Downloadable background music (free CC and public-domain tracks).
- Holidays by country and province/region with details; upcoming holidays list.
- Explore around me: nearby services as named map pins; emergency calls and location sharing; errand planner; parked-car finder.
- Bills and life reminders (bills, rent, fees, licences, CNIC, passport, medicine) with notifications.
- My numbers and documents with copy, official link and reminder.
- Compass and Qibla with altimeter; Qibla and Location widgets; satellite and live-traffic map views.
- Deals board (shop and restaurant offers, offline, auto-expiring, on the map).
- Place pages (pictures, history, details, nearby, directions); voice search; Accessibility options.
- Encyclopedia (Wikipedia English/Urdu, offline packs); Compare anything (up to 4 items).
- Free library (books, audiobooks, Urdu poetry and novels, newspapers, magazines, children's shelf).
- Details for films, dramas, songs and books (cast, crew, reviews, pictures, offline).
- Study: offline lessons per subject and level; textbook boards for all Pakistani provinces and worldwide.
- MintooSuite Auto Bot (paper): regime-switching grid/trend bot with 1% risk, three-tier stop, daily kill switch −3%, drawdown stop −10%, realistic costs; real money locked until the paper record passes.
- Auto Bot autopilot and amount box (50–1,000,000 USDT paper); later real money on Binance, Bitget, Bybit and OKX futures under strict safeguards.
- Trading Rule Book window with live rule checks on Ideas and Signals.
- My results, Market mood gauge, three new phone widgets, Free & legal media by region.
- Shock guard and similar past setups under charts.

### Changed
- Every open trade shows its exchange; MEXC/Bitget/Bybit/OKX charts zoom and pan like Binance.
- Smooth screen transitions without flicker; chart uses one live feed.
- No API keys required anywhere; "near me" lists open inside the app.
- Menu reorganised into 12 groups, duplicates removed; Nebula design.
- 30-second start (one-tap agreement, guest entry, permissions only when needed).
- One bot (MSAATB): previous Practice, Real, Paper and Grid bots retired and their trades handed over.
- Stricter real-money pass-mark (20 trading days, 25 confirming trades), first real trades at reduced risk, isolated margin enforced.
- API secrets signed on the device and never returned to the page; PIN for real money.

### Fixed
- Google Play compliance: Billing Library 8, Play-only payments and updates in the Play version.
- Security: licence codes tied to signed-in email, area-level locations, stricter Firestore rules.
- Exchange tags follow the row; paper trades remember their exchange.
- Android app builds again (build 532 contained an outdated Android folder).
- Lock screen no longer causes freeze repairs or restarts; notifications can be cleared.
- Full account deletion including posts, photos, chats, reviews, deals and comments.

## Builds 495–519 (undated, before 20 Nov 2026)

### Added
- Store-policy fixes: in-app Play billing, AI report and consent, posting rules, report/block reviews, full account deletion; credits and licences window; privacy policy and delete-account page.
- Weather from MET Norway; official weekly prices from PBS (17 cities) with fair price range and where to buy; fruit and vegetable rates; word of the day.
- Daily hadith in Urdu with reference, Hadith window (offline and online books), translations in nine languages.
- One search for the whole app, then trusted websites.
- 56 public topic pages, sitemap, IndexNow and direct window links.
- Free legal forex (central-bank rates) and oil prices (U.S. EIA).
- Land units and converter; eight new place types; History overall summary.
- Tourism & sports window; live events per city.
- Clean design with Auto/Light/Dark; line icons; loading placeholders; price change flashes.
- Real photos on items (Wikimedia Commons, Openverse fallback, family-safe filtering), Photos gallery, reviews and offline advice.
- MintooSuite "M" logo as app icon, website icon and header logo.
- Offline dictionaries (English, English–Urdu thesaurus, medical, trading, business); Roads & traffic; in-app maps.
- Namaz and Azan timings, Azan widget, Calendar window; bots on gold, forex and indices with track record.
- Maps with layers and downloadable offline maps; free photo editor.

### Changed
- Protection: copyright notices, minified code, updated licence.
- Faster start; "For you" ordering; full Urdu screens.
- Smoother scrolling and lighter animations.
- Administrator tools hidden and switched off automatically after 5 minutes.

### Fixed
- App reporting "offline" while the internet worked.
- Weekly official price reader handles new PBS file names and number formats.
- Photos, places and downloads retried through Android when blocked.
