package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import model.GiangVien;
import model.GiangVienForm;
import util.KhongTimThayException;

public class GiangVienDao {

    private static final String GIANG_VIEN = "SELECT gv.id, gv.tai_khoan_id, tk.ten_dang_nhap, gv.ma_gv, gv.ho_ten, "
            + "COALESCE(gv.email, '') AS email, gv.khoa_id, k.ten AS khoa FROM giang_vien gv "
            + "JOIN tai_khoan tk ON tk.id = gv.tai_khoan_id JOIN khoa k ON k.id = gv.khoa_id ";

    private static final Sql.DocDong<GiangVien> DOC = rs -> new GiangVien(
            rs.getLong("id"), rs.getLong("tai_khoan_id"), rs.getString("ten_dang_nhap"), rs.getString("ma_gv"),
            rs.getString("ho_ten"), rs.getString("email"), rs.getLong("khoa_id"), rs.getString("khoa"));

    public long timIdTheoTaiKhoan(Connection conn, long taiKhoanId) throws SQLException {
        return Sql.mot(conn, "SELECT id FROM giang_vien WHERE tai_khoan_id = ?", rs -> rs.getLong("id"), taiKhoanId)
                .orElseThrow(KhongTimThayException::new);
    }

    public List<GiangVien> danhSach(Connection conn, String tuKhoa) throws SQLException {
        String mau = Sql.chua(tuKhoa);
        return Sql.danhSach(conn, GIANG_VIEN + "WHERE gv.ma_gv LIKE ? OR gv.ho_ten LIKE ? OR k.ten LIKE ? "
                + "ORDER BY gv.ma_gv", DOC, mau, mau, mau);
    }

    public Optional<GiangVien> tim(Connection conn, long giangVienId) throws SQLException {
        return Sql.mot(conn, GIANG_VIEN + "WHERE gv.id = ?", DOC, giangVienId);
    }

    public long them(Connection conn, long taiKhoanId, GiangVienForm form) throws SQLException {
        return Sql.them(conn, "INSERT INTO giang_vien (tai_khoan_id, ma_gv, ho_ten, email, khoa_id) "
                        + "VALUES (?, ?, ?, ?, ?)",
                taiKhoanId, form.maGv(), form.hoTen(), Sql.rongThiNull(form.email()), form.khoaId());
    }

    public int capNhat(Connection conn, long giangVienId, GiangVienForm form) throws SQLException {
        return Sql.ghi(conn, "UPDATE giang_vien SET ma_gv = ?, ho_ten = ?, email = ?, khoa_id = ? WHERE id = ?",
                form.maGv(), form.hoTen(), Sql.rongThiNull(form.email()), form.khoaId(), giangVienId);
    }

    public int xoa(Connection conn, long giangVienId) throws SQLException {
        return Sql.ghi(conn, "DELETE FROM giang_vien WHERE id = ?", giangVienId);
    }
}
