package dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import model.BuoiBaoNghi;
import model.BuoiDayBu;
import model.DonBaoNghi;
import model.TietHoc;
import model.TrangThaiDon;

public class BaoNghiDao {
    private static final String COT_BUOI = """
            lh.id AS lich_hoc_id, lp.id AS lop_hoc_phan_id, lp.ma AS ma_lop, hp.ten AS hoc_phan,
            gv.id AS giang_vien_id, gv.ho_ten AS giang_vien, lh.thu, hk.ngay_bat_dau, hk.ngay_ket_thuc
            """;
    private static final String BANG_BUOI = """
            FROM lich_hoc lh JOIN lop_hoc_phan lp ON lp.id = lh.lop_hoc_phan_id
            JOIN hoc_phan hp ON hp.id = lp.hoc_phan_id JOIN hoc_ky hk ON hk.id = lp.hoc_ky_id
            JOIN giang_vien gv ON gv.id = lp.giang_vien_id
            """;
    private static final String THONG_TIN = """
            SELECT bn.id AS bao_nghi_id, bn.ngay_nghi, bn.ly_do, bn.trang_thai AS trang_thai_nghi,
                   db.id AS day_bu_id, db.phong_id, p.ma AS phong, db.ngay_bu, db.tiet_bat_dau, db.tiet_ket_thuc,
                   db.trang_thai AS trang_thai_bu,
            """ + COT_BUOI + BANG_BUOI + """
            JOIN bao_nghi bn ON bn.lich_hoc_id = lh.id LEFT JOIN day_bu db ON db.bao_nghi_id = bn.id
            LEFT JOIN phong_hoc p ON p.id = db.phong_id
            """;

    public List<DonBaoNghi> cuaGiangVien(Connection conn, long taiKhoanId) throws SQLException {
        return Sql.danhSach(conn, THONG_TIN + " WHERE gv.tai_khoan_id = ? ORDER BY bn.ngay_nghi DESC, bn.id DESC",
                BaoNghiDao::docDon, taiKhoanId);
    }

    public List<DonBaoNghi> canDuyet(Connection conn) throws SQLException {
        return Sql.danhSach(conn, THONG_TIN + """
                WHERE bn.trang_thai = 'CHO_DUYET' OR db.trang_thai = 'CHO_DUYET'
                ORDER BY COALESCE(db.ngay_bu, bn.ngay_nghi), bn.id
                """, BaoNghiDao::docDon);
    }

    public Optional<BuoiBaoNghi> timBuoi(Connection conn, long taiKhoanId, long lichHocId) throws SQLException {
        return Sql.mot(conn, "SELECT " + COT_BUOI + BANG_BUOI + " WHERE lh.id = ? AND gv.tai_khoan_id = ?",
                BaoNghiDao::docBuoi, lichHocId, taiKhoanId);
    }

    public Optional<DonBaoNghi> timCuaGiangVien(Connection conn, long taiKhoanId, long baoNghiId) throws SQLException {
        return Sql.mot(conn, THONG_TIN + " WHERE bn.id = ? AND gv.tai_khoan_id = ?",
                BaoNghiDao::docDon, baoNghiId, taiKhoanId);
    }

    public Optional<DonBaoNghi> timTheoNgay(Connection conn, long taiKhoanId, long lichHocId, LocalDate ngay)
            throws SQLException {
        return Sql.mot(conn, THONG_TIN + " WHERE lh.id = ? AND bn.ngay_nghi = ? AND gv.tai_khoan_id = ?",
                BaoNghiDao::docDon, lichHocId, ngay, taiKhoanId);
    }

    public Optional<DonBaoNghi> tim(Connection conn, long baoNghiId) throws SQLException {
        return Sql.mot(conn, THONG_TIN + " WHERE bn.id = ?", BaoNghiDao::docDon, baoNghiId);
    }

    public long them(Connection conn, long lichHocId, LocalDate ngay, String lyDo) throws SQLException {
        return Sql.them(conn, "INSERT INTO bao_nghi (lich_hoc_id, ngay_nghi, ly_do) VALUES (?, ?, ?)",
                lichHocId, ngay, lyDo);
    }

    public int guiLai(Connection conn, long taiKhoanId, long baoNghiId, LocalDate ngay, String lyDo) throws SQLException {
        return Sql.ghi(conn, """
                UPDATE bao_nghi bn JOIN lich_hoc lh ON lh.id = bn.lich_hoc_id
                JOIN lop_hoc_phan lp ON lp.id = lh.lop_hoc_phan_id JOIN giang_vien gv ON gv.id = lp.giang_vien_id
                SET bn.ngay_nghi = ?, bn.ly_do = ?, bn.trang_thai = 'CHO_DUYET', bn.nguoi_duyet_id = NULL
                WHERE bn.id = ? AND gv.tai_khoan_id = ? AND bn.trang_thai IN ('TU_CHOI', 'DA_HUY')
                """, ngay, lyDo, baoNghiId, taiKhoanId);
    }

    public int huy(Connection conn, long taiKhoanId, long baoNghiId) throws SQLException {
        return Sql.ghi(conn, """
                UPDATE bao_nghi bn JOIN lich_hoc lh ON lh.id = bn.lich_hoc_id
                JOIN lop_hoc_phan lp ON lp.id = lh.lop_hoc_phan_id JOIN giang_vien gv ON gv.id = lp.giang_vien_id
                SET bn.trang_thai = 'DA_HUY'
                WHERE bn.id = ? AND gv.tai_khoan_id = ? AND bn.trang_thai = 'CHO_DUYET'
                """, baoNghiId, taiKhoanId);
    }

    public int duyet(Connection conn, long taiKhoanId, long baoNghiId, TrangThaiDon ketQua) throws SQLException {
        return Sql.ghi(conn, """
                UPDATE bao_nghi SET trang_thai = ?, nguoi_duyet_id = ?
                WHERE id = ? AND trang_thai = 'CHO_DUYET'
                """, ketQua.name(), taiKhoanId, baoNghiId);
    }

    public Set<Long> sinhVienCuaLop(Connection conn, long lopHocPhanId) throws SQLException {
        return new LinkedHashSet<>(Sql.danhSach(conn, """
                SELECT sv.tai_khoan_id FROM dang_ky dk JOIN sinh_vien sv ON sv.id = dk.sinh_vien_id
                WHERE dk.lop_hoc_phan_id = ? ORDER BY sv.tai_khoan_id
                """, rs -> rs.getLong(1), lopHocPhanId));
    }

    private static BuoiBaoNghi docBuoi(ResultSet rs) throws SQLException {
        return new BuoiBaoNghi(rs.getLong("lich_hoc_id"), rs.getLong("lop_hoc_phan_id"),
                rs.getLong("giang_vien_id"), rs.getString("ma_lop"), rs.getString("hoc_phan"),
                rs.getString("giang_vien"), rs.getInt("thu"), rs.getObject("ngay_bat_dau", LocalDate.class),
                rs.getObject("ngay_ket_thuc", LocalDate.class));
    }

    private static DonBaoNghi docDon(ResultSet rs) throws SQLException {
        Long dayBuId = rs.getObject("day_bu_id", Long.class);
        BuoiDayBu bu = dayBuId == null ? null : new BuoiDayBu(dayBuId, rs.getLong("phong_id"), rs.getString("phong"),
                rs.getObject("ngay_bu", LocalDate.class),
                new TietHoc(rs.getInt("tiet_bat_dau"), rs.getInt("tiet_ket_thuc")),
                TrangThaiDon.valueOf(rs.getString("trang_thai_bu")));
        return new DonBaoNghi(rs.getLong("bao_nghi_id"), docBuoi(rs), rs.getObject("ngay_nghi", LocalDate.class),
                rs.getString("ly_do"), TrangThaiDon.valueOf(rs.getString("trang_thai_nghi")), bu);
    }
}
