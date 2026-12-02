package repository.db;

import domain.CererePrietenie;
import domain.StatusCerere;
import repository.Repository;
import validation.Validator;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

// Lab 7: repository JDBC nou, facut ca UtilizatorDbRepository
public class CererePrietenieDbRepository implements Repository<Long, CererePrietenie> {
    private static final String COLUMNS = "id, from_id, to_id, status, date";

    private final Validator<CererePrietenie> validator;
    private final String url;
    private final String user;
    private final String password;

    public CererePrietenieDbRepository(Validator<CererePrietenie> validator, String url, String user,
                                       String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static CererePrietenie map(ResultSet rs) throws SQLException {
        return new CererePrietenie(rs.getLong("id"), rs.getLong("from_id"), rs.getLong("to_id"),
                StatusCerere.valueOf(rs.getString("status")), rs.getTimestamp("date").toLocalDateTime());
    }

    @Override
    public CererePrietenie findOne(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id-ul nu poate fi gol");
        }
        String sql = "SELECT " + COLUMNS + " FROM friend_requests WHERE id = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw DbErrors.translate(e);
        }
    }

    @Override
    public Iterable<CererePrietenie> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM friend_requests ORDER BY id";
        List<CererePrietenie> cereri = new ArrayList<>();
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cereri.add(map(rs));
            }
            return cereri;
        } catch (SQLException e) {
            throw DbErrors.translate(e);
        }
    }

    @Override
    public CererePrietenie save(CererePrietenie entity) {
        if (entity == null) {
            throw new IllegalArgumentException("entitatea nu poate fi goala");
        }
        validator.validate(entity);
        // id-ul este generat de baza de date
        String sql = "INSERT INTO friend_requests(from_id, to_id, status, date) VALUES (?, ?, ?, ?)";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, entity.getFrom());
            ps.setLong(2, entity.getTo());
            ps.setString(3, entity.getStatus().name());
            ps.setTimestamp(4, Timestamp.valueOf(entity.getDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getLong("id"));
                }
            }
            return null;
        } catch (SQLException e) {
            throw DbErrors.translate(e);
        }
    }

    @Override
    public CererePrietenie delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id-ul nu poate fi gol");
        }
        String sql = "DELETE FROM friend_requests WHERE id = ? RETURNING " + COLUMNS;
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw DbErrors.translate(e);
        }
    }

    @Override
    public CererePrietenie update(CererePrietenie entity) {
        if (entity == null || entity.getId() == null) {
            throw new IllegalArgumentException("entitatea si id-ul ei nu pot fi goale");
        }
        validator.validate(entity);
        // la raspuns se schimba doar statusul
        String sql = "UPDATE friend_requests SET from_id = ?, to_id = ?, status = ?, date = ? WHERE id = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, entity.getFrom());
            ps.setLong(2, entity.getTo());
            ps.setString(3, entity.getStatus().name());
            ps.setTimestamp(4, Timestamp.valueOf(entity.getDate()));
            ps.setLong(5, entity.getId());
            return ps.executeUpdate() == 0 ? entity : null;
        } catch (SQLException e) {
            throw DbErrors.translate(e);
        }
    }
}