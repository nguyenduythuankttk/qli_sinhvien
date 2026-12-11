package model;

import java.time.LocalDate;

public record BuoiBaoNghi(long lichHocId, long lopHocPhanId, long giangVienId, String maLop, String hocPhan,
                         String giangVien, int thu, LocalDate hocTu, LocalDate hocDen) {
}
