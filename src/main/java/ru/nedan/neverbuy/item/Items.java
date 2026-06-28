package ru.nedan.neverbuy.item;

import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Pair;
import ru.nedan.neverbuy.inst.PriceKeeper;
import ru.nedan.neverbuy.item.data.AttributeData;
import ru.nedan.neverbuy.item.data.EnchantmentData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import static net.minecraft.enchantment.Enchantments.*;
import static net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE;
import static net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_VALUE;
import static net.minecraft.entity.attribute.EntityAttributes.*;
import static net.minecraft.item.Items.*;

public class Items {
    private static MinecraftClient client;
    private static final List<Item> ITEMS = new ArrayList<>();

    public static Item HELMET_CRUSH;
    public static Item CHESTPLATE_CRUSH;
    public static Item LEGGINGS_CRUSH;
    public static Item BOOTS_CRUSH;
    public static Item SWORD_CRUSH;
    public static Item MACE_CRUSH;
    public static Item PICKAXE_CRUSH;
    public static Item KEY_SPHERES;

    public static Item SPHERE_AFINA;
    public static Item SPHERE_CHAOS;
    public static Item SPHERE_SARIRE;
    public static Item SPHERE_BESTIA;
    public static Item SPHERE_ARES;
    public static Item SPHERE_HYDRA;
    public static Item SPHERE_IKARA;
    public static Item SPHERE_TITAN;
    public static Item SPHERE_ERIDA;

    public static Item ENCHANTED_GOLDEN_APPLE;
    public static Item BEACON;
    public static Item FLY_MODIFIER;
    public static Item NETHERITE;
    public static Item SHULKER;

    public static void init(MinecraftClient client0) {
        client = client0;
        ITEMS.clear();

        HELMET_CRUSH = register(Armor(NETHERITE_HELMET)
                .setName("Шлем Крушителя")
                .addEnchantments(
                        EnchantmentData.of(RESPIRATION, 3),
                        EnchantmentData.of(AQUA_AFFINITY, 1)
                )
                .build());

        CHESTPLATE_CRUSH = register(Armor(NETHERITE_CHESTPLATE)
                .setName("Нагрудник Крушителя")
                .build());

        LEGGINGS_CRUSH = register(Armor(NETHERITE_LEGGINGS)
                .setName("Поножи Крушителя")
                .build());

        BOOTS_CRUSH = register(Armor(NETHERITE_BOOTS)
                .setName("Ботинки Крушителя")
                .addEnchantments(
                        EnchantmentData.of(FEATHER_FALLING, 4),
                        EnchantmentData.of(SOUL_SPEED, 3),
                        EnchantmentData.of(DEPTH_STRIDER, 3)
                )
                .build());

        SWORD_CRUSH = register(new Item.Builder()
                .setName("Меч Крушителя")
                .setItem(NETHERITE_SWORD)
                .setDisplayStack(enchant(NETHERITE_SWORD))
                .addEnchantments(
                        EnchantmentData.of(SHARPNESS, 7),
                        EnchantmentData.of(SMITE, 7),
                        EnchantmentData.of(BANE_OF_ARTHROPODS, 7),
                        EnchantmentData.of(SWEEPING_EDGE, 3),
                        EnchantmentData.of(FIRE_ASPECT, 2),
                        EnchantmentData.of(LOOTING, 5),
                        EnchantmentData.of(UNBREAKING, 5),
                        EnchantmentData.of(MENDING, 1)
                )
                .addTooltip(
                        "Детекция III",
                        "Окисление II",
                        "Вампиризм II",
                        "Опытный III",
                        "Яд III"
                )
                .build());

        MACE_CRUSH = register(new Item.Builder()
                .setName("Булава Крушителя")
                .setItem(MACE)
                .setDisplayStack(enchant(MACE))
                .addEnchantments(
                        EnchantmentData.of(SHARPNESS, 7),
                        EnchantmentData.of(SMITE, 7),
                        EnchantmentData.of(BANE_OF_ARTHROPODS, 7),
                        EnchantmentData.of(DENSITY, 5),
                        EnchantmentData.of(BREACH, 3),
                        EnchantmentData.of(SWEEPING_EDGE, 3),
                        EnchantmentData.of(FIRE_ASPECT, 2),
                        EnchantmentData.of(LOOTING, 5),
                        EnchantmentData.of(UNBREAKING, 5),
                        EnchantmentData.of(MENDING, 1)
                )
                .addTooltip(
                        "Опытный III",
                        "Вампиризм II",
                        "Окисление II",
                        "Яд III",
                        "Детекция III"
                )
                .build());

        PICKAXE_CRUSH = register(new Item.Builder()
                .setName("Кирка Крушителя")
                .setDisplayStack(enchant(NETHERITE_PICKAXE))
                .setItem(NETHERITE_PICKAXE)
                .addEnchantments(
                        EnchantmentData.of(FORTUNE, 5),
                        EnchantmentData.of(EFFICIENCY, 10),
                        EnchantmentData.of(UNBREAKING, 5),
                        EnchantmentData.of(MENDING, 1)
                )
                .addTooltip(
                        "Паутина",
                        "Магнит",
                        "Пингер",
                        "Опытный III",
                        "Авто-Плавка",
                        "Бульдозер II"
                )
                .build());

        KEY_SPHERES = register(new Item.Builder()
                .setName("Отмычка к сферам")
                .setItem(TRIPWIRE_HOOK)
                .setDisplayStack(enchant(TRIPWIRE_HOOK))
                .addTags(new Pair<>("spookystash:stash_id", "spheres"))
                .setDisplayStack(enchant(TRIPWIRE_HOOK))
                .build());

        SPHERE_AFINA = register(Sphere("ewogICJ0aW1lc3RhbXAiIDogMTc1MDM0Mzg2MTE4NywKICAicHJvZmlsZUlkIiA6ICJlZGUyYzdhMGFjNjM0MTNiYjA5ZDNmMGJlZTllYzhlYyIsCiAgInByb2ZpbGVOYW1lIiA6ICJTcGhlcmVBdGhlbmEiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTNmOWVlZGEzYmEyM2ZlMTQyM2M0MDM2ZTdkZDBhNzQ0NjFkZmY5NmJhZGM1YjJmMmI5ZmFhN2NjMTZmMzgyZiIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9", new int[]{694031243,1593913619,-1794784623,596248838})
                .setName("Сфера Афины")
                .addAttributes(
                        AttributeData.of(ATTACK_SPEED, 0.15, ADD_MULTIPLIED_BASE),
                        AttributeData.of(MOVEMENT_SPEED, 0.15, ADD_MULTIPLIED_BASE),
                        AttributeData.of(ATTACK_DAMAGE, 3, ADD_VALUE),
                        AttributeData.of(MAX_HEALTH, -2, ADD_VALUE)
                )
                .build());

        SPHERE_CHAOS = register(Sphere("ewogICJ0aW1lc3RhbXAiIDogMTc1MDI3ODY0MTkwMCwKICAicHJvZmlsZUlkIiA6ICIxNzRjZmRiNGEzY2I0M2I1YmZjZGU0MjRjM2JiMmM2ZSIsCiAgInByb2ZpbGVOYW1lIiA6ICJtYXJhZWwxOCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9lN2E3YWU3Y2RjZjYxNmU4YjdhNDIyMWE2MjFiMjQzNTc1M2M2MGVkNmEyNThlYTA2MGRhZTMwMDJmZmU5ZTI4IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=", new int[]{-1582985800,1375286202,-1125478243,595287099})
                .setName("Сфера Хаоса")
                .addAttributes(
                        AttributeData.of(ATTACK_DAMAGE, 2.5, ADD_VALUE),
                        AttributeData.of(MOVEMENT_SPEED, 0.07, ADD_MULTIPLIED_BASE),
                        AttributeData.of(ATTACK_SPEED, 0.13, ADD_MULTIPLIED_BASE),
                        AttributeData.of(ARMOR, 1.5, ADD_VALUE),
                        AttributeData.of(MAX_HEALTH, -4, ADD_VALUE),
                        AttributeData.of(GRAVITY, 0.09, ADD_MULTIPLIED_BASE)
                )
                .build());

        SPHERE_SARIRE = register(Sphere("ewogICJ0aW1lc3RhbXAiIDogMTc1MDI3ODYwODUyOCwKICAicHJvZmlsZUlkIiA6ICJkMTQ4NjFiM2UwZmM0Njk5OTFlMTcyNTllMzdiZjZhZCIsCiAgInByb2ZpbGVOYW1lIiA6ICJyYXhpdG9jbCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS83NzFhOWE0OThiNGZhNWVjNDkzNjJmOWJjODhlZGE0ZjUyYjA0ZGU0OWQ3NWFhM2NhMzMyYTFmZWExYWEwZTU3IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=", new int[]{-2101547208,2058105556,-1495491604,1400184240})
                .setName("Сфера Сатира")
                .addAttributes(
                        AttributeData.of(ATTACK_DAMAGE, 2, ADD_VALUE),
                        AttributeData.of(ATTACK_SPEED, 0.15, ADD_MULTIPLIED_BASE),
                        AttributeData.of(JUMP_STRENGTH, -0.1, ADD_MULTIPLIED_BASE)
                )
                .build());

        SPHERE_BESTIA = register(Sphere("ewogICJ0aW1lc3RhbXAiIDogMTc1MDM0MzgzNDkzMCwKICAicHJvZmlsZUlkIiA6ICI1MzUzNWIxN2M0ZDY0NWQ0YWUwY2U2ZjM4Zjk0NTFjYSIsCiAgInByb2ZpbGVOYW1lIiA6ICJVYml2aXMiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTQxMWFjMTczODFiOWZjZTliYWIzYzcyYWZkYjdmMTk4NTcwZGFmNDczMmJkODExZDMxYzIyN2Q4MGZhMzliMSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9", new int[]{-1896649230,-398640094,-1320063783,945063190})
                .setName("Сфера Бестии")
                .addAttributes(
                        AttributeData.of(ARMOR, 1, ADD_VALUE),
                        AttributeData.of(MOVEMENT_SPEED, 0.1, ADD_MULTIPLIED_BASE),
                        AttributeData.of(ATTACK_SPEED, 0.1, ADD_MULTIPLIED_BASE),
                        AttributeData.of(MAX_HEALTH, 4, ADD_VALUE)
                )
                .build());

        SPHERE_ARES = register(Sphere("ewogICJ0aW1lc3RhbXAiIDogMTc1MDM0Mzc3NDI1NSwKICAicHJvZmlsZUlkIiA6ICJhYWMxYjA2OWNkMjE0NWE2ODNlNzQxNzE4MDcxMGU4MiIsCiAgInByb2ZpbGVOYW1lIiA6ICJqdXNhbXUiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzE2YWRjNmJhZmNiNTdmZDcwN2RlZTdkZDZhNzM2ZmUxMjY3MTFkNTNhMWZkNmNlNzg5ZGE0MWIzYmUxM2YyYSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9", new int[]{2124864246,465122563,-1511078600,-555424585})
                .setName("Сфера Ареса")
                .addAttributes(
                        AttributeData.of(MAX_HEALTH, -2, ADD_VALUE),
                        AttributeData.of(ARMOR, -2, ADD_VALUE),
                        AttributeData.of(ATTACK_DAMAGE, 6, ADD_VALUE)
                )
                .build());

        SPHERE_HYDRA = register(Sphere("ewogICJ0aW1lc3RhbXAiIDogMTc1MDI3ODUzMjE4MywKICAicHJvZmlsZUlkIiA6ICI1OGZmZWI5NTMxNGQ0ODcwYTQwYjVjYjQyZDRlYTU5OCIsCiAgInByb2ZpbGVOYW1lIiA6ICJTa2luREJuZXQiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2UzYzExOGQ2OTZkOTEwZTU0ZGUwMmNhNGQ4MDc1NDNmOWIxOGMwMDhjOTgzOGQyZmY2OTM3NzYyMmZiMWQzMiIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9", new int[]{-1308798306,1128020291,-1307054059,-1317369961})
                .setName("Сфера Гидры")
                .addAttributes(
                        AttributeData.of(ARMOR, 2, ADD_VALUE),
                        AttributeData.of(MAX_HEALTH, 4, ADD_VALUE),
                        AttributeData.of(SUBMERGED_MINING_SPEED, 0.5, ADD_MULTIPLIED_BASE),
                        AttributeData.of(OXYGEN_BONUS, 0.5, ADD_MULTIPLIED_BASE)
                )
                .build());

        SPHERE_IKARA = register(Sphere("ewogICJ0aW1lc3RhbXAiIDogMTc1MDI3ODU4MjQ5MSwKICAicHJvZmlsZUlkIiA6ICJhZWNkODIxZTQyYzE0ZDJlOThmNTA1OTg1MWI5OWMzNyIsCiAgInByb2ZpbGVOYW1lIiA6ICJSb2RyaVgyMDc1IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2M2ODAzZTZkNTY2N2EyZDYxMDYyOGJjM2IzMmY4NjNjZGE0OTVjNDY1NjE2ZGU2NTVjYjMyOTkzM2I2MWFmNzciLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==", new int[]{1858435695,-517000716,-1346102858,1389869685})
                .setName("Сфера Икара")
                .addAttributes(
                        AttributeData.of(ATTACK_DAMAGE, 2, ADD_VALUE),
                        AttributeData.of(MAX_HEALTH, 2, ADD_VALUE)
                )
                .build());

        SPHERE_TITAN = register(Sphere("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODFlOTY5ODQ1OGI3ODQxYzk2YWU0ZjI0ZWM4NGFlMDE3MjQxMDA2NDFjNTY0ZTJhN2IxODVmNDA2ZThlZDIzIn19fQ==", new int[]{654012711,1596536861,-2049048826,-850597571})
                .setName("Сфера Титана")
                .addAttributes(
                        AttributeData.of(ARMOR, 2.5, ADD_VALUE),
                        AttributeData.of(ARMOR_TOUGHNESS, 2.5, ADD_VALUE),
                        AttributeData.of(MOVEMENT_SPEED, -0.15, ADD_MULTIPLIED_BASE)
                )
                .build());

        SPHERE_ERIDA = register(Sphere("ewogICJ0aW1lc3RhbXAiIDogMTc1MDM0Mzg2MTE4NywKICAicHJvZmlsZUlkIiA6ICJlZGUyYzdhMGFjNjM0MTNiYjA5ZDNmMGJlZTllYzhlYyIsCiAgInByb2ZpbGVOYW1lIiA6ICJ0aGVEZXZKYWRlIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzZlNGUyZjEwNDdmM2VjNmU5ZTQ1OTE4NDczOWUzM2I3YzFmYzYzYWQ4MjAyYmRhYjlmMDI0NTA4YWRkMjNlNWIiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==", new int[]{-122635583,2062758360,-2035264015,874042263})
                .setName("Сфера Эрида")
                .addAttributes(
                        AttributeData.of(LUCK, 1, ADD_VALUE),
                        AttributeData.of(MAX_HEALTH, 2, ADD_VALUE),
                        AttributeData.of(BLOCK_INTERACTION_RANGE, 1, ADD_VALUE)
                )
                .build());

        ENCHANTED_GOLDEN_APPLE = register(new Item.Builder()
                .setName("Чарка")
                .setItem(net.minecraft.item.Items.ENCHANTED_GOLDEN_APPLE)
                .build());

        BEACON = register(new Item.Builder()
                .setName("Маяк")
                .setItem(net.minecraft.item.Items.BEACON)
                .build());

        FLY_MODIFIER = register(new Item.Builder()
                .setItem(FEATHER)
                .setName("Модификатор полёта")
                .addTags(new Pair<>("spookyitems:spooky-item", "modifier-item-fly-day"))
                .build());

        NETHERITE = register(new Item.Builder()
                .setItem(NETHERITE_INGOT)
                .setName("Незеритовый слиток")
                .build());

        SHULKER = register(new Item.Builder()
                .setName("Шалкер")
                .setItem(SHULKER_BOX)
                .build());
    }

    private static Item register(Item item) {
        ITEMS.add(item);
        PriceKeeper.INSTANCE.setMaxPrice(item, 100);
        return item;
    }

    private static Item.Builder Armor(net.minecraft.item.Item item) {
        return new Item.Builder()
                .setItem(item)
                .setDisplayStack(enchant(item))
                .addEnchantments(
                        EnchantmentData.of(PROTECTION, 5),
                        EnchantmentData.of(BLAST_PROTECTION, 5),
                        EnchantmentData.of(FIRE_PROTECTION, 5),
                        EnchantmentData.of(PROJECTILE_PROTECTION, 5),
                        EnchantmentData.of(MENDING, 1),
                        EnchantmentData.of(UNBREAKING, 5)
                );
    }

    private static Item.Builder Sphere(String texture, int[] uuidInts) {
        return new Item.Builder()
                .setDisplayStack(withSkull(texture, uuidInts))
                .setItem(PLAYER_HEAD);
    }

    private static ItemStack enchant(net.minecraft.item.Item item) {
        assert client.world != null;

        ItemStack stack = item.getDefaultStack();

        RegistryEntry.Reference<Enchantment> entry =
                client.world.getRegistryManager()
                        .getOrThrow(RegistryKeys.ENCHANTMENT)
                        .getOrThrow(UNBREAKING);

        stack.addEnchantment(entry, 1);

        return stack;
    }

    private static ItemStack importStack(String str) {
        assert client.world != null;

        try {
            NbtCompound nbt = StringNbtReader.readCompound(str);

            RegistryWrapper.WrapperLookup registries = client.world.getRegistryManager();

            return ItemStack.CODEC
                    .parse(registries.getOps(NbtOps.INSTANCE), nbt)
                    .result()
                    .orElse(ItemStack.EMPTY);
        } catch (Exception e) {
            e.printStackTrace(System.err);
            return ItemStack.EMPTY;
        }
    }

    private static ItemStack withSkull(String textureValue, int[] uuidInts) {
        UUID uuid = new UUID(
                ((long) uuidInts[0] << 32) | (uuidInts[1] & 0xFFFFFFFFL),
                ((long) uuidInts[2] << 32) | (uuidInts[3] & 0xFFFFFFFFL)
        );

        PropertyMap properties = new PropertyMap(
                ImmutableMultimap.of(
                        "textures",
                        new Property("textures", textureValue)
                )
        );

        GameProfile profile = new GameProfile(
                uuid,
                "",
                properties
        );

        ItemStack stack = new ItemStack(PLAYER_HEAD);
        stack.set(
                DataComponentTypes.PROFILE,
                ProfileComponent.ofStatic(profile)
        );

        return stack;
    }

    public static List<Item> items() {
        return ITEMS;
    }

    public static Item getItem(ItemStack stack) {
        return items().stream()
                .filter(i -> {
                    if (isShulker(i.item()) && isShulker(stack.getItem())) {
                        return true;
                    }

                    return Item.CHECKER.test(stack, i);
                })
                .findFirst()
                .orElse(null);
    }

    public static Item byName(String name) {
        return items().stream()
                .filter(i -> i.name().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public static boolean containsItem(ItemStack stack) {
        return items().stream().anyMatch(i -> i.item() == stack.getItem());
    }

    public static boolean isShulker(net.minecraft.item.Item item) {
        return item instanceof BlockItem bi && bi.getBlock() instanceof ShulkerBoxBlock;
    }

    public static HashMap<String, Object> itemPrices() {
        PriceKeeper priceKeeper = PriceKeeper.INSTANCE;

        return ITEMS.stream().collect(
                HashMap::new,
                (map, item) -> map.put(item.name(), (long) priceKeeper.getMaxPrice(item)),
                HashMap::putAll
        );
    }
}
