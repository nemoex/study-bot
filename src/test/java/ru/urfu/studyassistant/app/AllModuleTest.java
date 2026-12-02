package ru.urfu.studyassistant.app;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.urfu.studyassistant.core.model.Lesson;
import ru.urfu.studyassistant.core.model.UserId;
import ru.urfu.studyassistant.core.port.ChatPlatform;
import ru.urfu.studyassistant.core.schedule.ScheduleRepository;
import ru.urfu.studyassistant.core.schedule.ScheduleService;
import ru.urfu.studyassistant.infrastructure.console.ConsoleChatPlatform;
import ru.urfu.studyassistant.infrastructure.persistence.JdbcScheduleRepository;
import ru.urfu.studyassistant.infrastructure.vk.VkChatPlatform;

import javax.sql.DataSource;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class AllModuleTest {

    private Injector injector;
    private DataSource dataSource;

    @BeforeEach
    void setUp() {
        AppConfig config = new AppConfig(
                "1", "token",
                "jdbc:h2:mem:all-" + System.nanoTime() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
                "sa", "");

        injector = Guice.createInjector(new AllModule(config));
        dataSource = injector.getInstance(DataSource.class);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (dataSource instanceof AutoCloseable closeable) {
            closeable.close();
        }
    }

    @Test
    void wiresConsoleAndVkPlatformsTogether() {
        Set<ChatPlatform> platforms = injector.getInstance(
                Key.get(new TypeLiteral<Set<ChatPlatform>>() { }));

        assertThat(platforms)
                .hasSize(2)
                .hasAtLeastOneElementOfType(ConsoleChatPlatform.class)
                .hasAtLeastOneElementOfType(VkChatPlatform.class);
    }

    @Test
    void sharesOneRepositoryBetweenServiceAndPlatforms() {
        ScheduleRepository repository = injector.getInstance(ScheduleRepository.class);
        ScheduleService service = injector.getInstance(ScheduleService.class);

        UserId user = new UserId("vk-1");
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        service.addLesson(user, new Lesson(tomorrow, LocalTime.of(10, 15), "ООП", "Иванов", "Р-101"));

        assertThat(repository).isInstanceOf(JdbcScheduleRepository.class);
        assertThat(repository.findByDate(user, tomorrow)).hasSize(1);
    }
}