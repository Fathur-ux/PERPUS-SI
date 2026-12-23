package service;

/** Pelanggaran aturan bisnis (batas pinjam, stok tidak cukup, dsb). */
public class AturanBisnisException extends Exception {
    public AturanBisnisException(String message) {
        super(message);
    }
}
