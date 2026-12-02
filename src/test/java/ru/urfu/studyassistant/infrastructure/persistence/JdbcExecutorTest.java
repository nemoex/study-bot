package ru.urfu.studyassistant.infrastructure.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JdbcExecutorTest {

    @Mock
    private DataSource ds;
    @Mock
    private Connection conn;
    @Mock
    private PreparedStatement ps;
    @Mock
    private ResultSet rs;

    private JdbcExecutor executor;

    @BeforeEach
    void setUp() {
        executor = new JdbcExecutor(ds);
    }

    @Test
    void queryReturnsMappedRowsAndClosesResources() throws SQLException {
        String sql = "SELECT name FROM test WHERE id = ?";
        when(ds.getConnection()).thenReturn(conn);
        when(conn.prepareStatement(sql)).thenReturn(ps);
        when(ps.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, true, false);
        when(rs.getString("name")).thenReturn("A", "B");

        List<String> res = executor.query(sql, s -> s.setInt(1, 42), r -> r.getString("name"));

        assertThat(res).containsExactly("A", "B");
        verify(ps).setInt(1, 42);
        verify(rs).close();
        verify(ps).close();
        verify(conn).close();
    }

    @Test
    void queryWrapsSqlException() throws SQLException {
        when(ds.getConnection()).thenThrow(new SQLException("DB error"));

        assertThatThrownBy(() -> executor.query("SELECT 1", s -> {}, r -> ""))
                .isInstanceOf(RuntimeException.class)
                .hasCauseInstanceOf(SQLException.class);
    }

    @Test
    void updateExecutesAndReturnsCount() throws SQLException {
        String sql = "DELETE FROM test WHERE id = ?";
        when(ds.getConnection()).thenReturn(conn);
        when(conn.prepareStatement(sql)).thenReturn(ps);
        when(ps.executeUpdate()).thenReturn(1);

        int count = executor.update(sql, s -> s.setInt(1, 7));

        assertThat(count).isEqualTo(1);
        verify(ps).setInt(1, 7);
        verify(ps).close();
        verify(conn).close();
    }

    @Test
    void updateWrapsSqlException() throws SQLException {
        when(ds.getConnection()).thenThrow(new SQLException("DB error"));

        assertThatThrownBy(() -> executor.update("DELETE FROM test", s -> {}))
                .isInstanceOf(RuntimeException.class)
                .hasCauseInstanceOf(SQLException.class);
    }
}