package ru.nedan.neverbuy.inst.spookytime.guiRender;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.cursor.StandardCursors;

import java.awt.*;
import java.util.function.Consumer;

public class ButtonRenderer {
    private final MinecraftClient client;
    private final Rectangle rectangle;
    private final String title;
    private final Consumer<ButtonRenderer> action;

    public ButtonRenderer(MinecraftClient client, Rectangle rectangle, String title, Consumer<ButtonRenderer> action) {
        this.client = client;
        this.rectangle = rectangle;
        this.title = title;
        this.action = action;
    }

    private static final int DEFAULT_BACKGROUND = 0xFF232933;
    private static final int DEFAULT_HOVER = 0xFF2B3442;
    private static final int DEFAULT_TEXT = 0xFFFFFFFF;

    private int backgroundColor = DEFAULT_BACKGROUND;
    private int hoverColor = DEFAULT_HOVER;
    private int textColor = DEFAULT_TEXT;

    public void setColors(int backgroundColor, int hoverColor, int textColor) {
        this.backgroundColor = backgroundColor;
        this.hoverColor = hoverColor;
        this.textColor = textColor;
    }

    public void render(DrawContext ctx, int mx, int my, boolean cursor) {
        boolean hovered = hovered(mx, my);

        ctx.fill(
                rectangle.x,
                rectangle.y,
                rectangle.x + rectangle.width,
                rectangle.y + rectangle.height,
                hovered ? hoverColor : backgroundColor
        );

        int center = rectangle.x + (rectangle.width - client.textRenderer.getWidth(title)) / 2;

        ctx.drawText(
                client.textRenderer,
                title,
                center,
                rectangle.y + (rectangle.height - client.textRenderer.fontHeight) / 2,
                textColor,
                true
        );

        if (cursor && hovered) {
            ctx.setCursor(StandardCursors.POINTING_HAND);
        }
    }

    public void mouseClicked(double mx, double my, int btn) {
        if (btn == 0 && hovered(mx, my)) {
            action.accept(this);
        }
    }

    private boolean hovered(double mx, double my) {
        return mx >= rectangle.x &&
                my >= rectangle.y &&
                mx <= rectangle.x + rectangle.width &&
                my <= rectangle.y + rectangle.height;
    }
}