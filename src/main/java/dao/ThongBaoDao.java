package dao;

import java.sql.Connection;
import java.sql.SQLException;

public class ThongBaoDao {

    public long them(Connection conn, String tieuDe, String noiDung, String lienKet) throws SQLException {
        return Sql.them(conn, "INSERT INTO thong_bao (tieu_de, noi_dung, lien_ket) VALUES (?, ?, ?)",
                tieuDe, noiDung, lienKet);
    }

    public void themNguoiNhan(Connection conn, long thongBaoId, long taiKhoanId) throws SQLException {
        Sql.ghi(conn, "INSERT INTO thong_bao_nhan (thong_bao_id, tai_khoan_id) VALUES (?, ?)", thongBaoId, taiKhoanId);
    }
}
