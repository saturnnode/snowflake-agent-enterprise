import java.sql.*;
import java.util.Properties;

public class SnowflakeViewManager {

    public static void main(String[] args) throws Exception {
        // JDBC接続情報（環境に合わせて変更）
        String url = System.getenv("SF_URL");
        Properties props = new Properties();
        props.put("user", System.getenv("SF_USER"));
        props.put("password", System.getenv("SF_PASSWORD"));
        props.put("warehouse", System.getenv("SF_WAREHOUSE"));
        props.put("db", System.getenv("SF_DATABASE"));
        props.put("schema", System.getenv("SF_SCHEMA"));

        try (Connection conn = DriverManager.getConnection(url, props);
             Statement stmt = conn.createStatement()) {

            // スキーマ切り替え
            stmt.execute("USE SCHEMA POC_DB.RAW");

            // ① 整形View
            stmt.execute("""
                CREATE OR REPLACE VIEW VW_CUSTOMER_FORMATTED AS
                SELECT
                  CUSTOMER_ID,
                  NAME,
                  ADDRESS,
                  TO_CHAR(PURCHASE_DATE, 'YYYY/MM/DD') AS PURCHASE_DATE_JP,
                  NVL(PRODUCT_NAME, '未購入') AS PRODUCT_NAME
                FROM CUSTOMER_JP
            """);
            stmt.execute("COMMENT ON VIEW VW_CUSTOMER_FORMATTED IS '顧客データの整形ビュー。日付形式と未購入商品の補完を含む。'");

            // ② 商品別集計View
            stmt.execute("""
                CREATE OR REPLACE VIEW VW_PRODUCT_STATS AS
                SELECT
                  PRODUCT_NAME,
                  COUNT(*) AS PURCHASE_COUNT
                FROM CUSTOMER_JP
                GROUP BY PRODUCT_NAME
            """);
            stmt.execute("COMMENT ON VIEW VW_PRODUCT_STATS IS '商品別の購入件数を集計するビュー。マーケティング分析用。'");

            // ③ 東京顧客抽出View
            stmt.execute("""
                CREATE OR REPLACE VIEW VW_CUSTOMER_TOKYO AS
                SELECT *
                FROM CUSTOMER_JP
                WHERE ADDRESS LIKE '東京都%'
            """);
            stmt.execute("COMMENT ON VIEW VW_CUSTOMER_TOKYO IS '東京都在住の顧客のみを抽出するビュー。地域別分析や通知用途。'");

            // ④ 商品マスタテーブル（存在しない場合のみ）
            stmt.execute("""
                CREATE OR REPLACE TABLE PRODUCT_MASTER (
                  NAME STRING,
                  CATEGORY STRING,
                  PRICE NUMBER(10,2)
                )
            """);
            stmt.execute("""
                INSERT INTO PRODUCT_MASTER VALUES 
                  ('ノートパソコン', 'PC関連', 98000),
                  ('スマートフォン', 'モバイル', 78000),
                  ('イヤホン', '周辺機器', 12000),
                  ('モニター', '周辺機器', 35000),
                  ('プリンター', '周辺機器', 25000),
                  ('タブレット', 'モバイル', 65000)
            """);

            // ⑤ 商品マスタJOIN View
            stmt.execute("""
                CREATE OR REPLACE VIEW VW_CUSTOMER_WITH_PRODUCT AS
                SELECT
                  C.CUSTOMER_ID,
                  C.NAME,
                  C.ADDRESS,
                  TO_CHAR(C.PURCHASE_DATE, 'YYYY/MM/DD') AS PURCHASE_DATE,
                  C.PRODUCT_NAME,
                  P.CATEGORY,
                  P.PRICE
                FROM CUSTOMER_JP C
                LEFT JOIN PRODUCT_MASTER P
                  ON C.PRODUCT_NAME = P.NAME
            """);
            stmt.execute("COMMENT ON VIEW VW_CUSTOMER_WITH_PRODUCT IS '顧客と商品マスタを結合したビュー。カテゴリや価格情報を含む。'");

            // ⑥ 多言語View
            stmt.execute("""
                CREATE OR REPLACE VIEW VW_CUSTOMER_LANG AS
                SELECT
                  CUSTOMER_ID,
                  NAME,
                  ADDRESS,
                  TO_CHAR(PURCHASE_DATE, 'YYYY/MM/DD') AS PURCHASE_DATE,
                  CASE
                    WHEN PRODUCT_NAME = 'ノートパソコン' THEN 'Laptop'
                    WHEN PRODUCT_NAME = 'スマートフォン' THEN 'Smartphone'
                    ELSE PRODUCT_NAME
                  END AS PRODUCT_NAME_EN
                FROM CUSTOMER_JP
            """);
            stmt.execute("COMMENT ON VIEW VW_CUSTOMER_LANG IS '商品名を英語に変換する多言語対応ビュー。海外連携や帳票出力に使用。'");

            String[] views = {
                "VW_CUSTOMER_FORMATTED",
                "VW_PRODUCT_STATS",
                "VW_CUSTOMER_TOKYO",
                "VW_CUSTOMER_WITH_PRODUCT",
                "VW_CUSTOMER_LANG"
            };

            for (String view : views) {
                System.out.println("----- " + view + " -----");
                try (ResultSet rs = stmt.executeQuery("SELECT * FROM " + view)) {
                ResultSetMetaData meta = rs.getMetaData();
                int colCount = meta.getColumnCount();
                // カラム名の出力
                for (int i = 1; i <= colCount; i++) {
                    System.out.print(meta.getColumnName(i));
                    if (i < colCount) System.out.print(" | ");
                }
                System.out.println();
                // データの出力
                while (rs.next()) {
                    for (int i = 1; i <= colCount; i++) {
                    System.out.print(rs.getString(i));
                    if (i < colCount) System.out.print(" | ");
                    }
                    System.out.println();
                }
                }
            }

            System.out.println("All views created and verified.");
        }
    }
}
