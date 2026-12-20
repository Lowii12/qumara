package com.qumara.registry;

import com.qumara.QumaraMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/** Los eventos estan definidos en assets/qumara/sounds.json; los .ogg los pones tu en assets/qumara/sounds/. */
public final class ModSounds {
    public static final SoundEvent AMBIENT = register("entity.qumara.ambient");
    public static final SoundEvent HURT    = register("entity.qumara.hurt");
    public static final SoundEvent DEATH   = register("entity.qumara.death");
    public static final SoundEvent SPAWN   = register("entity.qumara.spawn");
    public static final SoundEvent STEP    = register("entity.qumara.step");
    public static final SoundEvent SWIPE   = register("entity.qumara.swipe");
    public static final SoundEvent BITE    = register("entity.qumara.bite");
    public static final SoundEvent TONGUE  = register("entity.qumara.tongue");
    public static final SoundEvent ROOTS   = register("entity.qumara.roots");
    public static final SoundEvent MUSIC   = register("music.qumara.boss");

    private static SoundEvent register(String name) {
        ResourceLocation id = QumaraMod.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public static void init() {}
    private ModSounds() {}
}
