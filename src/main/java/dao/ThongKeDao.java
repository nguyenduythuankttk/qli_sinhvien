package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ThongKeDao {
    public record SoLuong(int sinhVien, int lop) {}
    public record KetQua(long hocPhanId, String hocPhan, BigDecimal quaTrinh, BigDecimal thi) {}

    public SoLuong dem(Connection conn, long hocKyId) throws SQLException {
        return Sql.mot(conn, """
                SELECT COUNT(DISTINCT dk.sinh_vien_id), COUNT(DISTINCT lp.id) FROM lop_hoc_phan lp
                LEFT JOIN dang_ky dk ON dk.lop_hoc_phan_id=lp.id WHERE lp.hoc_ky_id=?
                """, rs -> new SoLuong(rs.getInt(1), rs.getInt(2)), hocKyId).orElseThrow();
    }

    public List<KetQua> ketQua(Connection conn, long hocKyId) throws SQLException {
        return Sql.danhSach(conn, """
                SELECT hp.id, hp.ten, d.diem_qt, d.diem_thi FROM lop_hoc_phan lp
                JOIN hoc_phan hp ON hp.id=lp.hoc_phan_id JOIN dang_ky dk ON dk.lop_hoc_phan_id=lp.id
                JOIN diem d ON d.dang_ky_id=dk.id WHERE lp.hoc_ky_id=? AND lp.da_chot_diem
                ORDER BY hp.ten, hp.id, dk.id
                """, rs -> new KetQua(rs.getLong(1), rs.getString(2), rs.getBigDecimal(3), rs.getBigDecimal(4)), hocKyId);
    }
}
