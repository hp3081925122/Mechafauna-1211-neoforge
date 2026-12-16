package com.hp.mechafauna.client;

import com.hp.mechafauna.Mechafauna;
import com.hp.mechafauna.entity.FlyingSaucerBoss;
import com.hp.mechafauna.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.hp.hpslib.sound.HpsBossMusic;

// 飞碟母舰 Boss 战斗音乐：委托 HPSlib 零 Mixin 全局音乐仲裁器，支持平滑淡入淡出与多首领仲裁。
@EventBusSubscriber(modid = Mechafauna.MOD_ID, value = Dist.CLIENT)
public final class SaucerBossMusicEvents {
    private static final double MUSIC_RANGE = 96.0;

    private SaucerBossMusicEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.isPaused()) {
            return;
        }
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof FlyingSaucerBoss saucer && saucer.isAlive()) {
                HpsBossMusic.request(saucer, ModSounds.FLYING_SAUCER_BOSS_MUSIC.get(), 10, MUSIC_RANGE);
            }
        }
    }
}
