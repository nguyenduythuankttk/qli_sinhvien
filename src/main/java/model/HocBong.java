package model;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public record HocBong(long id, String ten, long hocKyId, String hocKy, BigDecimal soTien, int soSuat,
                      BigDecimal gpa4ToiThieu, int tinChiToiThieu, LocalDateTime hanNop, int daDuyet, int soDon) {

    public String lyDoKhongDuoc(LocalDateTime luc, boolean dangHoc, List<MonHoc> monTrongKy) {
        if (luc.isAfter(hanNop)) {
            return "Hết hạn";
        }
        if (!dangHoc) {
            return "Không đang học";
        }
        Optional<Gpa> gpa = Gpa.tinh(monTrongKy);
        if (gpa.isEmpty() || !monTrongKy.stream().allMatch(MonHoc::daChot)) {
            return "Chưa đủ điểm";
        }
        if (gpa.get().he4().compareTo(gpa4ToiThieu) < 0) {
            return "GPA chưa đủ";
        }
        return gpa.get().tinChi() < tinChiToiThieu ? "Thiếu tín chỉ" : "";
    }

    public boolean hetSuat() {
        return daDuyet >= soSuat;
    }

    public String tienHien() {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(soTien) + " đ";
    }

    public String hanHien() {
        return hanNop.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
