package ru.urfu.studyassistant.infrastructure.console;

import ru.urfu.studyassistant.core.model.UserId;
import ru.urfu.studyassistant.core.port.ChatPlatform;
import ru.urfu.studyassistant.core.port.Message;
import ru.urfu.studyassistant.core.port.MessageHandler;

import java.io.PrintStream;
import java.util.Scanner;

import com.google.inject.Inject;
import com.google.inject.name.Named;

public class ConsoleChatPlatform implements ChatPlatform {

    public static final String CONSOLE_USER_ID = "console-user";

    private final Scanner scanner;
    private final UserId currentUserId;
    private final PrintStream out;
    private MessageHandler handler;

    @Inject
    public ConsoleChatPlatform(Scanner scanner, @Named(CONSOLE_USER_ID) UserId currentUserId) {
        this(scanner, currentUserId, System.out);
    }

    // Только для тестов
    ConsoleChatPlatform(Scanner scanner, UserId currentUserId, PrintStream out) {
        this.scanner = scanner;
        this.currentUserId = currentUserId;
        this.out = out;
    }

    @Override
    public void setHandler(MessageHandler handler) {
        this.handler = handler;
    }

    @Override
    public void send(UserId to, String text) {
        out.println(text);
    }

    @Override
    public void run() {
        send(currentUserId, "Бот запущен. Введите /add для добавления пары или /help.");
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.trim().equals("/exit")) {
                send(currentUserId, "До встречи!");
                return;
            }
            send(currentUserId, handler.onMessage(new Message(currentUserId, line)));
        }
    }
}