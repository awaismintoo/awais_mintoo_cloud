#!/usr/bin/env bash
# MintooSuite quality gate: builds a test copy of the app and runs the automated checks.
# Usage: bash tests/run_all.sh path/to/index.html   (exit code 0 = all passed)
set -u
HERE="$(cd "$(dirname "$0")" && pwd)"; SRC="${1:-index.html}"; HOOK="${TMPDIR:-/tmp}/mw_hook.html"
"${PY:-python3}" "$HERE/make_hook.py" "$SRC" "$HOOK" >/dev/null || { echo "FAIL: could not prepare the test copy"; exit 1; }
export KL=1; FAIL=0; REPORT="${REPORT:-$HERE/TEST_REPORT.md}"
echo "# Test report" > "$REPORT"; echo "" >> "$REPORT"; echo "| Test | Result | Detail |" >> "$REPORT"; echo "|---|---|---|" >> "$REPORT"
check(){ name="$1"; pass_re="$2"; out=$(timeout 300 "${PY:-python3}" "$HERE/$name.py" "$HOOK" 2>&1 | grep -v '^\[agent' | tail -1); if echo "$out" | grep -Eq "$pass_re"; then r=PASS; else r=FAIL; FAIL=1; fi; echo "$name: $r  $out"; echo "| $name | $r | $(echo "$out" | cut -c1-90 | tr '|' '/') |" >> "$REPORT"; }
check tguardian 'ERRS \[\]$'
check tfull     'ERRS \[\]$'
check thome     'ERRS \[\]$'
check tpill     'ERRS \[\]$'
check tkill615b 'ERRS \[\]$'
check thold     'ERR \[\]$'
check sweep525  'ERRS 0 \[\]$'
check one683t   'trades opened: 1 ERR \[\]$'
check chs681b   'trade box True ERR \[\]$'
check texch     'exchanges traded: mexc\+bitget ERR \[\]$'
check tpop704   'pop704: ok ERR \[\]$'
check tcap11    'cap11: ok ERR \[\]$'
check t114      't114: ok ERR \[\]$'
check t115      't115: ok ERR \[\]$'
check t12       't12: ok ERR \[\]$'
check t13       't13: ok ERR \[\]$'
check t350      't350: ok ERR \[\]$'
out=$(bash "$HERE/noname.sh" "$SRC" | tail -1); case "$out" in 'noname: ok'*) r=PASS;; *) r=FAIL; FAIL=1;; esac; echo "noname: $r  $out"; echo "| noname | $r | $out |" >> "$REPORT"
echo "" >> "$REPORT"; [ $FAIL = 0 ] && echo "All checks passed." >> "$REPORT" || echo "Some checks FAILED: the app must not be released." >> "$REPORT"
exit $FAIL
