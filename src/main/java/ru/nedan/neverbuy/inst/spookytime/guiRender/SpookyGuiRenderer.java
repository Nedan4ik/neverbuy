package ru.nedan.neverbuy.inst.spookytime.guiRender;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.Window;
import net.minecraft.text.Text;
import ru.nedan.neverbuy.NeverBuy;
import ru.nedan.neverbuy.inst.spookytime.guiRender.page.SettingPage;
import ru.nedan.neverbuy.interfaces.IGuiRenderer;
import ru.nedan.neverbuy.interfaces.IPlayerContext;
import ru.nedan.neverbuy.item.Item;
import ru.nedan.neverbuy.item.Items;
import ru.nedan.neverbuy.mod.ModRegistry;
import ru.nedan.neverbuy.mod.telegram.Polling;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SpookyGuiRenderer implements IGuiRenderer {
    private MinecraftClient client;
    private IPlayerContext context;
    private final List<ItemComponent> components = new ArrayList<>();

    private int x, y, width, height;
    private int scroll, animatedScroll;
    private ButtonRenderer telegramButton;

    private final List<SettingPage> pages = new ArrayList<>();

    @Override
    public void init(MinecraftClient client) {
        this.client = client;
        this.context = NeverBuy.clientInstance().playerContext();
        this.components.clear();

        width = 230;
        height = 200;

        Window window = client.getWindow();

        x = (window.getScaledWidth() - width) / 2;
        y = (window.getScaledHeight() - height) / 2;

        int offset = 18;

        for (Item item : Items.items()) {
            ItemComponent component = new ItemComponent(client, item, new Rectangle(x + 2, y, width - 4, 21), offset);
            components.add(component);
            offset += component.height + 3;
        }

        int btnWidth = 100;
        int btnHeight = 18;

        int btnX = window.getScaledWidth() - btnWidth - 5;
        int btnY = window.getScaledHeight() - btnHeight - 5;

        telegramButton = new ButtonRenderer(client, new Rectangle(btnX, btnY, btnWidth, btnHeight), "Телеграм", btn -> {
            // отккрывает страницу телеграма

            SettingPage telegramPage = pages.getFirst();

            if (telegramPage.opened()) {
                telegramPage.close();
            } else {
                telegramPage.open(pages);
            }
        });

        this.pages.clear();

        Polling polling = ModRegistry.telegramPolling();
        if (polling.hasInit()) {
            pages.add(new SettingPage(client, "Телеграм", 100, (settingPage) -> {
                Rectangle pagePos = settingPage.rectangle();

                int tOffset = 30;
                int finalTOffset = tOffset;
                TextField tokenField = new TextField(client, new Rectangle(pagePos.x + 8, 0, pagePos.width - 16, 18), "Токен бота", polling.getToken(), polling::setToken, () -> pagePos.y + finalTOffset, chr -> chr != ' ');

                tOffset += tokenField.rectangle().height + 4;

                int finalTOffset1 = tOffset;

                TextField chatIDField = new TextField(client, new Rectangle(pagePos.x + 8, 0, pagePos.width - 16, 18), "Ваш chatID", String.valueOf(polling.getChatID()), str -> {
                    if (str.isEmpty()) str = "0";

                    long chatID = Long.parseLong(str);
                    polling.setChatID(chatID);
                }, () -> pagePos.y + finalTOffset1, Character::isDigit);

                tokenField.setColors(
                        0xFF20242B,
                        0xFFE6E6E6,
                        0xFF8B96A6
                );

                chatIDField.setColors(
                        0xFF20242B,
                        0xFFE6E6E6,
                        0xFF8B96A6
                );

                tOffset += chatIDField.rectangle().height + 7;

                ButtonRenderer testButton = new ButtonRenderer(client, new Rectangle(pagePos.x + 8, pagePos.y + tOffset, pagePos.width - 16, 18), "Проверить", button -> {
                    polling.sendMessage("Проверка");
                });

                settingPage.addField(tokenField);
                settingPage.addField(chatIDField);
                settingPage.addButton(testButton);
            }));
        }
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float partialTicks) {
        ctx.fill(x, y, x + width, y + height, 0xff000000 | 0x232323);

        Text text = Text.literal("Never SpookyBuy");
        ctx.drawText(client.textRenderer, text, x + (width - client.textRenderer.getWidth(text)) / 2, y + 4, -1, true);

        scroll = Math.clamp(scroll, getMaxScroll(), 0);
        animatedScroll += (int) ((scroll - animatedScroll) * 0.2);

        ctx.enableScissor(x, y + 16, x + width, y + height - 3);

        SettingPage someOpened = someOpened();

        boolean setCursor = someOpened == null;

        components.forEach(c -> {
            c.scroll = animatedScroll;
            c.render(ctx, mx, my, setCursor);
        });

        ctx.disableScissor();

        telegramButton.render(ctx, mx, my, true);

        if (someOpened != null) {
            someOpened.render(ctx, mx, my);
        }

        updateOffset();
    }

    @Override
    public void mouseClicked(double mx, double my, int btn) {
        SettingPage someOpened = someOpened();

        telegramButton.mouseClicked(mx, my, btn);

        if (someOpened != null) {
            someOpened.mouseClicked(mx, my, btn);
            return;
        }

        components.forEach(c -> c.mouseClicked(mx, my, btn));
    }

    @Override
    public void mouseReleased() {
    }

    @Override
    public void mouseScrolled(double mx, double my, double delta) {
        if (someOpened() != null) return;

        scroll += (int) (delta * 20);
    }

    @Override
    public void keyPressed(int keyCode) {
        SettingPage someOpened = someOpened();

        if (someOpened != null) {
            someOpened.keyPressed(keyCode);
            return;
        }

        components.forEach(c -> c.keyPressed(keyCode));
    }

    @Override
    public void charTyped(String chr) {
        SettingPage someOpened = someOpened();

        if (someOpened != null) {
            someOpened.charTyped(chr);
            return;
        }

        components.forEach(c -> c.charTyped(chr));
    }

    private int getMaxScroll() {
        int visibleHeight = (y + height - 3) - (y + 16);

        int contentHeight = 0;
        for (ItemComponent c : components) {
            contentHeight += c.height + 4;
        }

        int maxScroll = visibleHeight - contentHeight;

        return Math.min(0, maxScroll);
    }

    private void updateOffset() {
        int offset = 18;

        for (ItemComponent component : components) {
            component.offset = offset;
            offset += component.height + 3;
        }
    }

    private SettingPage someOpened() {
        return pages.stream()
                .filter(SettingPage::opened)
                .findFirst()
                .orElse(null);
    }

}
