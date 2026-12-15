#!/usr/bin/env bash
# Memastikan manifest gabungan (setelah semua pustaka ikut digabung) tidak memuat
# izin/komponen yang dilarang SPEC L-05. Jalankan setelah :androidApp:assembleDebug.
set -euo pipefail

manifests=$(find androidApp/build/intermediates -path '*merged_manifest*' -name AndroidManifest.xml 2>/dev/null || true)
if [[ -z "$manifests" ]]; then
  echo "Manifest gabungan tidak ditemukan. Jalankan ./gradlew :androidApp:assembleDebug dulu." >&2
  exit 1
fi

forbidden=(
  "android.permission.BIND_ACCESSIBILITY_SERVICE"
  "android.accessibilityservice.AccessibilityService"
  "android.permission.QUERY_ALL_PACKAGES"
  "android.permission.BIND_DEVICE_ADMIN"
)

status=0
for m in $manifests; do
  for f in "${forbidden[@]}"; do
    if grep -q "$f" "$m"; then
      echo "DILARANG (SPEC L-05/L-08): $f ditemukan di $m" >&2
      status=1
    fi
  done
done

if [[ $status -eq 0 ]]; then
  echo "Manifest bersih dari izin terlarang."
fi
exit $status
