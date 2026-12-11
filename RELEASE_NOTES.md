# MintooSuite 1.8.1

## New
- MSAATB trade sizing (pump & dump and planned, paper and real alike), in MSAATB › 💰 MSAATB money:
  - Every trade risks your risk % (default 2%) of the pot's value now, so trades grow after profits and shrink after losses.
  - Optional "Per trade" amount: no trade's margin goes above it, and at most pot ÷ amount trades run at once (e.g. $400 ÷ $50 = 8).
  - Empty = MSAATB decides: all open trades together never use more margin than the pot.
  - Never more than 8 trades at once per pot. The existing safety limits stay (planned trades: total open risk at most 3% of the account).

