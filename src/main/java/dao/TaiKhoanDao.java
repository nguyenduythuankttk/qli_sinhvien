package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import model.DangNhap;
import model.NguoiDung;
import model.TaiKhoan;

public class TaiKhoanDao {

    private static final String DANG_NHAP = "SELECT id, mat_khau_hash, trang_thai = 'HOAT_DONG' AS hoat_dong "
            + "FROM tai_khoan WHERE ";

    private static final Sql.DocDong<DangNhap> DOC_DANG_NHAP = rs -> new DangNhap(
            rs.getLong("id"), rs.getString("mat_khau_hash"), rs.getBoolean("hoat_dong"));

    private static final String BANG = "FROM tai_khoan tk JOIN vai_tro v ON v.id = tk.vai_tro_id "
            + "LEFT JOIN sinh_vien sv ON sv.tai_khoan_id = tk.id LEFT JOIN giang_vien gv ON gv.tai_khoan_id = tk.id ";

    private static final String TAI_KHOAN = "SELECT tk.id, tk.ten_dang_nhap, COALESCE(sv.ho_ten, gv.ho_ten, '') AS ten, "
            + "v.id AS vai_tro_id, v.ten AS vai_tro, tk.trang_thai = 'HOAT_DONG' AS hoat_dong, "
            + "(sv.id IS NOT NULL OR gv.id IS NOT NULL) AS co_ho_so " + BANG;

    private static final String TIM = "WHERE (tk.ten_dang_nhap LIKE ? OR sv.ho_ten LIKE ? OR gv.ho_ten LIKE ?)";

    private static final Sql.DocDong<TaiKhoan> DOC_TAI_KHOAN = rs -> new TaiKhoan(
            rs.getLong("id"), rs.getString("ten_dang_nhap"), rs.getString("ten"), rs.getLong("vai_tro_id"),
            rs.getString("vai_tro"), rs.getBoolean("hoat_dong"), rs.getBoolean("co_ho_so"));

    public Optional<DangNhap> timTheoTen(Connection conn, String tenDangNhap) throws SQLException {
        return Sql.mot(conn, DANG_NHAP + "ten_dang_nhap = ?", DOC_DANG_NHAP, tenDangNhap);
    }

    public Optional<DangNhap> timTheoId(Connection conn, long taiKhoanId) throws SQLException {
        return Sql.mot(conn, DANG_NHAP + "id = ?", DOC_DANG_NHAP, taiKhoanId);
    }

    public Optional<NguoiDung> nguoiDung(Connection conn, long taiKhoanId, Set<String> quyen) throws SQLException {
        return Sql.mot(conn, """
                SELECT COALESCE(sv.ho_ten, gv.ho_ten, tk.ten_dang_nhap) AS ten, v.ten AS vai_tro,
                    (SELECT COUNT(*) FROM thong_bao_nhan n WHERE n.tai_khoan_id = tk.id AND n.doc_luc IS NULL) AS chua_doc
                """
                        + BANG + "WHERE tk.id = ? AND tk.trang_thai = 'HOAT_DONG'",
                rs -> new NguoiDung(taiKhoanId, rs.getString("ten"), rs.getString("vai_tro"), quyen,
                        rs.getLong("chua_doc")), taiKhoanId);
    }

    public int doiMatKhau(Connection conn, long taiKhoanId, String hash) throws SQLException {
        return Sql.ghi(conn, "UPDATE tai_khoan SET mat_khau_hash = ? WHERE id = ?", hash, taiKhoanId);
    }

    public int doiVaiTro(Connection conn, long taiKhoanId, long vaiTroId) throws SQLException {
        return Sql.ghi(conn, "UPDATE tai_khoan SET vai_tro_id = ? WHERE id = ?", vaiTroId, taiKhoanId);
    }

    public int doiTrangThai(Connection conn, long taiKhoanId, boolean khoa) throws SQLException {
        return Sql.ghi(conn, "UPDATE tai_khoan SET trang_thai = ? WHERE id = ?",
                khoa ? "KHOA" : "HOAT_DONG", taiKhoanId);
    }

    public long them(Connection conn, String tenDangNhap, String hash, String maVaiTro) throws SQLException {
        return Sql.them(conn, "INSERT INTO tai_khoan (ten_dang_nhap, mat_khau_hash, vai_tro_id) "
                + "SELECT ?, ?, id FROM vai_tro WHERE ma = ?", tenDangNhap, hash, maVaiTro);
    }

    public long them(Connection conn, String tenDangNhap, String hash, long vaiTroId) throws SQLException {
        return Sql.them(conn, "INSERT INTO tai_khoan (ten_dang_nhap, mat_khau_hash, vai_tro_id) VALUES (?, ?, ?)",
                tenDangNhap, hash, vaiTroId);
    }

    public int xoa(Connection conn, long taiKhoanId) throws SQLException {
        return Sql.ghi(conn, "DELETE FROM tai_khoan WHERE id = ?", taiKhoanId);
    }

    public List<TaiKhoan> danhSach(Connection conn, String tuKhoa, int viTri, int soDong) throws SQLException {
        String mau = Sql.chua(tuKhoa);
        return Sql.danhSach(conn, TAI_KHOAN + TIM + " ORDER BY tk.id LIMIT ? OFFSET ?",
                DOC_TAI_KHOAN, mau, mau, mau, soDong, viTri);
    }

    public int dem(Connection conn, String tuKhoa) throws SQLException {
        String mau = Sql.chua(tuKhoa);
        return Sql.dem(conn, "SELECT COUNT(*) " + BANG + TIM, mau, mau, mau);
    }

    public Optional<TaiKhoan> tim(Connection conn, long taiKhoanId) throws SQLException {
        return Sql.mot(conn, TAI_KHOAN + "WHERE tk.id = ?", DOC_TAI_KHOAN, taiKhoanId);
    }
}
