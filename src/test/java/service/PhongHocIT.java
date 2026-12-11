package service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import csdl.CsdlThu;

class PhongHocIT extends CsdlThu {
    @Test
    void capNhatDungPhong() {
        var service = new PhongHocService();
        long id = service.them(2, new model.PhongHocForm("C101", "30"));
        service.capNhat(2, id, new model.PhongHocForm("C102", "45"));
        assertEquals(45, service.lay(2, id).sucChua());
        assertEquals("A101", service.lay(2, 1).ma());
    }
}
