package com.cinema.util;

import com.cinema.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

/**
 * Quản lý việc kết nối tới cơ sở dữ liệu SQLite và khởi tạo schema nếu chưa có.
 * File database sẽ được tạo tại thư mục chạy chương trình: cinema.db
 */
public class DatabaseConnection {
    private static final String DB_URL = "jdbc:sqlite:cinema.db";
    private static Connection connection;

    private DatabaseConnection() {
    }

    public static synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.sqlite.JDBC"); // nạp tường minh driver SQLite JDBC
                connection = DriverManager.getConnection(DB_URL);
                connection.createStatement().execute("PRAGMA foreign_keys = ON");
            }
            return connection;
        } catch (SQLException e) {
            throw new DataAccessException("Không thể kết nối cơ sở dữ liệu", e);
        } catch (ClassNotFoundException e) {
            throw new DataAccessException("Không tìm thấy driver SQLite JDBC (kiểm tra lại classpath)", e);
        }
    }

    /**
     * Tạo các bảng nếu chưa tồn tại. Gọi một lần khi khởi động chương trình.
     */
    public static void initSchema() {
        String sqlPhim = "CREATE TABLE IF NOT EXISTS phim (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "ten_phim TEXT NOT NULL," +
                "the_loai TEXT," +
                "thoi_luong_phut INTEGER," +
                "dao_dien TEXT," +
                "mo_ta TEXT," +
                "diem_danh_gia REAL DEFAULT 0)";

        String sqlPhong = "CREATE TABLE IF NOT EXISTS phong_chieu (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "ten_phong TEXT NOT NULL," +
                "so_hang INTEGER NOT NULL," +
                "so_cot INTEGER NOT NULL," +
                "so_hang_thuong INTEGER NOT NULL DEFAULT 0," +
                "so_hang_vip INTEGER NOT NULL DEFAULT 0," +
                "so_hang_doi INTEGER NOT NULL DEFAULT 0)";

        String sqlSuatChieu = "CREATE TABLE IF NOT EXISTS suat_chieu (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "phim_id INTEGER NOT NULL," +
                "phong_id INTEGER NOT NULL," +
                "thoi_gian_bat_dau TEXT NOT NULL," +
                "gia_ve_goc REAL NOT NULL," +
                "FOREIGN KEY (phim_id) REFERENCES phim(id) ON DELETE RESTRICT," +
                "FOREIGN KEY (phong_id) REFERENCES phong_chieu(id) ON DELETE RESTRICT)";

        String sqlKhachHang = "CREATE TABLE IF NOT EXISTS khach_hang (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "ho_ten TEXT NOT NULL," +
                "so_dien_thoai TEXT," +
                "email TEXT," +
                "thanh_vien INTEGER DEFAULT 0)";

        String sqlVe = "CREATE TABLE IF NOT EXISTS ve (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "suat_chieu_id INTEGER NOT NULL," +
                "khach_hang_id INTEGER NOT NULL," +
                "ma_ghe TEXT NOT NULL," +
                "loai_ve TEXT NOT NULL," +
                "thoi_gian_dat TEXT NOT NULL," +
                "gia_ve_goc REAL NOT NULL," +
                "FOREIGN KEY (suat_chieu_id) REFERENCES suat_chieu(id) ON DELETE RESTRICT," +
                "FOREIGN KEY (khach_hang_id) REFERENCES khach_hang(id) ON DELETE RESTRICT," +
                "UNIQUE(suat_chieu_id, ma_ghe))";

        try (Statement stmt = getConnection().createStatement()) {
            stmt.execute(sqlPhim);
            stmt.execute(sqlPhong);
            stmt.execute(sqlSuatChieu);
            stmt.execute(sqlKhachHang);
            stmt.execute(sqlVe);
        } catch (SQLException e) {
            throw new DataAccessException("Không thể khởi tạo schema cơ sở dữ liệu", e);
        }

        // MIGRATE: nếu database đã tồn tại từ phiên bản cũ (thiếu cột mới do CREATE TABLE
        // IF NOT EXISTS không tự cập nhật bảng đã có), tự động ADD COLUMN còn thiếu.
        // Nhờ đó người dùng không cần xóa tay file cinema.db mỗi khi chương trình được cập nhật.
        themCotNeuThieu("phong_chieu", "so_hang_thuong", "INTEGER NOT NULL DEFAULT 0");
        themCotNeuThieu("phong_chieu", "so_hang_vip", "INTEGER NOT NULL DEFAULT 0");
        themCotNeuThieu("phong_chieu", "so_hang_doi", "INTEGER NOT NULL DEFAULT 0");
    }

    /**
     * Kiểm tra bảng {@code tenBang} đã có cột {@code tenCot} chưa; nếu chưa thì thêm vào
     * với kiểu dữ liệu {@code dinhNghiaCot}. An toàn để gọi nhiều lần (idempotent).
     */
    private static void themCotNeuThieu(String tenBang, String tenCot, String dinhNghiaCot) {
        try (Statement stmt = getConnection().createStatement()) {
            Set<String> cacCotHienCo = new HashSet<>();
            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(" + tenBang + ")")) {
                while (rs.next()) {
                    cacCotHienCo.add(rs.getString("name"));
                }
            }
            if (!cacCotHienCo.contains(tenCot)) {
                stmt.execute("ALTER TABLE " + tenBang + " ADD COLUMN " + tenCot + " " + dinhNghiaCot);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Không thể cập nhật cấu trúc bảng " + tenBang, e);
        }
    }
}
