package ru.urfu.studyassistant.infrastructure.persistence;

import com.google.inject.Inject;
import ru.urfu.studyassistant.core.model.Lesson;

import java.sql.ResultSet;
import java.sql.SQLException;

public class LessonRowMapper implements RowMapper<Lesson> {

    @Inject
    public LessonRowMapper() {
    }

    @Override
    public Lesson map(ResultSet rs) throws SQLException {
        return new Lesson(
                rs.getDate("lesson_date").toLocalDate(),
                rs.getTime("start_time").toLocalTime(),
                rs.getString("subject"),
                rs.getString("teacher"),
                rs.getString("room")
        );
    }
}