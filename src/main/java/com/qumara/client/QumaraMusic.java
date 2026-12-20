package com.qumara.client;

import com.qumara.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;

/** Musica de jefe: suena en bucle mientras Qumara este viva cerca, y silencia la musica normal del juego. */
public final class QumaraMusic {
    private static MusicInstance playing;

    public static void tick(Minecraft mc) {
        var boss = QumaraBossBarHud.current;
        if (boss != null && !boss.isDeadOrDying()) {
            mc.getMusicManager().stopPlaying();
            if (playing == null || playing.isStopped()) {
                playing = new MusicInstance();
                mc.getSoundManager().play(playing);
            }
        } else if (playing != null) {
            mc.getSoundManager().stop(playing);
            playing = null;
        }
    }

    private static class MusicInstance extends AbstractTickableSoundInstance {
        MusicInstance() {
            super(ModSounds.MUSIC, SoundSource.MUSIC, SoundInstance.createUnseededRandom());
            this.looping = true;
            this.delay = 0;
            this.volume = 1.0f;
            this.relative = true;
            this.attenuation = SoundInstance.Attenuation.NONE;
        }
        @Override public void tick() {}
    }

    private QumaraMusic() {}
}
