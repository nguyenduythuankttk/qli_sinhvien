package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import model.DonHocBong;
import model.Gpa;
import model.HocBong;
import model.HocBongForm;
import model.LuaChon;

public class HocBongDao {

    private static final String HOC_BONG = "SELECT hb.*, hk.ten AS hoc_ky, "
            + "(SELECT COUNT(*) FROM don_hoc_bong d WHERE d.hoc_bong_id = hb.id) AS so_don, "
            + "(SELECT COUNT(*) FROM don_hoc_bong d WHERE d.hoc_bong_id = hb.id AND d.trang_thai = 'DAT') AS da_duyet "
            + "FROM hoc_bong hb JOIN hoc_ky hk ON hk.id = hb.hoc_ky_id ";

    private static final Sql.DocDong<HocBong> DOC = rs -> new HocBong(
            rs.getLong("id"), rs.getString("ten"), rs.getLong("hoc_ky_id"), rs.getString("hoc_ky"),
            rs.getBigDecimal("so_tien"), rs.getInt("so_suat"), rs.getBigDecimal("gpa4_toi_thieu"),
            rs.getInt("tin_chi_toi_thieu"), rs.getObject("han_nop", LocalDateTime.class),
            rs.getInt("da_duyet"), rs.getInt("so_don"));

    public List<HocBong> danhSach(Connection conn) throws SQLException {
        return Sql.danhSach(conn, HOC_BONG + "ORDER BY hb.han_nop DESC, hb.id", DOC);
    }

    public Optional<HocBong> tim(Connection conn, long hocBongId) throws SQLException {
        return Sql.mot(conn, HOC_BONG + "WHERE hb.id = ?", DOC, hocBongId);
    }

    public void giuHocBong(Connection conn, long hocBongId) throws SQLException {
        Sql.mot(conn, "SELECT id FROM hoc_bong WHERE id = ? FOR UPDATE", rs -> rs.getLong("id"), hocBongId);
    }

    public List<LuaChon> hocKy(Connection conn) throws SQLException {
        return Sql.danhSach(conn, "SELECT id, ten FROM hoc_ky ORDER BY ngay_bat_dau DESC",
                rs -> new LuaChon(rs.getLong("id"), rs.getString("ten")));
    }

    public long them(Connection conn, HocBongForm form) throws SQLException {
        return Sql.them(conn, "INSERT INTO hoc_bong (ten, hoc_ky_id, so_tien, so_suat, gpa4_toi_thieu, "
                        + "tin_chi_toi_thieu, han_nop) VALUES (?, ?, ?, ?, ?, ?, ?)",
                form.ten(), form.hocKy(), form.tien(), form.suat(), form.gpa(), form.tinChi(), form.han());
    }

    public int capNhat(Connection conn, long hocBongId, HocBongForm form) throws SQLException {
        return Sql.ghi(conn, "UPDATE hoc_bong SET ten = ?, hoc_ky_id = ?, so_tien = ?, so_suat = ?, "
                        + "gpa4_toi_thieu = ?, tin_chi_toi_thieu = ?, han_nop = ? WHERE id = ?",
                form.ten(), form.hocKy(), form.tien(), form.suat(), form.gpa(), form.tinChi(), form.han(), hocBongId);
    }

    public int xoa(Connection conn, long hocBongId) throws SQLException {
        return Sql.ghi(conn, "DELETE FROM hoc_bong WHERE id = ?", hocBongId);
    }

    public List<DonHocBong> don(Connection conn, long hocBongId) throws SQLException {
        return Sql.danhSach(conn, "SELECT d.id, sv.ma_sv, sv.ho_ten, d.gpa4_luc_nop, d.gpa10_luc_nop, d.trang_thai "
                        + "FROM don_hoc_bong d JOIN sinh_vien sv ON sv.id = d.sinh_vien_id WHERE d.hoc_bong_id = ? "
                        + "ORDER BY d.gpa4_luc_nop DESC, d.gpa10_luc_nop DESC, d.id",
                rs -> new DonHocBong(rs.getLong("id"), rs.getString("ma_sv"), rs.getString("ho_ten"),
                        rs.getBigDecimal("gpa4_luc_nop"), rs.getBigDecimal("gpa10_luc_nop"),
                        rs.getString("trang_thai")), hocBongId);
    }

    public Map<Long, String> trangThaiDon(Connection conn, long sinhVienId) throws SQLException {
        Map<Long, String> trangThai = new HashMap<>();
        Sql.danhSach(conn, "SELECT hoc_bong_id, trang_thai FROM don_hoc_bong WHERE sinh_vien_id = ?",
                rs -> trangThai.put(rs.getLong("hoc_bong_id"), rs.getString("trang_thai")), sinhVienId);
        return trangThai;
    }

    public long nop(Connection conn, long hocBongId, long sinhVienId, Gpa gpa) throws SQLException {
        return Sql.them(conn, "INSERT INTO don_hoc_bong (hoc_bong_id, sinh_vien_id, gpa4_luc_nop, gpa10_luc_nop) "
                + "VALUES (?, ?, ?, ?)", hocBongId, sinhVienId, gpa.he4(), gpa.he10());
    }

    public Optional<Long> hocBongCuaDon(Connection conn, long donHocBongId) throws SQLException {
        return Sql.mot(conn, "SELECT hoc_bong_id FROM don_hoc_bong WHERE id = ?",
                rs -> rs.getLong("hoc_bong_id"), donHocBongId);
    }

    public long taiKhoanNopDon(Connection conn, long donHocBongId) throws SQLException {
        return Sql.mot(conn, "SELECT sv.tai_khoan_id FROM don_hoc_bong d JOIN sinh_vien sv ON sv.id = d.sinh_vien_id "
                + "WHERE d.id = ?", rs -> rs.getLong("tai_khoan_id"), donHocBongId).orElseThrow();
    }

    public int duyet(Connection conn, long nguoiDuyetId, long donHocBongId, String trangThai) throws SQLException {
        return Sql.ghi(conn, "UPDATE don_hoc_bong SET trang_thai = ?, nguoi_duyet_id = ?, duyet_luc = NOW() "
                + "WHERE id = ? AND trang_thai = 'CHO_DUYET'", trangThai, nguoiDuyetId, donHocBongId);
    }
}
