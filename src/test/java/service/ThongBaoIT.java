package service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import csdl.CsdlThu;

class ThongBaoIT extends CsdlThu {
    @Test
    void danhDauRiengTungNguoi() {
        var service = new ThongBaoService();
        service.danhDauDaDoc(7, 1);
        service.danhDauDaDoc(7, 1);
        assertNotNull(service.chiTiet(7, 1).docLuc());
        assertNull(service.chiTiet(8, 1).docLuc());
        assertThrows(util.KhongTimThayException.class, () -> service.chiTiet(1, 1));
    }
}
