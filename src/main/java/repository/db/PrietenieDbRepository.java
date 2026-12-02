package repository.db;

import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import repository.FriendsPagingRepository;
import repository.Repository;
import util.paging.Page;
import util.paging.Pageable;
import validation.Validator;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PrietenieDbRepository implements Repository<Tuple<Long, Long>, Prietenie>, FriendsPagingRepository {
    private static final String COLUMNS = "id1, id2, friends_from";

    private final Validator<Prietenie> validator;
    private final String url;
    private final String user;
    private final String password;

    public PrietenieDbRepository(Validator<Prietenie> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static Prietenie map(ResultSet rs) throws SQLException {
        return new Prietenie(rs.getLong("id1"), rs.getLong("id2"),
                rs.getTimestamp("friends_from").toLocalDateTime());
    }

    private static void checkId(Tuple<Long, Long> id) {
        if (id == null || id.getFirst() == null || id.getSecond() == null) {
            throw new IllegalArgumentException("id must be not null");
        }
    }

    @Override
    public Prietenie findOne(Tuple<Long, Long> id) {
        checkId(id);
        String sql = "SELECT " + COLUMNS + " FROM friendships WHERE id1 = ? AND id2 = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id.getFirst());
            ps.setLong(2, id.getSecond());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw DbErrors.translate(e);
        }
    }

    @Override
    public Iterable<Prietenie> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM friendships ORDER BY id1, id2";
        List<Prietenie> friendships = new ArrayList<>();
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                friendships.add(map(rs));
            }
            return friendships;
        } catch (SQLException e) {
            throw DbErrors.translate(e);
        }
    }

    @Override
    public Page<Utilizator> findFriendsOnPage(Long userId, Pageable pageable) {
        String countSql = "SELECT count(*) FROM friendships WHERE id1 = ? OR id2 = ?";
        String pageSql = "SELECT u.id, u.first_name, u.last_name FROM friendships f "
                + "JOIN users u ON u.id = CASE WHEN f.id1 = ? THEN f.id2 ELSE f.id1 END "
                + "WHERE f.id1 = ? OR f.id2 = ? ORDER BY u.id LIMIT ? OFFSET ?";
        try (Connection c = connect()) {
            long total;
            try (PreparedStatement ps = c.prepareStatement(countSql)) {
                ps.setLong(1, userId);
                ps.setLong(2, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getLong(1);
                }
            }
            List<Utilizator> friends = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(pageSql)) {
                ps.setLong(1, userId);
                ps.setLong(2, userId);
                ps.setLong(3, userId);
                ps.setInt(4, pageable.pageSize());
                ps.setLong(5, pageable.offset());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        friends.add(new Utilizator(rs.getLong("id"), rs.getString("first_name"),
                                rs.getString("last_name")));
                    }
                }
            }
            return new Page<>(friends, total);
        } catch (SQLException e) {
            throw DbErrors.translate(e);
        }
    }

    @Override
    public Prietenie save(Prietenie entity) {
        if (entity == null) {
            throw new IllegalArgumentException("entity must be not null");
        }
        validator.validate(entity);
        String sql = "INSERT INTO friendships(id1, id2, friends_from) VALUES (?, ?, ?) "
                + "ON CONFLICT (id1, id2) DO NOTHING";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, entity.getIdUtilizator1());
            ps.setLong(2, entity.getIdUtilizator2());
            ps.setTimestamp(3, Timestamp.valueOf(entity.getData()));
            return ps.executeUpdate() == 0 ? entity : null;
        } catch (SQLException e) {
            throw DbErrors.translate(e);
        }
    }

    @Override
    public Prietenie delete(Tuple<Long, Long> id) {
        checkId(id);
        String sql = "DELETE FROM friendships WHERE id1 = ? AND id2 = ? RETURNING " + COLUMNS;
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id.getFirst());
            ps.setLong(2, id.getSecond());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw DbErrors.translate(e);
        }
    }

    @Override
    public Prietenie update(Prietenie entity) {
        if (entity == null) {
            throw new IllegalArgumentException("entitatea nu poate fi goala");
        }
        validator.validate(entity);
        String sql = "UPDATE friendships SET friends_from = ? WHERE id1 = ? AND id2 = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(entity.getData()));
            ps.setLong(2, entity.getIdUtilizator1());
            ps.setLong(3, entity.getIdUtilizator2());
            return ps.executeUpdate() == 0 ? entity : null;
        } catch (SQLException e) {
            throw DbErrors.translate(e);
        }
    }
}