#!/usr/bin/env bash
# ============================================================================
# Immersive Engineering 8.0.0 — reproducible jar build (no Gradle needed)
#
# Assembles the two release artifacts:
#   build/ImmersiveEngineering-8.0.0.jar      (client — no EventHelper dep)
#   build/ImmersiveEngineering-8.0.0-server.jar (server — requires EventHelper)
#
# Pipeline:
#   1. Build compile-time stubs.jar from lib/stubs (mods whose jars are not
#      available in this sandbox: ASM, IC2, EE3, Waila, MFR, CC, GT, Botania,
#      Hydraulicraft).
#   2. Produce lib/forge-bin-public.jar: forge-bin.jar (genuine MC 1.7.10 +
#      Forge, MCP-named) with a small visibility patch that widens a few
#      protected/private members to public, so the mod source compiles
#      unchanged.
#   3. Compile all client sources with the Eclipse JDT compiler (ECJ) against
#      forge-bin-public.jar + stubs.jar + the compat jars in lib/.
#   4. Package client/server jars with the correct mcmod.info.
# ============================================================================
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$REPO_ROOT"

# --- toolchain (override via env if needed) ---------------------------------
JAVA_BIN="${JAVA_BIN:-/home/user/tools/jdk4py/jdk4py/java-runtime/bin/java}"
ECJ_JAR="${ECJ_JAR:-/home/user/tools/wasmjava/node_modules/@ctxo/lang-java-analyzer/jar/ctxo-jdt-analyzer-17.jar}"
ECJ_MAIN="org.eclipse.jdt.internal.compiler.batch.Main"

WORK="${WORK:-/tmp/iebuild}"
mkdir -p "$WORK/out" "$WORK/stubs-out" build

echo "==> [1/4] Compiling compile-time stubs"
find lib/stubs -name '*.java' > "$WORK/stubs-sources.txt"
"$JAVA_BIN" -cp "$ECJ_JAR" "$ECJ_MAIN" \
    -source 1.8 -target 1.8 -encoding UTF-8 \
    -d "$WORK/stubs-out" -cp "lib/forge-bin.jar" \
    @"$WORK/stubs-sources.txt"
python3 - "$WORK/stubs-out" lib/stubs/stubs.jar << 'PY'
import os, sys, zipfile
src, dst = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(dst, 'w', zipfile.ZIP_DEFLATED) as z:
    for root, _, files in os.walk(src):
        for f in files:
            p = os.path.join(root, f)
            z.write(p, os.path.relpath(p, src))
print('    stubs.jar:', os.path.getsize(dst), 'bytes')
PY

echo "==> [2/4] Building forge-bin-public.jar (visibility patch)"
if [ ! -f lib/forge-bin-public.jar ] || [ lib/forge-bin.jar -nt lib/forge-bin-public.jar ]; then
    python3 tools/patch-forge-visibility.py
else
    echo "    already up to date"
fi

echo "==> [3/4] Compiling client sources (ECJ)"
find src/main/java -name '*.java' > "$WORK/client-sources.txt"
CP="lib/forge-bin-public.jar:lib/stubs/stubs.jar:lib/AquaTweaks-1.7.10-1.0-dev.jar"
CP="$CP:lib/compat/CoFHCore.jar:lib/compat/NotEnoughItems.jar:lib/compat/CodeChickenLib.jar"
CP="$CP:lib/compat/OpenComputers.jar:lib/compat/Computronics.jar:lib/compat/CraftTweaker.jar"
CP="$CP:lib/compat/MineTweaker3.jar:lib/compat/Thaumcraft.jar:lib/compat/Forestry.jar"
CP="$CP:lib/guava-23.0.jar:lib/gson-2.2.4.jar:lib/authlib-1.5.16.jar"
CP="$CP:lib/netty-all-4.0.10.Final.jar:lib/lwjgl-2.9.1.jar:lib/lwjgl_util-2.9.1.jar:lib/log4j-api-2.0-beta9.jar"
rm -rf "$WORK/out" && mkdir -p "$WORK/out"
"$JAVA_BIN" -cp "$ECJ_JAR" "$ECJ_MAIN" \
    -source 1.8 -target 1.8 -encoding UTF-8 \
    -d "$WORK/out" -cp "$CP" \
    @"$WORK/client-sources.txt"
echo "    compiled: $(find "$WORK/out" -name '*.class' | wc -l) classes"

echo "==> [4/4] Packaging jars"
python3 tools/package-jars.py "$WORK/out" build/

echo
echo "==> Done:"
ls -la build/ImmersiveEngineering-8.0.0.jar build/ImmersiveEngineering-8.0.0-server.jar
