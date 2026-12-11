package model;

import java.util.Set;

public record VaiTro(long id, String ma, String ten, Set<Long> quyenIds) {

    public boolean co(QuyenHan quyen) {
        return quyenIds.contains(quyen.id());
    }

    public boolean batBuoc(QuyenHan quyen) {
        return ma.equals("ADMIN") && quyen.ma().equals(Quyen.PHAN_QUYEN_QUAN_LY.name());
    }
}
