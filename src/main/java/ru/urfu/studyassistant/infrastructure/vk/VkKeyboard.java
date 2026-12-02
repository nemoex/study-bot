package ru.urfu.studyassistant.infrastructure.vk;

import com.google.gson.Gson;

import java.util.List;

@SuppressWarnings("unused")
public class VkKeyboard {

    private static final Gson GSON = new Gson();

    private final boolean one_time;
    private final List<List<Button>> buttons;

    public VkKeyboard(boolean oneTime, List<List<Button>> buttons) {
        this.one_time = oneTime;
        this.buttons = buttons;
    }

    public static VkKeyboard mainMenu() {
        return new VkKeyboard(false, List.of(
                List.of(
                        new Button(new Action("text", "/today"), "primary"),
                        new Button(new Action("text", "/week"), "primary")
                ),
                List.of(
                        new Button(new Action("text", "/help"), "secondary")
                )
        ));
    }

    public String toJson() {
        return GSON.toJson(this);
    }

    public static class Button {
        private final Action action;
        private final String color;

        public Button(Action action, String color) {
            this.action = action;
            this.color = color;
        }
    }

    public static class Action {
        private final String type;
        private final String label;

        public Action(String type, String label) {
            this.type = type;
            this.label = label;
        }
    }
}