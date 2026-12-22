import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PokeData {
    public List<Pokemon> findAll() throws SQLException {
        List<Pokemon> list = new ArrayList<>();
        String sql = "SELECT p.id_poke, p.nama_pokemon, s.level, s.type, p.weakness, p.deskripsi "
                   + "FROM pokemon p LEFT JOIN statistik s ON p.id_poke = s.id_poke "
                   + "ORDER BY p.id_poke ASC";

        try (Connection conn = Connector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Pokemon(
                    rs.getInt("id_poke"),
                    rs.getString("nama_pokemon"),
                    rs.getInt("level"),
                    rs.getString("type"),
                    rs.getString("weakness"),
                    rs.getString("deskripsi")
                ));
            }
        }
        return list;
    }

    public void insert(Pokemon p) throws SQLException {
        String sqlPoke = "INSERT INTO pokemon (nama_pokemon, weakness, deskripsi) VALUES (?, ?, ?)";
        String sqlStat = "INSERT INTO statistik (id_poke, level, type) VALUES (?, ?, ?)";

        try (Connection conn = Connector.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int newId;
                try (PreparedStatement ps = conn.prepareStatement(sqlPoke, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, p.getNama());
                    ps.setString(2, p.getWeakness());
                    ps.setString(3, p.getDeskripsi());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal mengambil id_poke.");
                        }
                        newId = keys.getInt(1);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlStat)) {
                    ps.setInt(1, newId);
                    ps.setInt(2, p.getLevel());
                    ps.setString(3, p.getType());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void update(Pokemon p) throws SQLException {
        String sqlPoke = "UPDATE pokemon SET nama_pokemon = ?, weakness = ?, deskripsi = ? WHERE id_poke = ?";
        String sqlStat = "UPDATE statistik SET level = ?, type = ? WHERE id_poke = ?";

        try (Connection conn = Connector.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlPoke)) {
                    ps.setString(1, p.getNama());
                    ps.setString(2, p.getWeakness());
                    ps.setString(3, p.getDeskripsi());
                    ps.setInt(4, p.getIdPoke());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlStat)) {
                    ps.setInt(1, p.getLevel());
                    ps.setString(2, p.getType());
                    ps.setInt(3, p.getIdPoke());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void delete(int idPoke) throws SQLException {
        String sql = "DELETE FROM pokemon WHERE id_poke = ?";

        try (Connection conn = Connector.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idPoke);
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}