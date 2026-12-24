#!/bin/bash
# the retired helper name must not show in the app itself (old pages and data of other releases never stop a build)
cd "$(dirname "$0")/.."; F=${1:-index.html}
N=$(cat "$F" privacy.html delete-account.html manifest.json srchidx.json topics/msaatb.html $(find android -name '*.java') 2>/dev/null | grep -aoE '(^|[^A-Za-z])(Baba|BABA)([^A-Za-z]|$)|بابا' | wc -l)
[ "$N" = 0 ] && echo "noname: ok ERR []" || echo "noname: found $N"
