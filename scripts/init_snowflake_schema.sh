#!/bin/bash
source ./env.sh

echo "=== Snowflake 初期化処理開始 ==="

javac -cp "../lib/snowflake-jdbc-3.9.2.jar;" -d ../bin ../src/InitSnowflakeSchema.java
java -Dfile.encoding=UTF-8 -cp "../bin;../lib/snowflake-jdbc-3.9.2.jar;" InitSnowflakeSchema > ../agent.log 2>&1

echo "=== Snowflake 初期化処理完了 ==="
