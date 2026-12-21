package com.oritong.chocomocha_core.api.client;

import com.oritong.chocomocha_core.api.config.JsonConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChocoConfigScreensTest {
    enum Mode {
        AUTO,
        ALWAYS,
        HIDDEN
    }

    static class BaseConfig {
        public boolean baseEnabled = true;
    }

    static class SampleConfig extends BaseConfig {
        public static final int IGNORED_STATIC_FINAL = 99;
        public static int ignoredStatic = 1;
        public transient String ignoredTransient = "secret";
        public final String ignoredFinal = "constant";
        private boolean ignoredPrivate = false;
        public List<Integer> ignoredIntList = List.of(1, 2);

        public int count = 10;
        public long ticks = 100L;
        public float alpha = 0.75F;
        public double chance = 0.25D;
        public String name = "mocha";
        public Mode mode = Mode.AUTO;
        public List<String> keywords = new ArrayList<>(List.of("coke", "acid"));
    }

    @Test
    void formatsFieldNamesReadably() {
        assertEquals("Quota Hud Alpha", JsonConfigFields.formatFieldName("quotaHudAlpha"));
        assertEquals("Quota 429 Retry Risk Weight", JsonConfigFields.formatFieldName("quota429RetryRiskWeight"));
        assertEquals("Max 20x Min Play Time Ticks", JsonConfigFields.formatFieldName("max20xMinPlayTimeTicks"));
        assertEquals("HTTP Server URL", JsonConfigFields.formatFieldName("HTTPServerURL"));
        assertEquals("Snake Case Name", JsonConfigFields.formatFieldName("snake_case_name"));
        assertEquals("Enable Opening Popup", JsonConfigFields.formatFieldName("enableOpeningPopup"));
    }

    @Test
    void discoversOnlySupportedPublicMutableInstanceFields() {
        List<JsonConfigFields.FieldDescriptor> fields = JsonConfigFields.discover(SampleConfig.class);
        List<String> names = fields.stream().map(JsonConfigFields.FieldDescriptor::name).toList();
        assertEquals(
            List.of("baseEnabled", "count", "ticks", "alpha", "chance", "name", "mode", "keywords"),
            names
        );
    }

    @Test
    void parsesAndFormatsListsAndNumbers() {
        assertEquals(List.of("a", "b", "c"), JsonConfigFields.parseList(" a, , b ,c , "));
        assertEquals("a, b", JsonConfigFields.formatList(List.of("a", "", "  b ")));
        assertEquals(List.of("line1", "line2"), JsonConfigFields.parseMultilineList("line1\n\n  line2 \r\n "));

        assertEquals(42, JsonConfigFields.parseNumeric(JsonConfigFields.FieldKind.INT, " 42 "));
        assertEquals(9999999999L, JsonConfigFields.parseNumeric(JsonConfigFields.FieldKind.LONG, "9999999999"));
        assertEquals(0.5F, JsonConfigFields.parseNumeric(JsonConfigFields.FieldKind.FLOAT, "0.5"));
        assertEquals(1.25D, JsonConfigFields.parseNumeric(JsonConfigFields.FieldKind.DOUBLE, "1.25"));

        JsonConfigFields.InvalidValueException intEx = assertThrows(
            JsonConfigFields.InvalidValueException.class,
            () -> JsonConfigFields.parseNumeric(JsonConfigFields.FieldKind.INT, "3.14")
        );
        assertTrue(intEx.isIntegerField());

        assertThrows(
            JsonConfigFields.InvalidValueException.class,
            () -> JsonConfigFields.parseNumeric(JsonConfigFields.FieldKind.DOUBLE, "NaN")
        );
        assertThrows(
            JsonConfigFields.InvalidValueException.class,
            () -> JsonConfigFields.parseNumeric(JsonConfigFields.FieldKind.FLOAT, "Infinity")
        );
    }

    @Test
    void cyclesEnumValues() {
        assertEquals(Mode.ALWAYS, JsonConfigFields.cycleEnum(Mode.AUTO, Mode.class));
        assertEquals(Mode.HIDDEN, JsonConfigFields.cycleEnum(Mode.ALWAYS, Mode.class));
        assertEquals(Mode.AUTO, JsonConfigFields.cycleEnum(Mode.HIDDEN, Mode.class));
        assertEquals(Mode.AUTO, JsonConfigFields.cycleEnum(null, Mode.class));
    }

    @Test
    void jsonConfigExposesDefaultFactoryAndCreateDefault(@TempDir Path tempDir) {
        JsonConfig<SampleConfig> config = new JsonConfig<>(
            tempDir.resolve("sample.json"),
            SampleConfig.class,
            SampleConfig::new
        );
        SampleConfig first = config.createDefault();
        SampleConfig second = config.defaultFactory().get();
        assertNotSame(first, second);
        assertEquals(10, first.count);
        assertEquals("mocha", second.name);
    }
}
