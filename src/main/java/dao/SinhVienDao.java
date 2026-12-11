package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import model.SinhVien;
import model.SinhVienForm;
import util.KhongTimThayException;

public class SinhVienDao {

    private static final String BANG = "FROM sinh_vien sv JOIN tai_khoan tk ON tk.id = sv.tai_khoan_id "
            + "JOIN lop l ON l.id = sv.lop_id ";

    private static final String SINH_VIEN = "SELECT sv.id, sv.tai_khoan_id, tk.ten_dang_nhap, sv.ma_sv, sv.ho_ten, "
            + "sv.ngay_sinh, sv.gioi_tinh, COALESCE(sv.email, '') AS email, COALESCE(sv.sdt, '') AS sdt, "
            + "sv.lop_id, l.ma AS lop, sv.trang_thai " + BANG;

    private static final String TIM = "WHERE (sv.ma_sv LIKE ? OR sv.ho_ten LIKE ? OR l.ma LIKE ?)";

    private static final Sql.DocDong<SinhVien> DOC = rs -> new SinhVien(
            rs.getLong("id"), rs.getLong("tai_khoan_id"), rs.getString("ten_dang_nhap"), rs.getString("ma_sv"),
            rs.getString("ho_ten"), rs.getObject("ngay_sinh", LocalDate.class), rs.getString("gioi_tinh"),
            rs.getString("email"), rs.getString("sdt"), rs.getLong("lop_id"), rs.getString("lop"),
            rs.getString("trang_thai"));

    public long timIdTheoTaiKhoan(Connection conn, long taiKhoanId) throws SQLException {
        return Sql.mot(conn, "SELECT id FROM sinh_vien WHERE tai_khoan_id = ?", rs -> rs.getLong("id"), taiKhoanId)
                .orElseThrow(KhongTimThayException::new);
    }

    public List<SinhVien> danhSach(Connection conn, String tuKhoa, int viTri, int soDong) throws SQLException {
        String mau = Sql.chua(tuKhoa);
        return Sql.danhSach(conn, SINH_VIEN + TIM + " ORDER BY sv.ma_sv LIMIT ? OFFSET ?",
                DOC, mau, mau, mau, soDong, viTri);
    }

    public int dem(Connection conn, String tuKhoa) throws SQLException {
        String mau = Sql.chua(tuKhoa);
        return Sql.dem(conn, "SELECT COUNT(*) " + BANG + TIM, mau, mau, mau);
    }

    public Optional<SinhVien> tim(Connection conn, long sinhVienId) throws SQLException {
        return Sql.mot(conn, SINH_VIEN + "WHERE sv.id = ?", DOC, sinhVienId);
    }

    public long them(Connection conn, long taiKhoanId, SinhVienForm form) throws SQLException {
        return Sql.them(conn, "INSERT INTO sinh_vien (tai_khoan_id, ma_sv, ho_ten, ngay_sinh, gioi_tinh, email, sdt, "
                        + "lop_id, trang_thai) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                taiKhoanId, form.maSv(), form.hoTen(), form.ngaySinh(), form.gioiTinh(),
                Sql.rongThiNull(form.email()), Sql.rongThiNull(form.sdt()), form.lopId(), form.trangThai());
    }

    public int capNhat(Connection conn, long sinhVienId, SinhVienForm form) throws SQLException {
        return Sql.ghi(conn, "UPDATE sinh_vien SET ma_sv = ?, ho_ten = ?, ngay_sinh = ?, gioi_tinh = ?, email = ?, "
                        + "sdt = ?, lop_id = ?, trang_thai = ? WHERE id = ?",
                form.maSv(), form.hoTen(), form.ngaySinh(), form.gioiTinh(), Sql.rongThiNull(form.email()),
                Sql.rongThiNull(form.sdt()), form.lopId(), form.trangThai(), sinhVienId);
    }

    public int xoa(Connection conn, long sinhVienId) throws SQLException {
        return Sql.ghi(conn, "DELETE FROM sinh_vien WHERE id = ?", sinhVienId);
    }
}
