#!/bin/bash
source ./env.sh

echo "=== Snowflake Agent Start ==="

# --- SnowflakeAgent.java ---
# echo "Compiling SnowflakeAgent.java..."
javac -cp "../lib/snowflake-jdbc-3.9.2.jar;" -d ../bin ../src/SnowflakeAgent.java
echo "Running SnowflakeAgent..."
java -Dfile.encoding=UTF-8 -cp "../bin;../lib/snowflake-jdbc-3.9.2.jar;" SnowflakeAgent > ../agent.log 2>&1

echo "=== All Agent Tasks Completed ==="
