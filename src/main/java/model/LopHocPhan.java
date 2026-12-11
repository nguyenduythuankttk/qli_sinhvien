package model;

public record LopHocPhan(long id, String ma, long hocPhanId, String hocPhan, long hocKyId, String hocKy,
                        long giangVienId, String giangVien, int siSoToiDa, boolean daChotDiem) {
}
