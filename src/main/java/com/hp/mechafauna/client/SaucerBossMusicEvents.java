package com.hp.mechafauna.client;

import com.hp.mechafauna.Mechafauna;
import com.hp.mechafauna.entity.FlyingSaucerBoss;
import com.hp.mechafauna.registry.ModSounds;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.hpslib.sound.HpsBossMusic;
import org.slf4j.Logger;

// 飞碟母舰 Boss 战斗音乐：委托 HPSlib 零 Mixin 全局音乐仲裁器，支持平滑淡入淡出与多首领仲裁。
@Mod.EventBusSubscriber(modid = Mechafauna.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SaucerBossMusicEvents {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final double MUSIC_RANGE = 96.0;
    private static int lastRequestedSaucerId = -1;

    private SaucerBossMusicEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.isPaused()) {
            return;
        }
        boolean foundAlive = false;
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof FlyingSaucerBoss saucer && saucer.isAlive()) {
                foundAlive = true;
                if (lastRequestedSaucerId != saucer.getId()) {
                    lastRequestedSaucerId = saucer.getId();
                    LOGGER.debug("Requesting HpsBossMusic for FlyingSaucerBoss id={} range={}", saucer.getId(), MUSIC_RANGE);
                }
                HpsBossMusic.request(saucer, ModSounds.FLYING_SAUCER_BOSS_MUSIC.get(), 10, MUSIC_RANGE);
            }
        }
        if (!foundAlive) {
            lastRequestedSaucerId = -1;
        }
    }
}
