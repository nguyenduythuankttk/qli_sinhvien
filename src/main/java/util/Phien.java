package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class Phien {

    private static final String TAI_KHOAN_ID = "taiKhoanId";
    private static final String CSRF = "csrf";
    private static final SecureRandom NGAU_NHIEN = new SecureRandom();

    private Phien() {
    }

    public static void mo(HttpServletRequest req, long taiKhoanId) {
        dong(req);
        HttpSession phien = req.getSession(true);
        phien.setAttribute(TAI_KHOAN_ID, taiKhoanId);
        phien.setAttribute(CSRF, tokenMoi());
    }

    public static void dong(HttpServletRequest req) {
        HttpSession phien = req.getSession(false);
        if (phien != null) {
            phien.invalidate();
        }
    }

    public static long taiKhoanId(HttpServletRequest req) {
        return timTaiKhoanId(req).orElseThrow(KhongCoQuyenException::new);
    }

    public static Optional<Long> timTaiKhoanId(HttpServletRequest req) {
        return doc(req, TAI_KHOAN_ID).map(Long.class::cast);
    }

    public static boolean dungCsrf(HttpServletRequest req) {
        String gui = ThamSo.chuoi(req, CSRF);
        return doc(req, CSRF).map(String.class::cast)
                .filter(token -> MessageDigest.isEqual(
                        token.getBytes(StandardCharsets.UTF_8), gui.getBytes(StandardCharsets.UTF_8)))
                .isPresent();
    }

    private static Optional<Object> doc(HttpServletRequest req, String ten) {
        HttpSession phien = req.getSession(false);
        return phien == null ? Optional.empty() : Optional.ofNullable(phien.getAttribute(ten));
    }

    private static String tokenMoi() {
        byte[] token = new byte[32];
        NGAU_NHIEN.nextBytes(token);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(token);
    }
}
