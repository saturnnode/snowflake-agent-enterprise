#!/bin/bash
source ./env.sh

echo "=== SnowflakeBatchTest Start ==="

# コンパイル
javac -cp "../lib/snowflake-jdbc-3.9.2.jar;" -d ../bin ../src/SnowflakeBatchTest.java

echo "Running SnowflakeBatchTest..."
java -Dfile.encoding=UTF-8 -cp "../bin;../lib/snowflake-jdbc-3.9.2.jar;" SnowflakeBatchTest > ../agent.log 2>&1

echo "=== SnowflakeBatchTest End ==="
