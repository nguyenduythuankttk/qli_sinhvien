package model;

import java.time.LocalDate;

public record DonBaoNghi(long id, BuoiBaoNghi buoi, LocalDate ngay, String lyDo, TrangThaiDon trangThai, BuoiDayBu bu) {
}
