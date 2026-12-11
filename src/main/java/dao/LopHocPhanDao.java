package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import model.LopHocPhan;
import model.LuaChon;

public class LopHocPhanDao {
    private static final String THONG_TIN = """
            SELECT lp.*, hp.ten AS hoc_phan, hk.ten AS hoc_ky, gv.ho_ten AS giang_vien
            FROM lop_hoc_phan lp JOIN hoc_phan hp ON hp.id = lp.hoc_phan_id
            JOIN hoc_ky hk ON hk.id = lp.hoc_ky_id JOIN giang_vien gv ON gv.id = lp.giang_vien_id
            """;
    private static final Sql.DocDong<LopHocPhan> DOC = rs -> new LopHocPhan(rs.getLong("id"),
            rs.getString("ma"), rs.getLong("hoc_phan_id"), rs.getString("hoc_phan"), rs.getLong("hoc_ky_id"),
            rs.getString("hoc_ky"), rs.getLong("giang_vien_id"), rs.getString("giang_vien"),
            rs.getInt("si_so_toi_da"), rs.getBoolean("da_chot_diem"));

    public List<LopHocPhan> danhSach(Connection conn, String tuKhoa) throws SQLException {
        String mau = Sql.chua(tuKhoa);
        return Sql.danhSach(conn, THONG_TIN + """
                WHERE lp.ma LIKE ? OR hp.ten LIKE ? OR hk.ten LIKE ? ORDER BY hk.ngay_bat_dau DESC, lp.ma
                """, DOC, mau, mau, mau);
    }

    public Optional<LopHocPhan> tim(Connection conn, long lopHocPhanId) throws SQLException {
        return Sql.mot(conn, THONG_TIN + " WHERE lp.id = ?", DOC, lopHocPhanId);
    }

    public boolean khoa(Connection conn, long lopHocPhanId) throws SQLException {
        return Sql.mot(conn, "SELECT id FROM lop_hoc_phan WHERE id = ? FOR UPDATE",
                rs -> rs.getLong(1), lopHocPhanId).isPresent();
    }

    public long them(Connection conn, LopHocPhan lop) throws SQLException {
        return Sql.them(conn, """
                INSERT INTO lop_hoc_phan (ma, hoc_phan_id, hoc_ky_id, giang_vien_id, si_so_toi_da)
                VALUES (?, ?, ?, ?, ?)
                """, lop.ma(), lop.hocPhanId(), lop.hocKyId(), lop.giangVienId(), lop.siSoToiDa());
    }

    public int capNhat(Connection conn, long lopHocPhanId, LopHocPhan lop) throws SQLException {
        return Sql.ghi(conn, """
                UPDATE lop_hoc_phan SET ma = ?, hoc_phan_id = ?, hoc_ky_id = ?, giang_vien_id = ?, si_so_toi_da = ?
                WHERE id = ?
                """, lop.ma(), lop.hocPhanId(), lop.hocKyId(), lop.giangVienId(), lop.siSoToiDa(), lopHocPhanId);
    }

    public int xoa(Connection conn, long lopHocPhanId) throws SQLException {
        return Sql.ghi(conn, "DELETE FROM lop_hoc_phan WHERE id = ?", lopHocPhanId);
    }

    public int siSo(Connection conn, long lopHocPhanId) throws SQLException {
        return Sql.dem(conn, "SELECT COUNT(*) FROM dang_ky WHERE lop_hoc_phan_id = ?", lopHocPhanId);
    }

    public List<LuaChon> giangVien(Connection conn) throws SQLException {
        return Sql.danhSach(conn, "SELECT id, ho_ten FROM giang_vien ORDER BY ho_ten",
                rs -> new LuaChon(rs.getLong("id"), rs.getString("ho_ten")));
    }
}
