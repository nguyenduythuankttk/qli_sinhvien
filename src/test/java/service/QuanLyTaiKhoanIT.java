package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

import csdl.CsdlThu;
import model.TaiKhoan;
import model.TaiKhoanForm;
import model.Trang;
import util.KhongCoQuyenException;
import util.KhongTimThayException;
import util.ThamSoSaiException;

class QuanLyTaiKhoanIT extends CsdlThu {

    private static final long ADMIN = 1;
    private static final long DAO_TAO = 2;
    private static final long SV01 = 7;

    private final TaiKhoanService taiKhoan = new TaiKhoanService();
    private final PhanQuyenService phanQuyen = new PhanQuyenService();

    @Test
    void danhSachTimTheoTenDangNhapHoacHoTen() {
        assertEquals(16, taiKhoan.danhSach(ADMIN, "", 1).tong());
        assertEquals("sv01", taiKhoan.danhSach(ADMIN, "Văn An", 1).dong().get(0).tenDangNhap());
        assertEquals(4, taiKhoan.danhSach(ADMIN, "gv0", 1).tong());
        assertEquals(0, taiKhoan.danhSach(ADMIN, "%", 1).tong());
    }

    @Test
    void phanTrangKhongTrungKhongSot() {
        for (int i = 0; i < 10; i++) {
            ghi("INSERT INTO tai_khoan (ten_dang_nhap, mat_khau_hash, vai_tro_id) VALUES ('them" + i + "', 'x', 2)");
        }
        Trang<TaiKhoan> trang1 = taiKhoan.danhSach(ADMIN, "", 1);
        Trang<TaiKhoan> trang2 = taiKhoan.danhSach(ADMIN, "", 2);

        assertEquals(26, trang1.dong().stream().map(TaiKhoan::id).collect(java.util.stream.Collectors.toSet()).size()
                + trang2.dong().stream().filter(tk -> !trang1.dong().contains(tk)).count());
        assertEquals(2, trang1.soTrang());
    }

    @Test
    void themTaiKhoanRoiDangNhapDuoc() {
        long id = taiKhoan.them(ADMIN, new TaiKhoanForm("daotao2", "2", "matkhau"));

        assertEquals(id, taiKhoan.dangNhap("daotao2", "matkhau"));
        assertEquals("1", giaTri("SELECT COUNT(*) FROM nhat_ky WHERE tai_khoan_id = 1 AND hanh_dong = 'THEM' "
                + "AND ten_bang = 'tai_khoan' AND doi_tuong_id = " + id));
    }

    @Test
    void khongThemDuocTaiKhoanTrungHoacVaiTroCanHoSo() {
        assertEquals("Đã tồn tại", loi(() -> taiKhoan.them(ADMIN, new TaiKhoanForm("DAOTAO", "2", "matkhau"))));
        assertEquals("Chưa chọn vai trò", loi(() -> taiKhoan.them(ADMIN, new TaiKhoanForm("moi", "4", "matkhau"))));
        assertEquals("Mật khẩu từ 6 ký tự", loi(() -> taiKhoan.them(ADMIN, new TaiKhoanForm("moi", "2", "123"))));
    }

    @Test
    void khoaVaMoDungTaiKhoan() {
        taiKhoan.doiTrangThai(ADMIN, SV01, true);

        assertEquals("sv01", giaTri("SELECT GROUP_CONCAT(ten_dang_nhap) FROM tai_khoan WHERE trang_thai = 'KHOA'"));

        taiKhoan.doiTrangThai(ADMIN, SV01, false);
        assertEquals(SV01, taiKhoan.dangNhap("sv01", "123456"));
    }

    @Test
    void adminKhongTuKhoaKhongTuDoiVaiTro() {
        assertEquals("Không thể tự khoá", loi(() -> taiKhoan.doiTrangThai(ADMIN, ADMIN, true)));
        assertEquals("Không thể tự đổi vai trò", loi(() -> taiKhoan.doiVaiTro(ADMIN, ADMIN, "2")));
    }

    @Test
    void chiDoiVaiTroTaiKhoanKhongCoHoSo() {
        taiKhoan.doiVaiTro(ADMIN, DAO_TAO, "1");

        assertEquals("1", giaTri("SELECT vai_tro_id FROM tai_khoan WHERE id = 2"));
        assertEquals("Tài khoản gắn hồ sơ", loi(() -> taiKhoan.doiVaiTro(ADMIN, SV01, "1")));
    }

    @Test
    void datLaiMatKhauDungTaiKhoan() {
        taiKhoan.datLaiMatKhau(ADMIN, SV01, "matkhaumoi");

        assertEquals(SV01, taiKhoan.dangNhap("sv01", "matkhaumoi"));
        assertEquals(8L, taiKhoan.dangNhap("sv02", "123456"));
    }

    @Test
    void khongCoTaiKhoanThiKhongTimThay() {
        assertThrows(KhongTimThayException.class, () -> taiKhoan.lay(ADMIN, 999));
        assertThrows(KhongTimThayException.class, () -> taiKhoan.doiTrangThai(ADMIN, 999, true));
        assertThrows(KhongTimThayException.class, () -> taiKhoan.datLaiMatKhau(ADMIN, 999, "matkhau"));
    }

    @Test
    void nguoiKhacKhongQuanLyDuocTaiKhoan() {
        assertThrows(KhongCoQuyenException.class, () -> taiKhoan.danhSach(DAO_TAO, "", 1));
        assertThrows(KhongCoQuyenException.class, () -> taiKhoan.datLaiMatKhau(SV01, ADMIN, "matkhau"));
        assertThrows(KhongCoQuyenException.class, () -> phanQuyen.capNhat(SV01, 4, Set.of(1L)));
    }

    @Test
    void capNhatQuyenChiDoiDungVaiTro() {
        phanQuyen.capNhat(ADMIN, 4, Set.of(7L, 12L));

        assertEquals("7,12", quyenCua(4));
        assertEquals("7,8,9,15,17", quyenCua(3));
        assertEquals("1,2,14", quyenCua(1));
    }

    @Test
    void goHetQuyenCuaVaiTroDuoc() {
        phanQuyen.capNhat(ADMIN, 4, Set.of());

        assertEquals(null, quyenCua(4));
    }

    @Test
    void adminLuonGiuQuyenPhanQuyen() {
        assertEquals("Admin phải giữ quyền này", loi(() -> phanQuyen.capNhat(ADMIN, 1, Set.of(1L))));
        assertEquals("1,2,14", quyenCua(1));
    }

    @Test
    void vaiTroHoacQuyenKhongCoThiChan() {
        assertThrows(KhongTimThayException.class, () -> phanQuyen.capNhat(ADMIN, 99, Set.of(1L)));
        assertThrows(ThamSoSaiException.class, () -> phanQuyen.capNhat(ADMIN, 4, Set.of(99L)));
        assertTrue(quyenCua(4).contains("12"));
    }

    private static String quyenCua(long vaiTroId) {
        return giaTri("SELECT GROUP_CONCAT(quyen_id ORDER BY quyen_id) FROM vai_tro_quyen WHERE vai_tro_id = " + vaiTroId);
    }
}
