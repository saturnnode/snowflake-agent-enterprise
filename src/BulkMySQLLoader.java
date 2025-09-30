import java.sql.*;
import java.util.Properties;

public class BulkMySQLLoader {
    public static void main(String[] args) throws Exception {
        // MySQL接続情報
        String mysqlUrl = System.getenv("MYSQL_URL"); 
        String mysqlUser = System.getenv("MYSQL_USER");
        String mysqlPassword = System.getenv("MYSQL_PASSWORD");

        // Snowflake接続情報
        String sfUrl = System.getenv("SF_URL");
        Properties sfProps = new Properties();
        sfProps.put("user", System.getenv("SF_USER"));
        sfProps.put("password", System.getenv("SF_PASSWORD"));
        sfProps.put("warehouse", System.getenv("SF_WAREHOUSE"));
        sfProps.put("db", System.getenv("SF_DATABASE"));
        sfProps.put("schema", System.getenv("SF_SCHEMA"));

        // MySQLからデータ取得
        try (Connection mysqlConn = DriverManager.getConnection(mysqlUrl, mysqlUser, mysqlPassword);
             Statement mysqlStmt = mysqlConn.createStatement();
             ResultSet rs = mysqlStmt.executeQuery("SELECT CUSTOMER_ID, NAME, ADDRESS, PURCHASE_DATE, PRODUCT_NAME FROM CUSTOMER_MYSQL");
             Connection sfConn = DriverManager.getConnection(sfUrl, sfProps);
             PreparedStatement sfPstmt = sfConn.prepareStatement(
                 "INSERT INTO CUSTOMER_JP (CUSTOMER_ID, NAME, ADDRESS, PURCHASE_DATE, PRODUCT_NAME) VALUES (?, ?, ?, ?, ?)")
        ) {
            int count = 0;
            while (rs.next()) {
                sfPstmt.setString(1, rs.getString("CUSTOMER_ID"));
                sfPstmt.setString(2, rs.getString("NAME"));
                sfPstmt.setString(3, rs.getString("ADDRESS"));
                sfPstmt.setDate(4, rs.getDate("PURCHASE_DATE"));
                sfPstmt.setString(5, rs.getString("PRODUCT_NAME"));
                sfPstmt.executeUpdate();
                count++;
            }
            System.out.println("MySQLからSnowflakeへ" + count + "件のデータをロードしました。");

            // Snowflakeからデータ取得・表示
            try (Statement sfStmt = sfConn.createStatement();
                 ResultSet sfRs = sfStmt.executeQuery("SELECT CUSTOMER_ID, NAME, ADDRESS, PURCHASE_DATE, PRODUCT_NAME FROM CUSTOMER_JP")) {
                System.out.println("Snowflake CUSTOMER_JPの内容:");
                while (sfRs.next()) {
                    System.out.println(
                        "ID: " + sfRs.getString("CUSTOMER_ID") +
                        ", NAME: " + sfRs.getString("NAME") +
                        ", ADDRESS: " + sfRs.getString("ADDRESS") +
                        ", PURCHASE_DATE: " + sfRs.getDate("PURCHASE_DATE") +
                        ", PRODUCT_NAME: " + sfRs.getString("PRODUCT_NAME")
                    );
                }
            }
        }
    }
}
