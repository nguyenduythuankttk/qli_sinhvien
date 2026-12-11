package model;

import java.time.LocalDate;

public record BuoiHoc(LocalDate ngay, long lichHocId, String maLop, String hocPhan, String phong, TietHoc tiet,
                     boolean nghi, boolean bu, boolean cuaGiangVien) {
}
