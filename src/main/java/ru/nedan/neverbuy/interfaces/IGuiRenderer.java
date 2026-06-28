package ru.nedan.neverbuy.interfaces;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import ru.nedan.neverbuy.annotation.Comment;

@Comment("Универсальный интерфейс рендеринга GUI, чтобы не создавать отдельную реализацию Screen для каждого сервера.")
public interface IGuiRenderer {

    void init(MinecraftClient client);

    void render(DrawContext ctx, int mx, int my, float partialTicks);

    void mouseClicked(double mx, double my, int btn);

    void mouseReleased();

    void mouseScrolled(double mx, double my, double delta);

    void keyPressed(int keyCode);

    void charTyped(String chr);

}
