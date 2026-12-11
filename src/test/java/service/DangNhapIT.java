package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import csdl.CsdlThu;
import model.NguoiDung;
import model.Quyen;
import util.Db;
import util.KhongCoQuyenException;

class DangNhapIT extends CsdlThu {

    private final TaiKhoanService service = new TaiKhoanService();

    @Test
    void dungMatKhauThiTraVeTaiKhoanId() {
        assertEquals(7L, service.dangNhap("sv01", "123456"));
    }

    @Test
    void saiMatKhauHoacSaiTenBaoCungMotLoi() {
        assertEquals("Sai tài khoản hoặc mật khẩu", loi(() -> service.dangNhap("sv01", "sai")));
        assertEquals("Sai tài khoản hoặc mật khẩu", loi(() -> service.dangNhap("khongco", "123456")));
    }

    @Test
    void taiKhoanKhoaKhongDangNhapDuoc() {
        ghi("UPDATE tai_khoan SET trang_thai = 'KHOA' WHERE id = 7");

        assertEquals("Tài khoản đã khoá", loi(() -> service.dangNhap("sv01", "123456")));
        assertTrue(service.nguoiDung(7).isEmpty());
    }

    @Test
    void nguoiDungCoTenVaQuyenTheoVaiTro() {
        NguoiDung sv = service.nguoiDung(7).orElseThrow();

        assertEquals("Nguyễn Văn An", sv.ten());
        assertTrue(sv.co(Quyen.DIEM_XEM));
        assertFalse(sv.co(Quyen.SINH_VIEN_QUAN_LY));
        assertEquals("admin", service.nguoiDung(1).orElseThrow().ten());
    }

    @Test
    void doiMatKhauChiDoiCuaChinhMinh() {
        service.doiMatKhau(7, "123456", "matkhaumoi", "matkhaumoi");

        assertEquals(7L, service.dangNhap("sv01", "matkhaumoi"));
        assertEquals(8L, service.dangNhap("sv02", "123456"));
        assertEquals("DOI_MAT_KHAU", giaTri("SELECT hanh_dong FROM nhat_ky WHERE tai_khoan_id = 7 AND doi_tuong_id = 7"));
    }

    @Test
    void doiMatKhauSaiThiGiuNguyen() {
        assertEquals("Sai mật khẩu cũ", loi(() -> service.doiMatKhau(7, "sai", "matkhaumoi", "matkhaumoi")));
        assertEquals("Mật khẩu không khớp", loi(() -> service.doiMatKhau(7, "123456", "matkhaumoi", "khac123")));

        assertEquals(7L, service.dangNhap("sv01", "123456"));
    }

    @Test
    void yeuCauQuyenDocLaiTuCsdlMoiLan() {
        Db.giaoDich(conn -> PhanQuyen.yeuCau(conn, 7, Quyen.DIEM_XEM));

        ghi("DELETE vq FROM vai_tro_quyen vq JOIN quyen q ON q.id = vq.quyen_id WHERE q.ma = 'DIEM_XEM'");

        assertThrows(KhongCoQuyenException.class,
                () -> Db.giaoDich(conn -> PhanQuyen.yeuCau(conn, 7, Quyen.DIEM_XEM)));
    }

    @Test
    void taiKhoanKhoaThiMatHetQuyen() {
        ghi("UPDATE tai_khoan SET trang_thai = 'KHOA' WHERE id = 7");

        assertThrows(KhongCoQuyenException.class,
                () -> Db.giaoDich(conn -> PhanQuyen.yeuCau(conn, 7, Quyen.DIEM_XEM)));
    }

    @Test
    void moiQuyenTrongCodeDeuCoTrongCsdl() {
        for (Quyen quyen : Quyen.values()) {
            assertEquals("1", giaTri("SELECT COUNT(*) FROM quyen WHERE ma = '" + quyen + "'"), quyen.name());
        }
        assertEquals(String.valueOf(Quyen.values().length), giaTri("SELECT COUNT(*) FROM quyen"));
    }
}
