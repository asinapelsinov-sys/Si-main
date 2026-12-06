package com.example.simine;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class ModItems {

    public static final ResourceKey<JukeboxSong> COLD_DISC_SONG = ResourceKey.create(
            Registries.JUKEBOX_SONG, ResourceLocation.fromNamespaceAndPath(SiMine.MODID, "cold_disc"));

    public static Item COLD_DISC;
    public static CreativeModeTab COLD_RECORDS_TAB;

    public static Block SI_ANVIL;
    public static Item SI_ANVIL_ITEM;
    public static CreativeModeTab SI_TAB;

    /**
     * Открыта ли вкладка Si-mine (хранится на клиенте, приходит с сервера).
     * Пока false - вкладка пустая, а пустые вкладки Minecraft не показывает.
     */
    public static volatile boolean siTabUnlocked = false;

    public static void register() {
        // --- Пластинка и её вкладка ---
        COLD_DISC = Registry.register(BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(SiMine.MODID, "cold_disc"),
                new Item(new Item.Properties()
                        .stacksTo(1)
                        .rarity(Rarity.RARE)
                        .jukeboxPlayable(COLD_DISC_SONG)));

        COLD_RECORDS_TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
                ResourceLocation.fromNamespaceAndPath(SiMine.MODID, "cold_records"),
                FabricItemGroup.builder()
                        .title(Component.translatable("itemGroup.simine.cold_records"))
                        .icon(() -> new ItemStack(COLD_DISC))
                        .displayItems((params, output) -> output.accept(COLD_DISC))
                        .build());

        // --- Ледяная наковальня ---
        SI_ANVIL = Registry.register(BuiltInRegistries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(SiMine.MODID, "si_anvil"),
                new SiAnvilBlock(BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_LIGHT_BLUE)
                        .requiresCorrectToolForDrops()
                        .strength(5.0F, 1200.0F)
                        .sound(SoundType.ANVIL)
                        .pushReaction(PushReaction.BLOCK)));

        SI_ANVIL_ITEM = Registry.register(BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(SiMine.MODID, "si_anvil"),
                new BlockItem(SI_ANVIL, new Item.Properties()));

        // --- Скрытая вкладка Si-mine ---
        SI_TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
                ResourceLocation.fromNamespaceAndPath(SiMine.MODID, "hidden"),
                FabricItemGroup.builder()
                        .title(Component.translatable("itemGroup.simine.hidden"))
                        .icon(() -> new ItemStack(SI_ANVIL_ITEM))
                        .displayItems((params, output) -> {
                            if (siTabUnlocked) {
                                output.accept(SI_ANVIL_ITEM);
                                // сюда добавляйте следующие предметы вкладки
                            }
                        })
                        .build());
    }
}
