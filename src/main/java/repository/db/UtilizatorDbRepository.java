package repository.db;

import domain.Utilizator;
import repository.PagingRepository;
import repository.RepositoryException;
import util.paging.Page;
import util.paging.Pageable;
import validation.Validator;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UtilizatorDbRepository implements PagingRepository<Long, Utilizator> {
    private static final String COLUMNS = "id, first_name, last_name";

    private final Validator<Utilizator> validator;
    private final String url;
    private final String user;
    private final String password;

    public UtilizatorDbRepository(Validator<Utilizator> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static Utilizator map(ResultSet rs) throws SQLException {
        return new Utilizator(rs.getLong("id"), rs.getString("first_name"), rs.getString("last_name"));
    }

    @Override
    public Utilizator findOne(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id ul nu poate fi gol");
        }
        String sql = "SELECT " + COLUMNS + " FROM users WHERE id = ?";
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
    public Iterable<Utilizator> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM users ORDER BY id";
        List<Utilizator> users = new ArrayList<>();
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(map(rs));
            }
            return users;
        } catch (SQLException e) {
            throw DbErrors.translate(e);
        }
    }

    @Override
    public Page<Utilizator> findAllOnPage(Pageable pageable) {
        String countSql = "SELECT count(*) FROM users";
        String pageSql = "SELECT " + COLUMNS + " FROM users ORDER BY id LIMIT ? OFFSET ?";
        try (Connection c = connect()) {
            long total;
            try (PreparedStatement ps = c.prepareStatement(countSql); ResultSet rs = ps.executeQuery()) {
                rs.next();
                total = rs.getLong(1);
            }
            List<Utilizator> users = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(pageSql)) {
                ps.setInt(1, pageable.pageSize());
                ps.setLong(2, pageable.offset());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        users.add(map(rs));
                    }
                }
            }
            return new Page<>(users, total);
        } catch (SQLException e) {
            throw DbErrors.translate(e);
        }
    }

    @Override
    public Utilizator save(Utilizator entity) {
        if (entity == null) {
            throw new IllegalArgumentException("entitatea nu poate fi goala");
        }
        validator.validate(entity);
        String sql = "INSERT INTO users(first_name, last_name) VALUES (?, ?)";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entity.getPrenume());
            ps.setString(2, entity.getNume());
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
    public Utilizator delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id nu poate sa fie goala");
        }
        String sql = "DELETE FROM users WHERE id = ? RETURNING " + COLUMNS;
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
    public Utilizator update(Utilizator entity) {
        if (entity == null || entity.getId() == null) {
            throw new IllegalArgumentException("enititatea si idul ei nu pot fi goale");
        }
        validator.validate(entity);
        String sql = "UPDATE users SET first_name = ?, last_name = ? WHERE id = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, entity.getPrenume());
            ps.setString(2, entity.getNume());
            ps.setLong(3, entity.getId());
            return ps.executeUpdate() == 0 ? entity : null;
        } catch (SQLException e) {
            throw DbErrors.translate(e);
        }
    }
}


