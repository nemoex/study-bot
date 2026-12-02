package ru.urfu.studyassistant.app;

import org.junit.jupiter.api.Test;
import ru.urfu.studyassistant.core.dialog.BotEngine;
import ru.urfu.studyassistant.core.model.UserId;
import ru.urfu.studyassistant.core.port.ChatPlatform;
import ru.urfu.studyassistant.core.port.MessageHandler;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BotRunnerTest {

    private static final class FakePlatform implements ChatPlatform {
        private final CountDownLatch started;
        private final AtomicReference<MessageHandler> handler = new AtomicReference<>();
        private final AtomicReference<Thread> thread = new AtomicReference<>();

        private FakePlatform(CountDownLatch started) {
            this.started = started;
        }

        @Override
        public void setHandler(MessageHandler handler) {
            this.handler.set(handler);
        }

        @Override
        public void send(UserId to, String text) {
            // ничего не отправляет: платформа-заглушка
        }

        @Override
        public void run() {
            thread.set(Thread.currentThread());
            started.countDown();
        }
    }

    private final BotEngine engine = new BotEngine(List.of());

    @Test
    void startsEveryPlatformWithSameEngine() throws InterruptedException {
        CountDownLatch started = new CountDownLatch(2);
        FakePlatform first = new FakePlatform(started);
        FakePlatform second = new FakePlatform(started);

        BotRunner runner = new BotRunner(Set.of(first, second), engine);
        runner.startAll();

        assertThat(started.await(5, TimeUnit.SECONDS)).isTrue();
        assertThat(first.handler.get()).isSameAs(engine);
        assertThat(second.handler.get()).isSameAs(engine);

        runner.awaitStop();

        assertThat(first.thread.get()).isNotSameAs(second.thread.get());
        assertThat(first.thread.get()).isNotSameAs(Thread.currentThread());
    }

    @Test
    void refusesToStartTwice() {
        BotRunner runner = new BotRunner(Set.of(new FakePlatform(new CountDownLatch(1))), engine);
        runner.startAll();

        assertThatThrownBy(runner::startAll).isInstanceOf(IllegalStateException.class);
    }
}