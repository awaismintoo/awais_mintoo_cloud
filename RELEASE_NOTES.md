# MintooSuite 1.4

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
# MintooSuite 1.3.1

## New
- Pump & dump trade details: tap any trade in the MSAATB pump list for open/close time, exchange, entry, result in $ and R, best and worst point during the trade, extra entries, why it closed, exit style, scanner, and what to learn from it.

## Fixed
- Planned trades (worst −$90.57 against a best of +$8.97): the same price check as paper trades now protects them, and no single planned trade may lose more than 1.5× its planned risk.
- The floating LIVE TRADES box shows your own trades (Mine); MSAATB trades are only in its own 🤖 MSAATB tab.

# MintooSuite 1.3

## New
- MSAATB control (top of the MSAATB window):
  - ⛔ MSAATB kill switch: tap twice to close every MSAATB trade (pump & dump and planned, paper and real).
  - Performance: Sharpe ratio and maximum drawdown for pump & dump and for planned trades.
  - Exit style chosen by MSAATB itself: every pump trade is also followed with 3 other exit styles (target +2% like yours, quick +1%, +2% with break-even after +1%); after 30+ trades the best one over the last 60 runs the real exits.
  - Two scanners with their own switches, for your alerts and for MSAATB: 📡 Pump & dump scanner (the original) and 🛰 Advanced pump & dump scanner (5 exchanges, works with the phone locked). "MSAATB decides" drops a scanner whose trades lose while the other wins.
- Installer: real download percentage for the new app, and Ctrl+C cancels the update safely.

## Fixed
- Bullish / bearish moves (2% in 2 minutes, early candles) no longer open pump & dump trades; they are listed as trend signals.
- All 5 exchanges in the Advanced scanner use the agreed rule: 4% in 1 minute, 7% in 3 minutes or 10% in 5 minutes, only while the move is alive.
- Original-scanner pumps on Binance now also reach MSAATB.
- The update no longer hangs at "Installing…": the background service stays off while the new version installs.

# MintooSuite 1.2.2

## New
- The update shows a green progress bar with a percentage in Termux, from start to "Update complete".
- Next to the exchange chip on a chart, the other exchanges that list the same coin ("also MEXC · Bitget").

## Fixed
- Minimising the app or locking the phone no longer takes it offline: while the phone is on, live prices, alerts and MSAATB keep running (a small "MintooSuite running" notification shows this). Prices reconnect at once when you come back.
- Pump alerts received while the app is in the background now reach MSAATB too.
- Bybit and OKX are no longer said to list every coin; their real lists are checked.
- Leaving the full-screen chart puts the chart back in the middle of the screen.

# MintooSuite 1.2.1

## Fixed
- Search (Markets and Search markets) finds coins on MEXC, Bitget, Bybit and OKX as you type, and lists every exchange that has the coin (WARD, DGMA).
- Markets: under each Binance coin, the price and % change of the same coin on MEXC, Bitget, Bybit and OKX.
- Pump alerts follow the agreed rule (4% in 1 minute, 7% in 3 minutes or 10% in 5 minutes) and only while the move is still alive; slow 15-minute rises are no longer called pumps.
- Floating buttons (zoom, B/S tags, avatar, trade-box button) and the live-trades box stay below the top bar, so they can always be grabbed again.

# MintooSuite 1.2

## Fixed
- ▲ L / ▼ S pills (Paper money, by hand): every tap opens one paper trade at once. The tap sound and the Kill count come with the tap; no trade form in between. Kill closes paper trades at once.
- Wrong exit prices: when the Binance price was missing for a moment, a same-named coin on MEXC or Bitget was used (AZERO closed at 0.0212 against a 0.00184 entry, +$5,281). A jump of 30% or more must now be seen 3 times over 3 seconds before a paper trade uses it.
- The chart no longer swaps a slow or non-Binance coin for BTC; it keeps your coin and tries again.
- Binance IP ban: every Binance request (including the background scans) follows Binance's own request counter, slows down before the limit, and pauses completely while Binance asks it to wait.
- The page no longer jumps up or down by itself. After the phone was locked, the app minimised or closed by Android, you come back to the same window and place.
- Markets: the Binance, MEXC, Bitget, Bybit and OKX buttons now change the list, with that exchange's own price, change and volume.
- Pump pop-ups: Dismiss and Open chart work on the first tap; no pop-up for the coin already on screen; Open chart centres the chart.
- Phone Back goes back and leaves the trade box open (it has its own ✕).
- Home always opens the home screen you chose.
- Dragging the MSAATB avatar no longer opens its window.
- Click sound plays on finger-up for every button.

## Removed
- The green PAPER pop-up and badge on top of windows (real-money mode keeps its red badge).
- The "Take a short break" pop-up.

## Changed
- Every remaining "Baba" is now "MSAATB".

# MintooSuite 1.1.6

## Fixed
- Report command: Android 13 does not let Termux read files another app saved in Downloads, so the 1.1.5 report came without the app's part. The app now hands the report straight to Termux (no file is saved by the app at all).

# MintooSuite 1.1.5

## Fixed
- Lock-screen card: with the standard alerts the app always told the Android part that "Full-screen alarm" was off, so the big card never showed. It now sends your setting.
- Alert centre: notification rows keep one height (they flickered between two sizes on every redraw).

## New
- On-demand report for Termux: bash ~/mw_report.sh writes one zip in Downloads to attach in the chat. The app writes nothing unless you run it. No keys or secrets.

# MintooSuite 1.1.4

## Fixed
- MSAATB now receives MEXC pump alerts from the pump & new-coin watch ("X is pumping on MEXC futures"); before, only the Binance alert stream reached MSAATB, so it never traded MEXC pumps.
- MEXC real futures trading is no longer blocked: MEXC opened its Futures API to KYC-verified accounts (all pairs except the Innovation Zone).
- Pro dark chart: the chart's own white background is now dark in Pro (checked with real candles).
- Trading control centre: each exchange's error names that exchange (MEXC said "Binance refused"); the Binance key's LIVE/TEST mode is read from your real saved settings (it said TEST while on paper money); long messages stay inside their boxes.
- Menu opens at the top after you close the app (away more than 15 s); a quick app switch keeps your place.
- Pump & dump card shows "Skipped alerts (why)".
- Lock-screen card: declared to show over the lock screen and turn the screen on; the report now says when "Full-screen alarm" is switched off.

# MintooSuite 1.1.3

Build server fix: the one-tap check counted only trades still open; on GitHub's slower machine the paper trade (confirmed opened) could already be closed again. It now also accepts the app's own confirmation and notes what happened.

# MintooSuite 1.1.2

Everything in 1.1, plus:
- My capital: "Start at half risk" switch (first 10 real trades at half risk; off = full risk from the first trade, the default). The old 50 trades at 0.25% start is gone.
- Real money per strategy: "Allow now" (tap twice, at your own risk) lets a strategy use real money before it passes 30 paper trades at profit factor 1.3; Undo any time.
- Build server: automatic checks now run fully offline (live price connections switched off in tests), as they do on the developer machine.

# MintooSuite 1.1.1

Everything in 1.1, plus: the build server's one-tap check no longer fails when a different font moves the screen (1.0.4 and 1.1 made no app because of it).

## From 1.1

MintooSuite, developed by Muhammad Awais in collaboration with Claude by Anthropic.

## New
- My capital (Menu › Real exchanges & My capital): Pump & dump pot ($200) and Planned trades pot ($100, shared by trend, grid and scalp), both editable; "Mine" amount MSAATB never uses (Money wall); risk per trade 1% / 2% (default) / 3%; leverage default 5×, adjusted per trade between your lowest (2×) and highest (10×) and lowered whenever liquidation would come before the stop; daily loss limit per pot (6%); profits compound inside each pot.
- MSAATB overview: the MSAATB window starts with trading, bills and calendar from all your windows. It only reads; you act with one tap. Ask MSAATB AI "my day" or "what is due".
- "All MSAATB (paper)" line adds planned and pump & dump results.

## Fixed
- Pro dark chart: the chart itself is now drawn dark (the old colour filter did nothing on some phones).
- The two MSAATB score cards are labelled: "Planned trades" and "Pump & dump".

## Changed (MSAATB planned trades review)
- Winners run longer: the early exit starts only after +2R and reads 3-minute candles.
- Coins whose 1-minute candle was bigger than the stop are skipped (gap risk); trades follow the 12-hour trend only.
- Real money goes only to a strategy whose own last 30 paper trades reached profit factor 1.3.
- Real orders size for slippage (pump trades 1.6×, others 1.15×), so actual losses stay near the chosen risk.

---

# MintooSuite 1.0.4

MintooSuite, developed by Muhammad Awais in collaboration with Claude by Anthropic.

## Fixed
- The dark message box no longer appears over other apps. It is now off by default; switch it on in Settings › Alerts, notifications & sounds › Floating box over other apps.

## New
- Baba ideas (10m + 15m agree): Off, In the app only (default) or Quiet notification.
- Pop-up notifications switch: on = messages drop down from the top; off = they wait quietly in the notification shade. Pump & dump alerts are never affected.
- Menu › Real exchanges is now the single switch for real money. MSAATB places real orders only on ticked exchanges, for every trade type; otherwise the order is skipped, kept on paper, and the reason is shown. The separate exchange chips inside MSAATB became a read-only line that opens Real exchanges.

---

# MintooSuite 1.0.3

MintooSuite, developed by Muhammad Awais in collaboration with Claude by Anthropic.

## Fixed
- MSAATB now trades pumps and dumps alerted by MEXC, Bitget, Bybit and OKX. Before, the 1-second confirmation read the price only from Binance, so coins alerted by other exchanges were always skipped ("move did not continue 1 s after the alert"). The confirmation and the trade management now read the price from the exchange that alerted (futures first, then spot).
- Every MSAATB pump & dump trade shows its exchange.
- Android app build: one automatic check waited a fixed 6 seconds and failed on GitHub's slower machines; it now waits until the trade appears (tested 4x slower).

## Changed
- Fast entries use a stop sized to the coin's recent volatility (1-minute ATR, between 0.6% and 2.5%) instead of a fixed 0.8%, with the same dollar risk per trade.
- "Pump mode" is now called "Pump & dump mode".
- New automatic check: a MEXC and a Bitget pump are entered, managed and closed with their own exchange's price.

---

# MintooSuite 1.0.2

MintooSuite, developed by Muhammad Awais in collaboration with Claude by Anthropic.

## Fixed
- The Android app is built again: the automatic quality checks on GitHub could not prepare their test copy of the shipped app, so no app was made for 1.0.1. The checks now run on the shipped app itself (all 9 pass) and are retried once if a check fails.

---

# MintooSuite 1.0.1

MintooSuite, developed by Muhammad Awais in collaboration with Claude by Anthropic.

## What's new
- The version is shown as MintooSuite 1.0.1 in Menu › About and at the bottom of pages.
- Problem log: one place for every problem the app noticed, with a Send error report button (WhatsApp or e-mail; no keys, passwords or balances included). Also reachable from Settings › Problems & support.
- Settings › Permissions lists only permissions the app uses; every row opens the right phone setting. Pictures are picked with Android's own photo picker, which needs no permission.
- Pump and dump alert sound keeps ringing while any pump or dump notification is in the panel and stops when none is left (swiped one by one or Clear all), when the big card is dismissed, or when that coin's chart is opened.
- The background notice simply reads "MintooSuite".
- Credit line in About, Credits and Legal.

## For developers
- Automatic quality gate: every Android build runs the test suite first; no app is published if a check fails.
- Engineering documentation in docs/ (architecture, build, features) and a full CHANGELOG.md.
- Rollback: `ROLLBACK=1 bash mintoo_FULL_APP.sh` restores the previous version and rebuilds it.
