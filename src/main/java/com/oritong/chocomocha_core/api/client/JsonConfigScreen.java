package com.oritong.chocomocha_core.api.client;

import com.oritong.chocomocha_core.api.config.JsonConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Physical-client-only auto-generated configuration screen for a {@link JsonConfig}.
 * Built for Minecraft 1.20.1 (Forge).
 */
public final class JsonConfigScreen<T> extends Screen {
    private static final int MAX_EDIT_LENGTH = 16384;
    private static final int ROW_HEIGHT = 26;
    private static final int ERROR_COLOR = 0xFFFF6B6B;
    private static final int LABEL_COLOR = 0xFFFFFFFF;
    private static final int MUTED_COLOR = 0xFFBBBBBB;
    private static final int ON_COLOR = 0xFF7CFC9A;
    private static final int OFF_COLOR = 0xFFFFA5A5;

    private final Screen parent;
    private final String modId;
    private final JsonConfig<T> config;
    @Nullable
    private final Runnable afterSave;
    @Nullable
    private final Supplier<T> defaultsSupplier;
    private final List<FieldState> fieldStates = new ArrayList<>();

    private ConfigList list;
    @Nullable
    private Component errorMessage;
    @Nullable
    private Component hoveredTooltip;

    public JsonConfigScreen(
        Screen parent,
        String modId,
        JsonConfig<T> config,
        Component title,
        @Nullable Runnable afterSave,
        @Nullable Supplier<T> defaultsSupplier
    ) {
        super(Objects.requireNonNull(title, "title must not be null"));
        this.parent = parent;
        this.modId = Objects.requireNonNull(modId, "modId must not be null");
        this.config = Objects.requireNonNull(config, "config must not be null");
        this.afterSave = afterSave;
        this.defaultsSupplier = defaultsSupplier != null ? defaultsSupplier : config::createDefault;

        T current = config.get();
        for (JsonConfigFields.FieldDescriptor descriptor : JsonConfigFields.discover(current.getClass())) {
            fieldStates.add(FieldState.fromInstance(modId, descriptor, current));
        }
    }

    @Override
    protected void init() {
        int headerBottom = 32;
        int footerTop = this.height - 46;
        this.list = new ConfigList(this.minecraft, this.width, this.height, headerBottom, Math.max(headerBottom + ROW_HEIGHT, footerTop), ROW_HEIGHT);
        for (FieldState state : fieldStates) {
            this.list.addConfigEntry(new ConfigEntry(state));
        }
        this.addRenderableWidget(this.list);

        int buttonY = this.height - 28;
        int gap = 8;
        if (this.defaultsSupplier != null) {
            int btnWidth = 112;
            int totalWidth = btnWidth * 3 + gap * 2;
            int startX = (this.width - totalWidth) / 2;
            this.addRenderableWidget(Button.builder(
                Component.translatable("gui.chocomocha_core.config.save"),
                btn -> saveAndClose()
            ).bounds(startX, buttonY, btnWidth, 20).build());
            this.addRenderableWidget(Button.builder(
                Component.translatable("gui.chocomocha_core.config.reset"),
                btn -> resetDefaults()
            ).bounds(startX + btnWidth + gap, buttonY, btnWidth, 20).build());
            this.addRenderableWidget(Button.builder(
                Component.translatable("gui.chocomocha_core.config.cancel"),
                btn -> onClose()
            ).bounds(startX + (btnWidth + gap) * 2, buttonY, btnWidth, 20).build());
        } else {
            int btnWidth = 130;
            int totalWidth = btnWidth * 2 + gap;
            int startX = (this.width - totalWidth) / 2;
            this.addRenderableWidget(Button.builder(
                Component.translatable("gui.chocomocha_core.config.save"),
                btn -> saveAndClose()
            ).bounds(startX, buttonY, btnWidth, 20).build());
            this.addRenderableWidget(Button.builder(
                Component.translatable("gui.chocomocha_core.config.cancel"),
                btn -> onClose()
            ).bounds(startX + btnWidth + gap, buttonY, btnWidth, 20).build());
        }
    }

    private void saveAndClose() {
        clearValidationErrors();
        List<PendingWrite> writes = new ArrayList<>(fieldStates.size());
        for (FieldState state : fieldStates) {
            try {
                writes.add(new PendingWrite(state.descriptor, state.parseValue()));
            } catch (JsonConfigFields.InvalidValueException ex) {
                state.invalid = true;
                if (state.editBox != null) {
                    state.editBox.setTextColor(ERROR_COLOR);
                    focusEditBox(state.editBox);
                }
                String errorKey = ex.isIntegerField()
                    ? "gui.chocomocha_core.config.invalid_integer"
                    : "gui.chocomocha_core.config.invalid_number";
                this.errorMessage = Component.translatable(errorKey, state.label, ex.rawValue());
                return;
            }
        }

        try {
            config.update(target -> {
                for (PendingWrite write : writes) {
                    write.descriptor.write(target, write.value);
                }
                if (afterSave != null) {
                    afterSave.run();
                }
            });
        } catch (RuntimeException ex) {
            String message = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
            this.errorMessage = Component.translatable("gui.chocomocha_core.config.save_failed", message);
            return;
        }

        onClose();
    }

    private void resetDefaults() {
        if (this.defaultsSupplier == null) {
            return;
        }
        T defaults = Objects.requireNonNull(this.defaultsSupplier.get(), "defaultsSupplier returned null");
        clearValidationErrors();
        for (FieldState state : fieldStates) {
            state.loadFrom(defaults);
            state.syncWidgets();
        }
        this.errorMessage = null;
    }

    private void clearValidationErrors() {
        this.errorMessage = null;
        for (FieldState state : fieldStates) {
            state.invalid = false;
            if (state.editBox != null) {
                state.editBox.setTextColor(0xFFE0E0E0);
            }
        }
    }

    private void focusEditBox(EditBox target) {
        if (this.list != null) {
            this.list.clearOtherFocus(target);
        }
        target.setFocused(true);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.hoveredTooltip = null;
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 12, LABEL_COLOR);

        if (fieldStates.isEmpty()) {
            graphics.drawCenteredString(
                this.font,
                Component.translatable("gui.chocomocha_core.config.empty"),
                this.width / 2,
                this.height / 2 - 4,
                MUTED_COLOR
            );
        }

        if (this.errorMessage != null) {
            String clipped = this.font.plainSubstrByWidth(this.errorMessage.getString(), Math.max(80, this.width - 24));
            graphics.drawCenteredString(this.font, clipped, this.width / 2, this.height - 42, ERROR_COLOR);
        }

        if (this.hoveredTooltip != null) {
            graphics.renderTooltip(this.font, this.font.split(this.hoveredTooltip, Math.min(260, this.width - 20)), mouseX, mouseY);
        }
    }

    private static Component resolveLabel(String modId, String fieldName) {
        String key = "config." + modId + "." + fieldName;
        if (I18n.exists(key)) {
            return Component.translatable(key);
        }
        return Component.literal(JsonConfigFields.formatFieldName(fieldName));
    }

    @Nullable
    private static Component resolveTooltip(String modId, String fieldName) {
        String key = "config." + modId + "." + fieldName + ".tooltip";
        if (I18n.exists(key)) {
            return Component.translatable(key);
        }
        return null;
    }

    private static Component booleanLabel(boolean value) {
        return Component.translatable(value ? "gui.chocomocha_core.config.on" : "gui.chocomocha_core.config.off")
            .withStyle(style -> style.withColor(value ? ON_COLOR : OFF_COLOR));
    }

    private static Component enumLabel(String modId, String fieldName, @Nullable Enum<?> value) {
        if (value == null) {
            return CommonComponents.EMPTY;
        }
        String key = "config." + modId + "." + fieldName + "." + value.name();
        if (I18n.exists(key)) {
            return Component.translatable(key);
        }
        return Component.literal(value.name());
    }

    private record PendingWrite(JsonConfigFields.FieldDescriptor descriptor, Object value) {
    }

    private static final class FieldState {
        final String modId;
        final JsonConfigFields.FieldDescriptor descriptor;
        final Component label;
        @Nullable
        final Component tooltip;

        boolean boolValue;
        @Nullable
        Enum<?> enumValue;
        String textValue = "";
        boolean invalid;

        @Nullable
        Button toggleButton;
        @Nullable
        EditBox editBox;

        private FieldState(String modId, JsonConfigFields.FieldDescriptor descriptor) {
            this.modId = modId;
            this.descriptor = descriptor;
            this.label = resolveLabel(modId, descriptor.name());
            this.tooltip = resolveTooltip(modId, descriptor.name());
        }

        static FieldState fromInstance(String modId, JsonConfigFields.FieldDescriptor descriptor, Object instance) {
            FieldState state = new FieldState(modId, descriptor);
            state.loadFrom(instance);
            return state;
        }

        void loadFrom(Object instance) {
            Object raw = descriptor.read(instance);
            switch (descriptor.kind()) {
                case BOOLEAN -> this.boolValue = JsonConfigFields.asBoolean(raw);
                case ENUM -> this.enumValue = JsonConfigFields.asEnum(raw, descriptor.type());
                case STRING -> this.textValue = raw == null ? "" : raw.toString();
                case STRING_LIST -> this.textValue = JsonConfigFields.formatList(raw);
                case INT, LONG, FLOAT, DOUBLE -> this.textValue = JsonConfigFields.formatNumeric(raw);
            }
        }

        void syncWidgets() {
            if (toggleButton != null) {
                toggleButton.setMessage(descriptor.kind() == JsonConfigFields.FieldKind.BOOLEAN
                    ? booleanLabel(boolValue)
                    : enumLabel(modId, descriptor.name(), enumValue));
            }
            if (editBox != null && !editBox.getValue().equals(textValue)) {
                editBox.setValue(textValue);
            }
        }

        Object parseValue() {
            return switch (descriptor.kind()) {
                case BOOLEAN -> boolValue;
                case ENUM -> enumValue;
                case STRING -> textValue;
                case STRING_LIST -> JsonConfigFields.parseList(textValue);
                case INT, LONG, FLOAT, DOUBLE -> JsonConfigFields.parseNumeric(descriptor.kind(), textValue);
            };
        }
    }

    private final class ConfigList extends ContainerObjectSelectionList<ConfigEntry> {
        ConfigList(Minecraft mc, int width, int height, int y0, int y1, int itemHeight) {
            super(mc, width, height, y0, y1, itemHeight);
        }

        @Override
        public int getRowWidth() {
            return Math.min(360, this.width - 24);
        }

        @Override
        protected int getScrollbarPosition() {
            return this.width / 2 + getRowWidth() / 2 + 8;
        }

        void addConfigEntry(ConfigEntry entry) {
            this.addEntry(entry);
        }

        @Override
        public void setFocused(@Nullable GuiEventListener listener) {
            super.setFocused(listener);
            GuiEventListener keep = null;
            for (ConfigEntry entry : this.children()) {
                if (entry == listener) {
                    keep = entry.primaryFocusWidget();
                    break;
                }
            }
            clearOtherFocus(keep);
        }

        void clearOtherFocus(@Nullable GuiEventListener keep) {
            for (ConfigEntry entry : this.children()) {
                entry.clearFocusIfNot(keep);
            }
        }
    }

    private final class ConfigEntry extends ContainerObjectSelectionList.Entry<ConfigEntry> {
        private final FieldState state;
        private final List<AbstractWidget> widgets = new ArrayList<>();
        private final AbstractWidget primary;
        @Nullable
        private final Button listEditButton;

        ConfigEntry(FieldState state) {
            this.state = state;
            Font font = JsonConfigScreen.this.font;

            switch (state.descriptor.kind()) {
                case BOOLEAN -> {
                    Button button = Button.builder(booleanLabel(state.boolValue), btn -> {
                        state.boolValue = !state.boolValue;
                        btn.setMessage(booleanLabel(state.boolValue));
                        clearValidationErrors();
                    }).bounds(0, 0, 140, 20).build();
                    state.toggleButton = button;
                    state.editBox = null;
                    this.primary = button;
                    this.listEditButton = null;
                    this.widgets.add(button);
                }
                case ENUM -> {
                    Button button = Button.builder(enumLabel(state.modId, state.descriptor.name(), state.enumValue), btn -> {
                        state.enumValue = JsonConfigFields.cycleEnum(state.enumValue, state.descriptor.type());
                        btn.setMessage(enumLabel(state.modId, state.descriptor.name(), state.enumValue));
                        clearValidationErrors();
                    }).bounds(0, 0, 140, 20).build();
                    state.toggleButton = button;
                    state.editBox = null;
                    this.primary = button;
                    this.listEditButton = null;
                    this.widgets.add(button);
                }
                case STRING_LIST -> {
                    EditBox box = new EditBox(font, 0, 0, 114, 20, state.label);
                    box.setMaxLength(MAX_EDIT_LENGTH);
                    box.setValue(state.textValue);
                    box.setResponder(val -> {
                        state.textValue = val;
                        if (state.invalid) {
                            state.invalid = false;
                            box.setTextColor(0xFFE0E0E0);
                        }
                    });
                    state.editBox = box;
                    state.toggleButton = null;
                    this.primary = box;

                    Button editBtn = Button.builder(Component.literal("..."), btn -> {
                        if (JsonConfigScreen.this.minecraft != null) {
                            JsonConfigScreen.this.minecraft.setScreen(new ListEditorScreen(JsonConfigScreen.this, state));
                        }
                    }).bounds(0, 0, 22, 20).build();
                    this.listEditButton = editBtn;
                    this.widgets.add(box);
                    this.widgets.add(editBtn);
                }
                default -> {
                    EditBox box = new EditBox(font, 0, 0, 140, 20, state.label);
                    box.setMaxLength(MAX_EDIT_LENGTH);
                    box.setValue(state.textValue);
                    if (state.invalid) {
                        box.setTextColor(ERROR_COLOR);
                    }
                    box.setResponder(val -> {
                        state.textValue = val;
                        if (state.invalid) {
                            state.invalid = false;
                            box.setTextColor(0xFFE0E0E0);
                        }
                    });
                    state.editBox = box;
                    state.toggleButton = null;
                    this.primary = box;
                    this.listEditButton = null;
                    this.widgets.add(box);
                }
            }
        }

        AbstractWidget primaryFocusWidget() {
            return primary;
        }

        void clearFocusIfNot(@Nullable GuiEventListener keep) {
            if (primary instanceof EditBox box && box != keep) {
                box.setFocused(false);
            }
        }

        @Override
        public void render(
            GuiGraphics graphics,
            int index,
            int top,
            int left,
            int rowWidth,
            int rowHeight,
            int mouseX,
            int mouseY,
            boolean hovered,
            float partialTick
        ) {
            int controlAreaWidth = Math.min(160, Math.max(110, rowWidth / 2 - 12));
            int controlRight = left + rowWidth - 4;
            int controlX = controlRight - controlAreaWidth;
            int controlY = top + (rowHeight - 20) / 2;

            if (listEditButton != null) {
                int boxWidth = Math.max(60, controlAreaWidth - 26);
                primary.setX(controlX);
                primary.setY(controlY);
                primary.setWidth(boxWidth);
                listEditButton.setX(controlX + boxWidth + 4);
                listEditButton.setY(controlY);
                listEditButton.setWidth(22);
            } else {
                primary.setX(controlX);
                primary.setY(controlY);
                primary.setWidth(controlAreaWidth);
            }

            int maxLabelWidth = Math.max(40, controlX - left - 12);
            String labelText = JsonConfigScreen.this.font.plainSubstrByWidth(state.label.getString(), maxLabelWidth);
            if (!labelText.equals(state.label.getString()) && labelText.length() > 1) {
                labelText = JsonConfigScreen.this.font.plainSubstrByWidth(state.label.getString(), Math.max(10, maxLabelWidth - 8)) + "...";
            }
            int labelY = top + (rowHeight - JsonConfigScreen.this.font.lineHeight) / 2;
            graphics.drawString(JsonConfigScreen.this.font, labelText, left + 4, labelY, LABEL_COLOR, true);

            for (AbstractWidget widget : widgets) {
                widget.render(graphics, mouseX, mouseY, partialTick);
            }

            if (hovered && state.tooltip != null) {
                JsonConfigScreen.this.hoveredTooltip = state.tooltip;
            }
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            boolean handled = super.mouseClicked(mouseX, mouseY, button);
            if (handled && primary instanceof EditBox box && box.isMouseOver(mouseX, mouseY)) {
                JsonConfigScreen.this.focusEditBox(box);
            } else if (handled) {
                JsonConfigScreen.this.list.clearOtherFocus(null);
            }
            return handled;
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return widgets;
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return widgets;
        }
    }

    private static final class ListEditorScreen extends Screen {
        private final Screen returnScreen;
        private final FieldState state;
        private MultiLineEditBox editor;

        ListEditorScreen(Screen returnScreen, FieldState state) {
            super(state.label);
            this.returnScreen = returnScreen;
            this.state = state;
        }

        @Override
        protected void init() {
            int editorWidth = Math.min(360, this.width - 32);
            int editorHeight = Math.max(80, this.height - 96);
            int editorX = (this.width - editorWidth) / 2;
            int editorY = 40;

            String initial = String.join("\n", JsonConfigFields.parseList(state.textValue));
            this.editor = new MultiLineEditBox(
                this.font,
                editorX,
                editorY,
                editorWidth,
                editorHeight,
                Component.translatable("gui.chocomocha_core.config.list_hint"),
                state.label
            );
            this.editor.setCharacterLimit(MAX_EDIT_LENGTH);
            this.editor.setValue(initial);
            this.addRenderableWidget(this.editor);

            int buttonY = this.height - 28;
            int btnWidth = 110;
            int gap = 8;
            int startX = (this.width - (btnWidth * 2 + gap)) / 2;
            this.addRenderableWidget(Button.builder(
                Component.translatable("gui.chocomocha_core.config.done"),
                btn -> {
                    List<String> items = JsonConfigFields.parseMultilineList(this.editor.getValue());
                    state.textValue = String.join(", ", items);
                    state.syncWidgets();
                    onClose();
                }
            ).bounds(startX, buttonY, btnWidth, 20).build());
            this.addRenderableWidget(Button.builder(
                Component.translatable("gui.chocomocha_core.config.cancel"),
                btn -> onClose()
            ).bounds(startX + btnWidth + gap, buttonY, btnWidth, 20).build());
        }

        @Override
        public void onClose() {
            if (this.minecraft != null) {
                this.minecraft.setScreen(this.returnScreen);
            }
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            this.renderBackground(graphics);
            super.render(graphics, mouseX, mouseY, partialTick);
            graphics.drawCenteredString(this.font, this.title, this.width / 2, 12, LABEL_COLOR);
            graphics.drawCenteredString(
                this.font,
                Component.translatable("gui.chocomocha_core.config.list_hint"),
                this.width / 2,
                25,
                MUTED_COLOR
            );
        }
    }
}
