# MintooSuite 1.7.2

## Fixed
- Prices going offline: a watchdog re-opens the live stream as soon as prices are 6 seconds old (before, a half-dead connection could wait 50–130 s). A Binance request-limit pause now only holds back heavy requests, never live prices.
- Home exchange buttons: same style as the welcome tile's round buttons (glossy circle, official logo, white name), drawn with no flicker, one smooth sideways row; "● LIVE" removed. Tapping Binance, MEXC or Bitget opens Markets on that exchange instead of the old scanner pages.
- Header: the sun / moon button no longer shifts the page by 8 px when the header redraws (that was the jumping in Real exchanges and Home).
- Real exchanges: the TEST-mode note is drawn with the window (no more appearing / disappearing) and explains why a LIVE key can still trade in TEST.
- MSAATB window: repeated notes removed in the same moment the list is drawn (no jump).
- Menu: lighter, flat tiles and smoother scrolling (background helpers no longer wake up on every price tick).

