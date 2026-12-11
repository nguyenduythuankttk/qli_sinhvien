package util;

import org.mindrot.jbcrypt.BCrypt;

public final class MatKhau {

    private MatKhau() {
    }

    public static String bam(String matKhau) {
        return BCrypt.hashpw(matKhau, BCrypt.gensalt());
    }

    public static boolean dung(String matKhau, String hash) {
        return BCrypt.checkpw(matKhau, hash);
    }
}
