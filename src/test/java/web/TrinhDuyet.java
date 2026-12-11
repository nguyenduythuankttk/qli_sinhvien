package web;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class TrinhDuyet {

    private static final Pattern O_CSRF = Pattern.compile("name=\"csrf\" value=\"([^\"]+)\"");

    private final CookieManager cookie = new CookieManager();
    private final HttpClient client = HttpClient.newBuilder().cookieHandler(cookie).build();
    private final String goc;
    private String csrf = "";

    record TraLoi(int ma, String noiDung, String chuyenToi) {
        boolean co(String chu) {
            return noiDung.contains(chu);
        }
    }

    TrinhDuyet(String goc) {
        this.goc = goc;
    }

    TraLoi mo(String duongDan) {
        return goi(HttpRequest.newBuilder(URI.create(goc + duongDan)).GET());
    }

    TraLoi gui(String duongDan, String... truong) {
        return guiVoiCsrf(csrf, duongDan, truong);
    }

    TraLoi guiVoiCsrf(String token, String duongDan, String... truong) {
        StringBuilder than = new StringBuilder("csrf=").append(ma(token));
        for (int i = 0; i < truong.length; i += 2) {
            than.append('&').append(truong[i]).append('=').append(ma(truong[i + 1]));
        }
        return goi(HttpRequest.newBuilder(URI.create(goc + duongDan))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(than.toString())));
    }

    String maPhien() {
        return cookie.getCookieStore().getCookies().stream()
                .filter(c -> c.getName().equals("JSESSIONID")).map(c -> c.getValue()).findFirst().orElse("");
    }

    private TraLoi goi(HttpRequest.Builder yeuCau) {
        try {
            HttpResponse<String> tl = client.send(yeuCau.build(), HttpResponse.BodyHandlers.ofString());
            Matcher m = O_CSRF.matcher(tl.body());
            if (m.find()) {
                csrf = m.group(1);
            }
            return new TraLoi(tl.statusCode(), tl.body(),
                    tl.headers().firstValue("Location").map(v -> v.replaceFirst("^(https?://[^/]+)?/dt", "")).orElse(""));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private static String ma(String chu) {
        return URLEncoder.encode(chu, StandardCharsets.UTF_8);
    }
}
