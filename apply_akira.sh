#!/usr/bin/env bash
set -euo pipefail
Z="$1"; HERE="$(cd "$(dirname "$0")" && pwd)"
SRC="$Z/ZalithLauncher/src/main/java/com/movtery/zalithlauncher"
mkdir -p "$SRC/ui/akira" && cp "$HERE/patch/AkiraEffects.kt" "$SRC/ui/akira/"
sed -i 's/^launcher_app_name=.*/launcher_app_name=Akira/' "$Z/ZalithLauncher/gradle.properties"
grep -q 'applicationIdSuffix = ".v2"' "$Z/ZalithLauncher/build.gradle.kts"
sed -i '0,/applicationIdSuffix = ".v2"/s//applicationIdSuffix = ".akira"/' "$Z/ZalithLauncher/build.gradle.kts"
python3 - "$SRC/ui/activities/MainActivity.kt" <<'PY'
import sys,re
p=sys.argv[1];s=open(p,encoding='utf-8').read()
pat=re.compile(r'(Background\(\s*modifier = Modifier\.fillMaxSize\(\),\s*viewModel = backgroundViewModel\s*\))')
if not pat.search(s): sys.exit('Background(...) cagrisi bulunamadi')
s=pat.sub(r'\1\n                    com.movtery.zalithlauncher.ui.akira.AkiraEffects(Modifier.fillMaxSize())',s,count=1)
open(p,'w',encoding='utf-8').write(s)
PY
echo "Akira yamasi uygulandi."
