package model;

import java.time.LocalDateTime;

public record ThongBao(long id, String tieuDe, String noiDung, String lienKet, LocalDateTime taoLuc,
                      LocalDateTime docLuc) {
    public String duongDan() {
        return lienKet != null && lienKet.matches("/[a-z0-9-]+(/[a-z0-9-]+)*(\\?[a-zA-Z0-9_=&-]+)?")
                ? lienKet : "";
    }
}
