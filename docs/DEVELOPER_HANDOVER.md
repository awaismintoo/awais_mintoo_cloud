# MintooSuite developer handover

Owner: Muhammad Awais (Islamabad, Pakistan), awaisrajpoot2@yahoo.com.
Developed by Muhammad Awais in collaboration with Claude by Anthropic.
Current release: 3.2.5, build 2026-12-18.783.

## What a new developer needs
| Need | Where |
|---|---|
| How the app is built and how parts connect | docs/ARCHITECTURE.md |
| How to build, test, release and roll back | docs/BUILD.md |
| Every window and feature | docs/FEATURES.md |
| What changed in each version | CHANGELOG.md |
| Web app (everything the user sees) | index.html, sw.js, manifest.json, srchidx.json |
| Android app (Java, services, alerts, widgets, self-update) | android/ (flavors: full = GitHub, play = Google Play) |
| Automatic checks (must all pass before an app is built) | tests/run_all.sh (16 checks) |
| Build robot | .github/workflows/ (APK build after tests; hourly data; weekly photos) |
| Trading engine (24/7 server) | msaatb/msaatb_engine.py, msaatb/cloud/ (Dockerfile, render.yaml) |
| Exness MT5 robot | msaatb/MSAATB_EA.mq5 |
| Data jobs | data/fetch_*.py |
| Play Store papers | PLAY_STORE_GUIDE.md, PLAY_PERMISSIONS_DECLARATION.md, privacy.html, delete-account.html |
| Ownership and licence | LICENSE.txt, copyright_pack/ |
| Phone report tool | mw_report.sh (packs app report, install log and phone info) |

## Rules the code must keep
- API keys and secrets are never written in files or chat; keys are trade-only, never withdrawals; keys never go into cloud backups.
- Safety and WAIT rules are never loosened to show more trades. Real money only with the owner's confirmation.
- All five exchanges (Binance, MEXC, Bitget, Bybit, OKX) for every trading feature.
- One app only, new build number every release, full verification (16 checks + test install) before release.
- Fixed tile sizes: nothing on screen may jump while loading.

## Not stored anywhere in the project (owner keeps them)
- Android signing keystore and its passwords.
- Exchange API keys, server passwords, Play Console and GitHub sign-ins.
