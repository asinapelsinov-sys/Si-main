package com.example.simine;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.Rarity;

public class ModItems {

    public static final ResourceKey<JukeboxSong> COLD_DISC_SONG = ResourceKey.create(
            Registries.JUKEBOX_SONG, ResourceLocation.fromNamespaceAndPath(SiMine.MODID, "cold_disc"));

    public static Item COLD_DISC;
    public static CreativeModeTab COLD_RECORDS_TAB;

    public static void register() {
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
    }
}
