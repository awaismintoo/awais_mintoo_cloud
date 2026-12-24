# MintooSuite Build and Release

MintooSuite, developed by Muhammad Awais in collaboration with Claude by Anthropic.

Version 3.6.0 (24 December 2026). How the web app is assembled, tested, packaged and released, and how to roll back.

## 1. Prerequisites

| Where | Requirement |
|---|---|
| Build workstation | Python 3.10+, esbuild (used by `tools/minify.py`), Playwright with Chromium (for local test runs), `tar`, `base64` |
| Phone | Termux with `git`, `curl`, optionally `gh` (signed in) and `unzip`; storage permission (`termux-setup-storage`) |
| GitHub | Repository `awaismintoo/awais_mintoo_cloud` with Actions enabled and signing secrets set |
| CI runner | `ubuntu-24.04`, Temurin JDK 17, Android SDK 36 (installed by the workflow) |

## 2. Producing the readable build

The readable build is generated from the base app, replacement pairs and ordered modules:

```
python3 b494/patch.py awaismintoo/awais_mintoo_cloud/index.html w494/index.html
```

`patch.py`:

1. Loads the base `index.html`.
2. Applies each replacement pair with an exact expected count; any mismatch aborts with `anchor count N != M`.
3. Applies the pairs from `r683.json` and the `r681_old.txt` / `r681_new.txt` pair.
4. Sets the `BUILD` marker.
5. Concatenates the modules in the listed order and injects them into the page.
6. Writes the combined, readable `index.html`.

Always test against this readable file; it is the source of truth for the release.

## 3. Minification

```
python3 tools/minify.py w494/index.html w494/pay535/index.html
```

- Minifies each executable inline `<script>` larger than 2 KB with esbuild (`--minify-whitespace --minify-syntax`, target ES2017). Identifiers are kept by default; pass `all` as the third argument to also minify identifiers.
- JSON and JSON-LD scripts and external scripts are left untouched.
- If esbuild fails on a block, the original block is kept and the failure is printed.

## 4. Packaging the installer

The installer is a single Termux shell script:

```
mintoo_FULL_APP.sh = head.sh + base64(tar.gz payload) + tail.sh
```

| Part | Content |
|---|---|
| Head | Locates or clones the project, syncs with `origin/main`, writes a timestamped backup to `~/mintoo_backups/`, starts the payload here-document |
| Payload | Base64 of a tar.gz containing `index.html`, the Android project, workflows, tests, data jobs, topic pages and supporting files |
| Tail | Extracts the payload, verifies the `BUILD` marker, commits and pushes, dispatches the Android workflow, waits, downloads and installs the APK |

Install on the phone with one command:

```
bash mintoo_FULL_APP.sh
```

The script never prompts for a GitHub password (`GIT_TERMINAL_PROMPT=0`); it uses `gh` or stored git credentials if present.

## 5. CI quality gate

Workflow: `.github/workflows/android.yml` ("Build signed Android app", manual `workflow_dispatch`).

1. **Quality gate**: installs Playwright and Chromium and runs `bash tests/run_all.sh index.html`. The report is appended to the job summary.
2. Set up JDK 17 and Android SDK 36.
3. Copy the web app into the Android assets.
4. Decode the signing key and build the signed APK and AAB.
5. Print the signing certificate fingerprint.
6. Upload artifacts and publish a GitHub release.

`tests/run_all.sh` uses `make_hook.py` to produce an instrumented test copy and runs these checks; any failure exits non-zero and no app is built:

| Check | Covers |
|---|---|
| `tguardian` | MSAATB managing exits of trades opened by hand |
| `tfull` | Full window sweep, script errors |
| `thome` | Home screen tiles and layout |
| `tpill` | One-tap Long/Short pills |
| `tkill615b` | Kill switch scope (MSAATB untouched) |
| `thold` | Spot holdings |
| `sweep525` | Every window opens without errors |
| `one683t` | Exactly one trade opens per action |
| `chs681b` | Chart trade box |

Run locally: `bash tests/run_all.sh w494/index.html` (exit code 0 means pass; report in `tests/TEST_REPORT.md`).

## 6. Signing secrets

Configured as GitHub Actions repository secrets. Values are never committed or printed.

| Secret | Purpose |
|---|---|
| `KEYSTORE_B64` | Base64 of the release keystore |
| `KEYSTORE_PASSWORD` | Keystore password (also used as key password) |
| `KEY_ALIAS` | Alias of the signing key |

`GITHUB_TOKEN` (provided by Actions) is used to publish releases.

## 7. Releasing

Each successful run publishes release `build-<run number>` with:

| Asset | Use |
|---|---|
| `app-release.apk` | `full` flavor (includes VPN); sideload on phones |
| `app-release.aab` | `play` flavor; upload to Google Play |
| `app-play-release.apk` | `play` flavor for testing before upload |

The installer then:

1. Polls releases every 30 seconds (up to 30 minutes) until a new tag appears; stops early if the workflow concludes with failure.
2. Downloads `app-release.apk` to `Downloads/`, checks size and zip integrity.
3. Sends the `com.mintoosuite.terminal.PREPARE_UPDATE` broadcast so the app stops its service and closes.
4. Opens the Android package installer, then reopens the app.

The website (GitHub Pages) updates from the same push within 1-2 minutes. Each release gets a new build number; a number is never reused.

## 8. Rollback

Every installer run writes a backup before changing anything:

```
~/mintoo_backups/before_<build>_<YYYYmmdd_HHMMSS>.tgz
```

Restore the previous version and rebuild:

```
ROLLBACK=1 bash mintoo_FULL_APP.sh
```

This restores the most recent backup into the project, commits and pushes it, and triggers the Android build so the previous app is rebuilt and installed.

Manual equivalent:

```
cd ~/awais_mintoo_cloud
tar xzf ~/mintoo_backups/<backup>.tgz -C .
git add -A && git commit -m "Rollback" && git push origin HEAD:main
```

Then run "Build signed Android app" from the Actions tab. Android does not allow installing a lower `versionCode` over a newer one, so a rollback is released as a new build containing the previous code.

## Added in 3.6.0

- `data/pack_assets.py` runs in `android.yml` after the page is copied into the assets. It takes the coin logos and place photos from the `media` branch and Wikimedia Commons, shrinks them to WebP, and writes the two lists into the page (`/*LG360*/`, `/*PH360*/`). It has a time limit and may fail without stopping the build; the app then uses its online sources.
- `data/fetch_data.py` also writes `unlocks.json` (token unlock dates, DefiLlama) to the `data` branch.
