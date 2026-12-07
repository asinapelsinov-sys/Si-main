package com.example.simine;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class ModMenus {

    public static MenuType<SiAnvilMenu> SI_ANVIL;

    public static void register() {
        SI_ANVIL = Registry.register(BuiltInRegistries.MENU,
                ResourceLocation.fromNamespaceAndPath(SiMine.MODID, "si_anvil"),
                new MenuType<>(SiAnvilMenu::new, FeatureFlags.VANILLA_SET));
    }
}
