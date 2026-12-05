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
