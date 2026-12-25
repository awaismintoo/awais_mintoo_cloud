# MintooSuite 3.8.4

- Pump and dump alerts keep their direction. An old check looked again after 4 seconds and could turn a dump into a pump in the lists (APR, 25 Dec)
- A real alert is no longer thrown away because the price wobbled by 0.3%: only when a third of the move is gone
- Bullish / bearish candle notices and bot signals are no longer mixed with pump and dump alerts: they have their own words (Candle signal, Bot signal), never ring, and a switch of their own in the Alert centre keeps them off the phone
- In the first minutes after a restart, when the last hour of a coin is not known yet, an alert needs ten times its usual money of the day
- A dip in a coin that has risen for an hour is listed as a pullback, not rung as a dump, until it falls below its price of an hour ago (CATI, 25 Dec)
- Pump and dump alerts: no limit on the money of the day any more. A small coin rings when at least $20,000 comes into the move within a minute, at least ten times its usual and eight times its last hour (five for a move of 4%)
- MSAATB and Your way take small coins too, on paper: first the live order book is read, and only when $500 can get out within 2% and for at most 1% is the coin taken
- Your way has its own switch and goes on while MSAATB is stopped. Before, it silently got no alerts then, although its card said On
- MSAATB says plainly when it is stopped, since when and by whom
- By hand and MSAATB: the list of exchanges shows the true state of each one: Connected, Connecting, or No answer with the reason. Before, four of them could say Waiting for prices although they were connected, until the app was left and opened again
- Trade a coin lists coins of every connected exchange, with the change of the day given by that exchange
- Alerts: a busy exchange is no longer shown as connecting by mistake
- Alerts: the long list of signals is folded under one arrow, and its texts are no longer cut
- Save report (zip) shows if MSAATB was trading or stopped, and which small coins Your way left out
