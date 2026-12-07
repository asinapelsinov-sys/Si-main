package com.example.simine;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;

public class ModComponents {

    /** Метка на предмете: на него наложена руна верности. */
    public static DataComponentType<Boolean> LOYALTY_RUNE;

    public static void register() {
        LOYALTY_RUNE = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
                ResourceLocation.fromNamespaceAndPath(SiMine.MODID, "loyalty_rune"),
                DataComponentType.<Boolean>builder()
                        .persistent(Codec.BOOL)
                        .networkSynchronized(ByteBufCodecs.BOOL)
                        .build());
    }
}
