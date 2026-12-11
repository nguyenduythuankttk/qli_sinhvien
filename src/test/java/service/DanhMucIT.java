package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import csdl.CsdlThu;
import model.GiangVienForm;
import model.KhoaForm;
import model.LopForm;
import util.KhongCoQuyenException;
import util.KhongTimThayException;

class DanhMucIT extends CsdlThu {

    private static final long DAO_TAO = 2;
    private static final long GV01 = 3;

    private final KhoaService khoa = new KhoaService();
    private final LopService lop = new LopService();
    private final GiangVienService giangVien = new GiangVienService();

    @Test
    void timKhoaTheoMaHoacTen() {
        assertEquals(3, khoa.danhSach(DAO_TAO, "").size());
        assertEquals("KT", khoa.danhSach(DAO_TAO, "kinh").get(0).ma());
        assertEquals("CNTT", khoa.danhSach(DAO_TAO, "cntt").get(0).ma());
    }

    @Test
    void themSuaXoaKhoa() {
        long id = khoa.them(DAO_TAO, new KhoaForm("LUAT", "Luật"));
        khoa.capNhat(DAO_TAO, id, new KhoaForm("LUAT", "Luật học"));
        assertEquals("Luật học", khoa.lay(DAO_TAO, id).ten());

        khoa.xoa(DAO_TAO, id);

        assertThrows(KhongTimThayException.class, () -> khoa.lay(DAO_TAO, id));
        assertEquals("THEM,CAP_NHAT,XOA", giaTri("SELECT GROUP_CONCAT(hanh_dong ORDER BY id) FROM nhat_ky "
                + "WHERE ten_bang = 'khoa' AND doi_tuong_id = " + id));
    }

    @Test
    void khoaTrungMaHoacDangDungThiChan() {
        assertEquals("Đã tồn tại", loi(() -> khoa.them(DAO_TAO, new KhoaForm("CNTT", "Khác"))));
        assertEquals("Đang được dùng", loi(() -> khoa.xoa(DAO_TAO, 1)));
        assertEquals("Thiếu tên khoa", loi(() -> khoa.them(DAO_TAO, new KhoaForm("LUAT", ""))));
        assertEquals("3", giaTri("SELECT COUNT(*) FROM khoa"));
    }

    @Test
    void suaKhoaKhongTonTaiThiKhongGhiNhatKy() {
        assertThrows(KhongTimThayException.class, () -> khoa.capNhat(DAO_TAO, 999, new KhoaForm("LUAT", "Luật")));

        assertEquals("0", giaTri("SELECT COUNT(*) FROM nhat_ky"));
    }

    @Test
    void themSuaXoaLop() {
        long id = lop.them(DAO_TAO, new LopForm("26NN1", "Ngoại ngữ 1", "3"));
        lop.capNhat(DAO_TAO, id, new LopForm("26NN1", "Ngoại ngữ 1", "1"));

        assertEquals("Công nghệ thông tin", lop.lay(DAO_TAO, id).khoa());
        lop.xoa(DAO_TAO, id);
        assertEquals("Đang được dùng", loi(() -> lop.xoa(DAO_TAO, 1)));
        assertEquals("Chưa chọn khoa", loi(() -> lop.them(DAO_TAO, new LopForm("26X", "X", ""))));
        assertEquals("Lựa chọn không tồn tại", loi(() -> lop.them(DAO_TAO, new LopForm("26X", "X", "99"))));
    }

    @Test
    void themGiangVienThiCoTaiKhoanDangNhap() {
        long id = giangVien.them(DAO_TAO, new GiangVienForm("GV099", "Mai Anh", "mai@example.com", "1", "matkhau"));
        TaiKhoanService taiKhoan = new TaiKhoanService();

        long taiKhoanId = taiKhoan.dangNhap("gv099", "matkhau");

        assertEquals("Mai Anh", taiKhoan.nguoiDung(taiKhoanId).orElseThrow().ten());
        assertEquals("Giảng viên", taiKhoan.nguoiDung(taiKhoanId).orElseThrow().vaiTro());
        assertEquals("gv099", giangVien.lay(DAO_TAO, id).taiKhoan());
    }

    @Test
    void themGiangVienLoiThiKhongDeLaiTaiKhoanThua() {
        assertEquals("Lựa chọn không tồn tại", loi(() -> giangVien.them(DAO_TAO,
                new GiangVienForm("GV099", "Mai Anh", "", "99", "matkhau"))));

        assertEquals("0", giaTri("SELECT COUNT(*) FROM tai_khoan WHERE ten_dang_nhap = 'gv099'"));
    }

    @Test
    void suaGiangVienKhongDoiTaiKhoan() {
        giangVien.capNhat(DAO_TAO, 1, new GiangVienForm("GV001", "Trần Văn Bình", "", "2", ""));

        assertEquals("Kinh tế", giangVien.lay(DAO_TAO, 1).khoa());
        assertEquals(GV01, new TaiKhoanService().dangNhap("gv01", "123456"));
    }

    @Test
    void xoaGiangVienChuaDungThiXoaCaTaiKhoan() {
        long id = giangVien.them(DAO_TAO, new GiangVienForm("GV099", "Mai Anh", "", "1", "matkhau"));

        giangVien.xoa(DAO_TAO, id);

        assertEquals("0", giaTri("SELECT COUNT(*) FROM tai_khoan WHERE ten_dang_nhap = 'gv099'"));
        assertEquals("Đang được dùng", loi(() -> giangVien.xoa(DAO_TAO, 1)));
        assertEquals("Sai email", loi(() -> giangVien.them(DAO_TAO,
                new GiangVienForm("GV098", "Mai Anh", "khong-phai-email", "1", "matkhau"))));
    }

    @Test
    void giangVienKhongSuaDuocDanhMuc() {
        assertThrows(KhongCoQuyenException.class, () -> khoa.xoa(GV01, 1));
        assertThrows(KhongCoQuyenException.class, () -> lop.danhSach(GV01, ""));
        assertThrows(KhongCoQuyenException.class, () -> giangVien.lay(GV01, 1));
    }
}
