#!/usr/bin/env bash
# MintooSuite quality gate: builds a test copy of the app and runs the automated checks.
# Usage: bash tests/run_all.sh path/to/index.html   (exit code 0 = all passed)
set -u
HERE="$(cd "$(dirname "$0")" && pwd)"; SRC="${1:-index.html}"; HOOK="${TMPDIR:-/tmp}/mw_hook.html"
"${PY:-python3}" "$HERE/make_hook.py" "$SRC" "$HOOK" >/dev/null || { echo "FAIL: could not prepare the test copy"; exit 1; }
export KL=1; FAIL=0; REPORT="${REPORT:-$HERE/TEST_REPORT.md}"
echo "# Test report" > "$REPORT"; echo "" >> "$REPORT"; echo "| Test | Result | Detail |" >> "$REPORT"; echo "|---|---|---|" >> "$REPORT"
D=$(mktemp -d); JOBS="${JOBS:-$(nproc 2>/dev/null || echo 2)}"; NAMES=""
# a check never sees the real internet (a dead proxy is set in every check): real prices would mix with the test prices
go(){ timeout 300 "${PY:-python3}" "$HERE/$1.py" "$HOOK" > "$D/$1.$2.log" 2>&1; grep -v '^\[agent' "$D/$1.$2.log" | tail -1; }
why(){ grep -hE '^BAD|Error|line [0-9]+, in' "$D/$1".*.log 2>/dev/null | grep -v '^\[agent' | tail -6 | cut -c1-300 | sed "s/^/   $1: /"; }
one(){ out=$(go "$1" 1); echo "$out" | grep -Eq "$2" || { echo "$1: once more"; why "$1"; out=$(go "$1" 2); }; echo "$out" | grep -Eq "$2" && r=PASS || { r=FAIL; why "$1"; }; echo "$r|$out" > "$D/$1"; echo "$1: $r  $out"; }
check(){ NAMES="$NAMES $1"; while [ "$(jobs -rp | wc -l)" -ge "$JOBS" ]; do sleep 0.3; done; one "$1" "$2" & }
out=$(bash "$HERE/noname.sh" "$SRC" | tail -1); case "$out" in 'noname: ok'*) r=PASS;; *) r=FAIL; FAIL=1;; esac; echo "noname: $r  $out"; echo "| noname | $r | $out |" >> "$REPORT"
check tguardian 'ERRS \[\]$'
check tfull 'ERRS \[\]$'
check thome 'ERRS \[\]$'
check tpill 'ERRS \[\]$'
check tkill615b 'ERRS \[\]$'
check thold 'ERR \[\]$'
check sweep525 'ERRS 0 \[\]$'
check one683t 'trades opened: 1 ERR \[\]$'
check chs681b 'trade box True ERR \[\]$'
check texch 'exchanges traded: mexc\+bitget ERR \[\]$'
check tpop704 'pop704: ok ERR \[\]$'
check tcap11 'cap11: ok ERR \[\]$'
check t114 't114: ok ERR \[\]$'
check t115 't115: ok ERR \[\]$'
check t12 't12: ok ERR \[\]$'
check t13 't13: ok ERR \[\]$'
check t350 't350: ok ERR \[\]$'
check t352 't352: ok ERR \[\]$'
check t363 't363: ok ERR \[\]$'
check t362 't362: ok ERR \[\]$'
check t361 't361: ok ERR \[\]$'
check t364 't364: ok ERR \[\]$'
check t365 't365: ok ERR \[\]$'
check t380 't380: ok ERR \[\]$'
check t381 't381: ok ERR \[\]$'
check t382 't382: ok ERR \[\]$'
check t383 't383: ok ERR \[\]$'
check t384 't384: ok ERR \[\]$'
check t390 't390: ok ERR \[\]$'
check t391 't391: ok ERR \[\]$'
check t392 't392: ok ERR \[\]$'
check t3100 't3100: ok ERR \[\]$'
check t3101 't3101: ok ERR \[\]$'
check t311 't311: ok ERR \[\]$'
check tstop 'tstop: ok ERR \[\]$'
check tturn 'tturn: ok ERR \[\]$'
check t370 't370: ok ERR \[\]$'
check t360 't360: ok ERR \[\]$'
wait
for n in $NAMES; do l=$(cat "$D/$n" 2>/dev/null || echo "FAIL|no answer"); r=${l%%|*}; [ "$r" = PASS ] || FAIL=1; echo "| $n | $r | $(echo "${l#*|}" | cut -c1-90 | tr '|' '/') |" >> "$REPORT"; done
echo "" >> "$REPORT"; [ $FAIL = 0 ] && echo "All checks passed." >> "$REPORT" || echo "Some checks FAILED: the app must not be released." >> "$REPORT"
exit $FAIL
