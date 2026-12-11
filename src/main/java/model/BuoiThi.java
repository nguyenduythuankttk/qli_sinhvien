package model;

import java.time.LocalDate;

public record BuoiThi(long lopHocPhanId, String ma, String hocPhan, LocalDate ngay, String phong,
                      Integer tietBatDau, Integer tietKetThuc, Integer vang, int tongTiet) {
    public boolean camThi() {
        return vang != null && tongTiet > 0 && (long) vang * 5 > tongTiet;
    }
}
