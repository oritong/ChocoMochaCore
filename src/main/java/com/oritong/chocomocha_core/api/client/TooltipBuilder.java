package com.oritong.chocomocha_core.api.client;

import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Fluent builder for item and screen tooltip components.
 */
public final class TooltipBuilder {
    private final List<Component> lines = new ArrayList<>();

    public TooltipBuilder line(Component line) {
        lines.add(Objects.requireNonNull(line, "line must not be null"));
        return this;
    }

    public TooltipBuilder line(String text) {
        return line(Component.literal(Objects.requireNonNull(text, "text must not be null")));
    }

    public TooltipBuilder translatable(String key, Object... args) {
        return line(Component.translatable(Objects.requireNonNull(key, "key must not be null"), args));
    }

    public TooltipBuilder emptyLine() {
        return line(Component.empty());
    }

    public TooltipBuilder when(boolean condition, Consumer<TooltipBuilder> action) {
        Objects.requireNonNull(action, "action must not be null");
        if (condition) {
            action.accept(this);
        }
        return this;
    }

    public TooltipBuilder appendTo(List<Component> target) {
        Objects.requireNonNull(target, "target must not be null");
        target.addAll(lines);
        return this;
    }

    public List<Component> build() {
        return List.copyOf(lines);
    }
}
