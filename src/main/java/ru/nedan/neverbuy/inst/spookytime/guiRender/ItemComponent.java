package ru.nedan.neverbuy.inst.spookytime.guiRender;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.cursor.Cursor;
import net.minecraft.client.gui.cursor.StandardCursors;
import ru.nedan.neverbuy.inst.PriceKeeper;
import ru.nedan.neverbuy.item.Item;

import java.awt.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;

public class ItemComponent {
    private final MinecraftClient client;
    private final Item item;

    public final int x, y, width, defaultHeight;
    public int offset, scroll;

    public int height;
    private int toHeight;

    private boolean extended;

    private final List<TextField> textFields = new ArrayList<>();

    public ItemComponent(MinecraftClient client, Item item, Rectangle rect, int offset) {
        this.client = client;
        this.item = item;
        this.x = rect.x;
        this.y = rect.y;
        this.width = rect.width;
        this.height = rect.height;
        this.offset = offset;

        this.toHeight = height;
        this.defaultHeight = height;

        PriceKeeper keeper = PriceKeeper.INSTANCE;
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');

        DecimalFormat format = new DecimalFormat("#,###", symbols);

        textFields.add(new TextField(
                client,
                new Rectangle(x + 4, -1, width - 8, 14),
                "Цена продажи",
                format.format(keeper.getMaxPrice(item)),
                str -> {
                    if (str == null || str.isBlank()) {
                        keeper.setMaxPrice(item, 100);
                        return;
                    }

                    try {
                        keeper.setMaxPrice(item, parsePrice(str));
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                        keeper.setMaxPrice(item, 100);
                    }
                },
                () -> y + offset() + (extended ? defaultHeight + 3 : height + 1)
        ));
    }

    private static int parsePrice(String str) {
        String s = str.toLowerCase().replace(" ", "");

        long multiplier = 1;

        while (s.endsWith("k")) {
            if (multiplier > Integer.MAX_VALUE / 1_000L) {
                return Integer.MAX_VALUE;
            }

            multiplier *= 1_000L;
            s = s.substring(0, s.length() - 1);
        }

        if (s.isEmpty()) {
            throw new NumberFormatException();
        }

        long result;

        if (s.indexOf('.') != s.lastIndexOf('.')) {
            s = s.replace(".", "");
        } else if (s.contains(".")) {
            int dot = s.indexOf('.');
            String before = s.substring(0, dot);
            String after = s.substring(dot + 1);

            if (multiplier > 1 && !after.isEmpty() && after.length() <= 2) {
                double value = Double.parseDouble(before + "." + after);

                if (value * multiplier >= Integer.MAX_VALUE) {
                    return Integer.MAX_VALUE;
                }

                return (int) Math.round(value * multiplier);
            }

            s = before + after;
        }

        long base = Long.parseLong(s);

        try {
            result = Math.multiplyExact(base, multiplier);
        } catch (ArithmeticException e) {
            return Integer.MAX_VALUE;
        }

        if (result > Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }

        if (result < Integer.MIN_VALUE) {
            return Integer.MIN_VALUE;
        }

        return (int) result;
    }

    public void render(DrawContext ctx, int mx, int my, boolean cursor) {
        height += (int) ((toHeight - height) * 0.5);

        ctx.enableScissor(x, y + offset(), x + width, y + offset() + height);
        ctx.fill(x, y + offset(), x + width, y + offset() + height, 0xff000000 | 0x272727);

        ctx.fill(x + 2, y + offset() + 1, x + 19 + 2, y + offset() + 19 + 1, 0xff000000 | 0x4A4A4A);
        ctx.drawItem(this.item.displayStack(), x + 3, y + offset() + 2);

        ctx.drawText(client.textRenderer, this.item.name(), x + 26, y + offset() + 7, -1, true);

        textFields.forEach(t -> t.render(ctx, mx, my, cursor && extended));

        ctx.disableScissor();

        if (cursor && hovered(mx, my)) {
            ctx.setCursor(StandardCursors.POINTING_HAND);
        }
    }

    public void mouseClicked(double mx, double my, int btn) {
        if (hovered(mx, my)) {
            if (btn == 1) {
                extended = !extended;

                if (extended) {
                    toHeight = defaultHeight + textFields.stream()
                            .mapToInt(t -> t.rectangle().height + 5)
                            .sum();
                } else {
                    toHeight = defaultHeight;
                }
            }
        }

        textFields.forEach(t -> t.mouseClicked(mx, my, btn));
    }

    public void keyPressed(int keyCode) {
        textFields.forEach(t -> t.keyPressed(keyCode));
    }

    public void charTyped(String chr) {
        textFields.forEach(t -> t.charTyped(chr));
    }

    private int offset() {
        return offset + scroll;
    }

    private boolean hovered(double mx, double my) {
        return mx >= x && my >= y + offset() && mx <= x + width && my <= y + offset() + defaultHeight;
    }
}
