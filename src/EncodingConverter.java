import java.io.*;
import java.sql.*;
import java.util.Properties;

public class EncodingConverter {

    public static void main(String[] args) throws Exception {
        // ファイル変換：Shift_JIS → UTF-8
        String inputFile = "../src/csv/customer_sjis.csv";
        String outputFile = "../src/csv/customer_utf8.csv";
        convertEncoding(inputFile, outputFile, "Shift_JIS", "UTF-8");

        // SnowflakeへのINSERT（JDBC経由）
        insertIntoSnowflake(outputFile);
    }

    public static void convertEncoding(String inputFile, String outputFile, String fromEncoding, String toEncoding) throws IOException {
        try (
            BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(inputFile), fromEncoding));
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(outputFile), toEncoding))
        ) {
            String line;
            while ((line = reader.readLine()) != null) {
                writer.write(line);
                writer.newLine();
            }
            System.out.println("Encoding conversion completed: " + outputFile);
        }
    }

    public static void insertIntoSnowflake(String csvFile) throws Exception {
        // JDBC接続情報（環境に合わせて変更）
        String url = System.getenv("SF_URL");
        Properties props = new Properties();
        props.put("user", System.getenv("SF_USER"));
        props.put("password", System.getenv("SF_PASSWORD"));
        props.put("warehouse", System.getenv("SF_WAREHOUSE"));
        props.put("db", System.getenv("SF_DATABASE"));
        props.put("schema", System.getenv("SF_SCHEMA"));

        try (Connection conn = DriverManager.getConnection(url, props);
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO CUSTOMER_JP (CUSTOMER_ID, NAME, ADDRESS, PURCHASE_DATE, PRODUCT_NAME) VALUES (?, ?, ?, ?, ?)");
             BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(csvFile), "UTF-8"))
        ) {
            String line;
            reader.readLine(); // ヘッダーをスキップ
            while ((line = reader.readLine()) != null) {
                String[] cols = line.split(",");
                pstmt.setString(1, cols[0]);
                pstmt.setString(2, cols[1]);
                pstmt.setString(3, cols[2]);
                pstmt.setDate(4, Date.valueOf(cols[3].replace("/", "-"))); // '2025/09/01' → '2025-09-01'
                pstmt.setString(5, cols[4]);
                pstmt.executeUpdate();
            }
            System.out.println("Data inserted into Snowflake.");
        }
    }
}
