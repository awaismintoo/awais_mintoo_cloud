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
