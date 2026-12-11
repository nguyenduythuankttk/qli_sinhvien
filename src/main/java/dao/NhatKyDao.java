package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import model.Trang;

public class NhatKyDao {

    public record Dong(String luc, String taiKhoan, String hanhDong, String tenBang, long doiTuongId) {}

    public Trang<Dong> tim(Connection conn, String taiKhoan, LocalDate ngay, int trang)
            throws SQLException {
        String loc = """
                FROM nhat_ky nk JOIN tai_khoan tk ON tk.id=nk.tai_khoan_id
                WHERE tk.ten_dang_nhap LIKE ? AND (? IS NULL OR DATE(nk.luc)=?)
                """;
        String mau = Sql.chua(taiKhoan);
        int tong = Sql.dem(conn, "SELECT COUNT(*) " + loc, mau, ngay, ngay);
        int soTrang = Math.max(1, (tong + Trang.SO_DONG - 1) / Trang.SO_DONG);
        int trangHienTai = Math.max(1, Math.min(trang, soTrang));
        var dong = Sql.danhSach(conn, "SELECT nk.luc, tk.ten_dang_nhap, nk.hanh_dong, nk.ten_bang, nk.doi_tuong_id "
                + loc + " ORDER BY nk.luc DESC, nk.id DESC LIMIT ? OFFSET ?",
                rs -> new Dong(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getLong(5)),
                mau, ngay, ngay, Trang.SO_DONG, Trang.viTri(trangHienTai));
        return new Trang<>(dong, trangHienTai, tong);
    }

    public void ghi(Connection conn, long nguoiThucHienId, String hanhDong, String tenBang, long doiTuongId)
            throws SQLException {
        Sql.them(conn, "INSERT INTO nhat_ky (tai_khoan_id, hanh_dong, ten_bang, doi_tuong_id) VALUES (?, ?, ?, ?)",
                nguoiThucHienId, hanhDong, tenBang, doiTuongId);
    }
}
