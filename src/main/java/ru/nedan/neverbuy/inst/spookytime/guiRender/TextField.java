package ru.nedan.neverbuy.inst.spookytime.guiRender;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.cursor.StandardCursors;
import net.minecraft.client.util.InputUtil;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.awt.*;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class TextField {
    private final MinecraftClient client;
    private final String title;
    private final Consumer<String> action;
    private final Rectangle rectangle;
    private final Supplier<Integer> yGetter;
    private final Predicate<Character> predicate;

    private final StringBuilder value = new StringBuilder();
    private boolean focus;

    private int color = 0xff000000 | 0x202020, textColor = -1, emptyColor = 0xff000000 | 0x454545;

    public TextField(MinecraftClient client, Rectangle rect, String title, @Nullable String initialValue, Consumer<String> consumer, @Nullable Supplier<Integer> yGetter, Predicate<Character> predicate) {
        this.client = client;
        this.title = title;
        this.action = consumer;
        this.rectangle = rect;

        this.yGetter = Objects.requireNonNullElseGet(yGetter, () -> () -> rect.y);

        if (initialValue != null) {
            setValue(initialValue);
        }

        this.predicate = predicate;
    }

    public TextField(MinecraftClient client, Rectangle rect, String title, @Nullable String initialValue, Consumer<String> consumer, @Nullable Supplier<Integer> yGetter) {
        this(client, rect, title, initialValue, consumer, yGetter, character -> Character.isDigit(character) || character == '.' || character == 'k');
    }

    public void render(DrawContext ctx, int mx, int my, boolean cursor) {
        ctx.fill(rectangle.x, rectangle.y + yGetter.get(), rectangle.x + rectangle.width, rectangle.y + rectangle.height + yGetter.get(), color);

        String strToRender;
        int colorToRender;

        if (value.isEmpty()) {
            strToRender = title;
            colorToRender = emptyColor;
        } else {
            strToRender = value.toString();
            colorToRender = textColor;
        }

        int x = rectangle.x + 2;
        int y = rectangle.y + yGetter.get() + (rectangle.height - client.textRenderer.fontHeight) / 2;

        ctx.drawText(
                client.textRenderer,
                strToRender,
                x,
                y,
                colorToRender,
                true
        );

        if (focus) {
            long time = System.currentTimeMillis();

            if ((time / 500) % 2 == 0) {
                int caretX = x + client.textRenderer.getWidth(value());
                int caretY = y - 1;

                int caretHeight = client.textRenderer.fontHeight;
                int caretWidth = 1;

                ctx.fill(
                        caretX,
                        caretY,
                        caretX + caretWidth,
                        caretY + caretHeight,
                        0xFFFFFFFF
                );
            }
        }

        if (cursor && hovered(mx, my)) {
            ctx.setCursor(StandardCursors.IBEAM);
        }
    }

    public void mouseClicked(double mx, double my, int btn) {
        focus = hovered(mx, my) && btn == 0;
    }

    public void keyPressed(int keyCode) {
        if (!focus) return;

        boolean ctrl =
                InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_CONTROL) ||
                        InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_CONTROL);

        if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            if (ctrl) {
                setValue("");
                onTextChange();
            } else {
                if (!this.value.isEmpty()) {
                    this.value.deleteCharAt(this.value.length() - 1);
                    onTextChange();
                }
            }
        } else if (keyCode == GLFW.GLFW_KEY_V) {
            if (ctrl) {
                String clip = client.keyboard.getClipboard();
                StringBuilder out = new StringBuilder();

                for (char character : clip.toCharArray()) {
                    if (predicate.test(character)) out.append(character);
                }

                this.value.append(out);
                onTextChange();
            }
        }
    }

    public void charTyped(String codePoint) {
        if (!focus) return;

        if (predicate.test(codePoint.charAt(0))) {
            value.append(codePoint);
            onTextChange();
        }
    }

    private boolean isValidPrice(String str) {
        return str.matches("\\d+|\\d{1,3}(\\.\\d{3})*");
    }

    public void setValue(String value) {
        this.value.setLength(0);
        this.value.append(value);
    }

    public String value() {
        return value.toString();
    }

    public boolean focus() {
        return focus;
    }

    public Rectangle rectangle() {
        return rectangle;
    }

    private void onTextChange() {
        action.accept(value());
    }

    private boolean hovered(double mx, double my) {
        return mx >= rectangle.x && mx <= rectangle.x + rectangle.width && my >= rectangle.y + yGetter.get() && my <= rectangle.y + yGetter.get() + rectangle.height;
    }

    public void setColors(int color, int textColor, int emptyColor) {
        this.color = color;
        this.textColor = textColor;
        this.emptyColor = emptyColor;
    }
}
