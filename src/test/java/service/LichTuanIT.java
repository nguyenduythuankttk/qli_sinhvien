package service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import csdl.CsdlThu;

class LichTuanIT extends CsdlThu {
    @Test
    void lichCaNhanChiCoLopDaDangKy() {
        var service = new LichTuanService();
        var ngay = java.time.LocalDate.parse("2027-02-22");
        assertTrue(service.lich(13, ngay).ngay().get(0).buoi().stream().anyMatch(b -> b.maLop().equals("WEB.262.01")));
        assertTrue(service.lich(7, ngay).ngay().get(0).buoi().isEmpty());
    }
}
