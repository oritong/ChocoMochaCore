package com.oritong.chocomocha_core.api.client;

import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TooltipBuilderTest {
    @Test
    void buildsImmutableLinesAndAppendsConditionally() {
        List<Component> lines = new TooltipBuilder()
            .line("Espresso")
            .when(false, b -> b.line("Hidden"))
            .when(true, b -> b.translatable("tooltip.chocomocha_core.hold_shift"))
            .emptyLine()
            .build();

        assertEquals(3, lines.size());
        assertEquals("Espresso", lines.get(0).getString());
        assertThrows(UnsupportedOperationException.class, () -> lines.add(Component.empty()));

        List<Component> target = new ArrayList<>();
        new TooltipBuilder().line("Mocha").appendTo(target);
        assertEquals(1, target.size());
        assertEquals("Mocha", target.get(0).getString());
    }
}
