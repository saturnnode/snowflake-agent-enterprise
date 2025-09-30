#!/bin/bash
source ./env.sh

echo "=== BulkMySQLLoader Start ==="

# コンパイル
javac -cp "../lib/snowflake-jdbc-3.9.2.jar;../lib/mysql-connector-java-8.0.17.jar;" -d ../bin ../src/BulkMySQLLoader.java

echo "Running BulkMySQLLoader..."
java -Dfile.encoding=UTF-8 -cp "../bin;../lib/snowflake-jdbc-3.9.2.jar;../lib/mysql-connector-java-8.0.17.jar;" BulkMySQLLoader > ../agent.log 2>&1

echo "=== BulkMySQLLoader End ==="