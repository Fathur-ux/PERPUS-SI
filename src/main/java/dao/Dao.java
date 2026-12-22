package dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak umum akses data (F5): dipakai ulang oleh AnggotaDao dan KoleksiDao. */
public interface Dao<T> {
    void simpan(T t) throws SQLException;

    void ubah(T t) throws SQLException;

    void hapus(T t) throws SQLException;

    List<T> cariSemua() throws SQLException;
}
