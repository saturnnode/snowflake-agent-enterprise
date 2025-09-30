#!/bin/bash
source ./env.sh

echo "=== EncodingConverter Start ==="

# --- EncodingConverter.java ---
# echo "Compiling EncodingConverter.java..."
javac -cp "../lib/snowflake-jdbc-3.9.2.jar;" -d ../bin ../src/EncodingConverter.java
echo "Running EncodingConverter..."
java -Dfile.encoding=UTF-8 -cp "../bin;../lib/snowflake-jdbc-3.9.2.jar;" EncodingConverter > ../agent.log 2>&1

echo "=== All Agent Tasks Completed ==="
