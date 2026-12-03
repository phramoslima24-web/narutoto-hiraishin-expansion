package com.narutotoaddon.hiraishin.events;

import com.narutotoaddon.hiraishin.HiraishinMod;
import com.narutotoaddon.hiraishin.command.HiraishinCommand;
import com.narutotoaddon.hiraishin.data.HiraishinCaps;
import com.narutotoaddon.hiraishin.data.HiraishinData;
import com.narutotoaddon.hiraishin.logic.DoraiBarrier;
import com.narutotoaddon.hiraishin.logic.HiraishinAbilities;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HiraishinMod.MODID)
public final class CommonEvents {

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> e) {
        if (e.getObject() instanceof Player) {
            HiraishinCaps.Provider provider = new HiraishinCaps.Provider();
            e.addCapability(HiraishinCaps.ID, provider);
            e.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone e) {
        e.getOriginal().reviveCaps();
        HiraishinData old = HiraishinData.of(e.getOriginal());
        HiraishinData now = HiraishinData.of(e.getEntity());
        if (old != null && now != null) {
            now.copyFrom(old);
        }
        e.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) {
            HiraishinAbilities.onLogin(sp);
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) {
            HiraishinAbilities.sync(sp);
        }
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) {
            HiraishinAbilities.sync(sp);
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        HiraishinAbilities.forget(e.getEntity().getUUID());
        DoraiBarrier.remove(e.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.side.isServer() && e.player instanceof ServerPlayer sp) {
            HiraishinAbilities.serverPlayerTick(sp);
        }
    }

    @SubscribeEvent
    public static void attack(LivingAttackEvent e) {
        if (!e.getEntity().level().isClientSide && DoraiBarrier.shouldBlock(e.getEntity(), e.getSource())) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        HiraishinCommand.register(e.getDispatcher());
    }

    private CommonEvents() {
    }
}
