#!/bin/bash
source ./env.sh

echo "=== SnowflakeViewManager Start ==="

# --- SnowflakeViewManager.java ---
echo "Compiling SnowflakeViewManager.java..."
javac -cp "../lib/snowflake-jdbc-3.9.2.jar;" -d ../bin ../src/SnowflakeViewManager.java
echo "Running SnowflakeViewManager..."
java -Dfile.encoding=UTF-8 -cp "../bin;../lib/snowflake-jdbc-3.9.2.jar;" SnowflakeViewManager > ../agent.log 2>&1

echo "=== All Agent Tasks Completed ==="
