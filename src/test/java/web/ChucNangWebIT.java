package web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import web.TrinhDuyet.TraLoi;

class ChucNangWebIT extends WebThu {

    private static final String CHEN_MA = "\"'><script>alert(1)</script>";

    @BeforeEach
    void conHanNop() {
        ghi("UPDATE hoc_bong SET han_nop = NOW() + INTERVAL 30 DAY");
    }

    @ParameterizedTest
    @CsvSource({
            "admin,/trang-chu /doi-mat-khau /tai-khoan /tai-khoan?q=sv /tai-khoan/them /tai-khoan/sua?taiKhoanId=1 "
                    + "/tai-khoan/sua?taiKhoanId=7 /phan-quyen",
            "daotao,/trang-chu /khoa /khoa/them /khoa/sua?khoaId=1 /lop /lop/them /lop/sua?lopId=1 /giang-vien "
                    + "/giang-vien/them /giang-vien/sua?giangVienId=1 /sinh-vien /sinh-vien?q=zzz /sinh-vien/them "
                    + "/sinh-vien/sua?sinhVienId=1 /sinh-vien/chi-tiet?sinhVienId=1 /hoc-bong /hoc-bong/them "
                    + "/hoc-bong/sua?hocBongId=1 /hoc-bong/don?hocBongId=1 /hoc-bong/don?hocBongId=2",
            "gv01,/trang-chu /nhap-diem /nhap-diem/lop?lopHocPhanId=1 /nhap-diem/lop?lopHocPhanId=5",
            "sv01,/trang-chu /ho-so /bang-diem /xin-hoc-bong"})
    void moiTrangDeuMoDuoc(String ten, String cacTrang) {
        TrinhDuyet td = dangNhap(ten);
        for (String trang : cacTrang.split(" ")) {
            TraLoi tl = td.mo(trang);

            assertEquals(200, tl.ma(), trang);
            assertTrue(tl.co("ĐẠI HỌC"), trang);
            assertFalse(tl.co("${") || tl.co("<c:"), trang);
        }
    }

    @ParameterizedTest
    @CsvSource({"daotao,/sinh-vien/sua", "daotao,/sinh-vien/sua?sinhVienId=abc", "daotao,/sinh-vien/chi-tiet?sinhVienId=-1",
            "daotao,/hoc-bong/don?hocBongId=1.5", "gv01,/nhap-diem/lop?lopHocPhanId=", "admin,/tai-khoan/sua?taiKhoanId=0"})
    void thieuIdHoacIdSaiThi400(String ten, String duongDan) {
        assertEquals(400, dangNhap(ten).mo(duongDan).ma());
    }

    @ParameterizedTest
    @CsvSource({"daotao,/sinh-vien/sua?sinhVienId=999", "gv01,/nhap-diem/lop?lopHocPhanId=6",
            "daotao,/hoc-bong/don?hocBongId=999", "admin,/tai-khoan/sua?taiKhoanId=999"})
    void idKhongCoHoacKhongPhaiCuaMinhThi404(String ten, String duongDan) {
        assertEquals(404, dangNhap(ten).mo(duongDan).ma());
    }

    @Test
    void moHaiTabLuuTabMoTruocThiChiDoiSinhVienCuaTabDo() {
        TrinhDuyet td = dangNhap("daotao");
        td.mo("/sinh-vien/sua?sinhVienId=2");
        td.mo("/sinh-vien/sua?sinhVienId=3");

        TraLoi tl = guiSinhVien(td, "/sinh-vien/sua", "2", "SV002", "Trần Thị Bảo Ngọc");

        assertEquals("/sinh-vien/chi-tiet?sinhVienId=2&tb=luu", tl.chuyenToi());
        assertEquals("Trần Thị Bảo Ngọc", giaTri("SELECT ho_ten FROM sinh_vien WHERE id = 2"));
        assertEquals("Lê Minh Châu", giaTri("SELECT ho_ten FROM sinh_vien WHERE id = 3"));
    }

    @Test
    void luuLoiThiGiuLaiDuLieuDaNhap() {
        TrinhDuyet td = dangNhap("daotao");
        td.mo("/sinh-vien/them");

        TraLoi tl = guiSinhVien(td, "/sinh-vien/them", "", "SV001", "Người Mới");

        assertEquals(422, tl.ma());
        assertTrue(tl.co("Đã tồn tại") && tl.co("value=\"Người Mới\""));
        assertEquals(422, td.gui("/lop/them", "ma", "26A", "ten", "A", "khoaId", "abc").ma());
    }

    @Test
    void themSinhVienRoiSinhVienDangNhapXemHoSo() {
        TrinhDuyet daoTao = dangNhap("daotao");
        daoTao.mo("/sinh-vien/them");
        guiSinhVien(daoTao, "/sinh-vien/them", "", "SV011", "Lý Thảo My");

        assertTrue(dangNhap("sv011").mo("/ho-so").co("Lý Thảo My"));
    }

    @Test
    void moLinkXoaKhongXoaGi() {
        TrinhDuyet td = dangNhap("daotao");
        ghi("INSERT INTO khoa (id, ma, ten) VALUES (50, 'LUAT', 'Luật')");

        td.mo("/khoa/xoa?khoaId=50");
        assertEquals("1", giaTri("SELECT COUNT(*) FROM khoa WHERE id = 50"));

        assertEquals("/khoa?tb=xoa", td.gui("/khoa/xoa", "khoaId", "50").chuyenToi());
        assertEquals("0", giaTri("SELECT COUNT(*) FROM khoa WHERE id = 50"));
    }

    @Test
    void xoaKhoaDangDungThiBaoLoiVaConNguyenForm() {
        TrinhDuyet td = dangNhap("daotao");
        td.mo("/khoa");

        TraLoi tl = td.gui("/khoa/xoa", "khoaId", "1");

        assertTrue(tl.co("Đang được dùng") && tl.co("value=\"CNTT\""));
    }

    @Test
    void chenMaVaoTenThiChiHienThanhChu() {
        ghi("UPDATE sinh_vien SET ho_ten = '" + CHEN_MA.replace("'", "''") + "', email = '<script>alert(1)' WHERE id = 1");
        ghi("UPDATE khoa SET ten = '" + CHEN_MA.replace("'", "''") + "' WHERE id = 1");
        ghi("UPDATE hoc_bong SET ten = '" + CHEN_MA.replace("'", "''") + "'");
        ghi("UPDATE hoc_phan SET ten = '" + CHEN_MA.replace("'", "''") + "'");
        ghi("UPDATE hoc_ky SET ten = CONCAT('<script>alert(1)', id)");
        ghi("UPDATE lop SET ma = '<script>alert(1)' WHERE id = 1");

        kiemTraKhongChayMa("admin", "/tai-khoan", "/tai-khoan/sua?taiKhoanId=7");
        kiemTraKhongChayMa("daotao", "/sinh-vien", "/sinh-vien/chi-tiet?sinhVienId=1", "/sinh-vien/sua?sinhVienId=1",
                "/khoa", "/khoa/sua?khoaId=1", "/lop", "/lop/sua?lopId=1", "/giang-vien", "/giang-vien/sua?giangVienId=1",
                "/hoc-bong", "/hoc-bong/sua?hocBongId=1", "/hoc-bong/don?hocBongId=1",
                "/sinh-vien?q=%22%3E%3Cscript%3Ealert(1)%3C/script%3E");
        kiemTraKhongChayMa("gv01", "/nhap-diem", "/nhap-diem/lop?lopHocPhanId=5", "/nhap-diem/lop?lopHocPhanId=1");
        kiemTraKhongChayMa("sv01", "/trang-chu", "/ho-so", "/bang-diem", "/xin-hoc-bong");
    }

    @Test
    void adminBatTatQuyenQuaWeb() {
        TrinhDuyet admin = dangNhap("admin");
        TrinhDuyet sv = dangNhap("sv01");
        admin.mo("/phan-quyen");

        assertEquals("/phan-quyen?tb=luu",
                admin.gui("/phan-quyen", "vaiTroId", "4", "quyenId", "10", "quyenId", "12").chuyenToi());

        assertEquals(403, sv.mo("/xin-hoc-bong").ma());
        assertEquals(200, sv.mo("/bang-diem").ma());
        assertTrue(admin.gui("/phan-quyen", "vaiTroId", "1", "quyenId", "1").co("Admin phải giữ quyền này"));
    }

    @Test
    void quyenBatBuocCuaAdminHienDaTichVaKhoa() {
        assertTrue(dangNhap("admin").mo("/phan-quyen").co("checked disabled>"));
    }

    @Test
    void tenVaMaSinhVienKhongDinhNhau() {
        assertTrue(dangNhap("daotao").mo("/hoc-bong/don?hocBongId=1").co("Nguyễn Văn An <small>SV001</small>"));
    }

    @Test
    void adminKhoaTaiKhoanQuaWeb() {
        TrinhDuyet td = dangNhap("admin");
        td.mo("/tai-khoan/sua?taiKhoanId=7");

        assertEquals("/tai-khoan/sua?taiKhoanId=7&tb=luu",
                td.gui("/tai-khoan/trang-thai", "taiKhoanId", "7", "khoa", "true").chuyenToi());

        assertEquals("KHOA", giaTri("SELECT trang_thai FROM tai_khoan WHERE id = 7"));
        assertTrue(td.gui("/tai-khoan/trang-thai", "taiKhoanId", "1", "khoa", "true").co("Không thể tự khoá"));
    }

    @Test
    void giangVienNhapDiemRoiChot() {
        TrinhDuyet td = dangNhap("gv01");
        String[] id = giaTri("SELECT GROUP_CONCAT(id ORDER BY id) FROM dang_ky WHERE lop_hoc_phan_id = 5").split(",");
        td.mo("/nhap-diem/lop?lopHocPhanId=5");

        TraLoi sai = td.gui("/nhap-diem/lop", "lopHocPhanId", "5", "dangKyId", id[0], "diemQt", "7.5", "diemThi", "99");
        assertTrue(sai.co("Sai điểm") && sai.co("value=\"7.5\"") && sai.co("value=\"99\""));

        String[] truong = new String[2 + id.length * 6];
        truong[0] = "lopHocPhanId";
        truong[1] = "5";
        for (int i = 0; i < id.length; i++) {
            System.arraycopy(new String[] {"dangKyId", id[i], "diemQt", "8", "diemThi", "8.8"}, 0, truong, 2 + i * 6, 6);
        }
        assertEquals("/nhap-diem/lop?lopHocPhanId=5&tb=luu", td.gui("/nhap-diem/lop", truong).chuyenToi());
        assertEquals("/nhap-diem/lop?lopHocPhanId=5&tb=chot", td.gui("/nhap-diem/chot", "lopHocPhanId", "5").chuyenToi());

        TraLoi bangDiem = dangNhap("sv01").mo("/bang-diem");
        assertTrue(bangDiem.co("<td>8.5</td>") && bangDiem.co("4.00"));
    }

    @Test
    void thieuCotDiemThi400() {
        TrinhDuyet td = dangNhap("gv01");
        td.mo("/nhap-diem/lop?lopHocPhanId=5");

        assertEquals(400, td.gui("/nhap-diem/lop", "lopHocPhanId", "5", "dangKyId", "30", "diemQt", "7").ma());
    }

    @Test
    void chenSinhVienIdCuaBanVaoFormVanNopChoChinhMinh() {
        TrinhDuyet td = dangNhap("sv08");
        td.mo("/xin-hoc-bong");

        TraLoi tl = td.gui("/xin-hoc-bong/nop", "hocBongId", "2", "sinhVienId", "1", "nguoiThucHienId", "7");

        assertEquals("/xin-hoc-bong?tb=nop", tl.chuyenToi());
        assertEquals("8", giaTri("SELECT GROUP_CONCAT(sinh_vien_id) FROM don_hoc_bong WHERE hoc_bong_id = 2"));
    }

    @Test
    void duyetDonThiSinhVienThayKetQua() {
        TrinhDuyet td = dangNhap("daotao");
        td.mo("/hoc-bong/don?hocBongId=1");

        assertEquals("/hoc-bong/don?hocBongId=1&tb=luu",
                td.gui("/hoc-bong/duyet", "hocBongId", "1", "donHocBongId", "4", "ketQua", "DAT").chuyenToi());

        assertTrue(dangNhap("sv01").mo("/xin-hoc-bong").co("Đạt"));
        assertTrue(dangNhap("sv02").mo("/xin-hoc-bong").co("Chờ"));
        assertEquals(400, td.gui("/hoc-bong/duyet", "hocBongId", "1", "donHocBongId", "3", "ketQua", "X").ma());
    }

    private static TraLoi guiSinhVien(TrinhDuyet td, String duongDan, String sinhVienId, String maSv, String hoTen) {
        return td.gui(duongDan, "sinhVienId", sinhVienId, "maSv", maSv, "hoTen", hoTen, "ngaySinh", "2007-07-25",
                "gioiTinh", "NU", "email", "", "sdt", "", "lopId", "1", "trangThai", "DANG_HOC", "matKhau", "123456");
    }

    private static void kiemTraKhongChayMa(String ten, String... cacTrang) {
        TrinhDuyet td = dangNhap(ten);
        for (String trang : cacTrang) {
            TraLoi tl = td.mo(trang);

            assertEquals(200, tl.ma(), trang);
            assertFalse(tl.co("<script>alert"), trang);
        }
    }
}
