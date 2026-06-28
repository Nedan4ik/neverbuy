package ru.nedan.neverbuy.inst.spookytime;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Pair;
import org.lwjgl.glfw.GLFW;
import ru.nedan.neverbuy.NeverBuy;
import ru.nedan.neverbuy.annotation.Comment;
import ru.nedan.neverbuy.inst.Counters;
import ru.nedan.neverbuy.inst.PriceKeeper;
import ru.nedan.neverbuy.inst.spookytime.guiRender.SpookyGuiRenderer;
import ru.nedan.neverbuy.interfaces.IAutoBuy;
import ru.nedan.neverbuy.interfaces.IGuiRenderer;
import ru.nedan.neverbuy.interfaces.IPlayerContext;
import ru.nedan.neverbuy.interfaces.IPriceKeeper;
import ru.nedan.neverbuy.item.Items;
import ru.nedan.neverbuy.mixin.accessor.HandledScreenAccessor;
import ru.nedan.neverbuy.mod.ModRegistry;
import ru.nedan.neverbuy.mod.telegram.Polling;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Comment("Автобай только для спукитайма.")
public class SpookyTime implements IAutoBuy {
    private final MinecraftClient client;

    private final NeverBuy clientInstance;
    private final IGuiRenderer guiRenderer = new SpookyGuiRenderer();

    private boolean state;

    public SpookyTime(NeverBuy clientInstance, MinecraftClient client) {
        this.clientInstance = clientInstance;
        this.client = client;

        ModRegistry.telegramPolling().addCallback(
                telegramObject -> {

                }
        );
    }

    private FocusItem focusItem = FocusItem.EMPTY;

    @Override
    public void update() {
        IPlayerContext playerContext = clientInstance.playerContext();

        if (playerContext == null) return;

        if (playerContext.currentScreen() instanceof GenericContainerScreen screen) {
            // работа автобая
            GenericContainerScreenHandler handler = screen.getScreenHandler();

            List<Slot> slots = new ArrayList<>(handler.slots);
            slots.removeIf(s -> parsePrice(s.getStack()) == -1);

            if (Counters.updateCounter().elapsed(200 + ThreadLocalRandom.current().nextLong(200, 750))) {
                playerContext.clickSlot(49);
                Counters.updateCounter().reset();
                return;
            }

            if (!Counters.buyCounter().elapsed(200)) return;

            for (Slot slot : slots) {
                ItemStack s = slot.getStack();
                ru.nedan.neverbuy.item.Item item = Items.getItem(s);
                if (item == null) continue;

                int maxPrice = priceKeeper().getMaxPrice(item);
                if (maxPrice == -1) continue;

                if (Items.isShulker(s.getItem())) {
                    ContainerComponent container =
                            s.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);

                    int additional = container.stream()
                            .map(Items::getItem)
                            .filter(Objects::nonNull)
                            .mapToInt(priceKeeper()::getMaxPrice)
                            .filter(price -> price != -1)
                            .sum();

                    maxPrice += additional;
                }

                int parsedPrice = parsePrice(s);
                if (parsedPrice > playerContext.balance()) continue;

                if (parsedPrice <= maxPrice) {
                    focusItem = new FocusItem(s.copy(), item);
                    playerContext.clickSlot(slot.id);

                    Counters.buyCounter().reset();
                    Counters.updateCounter().reset();

                    break;
                }
            }
        } else {
            // работа автоселла (пока только с хотбара)

            var item = _findItem();
        }
    }

    private final Pattern sellPattern = Pattern.compile("^\\[☃] У Вас купили (.+) за \\$([\\d,]+) на /ah$");
    private final Pattern buyPattern = Pattern.compile("^\\[☃] Вы успешно купили (.+) за \\$([\\d,]+)!$");

    @Override
    public void chat(String message) {
        Polling polling = ModRegistry.telegramPolling();

        // todo добавить if sendBuy
        {
            // проверка на покупку
            Matcher matcher = buyPattern.matcher(message);

            if (matcher.matches()) {
                String item = matcher.group(1);
                String price = matcher.group(2);

                String seller = parseSeller(focusItem.stack());
                String displayName = focusItem.item().name();

                StringBuilder outMessage = new StringBuilder(String.format("Вы успешно купили %s (%s x%s) у %s за $%s",
                        item, displayName, focusItem.stack().getCount(), seller, price));

                if (Items.isShulker(focusItem.stack().getItem())) {
                    outMessage.append("\n")
                            .append("Предметы в шалкере:\n");

                    ContainerComponent container = focusItem.stack().getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);

                    container.stream().forEach(stack -> {
                        outMessage.append(" • ")
                                .append(stack.getName().getString());

                        ru.nedan.neverbuy.item.Item item1 = Items.getItem(stack);

                        if (item1 != null) {
                            outMessage.append(" (")
                                    .append(item1.name())
                                    .append(")");
                        }

                        outMessage.append("\n");
                    });
                }

                polling.sendMessage(outMessage.toString());
            }
        }
    }

    @Override
    public void keyPressed(int keyCode) {
        if (keyCode == GLFW.GLFW_KEY_G) {
            toggle();
        }

        if (keyCode == GLFW.GLFW_KEY_Z && NeverBuy.clientInstance().debugMode()) {
            IPlayerContext context = clientInstance.playerContext();

            if (context.currentScreen() instanceof HandledScreen<?> handledScreen) {
                HandledScreenAccessor accessor = (HandledScreenAccessor) handledScreen;

                Slot slot = accessor.focusedSlot();
                if (slot != null) {
                    ru.nedan.neverbuy.item.Item item = Items.getItem(slot.getStack());

                    context.debugChat(Text.literal("--------------"));
                    context.debugChat(Text.literal("Debug:"));
                    context.debugChat(Text.literal("Price: " + parsePrice(slot.getStack())));

                    if (item != null) {
                        context.debugChat(Text.literal("Client Item: " + item + " (" + item.name() + ")"));
                    } else {
                        context.debugChat(Text.literal("Tag: " + slot.getStack().getComponents()));
                    }

                    if (Items.isShulker(slot.getStack().getItem())) {
                        int maxPrice = priceKeeper().getMaxPrice(item);

                        if (maxPrice != -1) {
                            ContainerComponent container =
                                    slot.getStack().getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);

                            context.debugChat(Text.literal("Shulker Items:"));
                            container.stream().forEach(stack -> {
                                ru.nedan.neverbuy.item.Item item1 = Items.getItem(stack);

                                if (item1 != null) {
                                    context.debugChat(Text.of(item1.name() + " x" + stack.getCount()));
                                }
                            });
                        }
                    }
                }
            }
        }
    }

    @Override
    public void toggle() {
        setEnabled(state = !state);
    }

    @Override
    public boolean isEnabled() {
        return state;
    }

    @Override
    public void enable() {
        IPlayerContext ctx = clientInstance.playerContext();
        ctx.debugChat(Text.literal("Автобай успешно ").append(Text.literal("включен!").formatted(Formatting.GREEN)));
    }

    @Override
    public void disable() {
        IPlayerContext ctx = clientInstance.playerContext();
        ctx.debugChat(Text.literal("Автобай успешно ").append(Text.literal("выключен!").formatted(Formatting.RED)));
    }

    @Override
    public IPriceKeeper priceKeeper() {
        return PriceKeeper.INSTANCE;
    }

    @Override
    public IGuiRenderer guiRenderer() {
        return guiRenderer;
    }

    @Override
    public int parsePrice(ItemStack stack) {
        if (stack.isEmpty()) return -1;

        IPlayerContext context = clientInstance.playerContext();

        List<Text> tooltip = stack.getTooltip(Item.TooltipContext.DEFAULT, context.player(), TooltipType.BASIC);

        boolean hasByOne = false;
        for (Text text : tooltip) {
            if (text.getString().startsWith("$ Цена за 1 шт.")) {
                hasByOne = true;
                break;
            }
        }

        int offset = hasByOne ? 2 : 1;

        for (int i = 0; i < tooltip.size() - offset; i++) {
            String line = tooltip.get(i).getString();

            if (!line.contains("$ Цена: $")) {
                continue;
            }

            if (!tooltip.get(i + offset).getString().contains("☤")) {
                continue;
            }

            try {
                return Integer.parseInt(
                        line.replace("$ Цена: $", "")
                                .replace("$", "")
                                .replace(" ", "")
                                .replace(",", "")
                ) * stack.getCount();
            } catch (NumberFormatException ignored) {
                return -1;
            }
        }

        return -1;
    }

    @Override
    public String parseSeller(ItemStack stack) {
        if (stack.isEmpty()) return "";

        IPlayerContext context = clientInstance.playerContext();
        List<Text> itemTooltip = stack.getTooltip(Item.TooltipContext.DEFAULT, context.player(), TooltipType.BASIC);

        for (Text line : itemTooltip) {
            try {
                if (line.getString().contains("☤ Продавец:")) {
                    return line.getString().replace("☤ Продавец: ", "").replaceAll("\\$", "").replace(" ", "");
                }
            } catch (Exception ignored) {
            }
        }

        return "";
    }

    private Pair<Integer, ru.nedan.neverbuy.item.Item> _findItem() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = clientInstance.playerContext().inventory().getStack(i);
            ru.nedan.neverbuy.item.Item item = Items.getItem(stack);

            if (item != null)
                return new Pair<>(i, item);
        }

        return null;
    }
}
