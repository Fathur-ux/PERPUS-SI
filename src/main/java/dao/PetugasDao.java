package dao;

import model.Petugas;
import util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PetugasDao {

    /** @return Petugas bila username/password cocok, null bila tidak. */
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, password, nama FROM petugas "
                + "WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Petugas(rs.getInt("id"), rs.getString("username"),
                            rs.getString("password"), rs.getString("nama"));
                }
                return null;
            }
        }
    }
}
