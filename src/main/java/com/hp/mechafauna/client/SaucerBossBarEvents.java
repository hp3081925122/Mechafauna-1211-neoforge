package com.hp.mechafauna.client;

import com.hp.mechafauna.Mechafauna;
import com.hp.mechafauna.entity.FlyingSaucerBoss;
import com.hp.mechafauna.entity.FlyingSaucerWeapon;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.hp.hpslib.render.bossbar.HpsBossBar;
import org.hp.hpslib.render.bossbar.HpsBossBarCanvas;

// 飞碟母舰多部件副血条：委托 HPSlib 统一注册与分发（返回 false 保留原版主血条，在其下方附加四个武器血条）。
@Mod.EventBusSubscriber(modid = Mechafauna.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SaucerBossBarEvents {
    private static final int BAR_WIDTH = 182;
    private static final int GAP = 4;
    private static final int SMALL_BAR_HEIGHT = 3;
    private static final int SECTION_HEIGHT = 16;

    private SaucerBossBarEvents() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        HpsBossBar.registerByMatcher(Mechafauna.MOD_ID + ":flying_saucer", SaucerBossBarEvents::matches, SaucerBossBarEvents::render, 0);
    }

    private static boolean matches(LerpingBossEvent boss) {
        return findSaucer(boss.getId()) != null;
    }

    private static FlyingSaucerBoss findSaucer(UUID barId) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return null;
        }
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof FlyingSaucerBoss candidate && candidate.getBossBarId().filter(barId::equals).isPresent()) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean render(HpsBossBar.Context ctx) {
        FlyingSaucerBoss saucer = findSaucer(ctx.bossEvent().getId());
        if (saucer == null) {
            return false;
        }
        HpsBossBarCanvas canvas = ctx.canvas();
        FlyingSaucerWeapon[] weapons = FlyingSaucerWeapon.values();
        int smallWidth = (BAR_WIDTH - GAP * (weapons.length - 1)) / weapons.length;
        int top = ctx.y() + 7;
        for (FlyingSaucerWeapon weapon : weapons) {
            int left = ctx.x() + weapon.ordinal() * (smallWidth + GAP);
            float maxHealth = saucer.getWeaponMaxHealth();
            float ratio = maxHealth <= 0.0F ? 0.0F : Mth.clamp(saucer.getWeaponHealth(weapon.ordinal()) / maxHealth, 0.0F, 1.0F);
            boolean destroyed = saucer.isWeaponDestroyed(weapon.ordinal());
            Component name = Component.translatable("entity.mechafauna.flying_saucer_boss.part." + weapon.name().toLowerCase(Locale.ROOT));
            int nameColor = destroyed ? 0xFF777777 : 0xFFFFFFFF;
            var graphics = canvas.raw();
            graphics.pose().pushPose();
            graphics.pose().translate(left + smallWidth / 2.0F, top, 0.0F);
            graphics.pose().scale(0.5F, 0.5F, 1.0F);
            graphics.drawString(canvas.font(), name, -canvas.font().width(name) / 2, 0, nameColor);
            graphics.pose().popPose();
            int barTop = top + 6;
            canvas.fill(left - 1, barTop - 1, left + smallWidth + 1, barTop + SMALL_BAR_HEIGHT + 1, 0xFF000000);
            canvas.fill(left, barTop, left + smallWidth, barTop + SMALL_BAR_HEIGHT, 0xFF3A1010);
            if (!destroyed) {
                int red = (int) Mth.lerp(ratio, 230.0F, 255.0F);
                int green = (int) Mth.lerp(ratio, 40.0F, 150.0F);
                int fillColor = 0xFF000000 | (red << 16) | (green << 8) | 40;
                canvas.fill(left, barTop, left + Math.round(smallWidth * ratio), barTop + SMALL_BAR_HEIGHT, fillColor);
            }
        }
        ctx.setIncrement(ctx.increment() + SECTION_HEIGHT);
        return false;
    }
}
