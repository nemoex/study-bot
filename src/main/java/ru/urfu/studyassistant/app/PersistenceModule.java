package ru.urfu.studyassistant.app;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import ru.urfu.studyassistant.core.schedule.ScheduleRepository;
import ru.urfu.studyassistant.infrastructure.logging.BotLogger;
import ru.urfu.studyassistant.infrastructure.persistence.Database;
import ru.urfu.studyassistant.infrastructure.persistence.JdbcScheduleRepository;

import javax.sql.DataSource;

public class PersistenceModule extends AbstractModule {

    private final AppConfig config;

    public PersistenceModule(AppConfig config) {
        this.config = config;
    }

    @Override
    protected void configure() {
        bind(AppConfig.class).toInstance(config);
        bind(ScheduleRepository.class).to(JdbcScheduleRepository.class).in(Singleton.class);
    }

    @Provides
    @Singleton
    DataSource dataSource(BotLogger logger) {
        Database database = new Database(config.dbUrl(), config.dbUser(), config.dbPassword());
        database.initSchema();
        logger.info("БД инициализирована");
        return database.getDataSource();
    }
}