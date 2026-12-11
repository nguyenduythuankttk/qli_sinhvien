package dao;

import java.sql.Connection;
import java.sql.SQLException;

public class NhatKyDao {

    public void ghi(Connection conn, long nguoiThucHienId, String hanhDong, String tenBang, long doiTuongId)
            throws SQLException {
        Sql.them(conn, "INSERT INTO nhat_ky (tai_khoan_id, hanh_dong, ten_bang, doi_tuong_id) VALUES (?, ?, ?, ?)",
                nguoiThucHienId, hanhDong, tenBang, doiTuongId);
    }
}
