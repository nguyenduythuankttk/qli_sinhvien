package csdl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mindrot.jbcrypt.BCrypt;

import util.Db;
import util.LoiCsdlException;

class CsdlMauIT extends CsdlThu {

    private static final String DIEM_TONG = "ROUND(d.diem_qt * 0.4 + d.diem_thi * 0.6, 1)";

    private static final Map<String, Set<String>> QUYEN_THEO_KE_HOACH = Map.of(
            "ADMIN", Set.of("TAI_KHOAN_QUAN_LY", "PHAN_QUYEN_QUAN_LY", "NHAT_KY_XEM"),
            "DAO_TAO", Set.of("SINH_VIEN_QUAN_LY", "DANH_MUC_QUAN_LY", "HOC_BONG_QUAN_LY", "BAO_NGHI_DUYET", "LICH_THI_QUAN_LY", "THONG_KE_XEM"),
            "GIANG_VIEN", Set.of("LICH_XEM", "DIEM_NHAP", "BAO_NGHI_GUI", "DIEM_DANH", "LICH_THI_XEM"),
            "SINH_VIEN", Set.of("LICH_XEM", "HO_SO_XEM", "DANG_KY_TIN_CHI", "DIEM_XEM", "HOC_BONG_NOP_DON", "LICH_THI_XEM"));

    @Test
    void duHaiMuoiLamBang() {
        assertEquals("25", giaTri("SELECT COUNT(*) FROM information_schema.tables "
                + "WHERE table_schema = DATABASE()"));
    }

    @Test
    void quyenCuaTungVaiTroDungKeHoach() {
        assertEquals("18", giaTri("SELECT COUNT(*) FROM quyen"));
        QUYEN_THEO_KE_HOACH.forEach((vaiTro, quyen) -> assertEquals(new TreeSet<>(quyen), cot(
                "SELECT q.ma FROM vai_tro_quyen vq JOIN quyen q ON q.id = vq.quyen_id "
                + "JOIN vai_tro v ON v.id = vq.vai_tro_id WHERE v.ma = '" + vaiTro + "'"), vaiTro));
    }

    @Test
    void moiVaiTroCoTaiKhoanDangNhapDuoc() {
        assertEquals("4", giaTri("SELECT COUNT(DISTINCT vai_tro_id) FROM tai_khoan WHERE trang_thai = 'HOAT_DONG'"));
        for (String hash : cot("SELECT mat_khau_hash FROM tai_khoan")) {
            assertTrue(BCrypt.checkpw("123456", hash));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "INSERT INTO dang_ky (sinh_vien_id, lop_hoc_phan_id, dang_ky_luc) "
                    + "SELECT sinh_vien_id, lop_hoc_phan_id, NOW() FROM dang_ky LIMIT 1",
            "UPDATE diem SET diem_thi = 10.1 LIMIT 1",
            "UPDATE diem SET diem_qt = -0.1 LIMIT 1",
            "UPDATE lich_hoc SET tiet_ket_thuc = tiet_bat_dau - 1 WHERE tiet_bat_dau > 1 LIMIT 1",
            "UPDATE hoc_ky SET ngay_ket_thuc = ngay_bat_dau LIMIT 1",
            "UPDATE hoc_bong SET so_suat = 0 LIMIT 1",
            "UPDATE hoc_bong SET gpa4_toi_thieu = 4.1 LIMIT 1",
            "DELETE FROM khoa WHERE id IN (SELECT khoa_id FROM lop)",
            "DELETE FROM dang_ky WHERE id IN (SELECT dang_ky_id FROM diem)",
            "INSERT INTO day_bu (bao_nghi_id, phong_id, ngay_bu, tiet_bat_dau, tiet_ket_thuc) "
                    + "SELECT bao_nghi_id, phong_id, ngay_bu, tiet_bat_dau, tiet_ket_thuc FROM day_bu LIMIT 1"
    })
    void csdlChanDuLieuSai(String sql) {
        LoiCsdlException loi = assertThrows(LoiCsdlException.class, () -> Db.giaoDich(conn -> {
            try (Statement st = conn.createStatement()) {
                int soDong = st.executeUpdate(sql);
                throw new AssertionError("Không bị chặn, " + soDong + " dòng: " + sql);
            }
        }));

        String maLoi = ((SQLException) loi.getCause()).getSQLState();
        assertFalse(maLoi.startsWith("42"), "Câu SQL sai, không phải bị ràng buộc chặn: " + loi.getMessage());
    }

    @Test
    void lichMauKhongTrungPhongHoacGiangVien() {
        assertEquals("0", giaTri("SELECT COUNT(*) FROM lich_hoc a JOIN lich_hoc b ON a.id < b.id AND a.thu = b.thu "
                + "AND a.tiet_bat_dau <= b.tiet_ket_thuc AND b.tiet_bat_dau <= a.tiet_ket_thuc "
                + "JOIN lop_hoc_phan la ON la.id = a.lop_hoc_phan_id JOIN lop_hoc_phan lb ON lb.id = b.lop_hoc_phan_id "
                + "WHERE la.hoc_ky_id = lb.hoc_ky_id AND (a.phong_id = b.phong_id OR la.giang_vien_id = lb.giang_vien_id)"));
    }

    @Test
    void ngayNghiMauDungThuVaTrongHocKy() {
        assertEquals("0", giaTri("SELECT COUNT(*) FROM bao_nghi bn JOIN lich_hoc lh ON lh.id = bn.lich_hoc_id "
                + "JOIN lop_hoc_phan l ON l.id = lh.lop_hoc_phan_id JOIN hoc_ky hk ON hk.id = l.hoc_ky_id "
                + "WHERE WEEKDAY(bn.ngay_nghi) + 2 <> lh.thu "
                + "OR bn.ngay_nghi NOT BETWEEN hk.ngay_bat_dau AND hk.ngay_ket_thuc"));
    }

    @Test
    void gpaTrongDonHocBongKhopVoiBangDiem() {
        String thang4 = "CASE WHEN " + DIEM_TONG + " >= 8.5 THEN 4 WHEN " + DIEM_TONG + " >= 7 THEN 3 WHEN "
                + DIEM_TONG + " >= 5.5 THEN 2 WHEN " + DIEM_TONG + " >= 4 THEN 1 ELSE 0 END";
        assertTrue(Integer.parseInt(giaTri("SELECT COUNT(*) FROM don_hoc_bong")) > 0);
        assertEquals("0", giaTri("SELECT COUNT(*) FROM don_hoc_bong don JOIN hoc_bong hb ON hb.id = don.hoc_bong_id JOIN ("
                + "SELECT dk.sinh_vien_id, l.hoc_ky_id, SUM(hp.so_tin_chi) tc, "
                + "ROUND(SUM(" + thang4 + " * hp.so_tin_chi) / SUM(hp.so_tin_chi), 2) gpa4, "
                + "ROUND(SUM(" + DIEM_TONG + " * hp.so_tin_chi) / SUM(hp.so_tin_chi), 2) gpa10 "
                + "FROM diem d JOIN dang_ky dk ON dk.id = d.dang_ky_id JOIN lop_hoc_phan l ON l.id = dk.lop_hoc_phan_id "
                + "JOIN hoc_phan hp ON hp.id = l.hoc_phan_id WHERE l.da_chot_diem GROUP BY dk.sinh_vien_id, l.hoc_ky_id) g "
                + "ON g.sinh_vien_id = don.sinh_vien_id AND g.hoc_ky_id = hb.hoc_ky_id "
                + "WHERE g.gpa4 <> don.gpa4_luc_nop OR g.gpa10 <> don.gpa10_luc_nop "
                + "OR g.gpa4 < hb.gpa4_toi_thieu OR g.tc < hb.tin_chi_toi_thieu"));
    }

    private static Set<String> cot(String sql) {
        return Db.doc(conn -> {
            Set<String> ketQua = new TreeSet<>();
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    ketQua.add(rs.getString(1));
                }
            }
            return ketQua;
        });
    }
}
