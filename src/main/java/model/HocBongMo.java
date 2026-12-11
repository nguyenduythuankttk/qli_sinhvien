package model;

public record HocBongMo(HocBong hocBong, String trangThai, String lyDo) {

    public boolean nopDuoc() {
        return trangThai.isEmpty() && lyDo.isEmpty();
    }
}
