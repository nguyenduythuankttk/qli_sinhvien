package util;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public final class KiemTra {

    private KiemTra() {
    }

    public static void batBuoc(String giaTri, int toiDa, String ten) {
        if (giaTri.isBlank()) {
            throw new NghiepVuException("Thiếu " + ten);
        }
        toiDa(giaTri, toiDa, ten);
    }

    public static void toiDa(String giaTri, int toiDa, String ten) {
        if (giaTri.length() > toiDa) {
            throw new NghiepVuException(Character.toUpperCase(ten.charAt(0)) + ten.substring(1) + " quá dài");
        }
    }

    public static void ma(String giaTri, String ten) {
        dung(giaTri.matches("[A-Za-z0-9._-]{2,20}"), "Sai " + ten);
    }

    public static void email(String giaTri) {
        dung(giaTri.isEmpty() || giaTri.matches("[^@\\s]{1,60}@[^@\\s]{1,39}"), "Sai email");
    }

    public static LocalDate ngay(String giaTri, String ten) {
        try {
            return LocalDate.parse(giaTri);
        } catch (DateTimeParseException e) {
            throw new NghiepVuException("Sai " + ten);
        }
    }

    public static LocalDateTime ngayGio(String giaTri, String ten) {
        try {
            return LocalDateTime.parse(giaTri);
        } catch (DateTimeParseException e) {
            throw new NghiepVuException("Sai " + ten);
        }
    }

    public static long luaChon(String giaTri, String ten) {
        try {
            return ThamSo.doiSangId(giaTri);
        } catch (ThamSoSaiException e) {
            throw new NghiepVuException("Chưa chọn " + ten);
        }
    }

    public static BigDecimal so(String giaTri, String nhoNhat, String lonNhat, int soLe, String ten) {
        String chuan = giaTri.strip().replace(',', '.');
        dung(chuan.matches("\\d{1,12}(\\.\\d{1,4})?"), "Sai " + ten);
        BigDecimal so = new BigDecimal(chuan);
        dung(so.stripTrailingZeros().scale() <= soLe
                && so.compareTo(new BigDecimal(nhoNhat)) >= 0
                && so.compareTo(new BigDecimal(lonNhat)) <= 0, "Sai " + ten);
        return so;
    }

    public static void matKhau(String matKhau) {
        dung(matKhau.length() >= 6, "Mật khẩu từ 6 ký tự");
        dung(matKhau.getBytes(StandardCharsets.UTF_8).length <= 72, "Mật khẩu quá dài");
    }

    public static void dung(boolean dieuKien, String loi) {
        if (!dieuKien) {
            throw new NghiepVuException(loi);
        }
    }

    public static void motDong(int soDong) {
        if (soDong != 1) {
            throw new KhongTimThayException();
        }
    }
}
