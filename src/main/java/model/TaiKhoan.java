package model;

public record TaiKhoan(long id, String tenDangNhap, String ten, long vaiTroId, String vaiTro,
                       boolean hoatDong, boolean coHoSo) {
}
