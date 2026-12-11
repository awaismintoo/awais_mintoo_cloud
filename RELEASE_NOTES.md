# MintooSuite 1.6

## New
- ⚙️ Advanced orders (paper money only for now), in Menu › Trading and at the top of Paper trading:
  - TWAP: your margin in equal slices over time (e.g. 5 slices, one every 2 minutes).
  - Scaled: equal limit orders between two prices; Long fills as price falls into them, Short as it rises.
  - Conditional: waits for a trigger price (above or below), then opens at market.
  - Take profit and stop loss by price, by $ PnL, or by ROI % (ROI = price move × leverage); shown as prices before you place.
  - Checks before placing: wrong-side SL/TP, a trigger that would fire at once, slices under $1. Orders cancel themselves after the hours you choose.
- Real exchanges get these only after paper testing and with your confirmation.

