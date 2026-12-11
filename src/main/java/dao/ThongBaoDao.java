package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import model.ThongBao;

public class ThongBaoDao {
    private static final String THONG_TIN = """
            SELECT tb.*, n.doc_luc FROM thong_bao tb JOIN thong_bao_nhan n ON n.thong_bao_id = tb.id
            WHERE n.tai_khoan_id = ?
            """;
    private static final Sql.DocDong<ThongBao> DOC = rs -> new ThongBao(rs.getLong("id"),
            rs.getString("tieu_de"), rs.getString("noi_dung"), rs.getString("lien_ket"),
            rs.getObject("tao_luc", LocalDateTime.class), rs.getObject("doc_luc", LocalDateTime.class));

    public long them(Connection conn, String tieuDe, String noiDung, String lienKet) throws SQLException {
        return Sql.them(conn, "INSERT INTO thong_bao (tieu_de, noi_dung, lien_ket) VALUES (?, ?, ?)",
                tieuDe, noiDung, lienKet);
    }

    public void themNguoiNhan(Connection conn, long thongBaoId, long taiKhoanId) throws SQLException {
        Sql.ghi(conn, "INSERT INTO thong_bao_nhan (thong_bao_id, tai_khoan_id) VALUES (?, ?)", thongBaoId, taiKhoanId);
    }

    public List<ThongBao> danhSach(Connection conn, long taiKhoanId, int viTri, int soDong) throws SQLException {
        return Sql.danhSach(conn, THONG_TIN + " ORDER BY tb.tao_luc DESC, tb.id DESC LIMIT ? OFFSET ?",
                DOC, taiKhoanId, soDong, viTri);
    }

    public int dem(Connection conn, long taiKhoanId) throws SQLException {
        return Sql.dem(conn, "SELECT COUNT(*) FROM thong_bao_nhan WHERE tai_khoan_id = ?", taiKhoanId);
    }

    public Optional<ThongBao> tim(Connection conn, long taiKhoanId, long thongBaoId) throws SQLException {
        return Sql.mot(conn, THONG_TIN + " AND tb.id = ?", DOC, taiKhoanId, thongBaoId);
    }

    public int danhDauDaDoc(Connection conn, long taiKhoanId, long thongBaoId) throws SQLException {
        return Sql.ghi(conn, """
                UPDATE thong_bao_nhan SET doc_luc = CURRENT_TIMESTAMP
                WHERE thong_bao_id = ? AND tai_khoan_id = ? AND doc_luc IS NULL
                """, thongBaoId, taiKhoanId);
    }
}
