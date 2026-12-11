package web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import web.TrinhDuyet.TraLoi;

class PhanQuyenWebIT extends WebThu {

    @ParameterizedTest
    @ValueSource(strings = {"/", "/trang-chu", "/sinh-vien", "/khong-co-trang-nay"})
    void chuaDangNhapThiVeTrangDangNhap(String duongDan) {
        TraLoi tl = moTrinhDuyet().mo(duongDan);

        assertEquals(302, tl.ma());
        assertEquals("/dang-nhap", tl.chuyenToi());
    }

    @ParameterizedTest
    @ValueSource(strings = {"admin", "daotao", "gv01", "sv01"})
    void bonVaiTroDangNhapDuoc(String ten) {
        TrinhDuyet td = moTrinhDuyet();
        td.mo("/dang-nhap");

        assertEquals("/trang-chu", td.gui("/dang-nhap", "tenDangNhap", ten, "matKhau", "123456").chuyenToi());
        assertEquals(200, td.mo("/trang-chu").ma());
    }

    @Test
    void dangNhapSaiHienLoiVaGiuTen() {
        TraLoi tl = moTrinhDuyet().gui("/dang-nhap", "tenDangNhap", "sv01", "matKhau", "sai");

        assertEquals(422, tl.ma());
        assertTrue(tl.co("Sai tài khoản hoặc mật khẩu"));
        assertTrue(tl.co("value=\"sv01\""));
    }

    @Test
    void dangNhapXongDoiMaPhien() {
        TrinhDuyet td = moTrinhDuyet();
        td.mo("/dang-nhap");
        td.gui("/dang-nhap", "tenDangNhap", "sv01", "matKhau", "123456");
        String lan1 = td.maPhien();
        td.gui("/dang-nhap", "tenDangNhap", "sv01", "matKhau", "123456");

        assertFalse(lan1.isEmpty());
        assertNotEquals(lan1, td.maPhien());
    }

    @ParameterizedTest
    @CsvSource({"sv01,/sinh-vien", "sv01,/tai-khoan", "sv01,/nhap-diem", "gv01,/hoc-bong", "gv01,/bang-diem",
            "daotao,/phan-quyen", "admin,/sinh-vien", "sv01,/sinh-vien/../tai-khoan", "sv01,/sinh-vien;a=b/sua"})
    void saiQuyenThi403(String ten, String duongDan) {
        TraLoi tl = dangNhap(ten).mo(duongDan);

        assertEquals(403, tl.ma());
        assertTrue(tl.co("Không có quyền"));
    }

    @Test
    void trangKhongCoThi404() {
        TraLoi tl = dangNhap("sv01").mo("/khong-co-trang-nay");

        assertEquals(404, tl.ma());
        assertTrue(tl.co("Không tìm thấy"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "sai"})
    void thieuTokenCsrfThi403(String token) {
        TrinhDuyet td = dangNhap("sv01");

        assertEquals(403, td.guiVoiCsrf(token, "/doi-mat-khau",
                "matKhauCu", "123456", "matKhauMoi", "matkhaumoi", "nhapLai", "matkhaumoi").ma());
        assertEquals("0", giaTri("SELECT COUNT(*) FROM nhat_ky"));
    }

    @Test
    void doiMatKhauQuaWeb() {
        TrinhDuyet td = dangNhap("sv01");
        td.mo("/doi-mat-khau");

        TraLoi tl = td.gui("/doi-mat-khau",
                "matKhauCu", "123456", "matKhauMoi", "matkhaumoi", "nhapLai", "matkhaumoi");

        assertEquals("/trang-chu?tb=luu", tl.chuyenToi());
        assertTrue(td.mo(tl.chuyenToi()).co("Đã lưu"));
    }

    @Test
    void goQuyenThiBiChanNgayLanBamKeTiep() {
        TrinhDuyet td = dangNhap("sv01");
        assertEquals(200, td.mo("/bang-diem").ma());

        ghi("DELETE vq FROM vai_tro_quyen vq JOIN quyen q ON q.id = vq.quyen_id WHERE q.ma = 'DIEM_XEM'");

        assertEquals(403, td.mo("/bang-diem").ma());
    }

    @Test
    void khoaTaiKhoanThiBiDayRaNgay() {
        TrinhDuyet td = dangNhap("sv01");

        ghi("UPDATE tai_khoan SET trang_thai = 'KHOA' WHERE ten_dang_nhap = 'sv01'");

        assertEquals("/dang-nhap", td.mo("/trang-chu").chuyenToi());
    }

    @Test
    void dangXuatXongPhaiDangNhapLai() {
        TrinhDuyet td = dangNhap("sv01");
        td.mo("/trang-chu");

        assertEquals("/dang-nhap", td.gui("/dang-xuat").chuyenToi());
        assertEquals("/dang-nhap", td.mo("/trang-chu").chuyenToi());
    }

    @Test
    void menuHienTheoQuyen() {
        TraLoi sv = dangNhap("sv01").mo("/trang-chu");
        TraLoi daoTao = dangNhap("daotao").mo("/trang-chu");

        assertTrue(sv.co("/bang-diem") && !sv.co("/sinh-vien"));
        assertTrue(daoTao.co("/sinh-vien") && !daoTao.co("/bang-diem"));
    }

    @Test
    void khongLoFileNoiBo() {
        TrinhDuyet td = dangNhap("admin");

        assertEquals(404, td.mo("/WEB-INF/web.xml").ma());
        assertEquals(404, td.mo("/WEB-INF/classes/db.properties").ma());
    }
}
