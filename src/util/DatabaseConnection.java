package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static String url;
    private static String user;
    private static String password;

    // Khoi static doc file db.properties 1 lan duy nhat khi nap lop
    static {
        try (FileInputStream fis = new FileInputStream("db.properties")) {
            Properties props = new Properties();
            props.load(fis);
            url = props.getProperty("url");
            user = props.getProperty("user");
            password = props.getProperty("password");
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (IOException e) {
            System.err.println("Loi: Khong tim thay file db.properties o thu muc goc du an!");
        } catch (ClassNotFoundException e) {
            System.err.println("Loi: Khong tim thay driver SQL Server JDBC trong thu muc lib/!");
        }
    }

    // Tra ve ket noi toi SQL Server
    public static Connection getConnection() throws SQLException {
        if (url == null || url.isEmpty()) {
            throw new SQLException("Chua cau hinh chuoi ket noi url trong db.properties!");
        }
        return DriverManager.getConnection(url, user, password);
    }

    // Ham main chay thu de kiem tra ket noi
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("KET NOI SQL SERVER THANH CONG!");
            }
        } catch (SQLException e) {
            System.err.println("Ket noi that bai: " + e.getMessage());
        }
    }
}