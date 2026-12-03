package com.narutotoaddon.hiraishin.logic;

import com.narutotoaddon.hiraishin.HiraishinMod;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Hiraishin: Dorai - barreira espaco-temporal esferica e estacionaria.
 * Dentro dela: criaturas hostis sao expulsas, projeteis sao refletidos/dissipados e dano vindo de fora e bloqueado.
 * O dono, aliados de equipe e seus pets passam livremente.
 */
@Mod.EventBusSubscriber(modid = HiraishinMod.MODID)
public final class DoraiBarrier {
    private record Barrier(UUID owner, ResourceKey<Level> dim, Vec3 center, double radius, int endTick) {
    }

    private static final Map<UUID, Barrier> ACTIVE = new HashMap<>();

    public static boolean isActive(UUID owner) {
        return ACTIVE.containsKey(owner);
    }

    public static void remove(UUID owner) {
        ACTIVE.remove(owner);
    }

    public static void create(ServerPlayer p, double radius, int durationTicks) {
        ServerLevel level = (ServerLevel) p.level();
        Vec3 c = p.position().add(0.0D, 0.9D, 0.0D);
        ACTIVE.put(p.getUUID(), new Barrier(p.getUUID(), level.dimension(), c, radius, p.server.getTickCount() + durationTicks));
        Fx.sound(level, c, "chargingchakra", SoundEvents.BEACON_ACTIVATE, 1.6F, 1.2F);
        Fx.flash(level, p.position());
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || ACTIVE.isEmpty()) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        int now = server.getTickCount();
        Iterator<Barrier> it = ACTIVE.values().iterator();
        while (it.hasNext()) {
            Barrier b = it.next();
            ServerLevel lvl = server.getLevel(b.dim());
            if (lvl == null) {
                it.remove();
                continue;
            }
            if (now >= b.endTick()) {
                Fx.sound(lvl, b.center(), "hiraishin", SoundEvents.BEACON_DEACTIVATE, 1.2F, 1.0F);
                lvl.sendParticles(Fx.YELLOW, b.center().x, b.center().y, b.center().z, 60, b.radius() * 0.5D, b.radius() * 0.5D, b.radius() * 0.5D, 0.02D);
                it.remove();
                continue;
            }
            tickBarrier(server, lvl, b, now);
        }
    }

    private static void tickBarrier(MinecraftServer server, ServerLevel lvl, Barrier b, int now) {
        ServerPlayer owner = server.getPlayerList().getPlayer(b.owner());
        double r = b.radius();
        Vec3 c = b.center();

        if (now % 2 == 0) {
            for (int i = 0; i < 14; i++) {
                double theta = lvl.random.nextDouble() * Math.PI * 2.0D;
                double cosPhi = lvl.random.nextDouble() * 2.0D - 1.0D;
                double sinPhi = Math.sqrt(1.0D - cosPhi * cosPhi);
                lvl.sendParticles(Fx.YELLOW_SMALL, c.x + r * sinPhi * Math.cos(theta), c.y + r * cosPhi, c.z + r * sinPhi * Math.sin(theta), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }

        AABB box = new AABB(c, c).inflate(r + 1.5D);
        for (Entity e : lvl.getEntities((Entity) null, box, ent -> ent.isAlive() && !ent.isSpectator())) {
            if (owner != null && (e == owner || e.isAlliedTo(owner))) {
                continue;
            }
            if (owner != null && e instanceof TamableAnimal t && t.isOwnedBy(owner)) {
                continue;
            }
            Vec3 rel = e.position().add(0.0D, e.getBbHeight() * 0.5D, 0.0D).subtract(c);
            double dist = rel.length();
            if (dist >= r) {
                continue;
            }
            if (e instanceof Projectile pr) {
                if (owner != null && pr.getOwner() == owner) {
                    continue;
                }
                if (pr instanceof AbstractHurtingProjectile) {
                    lvl.sendParticles(Fx.YELLOW, pr.getX(), pr.getY(), pr.getZ(), 10, 0.2D, 0.2D, 0.2D, 0.05D);
                    pr.discard();
                } else {
                    Vec3 out = dist < 1.0E-3D ? new Vec3(0.0D, 1.0D, 0.0D) : rel.scale(1.0D / dist);
                    pr.setDeltaMovement(out.scale(Math.max(0.8D, pr.getDeltaMovement().length())));
                    pr.hurtMarked = true;
                    if (owner != null) {
                        pr.setOwner(owner);
                    }
                    lvl.sendParticles(Fx.YELLOW, pr.getX(), pr.getY(), pr.getZ(), 6, 0.1D, 0.1D, 0.1D, 0.03D);
                }
            } else if (e instanceof LivingEntity) {
                Vec3 flat = new Vec3(rel.x, 0.0D, rel.z);
                double fl = flat.length();
                Vec3 dir = fl < 1.0E-3D ? new Vec3(1.0D, 0.0D, 0.0D) : flat.scale(1.0D / fl);
                e.setDeltaMovement(dir.x * 0.6D, Math.max(e.getDeltaMovement().y, 0.2D), dir.z * 0.6D);
                e.hurtMarked = true;
            }
        }
    }

    /** true se o dano deve ser anulado: vitima protegida dentro de uma barreira e origem do ataque fora dela. */
    public static boolean shouldBlock(LivingEntity victim, DamageSource src) {
        if (ACTIVE.isEmpty() || !(victim.level() instanceof ServerLevel sl)) {
            return false;
        }
        for (Barrier b : ACTIVE.values()) {
            if (!sl.dimension().equals(b.dim())) {
                continue;
            }
            double r = b.radius();
            Vec3 vc = victim.position().add(0.0D, victim.getBbHeight() * 0.5D, 0.0D);
            if (vc.distanceTo(b.center()) > r + 0.5D) {
                continue;
            }
            Player owner = sl.getPlayerByUUID(b.owner());
            boolean protectedVictim = victim.getUUID().equals(b.owner())
                    || (owner != null && (victim.isAlliedTo(owner) || (victim instanceof TamableAnimal t && t.isOwnedBy(owner))));
            if (!protectedVictim) {
                continue;
            }
            Entity ref = src.getDirectEntity() != null ? src.getDirectEntity() : src.getEntity();
            if (ref != null) {
                if (ref.position().distanceTo(b.center()) > r) {
                    return true;
                }
            } else if (src.is(DamageTypeTags.IS_EXPLOSION) || src.is(DamageTypeTags.IS_PROJECTILE)) {
                return true;
            }
        }
        return false;
    }

    private DoraiBarrier() {
    }
}
