package ru.prityka.sound;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import ru.prityka.PritykaMod;

/** Звуковые события Деда. OGG-файлы можно заменить своими без изменения Java-кода. */
public final class PritykaSounds {
    private PritykaSounds() {}

    public static final SoundEvent AMBIENT = register("ded_prityka_ambient");
    public static final SoundEvent ATTACK = register("ded_prityka_attack");
    public static final SoundEvent AFTER_EXPLOSION = register("ded_prityka_after_explosion");
    public static final SoundEvent WHISPER = register("ded_prityka_whisper");
    public static final SoundEvent GROAN = register("ded_prityka_groan");
    public static final SoundEvent LAUGH = register("ded_prityka_laugh");
    public static final SoundEvent GIANT_STEP = register("ded_prityka_giant_step");

    private static SoundEvent register(String name) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, PritykaMod.id(name),
                SoundEvent.createVariableRangeEvent(PritykaMod.id(name)));
    }

    public static void initialize() {}
}
