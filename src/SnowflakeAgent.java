import java.sql.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class SnowflakeAgent {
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
            stmt.execute("USE DATABASE " + database);
            stmt.execute("USE SCHEMA " + schema);

            stmt.execute("CREATE OR REPLACE TABLE TEST_TABLE (ID INT, NAME STRING)");
            stmt.execute("INSERT INTO TEST_TABLE VALUES (1, 'Alice'), (2, 'Bob'), (3, 'Charlie')");

            try (BufferedReader reader = new BufferedReader(new FileReader("../src/csv/data.csv"))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length == 2) {
                        int id = Integer.parseInt(parts[0].trim());
                        String name = parts[1].trim();
                        stmt.execute("INSERT INTO TEST_TABLE VALUES (" + id + ", '" + name + "')");
                    }
                }
                System.out.println("CSVデータの挿入が完了しました。");
            } catch (IOException e) {
                System.err.println("CSVファイルの読み込みに失敗しました: " + e.getMessage());
            }

            ResultSet rs = stmt.executeQuery("SELECT * FROM TEST_TABLE");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("ID") + ", NAME: " + rs.getString("NAME"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
