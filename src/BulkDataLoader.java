import java.sql.*;
import java.io.*;
import java.util.Properties;

public class BulkDataLoader {
    public static void main(String[] args) throws Exception {
        // CSVファイルパス（例: src/csv/data.csv）
        String csvFile = "../src/csv/data.csv";
        // Snowflake接続情報
        String url = System.getenv("SF_URL");
        Properties props = new Properties();
        props.put("user", System.getenv("SF_USER"));
        props.put("password", System.getenv("SF_PASSWORD"));
        props.put("warehouse", System.getenv("SF_WAREHOUSE"));
        props.put("db", System.getenv("SF_DATABASE"));
        props.put("schema", System.getenv("SF_SCHEMA"));

        try (Connection conn = DriverManager.getConnection(url, props);
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO TEST_TABLE (ID, NAME) VALUES (?, ?)");
             BufferedReader reader = new BufferedReader(new FileReader(csvFile))
        ) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    pstmt.setInt(1, Integer.parseInt(parts[0].trim()));
                    pstmt.setString(2, parts[1].trim());
                    pstmt.executeUpdate();
                }
            }
            System.out.println("CSVデータのバルクロードが完了しました。");

            // DBからデータ取得・表示
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT ID, NAME FROM TEST_TABLE")) {
                System.out.println("TEST_TABLEの内容:");
                while (rs.next()) {
                    System.out.println("ID: " + rs.getInt("ID") + ", NAME: " + rs.getString("NAME"));
                }
            }
        }
    }
}
