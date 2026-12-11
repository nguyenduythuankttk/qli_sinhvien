package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record HocKy(long id, String ten, LocalDate ngayBatDau, LocalDate ngayKetThuc, LocalDateTime dkMoLuc, LocalDateTime dkDongLuc, int tinChiToiDa) {
}
