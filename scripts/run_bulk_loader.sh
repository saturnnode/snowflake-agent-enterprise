#!/bin/bash
source ./env.sh

echo "=== BulkDataLoader Start ==="

# コンパイル
javac -cp "../lib/snowflake-jdbc-3.9.2.jar;" -d ../bin ../src/BulkDataLoader.java

echo "Running BulkDataLoader..."
java -Dfile.encoding=UTF-8 -cp "../bin;../lib/snowflake-jdbc-3.9.2.jar;" BulkDataLoader > ../agent.log 2>&1

echo "=== BulkDataLoader End ==="
