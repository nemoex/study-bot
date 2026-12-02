package ru.urfu.studyassistant.app;

import com.google.inject.Guice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MainAll {

    private static final Logger LOG = LoggerFactory.getLogger(MainAll.class);

    public static void main(String[] args) throws InterruptedException {
        AppConfig config;
        try {
            config = AppConfig.fromEnv();
        } catch (IllegalStateException e) {
            LOG.error(e.getMessage());
            System.exit(1);
            return;
        }

        BotRunner runner = Guice.createInjector(new AllModule(config))
                .getInstance(BotRunner.class);

        LOG.info("Запуск бота, платформ: {}", runner.platformCount());
        runner.startAll();
        runner.awaitStop();
        LOG.info("Бот остановлен");
    }
}