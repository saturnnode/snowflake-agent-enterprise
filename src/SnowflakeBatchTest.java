import java.sql.*;

public class SnowflakeBatchTest {
    public static void main(String[] args) {
        String url = System.getenv("SF_URL");
        String user = System.getenv("SF_USER");
        String password = System.getenv("SF_PASSWORD");
        String schema = System.getenv("SF_SCHEMA");
        String database = System.getenv("SF_DATABASE");
        String warehouse = System.getenv("SF_WAREHOUSE");

        // 環境変数チェック
        if (url == null || user == null || password == null || schema == null || database == null || warehouse == null) {
            System.err.println("環境変数が不足しています。SF_URL, SF_USER, SF_PASSWORD, SF_SCHEMA, SF_DATABASE, SF_WAREHOUSE を確認してください。");
            System.exit(2);
        }

        String result = "UNKNOWN";
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            Statement stmt = conn.createStatement();

            // スキーマとウェアハウスの設定
            stmt.execute("USE DATABASE " + database);
            stmt.execute("USE SCHEMA " + schema);
            stmt.execute("USE WAREHOUSE " + warehouse);

            // ① CUSTOMER_JP にテストデータ追加（101件）
            stmt.execute("DELETE FROM CUSTOMER_JP");
            stmt.execute("""
                    INSERT INTO CUSTOMER_JP (CUSTOMER_ID, NAME, ADDRESS, PURCHASE_DATE, PRODUCT_NAME)
                    SELECT
                        'CUST_' || LPAD(ROW_NUM::STRING, 4, '0'),
                        'テスト顧客_' || ROW_NUM,
                        '東京都江東区',
                        CURRENT_DATE - (ROW_NUM % 10),
                        CASE WHEN ROW_NUM % 3 = 0 THEN '商品A'
                            WHEN ROW_NUM % 3 = 1 THEN '商品B'
                            ELSE '商品C' END
                    FROM (
                        SELECT ROW_NUMBER() OVER (ORDER BY SEQ4()) AS ROW_NUM
                        FROM TABLE(GENERATOR(ROWCOUNT => 101))
                    );
            """);

            // ② Procedure実行
            ResultSet rs = stmt.executeQuery("CALL SP_PURGE_IF_OVERLOAD()");
            if (rs.next()) {
                result = rs.getString(1);
                System.out.println("Procedure result: " + result);
            }

            // ③ JOB_LOG に記録（Procedure結果をSTATUSに記録）
            stmt.execute("INSERT INTO JOB_LOG VALUES ('JP1_PURGE_JOB', CURRENT_TIMESTAMP, '" + result + "')");

            // ④ Dynamic Tableの確認
            rs = stmt.executeQuery("SELECT CUSTOMER_ID, PURCHASE_DATE FROM DT_RECENT_PURCHASES");
            System.out.println("Recent Purchases:");
            while (rs.next()) {
                System.out.println(rs.getString("CUSTOMER_ID") + " | " + rs.getDate("PURCHASE_DATE"));
            }

            // Dynamic Tableの更新時刻確認
            rs = stmt.executeQuery("""
                SELECT
                    REFRESH_END_TIME AS COMPLETED_AT,
                    STATE AS STATUS
                FROM SNOWFLAKE.ACCOUNT_USAGE.DYNAMIC_TABLE_REFRESH_HISTORY
                WHERE NAME = 'DT_RECENT_PURCHASES'
                ORDER BY REFRESH_END_TIME DESC
                LIMIT 1;
            """);
            while (rs.next()) {
                System.out.println("Last Refresh: " + rs.getTimestamp("COMPLETED_AT") + " | Status: " + rs.getString("STATUS"));
            }

        } catch (SQLException e) {
            result = "FAILURE";
            System.err.println("エラー発生: " + e.getMessage());
            e.printStackTrace();
        }

        // ⑤ JP1連携用の終了コード出力
        if ("削除実行".equals(result)) {
            System.exit(0); // 正常終了
        } else if ("案件未達".equals(result)) {
            System.exit(1); // 条件未達
        } else {
            System.exit(2); // エラーまたは不明
        }
    }
}
