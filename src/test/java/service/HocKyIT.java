package service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import csdl.CsdlThu;

class HocKyIT extends CsdlThu {
    @Test
    void khongDoiNgayCuaKyDaMoLop() {
        var service = new HocKyService();
        var cu = service.lay(2, 2);
        var moi = new model.HocKyForm(cu.ten(), cu.ngayBatDau().minusDays(1).toString(), cu.ngayKetThuc().toString(),
                cu.dkMoLuc().toString(), cu.dkDongLuc().toString(), "24");
        assertEquals("Học kỳ đã có lớp", loi(() -> service.capNhat(2, 2, moi)));
        assertEquals(cu, service.lay(2, 2));
    }
}
