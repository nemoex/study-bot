package ru.urfu.studyassistant.app;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ru.urfu.studyassistant.core.dialog.BotEngine;
import ru.urfu.studyassistant.core.port.ChatPlatform;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Singleton
public class BotRunner {

    private final Set<ChatPlatform> platforms;
    private final BotEngine engine;
    private final List<Thread> workers = new ArrayList<>();

    @Inject
    public BotRunner(Set<ChatPlatform> platforms, BotEngine engine) {
        this.platforms = platforms;
        this.engine = engine;
    }

    public synchronized void startAll() {
        if (!workers.isEmpty()) {
            throw new IllegalStateException("Платформы уже запущены");
        }
        for (ChatPlatform platform : platforms) {
            platform.setHandler(engine);
        }
        for (ChatPlatform platform : platforms) {
            Thread worker = new Thread(platform::run, "chat-" + platform.getClass().getSimpleName());
            worker.setDaemon(true);
            workers.add(worker);
            worker.start();
        }
    }
    
    public void awaitStop() throws InterruptedException {
        for (Thread worker : workers) {
            worker.join();
        }
    }

    public int platformCount() {
        return platforms.size();
    }
}