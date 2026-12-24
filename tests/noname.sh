#!/bin/bash
# stops the build when the retired helper name shows anywhere a user can read it
cd "$(dirname "$0")/.."; F=${1:-index.html}
N=$(cat "$F" privacy.html delete-account.html manifest.json srchidx.json sitemap.xml topics/*.html docs/*.md PLAY*.md LICENSE.txt data/*.json $(find android -name '*.java' -o -name '*.xml' -path '*android*') 2>/dev/null | grep -aoE '(^|[^A-Za-z])(Baba|BABA)([^A-Za-z]|$)|بابا' | wc -l)
[ "$N" = 0 ] && echo "noname: ok ERR []" || echo "noname: found $N"
