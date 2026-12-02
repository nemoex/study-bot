package ru.urfu.studyassistant.infrastructure.persistence;

import ru.urfu.studyassistant.core.model.Lesson;
import ru.urfu.studyassistant.core.model.UserId;
import ru.urfu.studyassistant.core.schedule.ScheduleRepository;

import com.google.inject.Inject;
import javax.sql.DataSource;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;

import java.util.List;

public class JdbcScheduleRepository implements ScheduleRepository {

    private final JdbcExecutor executor;
    private final LessonRowMapper mapper;

    @Inject
    public JdbcScheduleRepository(JdbcExecutor executor, LessonRowMapper mapper) {
        this.executor = executor;
        this.mapper = mapper;
    }

    public JdbcScheduleRepository(DataSource dataSource) {
        this(new JdbcExecutor(dataSource), new LessonRowMapper());
    }

    @Override
    public List<Lesson> findByDate(UserId userId, LocalDate date) {
        return findByDateRange(userId, date, date);
    }

    @Override
    public List<Lesson> findByDateRange(UserId userId, LocalDate from, LocalDate to) {
        String sql = """
                SELECT lesson_date, start_time, subject, teacher, room
                FROM lessons
                WHERE user_id = ? AND lesson_date BETWEEN ? AND ?
                ORDER BY lesson_date, start_time
                """;

        return executor.query(sql, ps -> {
            ps.setString(1, userId.value());
            ps.setDate(2, Date.valueOf(from));
            ps.setDate(3, Date.valueOf(to));
        }, mapper);
    }

    @Override
    public void add(UserId userId, Lesson lesson) {
        String sql = """
                INSERT INTO lessons (user_id, lesson_date, start_time, end_time, subject, teacher, room)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        executor.update(sql, ps -> {
            ps.setString(1, userId.value());
            ps.setDate(2, Date.valueOf(lesson.date()));
            ps.setTime(3, Time.valueOf(lesson.startTime()));
            ps.setTime(4, Time.valueOf(lesson.endTime()));
            ps.setString(5, lesson.subject());
            ps.setString(6, lesson.teacher());
            ps.setString(7, lesson.room());
        });
    }
}
