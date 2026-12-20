package com.qumara;

import com.qumara.entity.QumaraEntity;
import com.qumara.registry.ModSounds;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public class QumaraMod implements ModInitializer {
    public static final String MOD_ID = "qumara";

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static final EntityType<QumaraEntity> QUMARA = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, id("qumara"),
            EntityType.Builder.of(QumaraEntity::new, MobCategory.MONSTER)
                    .sized(3.5f, 6.0f)
                    .clientTrackingRange(16)
                    .build("qumara"));

    public static final Item QUMARA_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM, id("qumara_spawn_egg"),
            new SpawnEggItem(QUMARA, 0x3E7A1F, 0xD6336C, new Item.Properties()));

    @Override
    public void onInitialize() {
        ModSounds.init();
        FabricDefaultAttributeRegistry.register(QUMARA, QumaraEntity.createAttributes());
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS)
                .register(entries -> entries.accept(QUMARA_SPAWN_EGG));
    }
}
