# MintooSuite 1.8.4 (speed and cleanup, first part of the 1.9 work)

## Faster (measured in the test browser, before → after)
- Start-up: ready in 0.9 s instead of 1.6 s; heavy start-up work 1.4 s → 0.7 s.
- While open and idle: background jank cut from 7 slow moments (0.5 s) to 2–3 (0.13–0.17 s) per 20 s; script time −28%.
- How: the screen helpers now run at most ~1.4 times a second instead of 4 (prices, alerts, MSAATB and one-tap keep full speed); two helpers no longer force the page to re-measure itself.

## Changed
- Charts: signal tags are smaller; MSAATB's chart signal is now called "Mbot" (MSAATB stays the bot / AI name); UT Bot tags read "UT ▲ / UT ▼".
- Cleanup finished (approved plan): Trading control centre no longer repeats "Real money on every exchange" (in Real exchanges & capital) or "MSAATB walks around" (in Floating on screen); Trade Hub no longer repeats MSAATB, Track record and Trading Terminal; Fashion shows "Clothing" once.

