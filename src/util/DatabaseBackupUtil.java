package util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

public class DatabaseBackupUtil {

    private static final byte[] SQLITE_HEADER = "SQLite format 3\0".getBytes(StandardCharsets.US_ASCII);

    public static Path getDatabasePath() throws IOException {
        Properties props = new Properties();
        File propFile = new File("db.properties");
        if (!propFile.exists()) {
            throw new IOException("Không tìm thấy file db.properties tại: " + propFile.getAbsolutePath());
        }
        try (InputStream in = new FileInputStream(propFile)) {
            props.load(in);
        }

        String url = props.getProperty("db.url");
        if (url == null || url.isBlank()) {
            url = props.getProperty("url");
        }
        if (url == null || url.isBlank()) {
            throw new IOException("Không tìm thấy khóa 'db.url' hoặc 'url' trong db.properties.");
        }

        url = url.trim();
        if (url.startsWith("jdbc:sqlite:")) {
            url = url.substring("jdbc:sqlite:".length()).trim();
        }
        return Paths.get(url).toAbsolutePath().normalize();
    }

    public static boolean isValidSQLiteFile(File file) {
        if (file == null || !file.exists() || !file.isFile() || file.length() < 16) {
            return false;
        }
        byte[] header = new byte[16];
        try (InputStream in = new FileInputStream(file)) {
            if (in.read(header) < 16) return false;
            for (int i = 0; i < 16; i++) {
                if (header[i] != SQLITE_HEADER[i]) return false;
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static void backupDatabase(File destinationFile) throws IOException {
        Path dbPath = getDatabasePath();
        if (!Files.exists(dbPath)) {
            throw new IOException("Không tìm thấy file CSDL nguồn: " + dbPath);
        }
        Files.copy(dbPath, destinationFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public static Path restoreDatabase(File backupFile) throws IOException {
        if (!isValidSQLiteFile(backupFile)) {
            throw new IOException("File được chọn không phải định dạng SQLite hợp lệ!");
        }
        Path dbPath = getDatabasePath();
        Path bakPath = Paths.get(dbPath.toString() + ".bak");

        if (Files.exists(dbPath)) {
            Files.copy(dbPath, bakPath, StandardCopyOption.REPLACE_EXISTING);
        }
        Files.copy(backupFile.toPath(), dbPath, StandardCopyOption.REPLACE_EXISTING);
        return bakPath;
    }
}