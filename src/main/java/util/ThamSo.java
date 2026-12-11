package util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;

public final class ThamSo {

    private ThamSo() {
    }

    public static long id(HttpServletRequest req, String ten) {
        return doiSangId(req.getParameter(ten));
    }

    public static Set<Long> nhieuId(HttpServletRequest req, String ten) {
        Set<Long> ids = new LinkedHashSet<>();
        for (String giaTri : nhieuChuoi(req, ten)) {
            ids.add(doiSangId(giaTri));
        }
        return ids;
    }

    public static String chuoi(HttpServletRequest req, String ten) {
        String giaTri = req.getParameter(ten);
        return giaTri == null ? "" : giaTri.strip();
    }

    public static String matKhau(HttpServletRequest req, String ten) {
        String giaTri = req.getParameter(ten);
        return giaTri == null ? "" : giaTri;
    }

    public static String[] nhieuChuoi(HttpServletRequest req, String ten) {
        String[] giaTri = req.getParameterValues(ten);
        return giaTri == null ? new String[0] : giaTri;
    }

    public static boolean luaChon(HttpServletRequest req, String ten, String co, String khong) {
        String giaTri = chuoi(req, ten);
        if (!giaTri.equals(co) && !giaTri.equals(khong)) {
            throw new ThamSoSaiException();
        }
        return giaTri.equals(co);
    }

    public static LocalDate ngay(HttpServletRequest req, String ten, LocalDate macDinh) {
        String giaTri = chuoi(req, ten);
        if (giaTri.isEmpty()) return macDinh;
        try {
            return LocalDate.parse(giaTri);
        } catch (DateTimeParseException e) {
            throw new ThamSoSaiException();
        }
    }

    public static int trang(HttpServletRequest req) {
        String giaTri = chuoi(req, "trang");
        return giaTri.matches("[1-9]\\d{0,5}") ? Integer.parseInt(giaTri) : 1;
    }

    static long doiSangId(String giaTri) {
        if (giaTri == null || !giaTri.matches("[1-9]\\d{0,17}")) {
            throw new ThamSoSaiException();
        }
        return Long.parseLong(giaTri);
    }
}
