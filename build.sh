#!/bin/bash
set -e
cd "$(dirname "$0")"

LOOM_JARS=$(find /root/kaverienmc-shop/build/loom-cache/remapped_working -name "*.jar" | tr '\n' ':')
MINECRAFT_JAR="/root/.gradle/caches/fabric-loom/26.2/minecraft-merged.jar"
FABRIC_LOADER_JAR="/root/.gradle/caches/modules-2/files-2.1/net.fabricmc/fabric-loader/0.19.3/354dfaa02d0552e11867f85dff7cdbfaf813ba3e/fabric-loader-0.19.3.jar"
GSON_JAR="/root/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson/2.14.0/efc0e34ede4e3204eaefb84a00e55e8c86634382/gson-2.14.0.jar"
SLF4J_JAR="/root/minecraft-server/libraries/org/slf4j/slf4j-api/2.0.17/slf4j-api-2.0.17.jar"
BRIGADIER_JAR="/root/minecraft-server/libraries/com/mojang/brigadier/1.3.10/brigadier-1.3.10.jar"
JSPECIFY_JAR="/root/minecraft-server/libraries/org/jspecify/jspecify/1.0.0/jspecify-1.0.0.jar"
FASTUTIL_JAR="/root/minecraft-server/libraries/it/unimi/dsi/fastutil/8.5.18/fastutil-8.5.18.jar"
NETTY_JAR="/root/minecraft-server/libraries/io/netty/netty-buffer/4.2.15.Final/netty-buffer-4.2.15.Final.jar"
JAVAC="/usr/lib/jvm/java-25-openjdk-amd64/bin/javac"
JAR="/usr/lib/jvm/java-25-openjdk-amd64/bin/jar"
CP="${LOOM_JARS}${MINECRAFT_JAR}:${FABRIC_LOADER_JAR}:${GSON_JAR}:${SLF4J_JAR}:${BRIGADIER_JAR}:${JSPECIFY_JAR}:${FASTUTIL_JAR}:${NETTY_JAR}"

rm -rf out && mkdir -p out

echo "=== Compiling ==="
$JAVAC --release 21 -cp "$CP" -d out $(cat sources.txt)
echo "Compile OK"

echo "=== Building JAR ==="
cp src/main/resources/fabric.mod.json out/
$JAR cf gosmp-sync-1.0.2.jar -C out .
echo "JAR built: gosmp-sync-1.0.2.jar"

echo "=== Deploying to gosmp.net ==="
cp gosmp-sync-1.0.2.jar /var/www/gosmp.net/gosmp-sync-1.0.2.jar
echo "Done! https://gosmp.net/gosmp-sync-1.0.2.jar"
