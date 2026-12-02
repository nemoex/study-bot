package ru.urfu.studyassistant.infrastructure.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ru.urfu.studyassistant.core.model.Lesson;
import ru.urfu.studyassistant.core.model.UserId;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JdbcScheduleRepositoryTest {

    private JdbcScheduleRepository repository;

    @BeforeEach
    void setUp() {
        String dbName = "testdb_" + System.nanoTime(); 
        Database database = new Database("jdbc:h2:mem:" + dbName + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
        database.initSchema();
        repository = new JdbcScheduleRepository(database.getDataSource());
    }

   @Test
    void shouldSaveAndFindLesson() {
        UserId user = new UserId("vk-123");
        LocalDate date = LocalDate.of(2026, 10, 12);
        Lesson lesson = new Lesson(date, LocalTime.of(10, 15), "ООП", "Денис Матафонов", "Р-101");

        repository.add(user, lesson);
        List<Lesson> found = repository.findByDate(user, date);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).subject()).isEqualTo("ООП");
        assertThat(found.get(0).teacher()).isEqualTo("Денис Матафонов");
        assertThat(found.get(0).endTime()).isEqualTo(LocalTime.of(11, 45));
    }

    @Test
    void shouldIsolateUsers() {
        UserId user1 = new UserId("vk-111");
        UserId user2 = new UserId("vk-222");
        LocalDate date = LocalDate.of(2026, 10, 12);
        
        repository.add(user1, new Lesson(date, LocalTime.of(10, 15), "ООП", "Денис Матафонов", "Р-101"));

        assertThat(repository.findByDate(user1, date)).hasSize(1);
        assertThat(repository.findByDate(user2, date)).isEmpty();
    }

    @Test
    void shouldFindByDateRange() {
        UserId user = new UserId("vk-123");
        LocalDate date1 = LocalDate.of(2026, 10, 12);
        LocalDate date2 = LocalDate.of(2026, 10, 14);
        
        repository.add(user, new Lesson(date1, LocalTime.of(10, 15), "ООП", "Денис Матафонов", "Р-101"));
        repository.add(user, new Lesson(date2, LocalTime.of(14, 15), "Алгоритмы", "Кирилл Решке", "Т-333"));

        List<Lesson> found = repository.findByDateRange(user, date1, date2);
        assertThat(found).hasSize(2);
    }

    @Test
    void findByDateRangeDelegatesToExecutorWithBoundParams() throws SQLException {
        JdbcExecutor executor = mock(JdbcExecutor.class);
        LessonRowMapper mapper = new LessonRowMapper();
        JdbcScheduleRepository repo = new JdbcScheduleRepository(executor, mapper);

        UserId user = new UserId("vk-1");
        LocalDate from = LocalDate.of(2026, 10, 12);
        LocalDate to = LocalDate.of(2026, 10, 18);
        Lesson expected = new Lesson(from, LocalTime.of(10, 15), "Алгоритмы", "Решке", "Р-101");

        when(executor.query(anyString(), any(), eq(mapper))).thenReturn(List.of(expected));

        List<Lesson> res = repo.findByDateRange(user, from, to);
        assertThat(res).containsExactly(expected);

        ArgumentCaptor<StatementBinder> captor = ArgumentCaptor.forClass(StatementBinder.class);
        verify(executor).query(anyString(), captor.capture(), eq(mapper));

        PreparedStatement ps = mock(PreparedStatement.class);
        captor.getValue().bind(ps);
        verify(ps).setString(1, "vk-1");
        verify(ps).setDate(2, Date.valueOf(from));
        verify(ps).setDate(3, Date.valueOf(to));
    }

    @Test
    void addDelegatesToExecutorWithBoundParams() throws SQLException {
        JdbcExecutor executor = mock(JdbcExecutor.class);
        JdbcScheduleRepository repo = new JdbcScheduleRepository(executor, new LessonRowMapper());

        UserId user = new UserId("vk-1");
        Lesson lesson = new Lesson(LocalDate.of(2026, 10, 12), LocalTime.of(10, 15), "Алгоритмы", "Решке", "Р-101");

        repo.add(user, lesson);

        ArgumentCaptor<StatementBinder> captor = ArgumentCaptor.forClass(StatementBinder.class);
        verify(executor).update(anyString(), captor.capture());

        PreparedStatement ps = mock(PreparedStatement.class);
        captor.getValue().bind(ps);
        verify(ps).setString(1, "vk-1");
        verify(ps).setDate(2, Date.valueOf(lesson.date()));
        verify(ps).setTime(3, Time.valueOf(lesson.startTime()));
        verify(ps).setTime(4, Time.valueOf(lesson.endTime()));
        verify(ps).setString(5, "Алгоритмы");
        verify(ps).setString(6, "Решке");
        verify(ps).setString(7, "Р-101");
    }

    @Test
    void lessonRowMapperMapsResultSet() throws SQLException {
        ResultSet rs = mock(ResultSet.class);
        LocalDate date = LocalDate.of(2026, 10, 12);
        LocalTime time = LocalTime.of(10, 15);

        when(rs.getDate("lesson_date")).thenReturn(Date.valueOf(date));
        when(rs.getTime("start_time")).thenReturn(Time.valueOf(time));
        when(rs.getString("subject")).thenReturn("Алгоритмы");
        when(rs.getString("teacher")).thenReturn("Решке");
        when(rs.getString("room")).thenReturn("Р-101");

        Lesson lesson = new LessonRowMapper().map(rs);

        assertThat(lesson).isEqualTo(new Lesson(date, time, "Алгоритмы", "Решке", "Р-101"));
    }
}