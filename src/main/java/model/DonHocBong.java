package model;

import java.math.BigDecimal;

public record DonHocBong(long id, String maSv, String hoTen, BigDecimal gpa4, BigDecimal gpa10, String trangThai) {
}
