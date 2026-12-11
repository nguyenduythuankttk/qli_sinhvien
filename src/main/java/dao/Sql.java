package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class Sql {

    private Sql() {
    }

    @FunctionalInterface
    interface DocDong<T> {
        T doc(ResultSet rs) throws SQLException;
    }

    static <T> List<T> danhSach(Connection conn, String sql, DocDong<T> docDong, Object... thamSo)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            gan(ps, thamSo);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> ketQua = new ArrayList<>();
                while (rs.next()) {
                    ketQua.add(docDong.doc(rs));
                }
                return ketQua;
            }
        }
    }

    static <T> Optional<T> mot(Connection conn, String sql, DocDong<T> docDong, Object... thamSo)
            throws SQLException {
        return danhSach(conn, sql, docDong, thamSo).stream().findFirst();
    }

    static int dem(Connection conn, String sql, Object... thamSo) throws SQLException {
        return mot(conn, sql, rs -> rs.getInt(1), thamSo).orElse(0);
    }

    static int ghi(Connection conn, String sql, Object... thamSo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            gan(ps, thamSo);
            return ps.executeUpdate();
        }
    }

    static long them(Connection conn, String sql, Object... thamSo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            gan(ps, thamSo);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    static String chua(String tuKhoa) {
        return "%" + tuKhoa.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }

    static String rongThiNull(String giaTri) {
        return giaTri.isEmpty() ? null : giaTri;
    }

    private static void gan(PreparedStatement ps, Object[] thamSo) throws SQLException {
        for (int i = 0; i < thamSo.length; i++) {
            ps.setObject(i + 1, thamSo[i]);
        }
    }
}
