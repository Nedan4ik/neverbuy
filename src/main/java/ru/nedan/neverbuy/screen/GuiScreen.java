package ru.nedan.neverbuy.screen;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import ru.nedan.neverbuy.interfaces.IGuiRenderer;

public class GuiScreen extends Screen {
    private IGuiRenderer guiRenderer;

    public GuiScreen() {
        super(Text.literal(""));
    }

    @Override
    protected void init() {
        assertGuiRenderer();
        guiRenderer.init(client);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        assertGuiRenderer();
        guiRenderer.render(context, mouseX, mouseY, deltaTicks);

        super.render(context, mouseX, mouseY, deltaTicks);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        assertGuiRenderer();
        guiRenderer.mouseClicked(click.x(), click.y(), click.button());

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        assertGuiRenderer();
        guiRenderer.mouseReleased();

        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        assertGuiRenderer();
        guiRenderer.mouseScrolled(mouseX, mouseY, verticalAmount);

        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        assertGuiRenderer();
        guiRenderer.keyPressed(input.key());

        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        assertGuiRenderer();
        guiRenderer.charTyped(input.asString());

        return super.charTyped(input);
    }

    public void setGuiRenderer(IGuiRenderer guiRenderer) {
        this.guiRenderer = guiRenderer;
    }

    private void assertGuiRenderer() {
        if (guiRenderer == null) {
            throw new RuntimeException("GuiRenderer is null");
        }
    }
}
