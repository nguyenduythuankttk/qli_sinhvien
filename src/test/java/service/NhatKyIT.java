package service;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import model.SinhVienForm;
import csdl.CsdlThu;
import org.junit.jupiter.api.Test;

class NhatKyIT extends CsdlThu {
    private final NhatKyService nhatKy = new NhatKyService();

    @Test
    void adminThayBanGhiSauKhiSuaSinhVien() {
        var sinhVien = new SinhVienService();
        var form = SinhVienForm.tu(sinhVien.lay(2, 1));
        sinhVien.capNhat(2, 1, form);
        var moi = nhatKy.tim(1, "daotao", LocalDate.now(), 1).dong().get(0);
        assertEquals("CAP_NHAT", moi.hanhDong());
        assertEquals("sinh_vien", moi.tenBang());
        assertEquals(1, moi.doiTuongId());
    }

    @Test
    void phanTrangTheoNgayVaTaiKhoan() {
        for (int i = 1; i <= 21; i++) {
            ghi("INSERT INTO nhat_ky(tai_khoan_id,hanh_dong,ten_bang,doi_tuong_id,luc) "
                    + "VALUES(2,'CAP_NHAT','sinh_vien'," + i + ",'2026-01-01 08:00:00')");
        }
        var ngay = LocalDate.of(2026, 1, 1);
        var trang1 = nhatKy.tim(1, "daotao", ngay, 1);
        var trang2 = nhatKy.tim(1, "daotao", ngay, 2);
        assertEquals(20, trang1.dong().size());
        assertEquals(21, trang1.dong().get(0).doiTuongId());
        assertEquals(1, trang2.dong().get(0).doiTuongId());
        assertEquals(2, trang2.soTrang());
        assertEquals(0, nhatKy.tim(1, "gv01", ngay, 1).tong());
        assertEquals(0, nhatKy.tim(1, "daotao", ngay.plusDays(1), 1).tong());
    }
}
