package model;

import java.util.List;

public record Trang<T>(List<T> dong, int so, int tong) {

    public static final int SO_DONG = 20;

    public static int viTri(int so) {
        return (so - 1) * SO_DONG;
    }

    public int soTrang() {
        return Math.max(1, (tong + SO_DONG - 1) / SO_DONG);
    }
}
