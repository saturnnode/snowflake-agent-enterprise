import java.sql.*;

public class InitSnowflakeSchema {
    public static void main(String[] args) {
        String url = System.getenv("SF_URL");
        String user = System.getenv("SF_USER");
        String password = System.getenv("SF_PASSWORD");
        String warehouse = System.getenv("SF_WAREHOUSE");
        String database = System.getenv("SF_DATABASE");
        String schema = System.getenv("SF_SCHEMA");

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {

            stmt.execute("USE WAREHOUSE " + warehouse);
            stmt.execute("CREATE DATABASE IF NOT EXISTS " + database);
            stmt.execute("USE DATABASE " + database);
            stmt.execute("CREATE SCHEMA IF NOT EXISTS " + schema);
            stmt.execute("USE SCHEMA " + schema);

            // 必要なテーブルを事前作成（例: CUSTOMER_JP, PRODUCT_MASTER, JOB_LOG, DT_RECENT_PURCHASES など）
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS CUSTOMER_JP (
                  CUSTOMER_ID STRING,
                  NAME STRING,
                  ADDRESS STRING,
                  PURCHASE_DATE DATE,
                  PRODUCT_NAME STRING
                )
            """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS PRODUCT_MASTER (
                  NAME STRING,
                  CATEGORY STRING,
                  PRICE NUMBER(10,2)
                )
            """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS JOB_LOG (
                  JOB_NAME STRING,
                  EXEC_TIME TIMESTAMP,
                  STATUS STRING
                )
            """);

            // Dynamic Table（DT_RECENT_PURCHASES）を事前作成
            stmt.execute(
                    "CREATE OR REPLACE DYNAMIC TABLE DT_RECENT_PURCHASES " +
                    "LAG = '1 DAY' " +
                    "WAREHOUSE = '" + warehouse + "' " +
                    "AS SELECT CUSTOMER_ID, PURCHASE_DATE FROM CUSTOMER_JP " +
                    "WHERE PURCHASE_DATE >= CURRENT_DATE - INTERVAL '30 DAY'"
            );

            System.out.println("必要なスキーマ・テーブルの事前作成が完了しました。");
        } catch (SQLException e) {
            System.err.println("初期化エラー: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
