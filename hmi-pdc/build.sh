#!/bin/sh
# Build the independent Front PDC patch jar from a real converted MIBHMI.jar.
set -eu
HERE="$(cd "$(dirname "$0")" && pwd)"
: "${MIBHMI:?set MIBHMI to a real converted MIBHMI.jar, not a contract-stub jar}"
JAVAC="${JAVAC:-javac}"
JAVA="${JAVA:-$(dirname "$JAVAC")/java}"
JAR="${JAR:-$(dirname "$JAVAC")/jar}"
BUILD="${BUILD:-$HERE/build}"
TMP="$BUILD/tmp"
rm -rf "$TMP"
mkdir -p "$TMP/patcher" "$TMP/policy" "$TMP/tests" "$TMP/patched" "$TMP/classes"
EXPECTED_CLASS=5a54548b3745315fe9dc5d1d40d26899a00fd0e985b50afb5d27a312a61d7d1a
PATCHED_CLASS=051e364c05d34b3398ccc7fd56a37c1c669e3104d05c4df8d82d90a7c5530f39
TARGET=de/vw/mib/desktop/internal/popup/PopupStackManagerImpl.class
POLICY=de/vw/mib/desktop/internal/popup/ParkingPopupPolicy.class
[ "$(unzip -p "$MIBHMI" "$TARGET" | sha256sum | awk '{print $1}')" = "$EXPECTED_CLASS" ]

"$JAVAC" '-XDignore.symbol.file' -encoding UTF-8 -d "$TMP/patcher" "$HERE/tools/PatchPopupStack.java"
"$JAVA" -cp "$TMP/patcher" PatchPopupStack "$MIBHMI" "$TMP/patched" | tee "$TMP/asm.log"
grep -q '^PATCH background=1 restriction=1 input-major=48 runtime-major=48$' "$TMP/asm.log"
grep -q '^VERIFY unchanged-methods=60 changed-methods=2 class-ABI=unchanged$' "$TMP/asm.log"
[ "$(sha256sum "$TMP/patched/$TARGET" | awk '{print $1}')" = "$PATCHED_CLASS" ]
mkdir -p "$TMP/classes/de/vw/mib/desktop/internal/popup"
cp "$TMP/patched/$TARGET" "$TMP/classes/$TARGET"

"$JAVAC" -source 1.4 -target 1.4 -encoding UTF-8 -classpath "$MIBHMI" \
    -d "$TMP/policy" "$HERE/src/de/vw/mib/desktop/internal/popup/ParkingPopupPolicy.java"
cp "$TMP/policy/$POLICY" "$TMP/classes/$POLICY"
"$JAVAC" -source 1.4 -target 1.4 -encoding UTF-8 -d "$TMP/tests" \
    $(find "$HERE/test/stubs" -name '*.java' -type f | LC_ALL=C sort) \
    "$HERE/src/de/vw/mib/desktop/internal/popup/ParkingPopupPolicy.java" "$HERE/test/PolicyTest.java"
"$JAVA" -cp "$TMP/tests" de.vw.mib.desktop.internal.popup.PolicyTest "$TMP/switch-matrix" | tee "$TMP/policy-tests.log"
grep -q 'PDC POLICY TESTS PASS: 47 checks' "$TMP/policy-tests.log"

cat > "$TMP/MANIFEST.MF" <<'EOF'
Manifest-Version: 1.0
Implementation-Version: 1.1.2-Addon
Created-By: MST2 Cluster Nav CN PDC build

EOF
mkdir -p "$BUILD"
"$JAR" cfm "$BUILD/mst2-cluster-nav-pdc.jar" "$TMP/MANIFEST.MF" -C "$TMP/classes" .
# The Python build performs byte-for-byte class and jar checks; package.sh additionally normalizes
# every jar timestamp before creating the SD archive. Keep the ASM and policy logs as evidence.
cp "$TMP/asm.log" "$BUILD/asm.log"
cp "$TMP/policy-tests.log" "$BUILD/policy-tests.log"
printf '%s\n' "$BUILD/mst2-cluster-nav-pdc.jar"
