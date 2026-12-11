package model;

import java.time.LocalDate;

public record BuoiDayBu(long id, long phongId, String phong, LocalDate ngay, TietHoc tiet, TrangThaiDon trangThai) {
}
