package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import csdl.CsdlThu;
import model.SinhVien;
import model.SinhVienForm;
import util.KhongCoQuyenException;
import util.KhongTimThayException;

class SinhVienIT extends CsdlThu {

    private static final long DAO_TAO = 2;
    private static final long SV01 = 7;
    private static final long SV02 = 8;

    private final SinhVienService service = new SinhVienService();

    @Test
    void timTheoMaTenLop() {
        assertEquals(10, service.danhSach(DAO_TAO, "", 1).tong());
        assertEquals("SV003", service.danhSach(DAO_TAO, "minh châu", 1).dong().get(0).maSv());
        assertEquals(3, service.danhSach(DAO_TAO, "25KT1", 1).tong());
    }

    @Test
    void themSinhVienThiCoTaiKhoanDangNhap() {
        long id = service.them(DAO_TAO, form("SV011", "Lý Thảo My", "2007-06-01", "1"));
        TaiKhoanService taiKhoan = new TaiKhoanService();

        long taiKhoanId = taiKhoan.dangNhap("sv011", "matkhau");

        assertEquals(id, service.hoSo(taiKhoanId).id());
        assertEquals("Sinh viên", taiKhoan.nguoiDung(taiKhoanId).orElseThrow().vaiTro());
    }

    @Test
    void nhapSaiThiChan() {
        assertEquals("Đã tồn tại", loi(() -> service.them(DAO_TAO, form("SV001", "An", "2007-06-01", "1"))));
        assertEquals("Thiếu họ tên", loi(() -> service.them(DAO_TAO, form("SV011", "", "2007-06-01", "1"))));
        assertEquals("Sai ngày sinh", loi(() -> service.them(DAO_TAO, form("SV011", "An", "2999-01-01", "1"))));
        assertEquals("Chưa chọn lớp", loi(() -> service.them(DAO_TAO, form("SV011", "An", "2007-06-01", ""))));
        assertEquals("16", giaTri("SELECT COUNT(*) FROM tai_khoan"));
    }

    @Test
    void capNhatChiDoiDungSinhVien() {
        String cacSinhVienKhac = "SELECT GROUP_CONCAT(ho_ten ORDER BY id) FROM sinh_vien WHERE id <> 2";
        String truoc = giaTri(cacSinhVienKhac);

        service.capNhat(DAO_TAO, 2, form("SV002", "Trần Thị Bảo Ngọc", "2007-07-25", "3"));

        SinhVien sv = service.lay(DAO_TAO, 2);
        assertEquals("Trần Thị Bảo Ngọc", sv.hoTen());
        assertEquals("25KT1", sv.lop());
        assertEquals(truoc, giaTri(cacSinhVienKhac));
        assertEquals("2", giaTri("SELECT doi_tuong_id FROM nhat_ky WHERE ten_bang = 'sinh_vien'"));
    }

    @Test
    void sinhVienChiXemHoSoMinh() {
        assertEquals("SV001", service.hoSo(SV01).maSv());
        assertEquals("SV002", service.hoSo(SV02).maSv());
        assertThrows(KhongCoQuyenException.class, () -> service.lay(SV01, 2));
        assertThrows(KhongCoQuyenException.class, () -> service.capNhat(SV01, 1, form("SV001", "A", "2007-01-01", "1")));
        assertThrows(KhongCoQuyenException.class, () -> service.hoSo(DAO_TAO));
    }

    @Test
    void xoaSinhVien() {
        long id = service.them(DAO_TAO, form("SV011", "Lý Thảo My", "2007-06-01", "1"));

        service.xoa(DAO_TAO, id);

        assertEquals("0", giaTri("SELECT COUNT(*) FROM tai_khoan WHERE ten_dang_nhap = 'sv011'"));
        assertEquals("Đang được dùng", loi(() -> service.xoa(DAO_TAO, 1)));
        assertThrows(KhongTimThayException.class, () -> service.xoa(DAO_TAO, 999));
    }

    private static SinhVienForm form(String ma, String hoTen, String ngaySinh, String lopId) {
        return new SinhVienForm(ma, hoTen, ngaySinh, "NU", "", "", lopId, "DANG_HOC", "matkhau");
    }
}
