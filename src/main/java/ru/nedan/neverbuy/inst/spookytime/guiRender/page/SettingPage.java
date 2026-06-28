package ru.nedan.neverbuy.inst.spookytime.guiRender.page;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.Window;
import ru.nedan.neverbuy.inst.spookytime.guiRender.ButtonRenderer;
import ru.nedan.neverbuy.inst.spookytime.guiRender.TextField;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class SettingPage {
    private final MinecraftClient client;
    private final String title;
    private final List<TextField> textFields = new ArrayList<>();
    private final List<ButtonRenderer> buttons = new ArrayList<>();
    private final Rectangle rectangle;

    public SettingPage(MinecraftClient client, String title, int height, Consumer<SettingPage> consumer) {
        this.client = client;
        this.title = title;

        int w = 300;

        Window window = client.getWindow();

        int x = (window.getScaledWidth() - w) / 2, y = (window.getScaledHeight() - height) / 2;

        rectangle = new Rectangle(x, y, w, height);

        consumer.accept(this);
    }

    public void render(DrawContext ctx, int mx, int my) {
        int x = rectangle.x;
        int y = rectangle.y;
        int w = rectangle.width;
        int h = rectangle.height;

        final int BACKGROUND  = 0xFF171A20;
        final int HEADER      = 0xFF20252D;
        final int BORDER      = 0xFF303A46;
        final int ACCENT      = 0xFF4F8CFF;
        final int TEXT        = 0xFFFFFFFF;

        ctx.fill(x, y, x + w, y + h, BACKGROUND);

        ctx.fill(x, y, x + w, y + 24, HEADER);

        ctx.fill(x, y + 24, x + w, y + 25, BORDER);

        ctx.fill(x, y, x + 3, y + h, ACCENT);

        ctx.drawCenteredTextWithShadow(
                client.textRenderer,
                title,
                x + w / 2,
                y + 8,
                TEXT
        );

        for (TextField field : textFields) {
            field.render(ctx, mx, my, true);
        }

        for (ButtonRenderer button : buttons) {
            button.render(ctx, mx, my, true);
        }
    }

    public void mouseClicked(double mx, double my, int btn) {
        for (TextField field : textFields) {
            field.mouseClicked(mx, my, btn);
        }

        for (ButtonRenderer button : buttons) {
            button.mouseClicked(mx, my, btn);
        }
    }

    public void keyPressed(int keyCode) {
        for (TextField field : textFields) {
            field.keyPressed(keyCode);
        }
    }

    public void charTyped(String chr) {
        for (TextField field : textFields) {
            field.charTyped(chr);
        }
    }

    private boolean opened;

    public void open(List<SettingPage> allPages) {
        for (SettingPage page : allPages) {
            if (page.equals(this)) continue;

            page.close();
        }

        opened = true;
    }

    public void close() {
        opened = false;
    }

    public boolean opened() {
        return opened;
    }

    public Rectangle rectangle() {
        return rectangle;
    }

    public void addField(TextField field) {
        this.textFields.add(field);
    }

    public void addButton(ButtonRenderer button) {
        this.buttons.add(button);
    }
}
