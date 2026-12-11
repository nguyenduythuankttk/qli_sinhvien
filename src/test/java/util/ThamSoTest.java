package util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class ThamSoTest {

    @Test
    void docDuocId() {
        assertEquals(12L, ThamSo.doiSangId("12"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "abc", "-1", "0", "1.5", "1 OR 1=1", "99999999999999999999"})
    void idSaiThiChan(String giaTri) {
        assertThrows(ThamSoSaiException.class, () -> ThamSo.doiSangId(giaTri));
    }
}
