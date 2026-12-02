package ru.urfu.studyassistant.infrastructure.persistence;

import com.google.inject.Inject;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcExecutor {

    private final DataSource dataSource;

    @Inject
    public JdbcExecutor(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public <T> List<T> query(String sql, StatementBinder binder, RowMapper<T> mapper) {
        List<T> res = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    res.add(mapper.map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при выполнении SQL-запроса", e);
        }
        return res;
    }

    public int update(String sql, StatementBinder binder) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            binder.bind(ps);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при обновлении данных в БД", e);
        }
    }
}