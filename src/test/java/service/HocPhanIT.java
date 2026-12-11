package service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import csdl.CsdlThu;

class HocPhanIT extends CsdlThu {
    @Test
    void themHocPhanCoMonTruoc() {
        var service = new HocPhanService();
        long id = service.them(2, new model.HocPhanForm("WEB2", "Web nâng cao", "3", "1", "4"));
        assertEquals(4L, service.lay(2, id).hocPhanTruocId());
        assertTrue(service.danhSach(2, "WEB2").stream().anyMatch(mon -> mon.id() == id));
    }
}
