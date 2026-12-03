package com.narutotoaddon.hiraishin.logic;

import com.narutotoaddon.hiraishin.HiraishinConfig;
import com.narutotoaddon.hiraishin.data.HiraishinData;
import com.narutotoaddon.hiraishin.data.HiraishinData.Mark;
import com.narutotoaddon.hiraishin.data.HiraishinData.MarkType;
import com.narutotoaddon.hiraishin.entity.HiraishinKunaiEntity;
import com.narutotoaddon.hiraishin.net.ActionPacket;
import com.narutotoaddon.hiraishin.net.ModNetwork;
import com.narutotoaddon.hiraishin.net.SyncPacket;
import com.narutotoaddon.hiraishin.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Toda a logica do Hiraishin roda AQUI, no servidor. O cliente so envia pedidos (ActionPacket) e recebe estado (SyncPacket). */
public final class HiraishinAbilities {
    private static final Map<UUID, Integer> LAST_ACTION = new HashMap<>();
    private static final ResourceLocation LEGACY_ADVANCEMENT = new ResourceLocation("narutoto", "learn_hiraishin");

    // ------------------------------------------------------------------ entrada de acoes

    public static void handleAction(ServerPlayer p, int action) {
        if (!p.isAlive() || p.isSpectator()) {
            return;
        }
        if (action < 10) {
            Integer last = LAST_ACTION.get(p.getUUID());
            if (last != null && p.tickCount >= last && p.tickCount - last < 2) {
                return; // anti-spam de pacotes
            }
            LAST_ACTION.put(p.getUUID(), p.tickCount);
        }
        switch (action) {
            case ActionPacket.MARK -> mark(p);
            case ActionPacket.TELEPORT -> teleport(p);
            case ActionPacket.NEXT -> cycle(p, 1);
            case ActionPacket.PREV -> cycle(p, -1);
            case ActionPacket.DORAI -> castDorai(p);
            case ActionPacket.REMOVE -> removeSelected(p);
            case ActionPacket.MANUAL_UNLOCK, ActionPacket.MANUAL_KIT, ActionPacket.MANUAL_ALL -> manual(p, action);
            default -> {
            }
        }
    }

    public static void forget(UUID id) {
        LAST_ACTION.remove(id);
    }

    // ------------------------------------------------------------------ helpers

    private static void msg(ServerPlayer p, String key, Object... args) {
        p.displayClientMessage(Component.translatable("msg.narutoto_hiraishin." + key, args), true);
    }

    private static void chat(ServerPlayer p, String key, Object... args) {
        p.displayClientMessage(Component.translatable("msg.narutoto_hiraishin." + key, args), false);
    }

    private static String dimId(Level level) {
        return level.dimension().location().toString();
    }

    private static boolean genjutsu(ServerPlayer p) {
        MobEffect e = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("narutoto", "genjutsu"));
        if (e != null && p.hasEffect(e)) {
            msg(p, "genjutsu");
            return true;
        }
        return false;
    }

    private static boolean requireLearned(ServerPlayer p, HiraishinData d, int level) {
        if (d.level < level) {
            msg(p, level >= 2 ? "need_level2" : "not_learned");
            return false;
        }
        return true;
    }

    /** Cobra chakra (jogadores em Criativo nao pagam). */
    private static boolean pay(ServerPlayer p, double cost) {
        if (p.isCreative() || cost <= 0.0D) {
            return true;
        }
        if (!NarutotoBridge.hasChakra(p, cost)) {
            msg(p, "no_chakra", (int) cost);
            return false;
        }
        return NarutotoBridge.spendChakra(p, cost);
    }

    // ------------------------------------------------------------------ resolucao de marcas

    private enum Status { OK, LOST, UNLOADED }

    private record Resolved(Status status, @Nullable ServerLevel level, @Nullable Vec3 pos, @Nullable Entity entity) {
    }

    private static Resolved resolve(MinecraftServer server, Mark m) {
        ResourceLocation rl = ResourceLocation.tryParse(m.dim);
        ServerLevel home = rl == null ? null : server.getLevel(ResourceKey.create(Registries.DIMENSION, rl));
        if (m.type == MarkType.BLOCK) {
            if (home == null) {
                return new Resolved(Status.LOST, null, null, null);
            }
            return new Resolved(Status.OK, home, new Vec3(m.x, m.y, m.z), null);
        }
        if (m.entity != null) {
            for (ServerLevel lvl : server.getAllLevels()) {
                Entity e = lvl.getEntity(m.entity);
                if (e != null && e.isAlive()) {
                    m.x = e.getX();
                    m.y = e.getY();
                    m.z = e.getZ();
                    return new Resolved(Status.OK, lvl, e.position(), e);
                }
            }
        }
        if (home != null && !home.hasChunkAt(BlockPos.containing(m.x, m.y, m.z))) {
            return new Resolved(Status.UNLOADED, null, null, null);
        }
        return new Resolved(Status.LOST, null, null, null);
    }

    private static boolean addMark(HiraishinData d, Mark m) {
        for (int i = 0; i < d.marks.size(); i++) {
            if (d.marks.get(i).sameTarget(m)) {
                d.selected = i;
                return false;
            }
        }
        int max = HiraishinConfig.MAX_MARKS.get();
        while (d.marks.size() >= max && !d.marks.isEmpty()) {
            d.marks.remove(0);
        }
        d.marks.add(m);
        d.selected = d.marks.size() - 1;
        return true;
    }

    // ------------------------------------------------------------------ marcar

    public static void mark(ServerPlayer p) {
        HiraishinData d = HiraishinData.of(p);
        if (d == null || !requireLearned(p, d, 1) || genjutsu(p)) {
            return;
        }
        ServerLevel level = (ServerLevel) p.level();
        double range = HiraishinConfig.MARK_RANGE.get();
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getViewVector(1.0F);
        Vec3 end = eye.add(look.scale(range));
        BlockHitResult bhr = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        double maxSq = bhr.getType() == HitResult.Type.MISS ? range * range : eye.distanceToSqr(bhr.getLocation());
        AABB box = p.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0D);
        EntityHitResult ehr = ProjectileUtil.getEntityHitResult(p, eye, end, box,
                e -> !e.isSpectator() && e.isPickable() && e != p, maxSq);

        Mark mark;
        if (ehr != null && ehr.getEntity() instanceof LivingEntity target) {
            if (d.level < 2) {
                msg(p, "need_level2_entity");
                return;
            }
            if (target instanceof Player && !HiraishinConfig.MARK_PLAYERS.get()) {
                msg(p, "cannot_mark_player");
                return;
            }
            mark = entityMark(level, target);
        } else if (bhr.getType() == HitResult.Type.BLOCK) {
            BlockPos stand = bhr.getBlockPos().relative(bhr.getDirection());
            mark = new Mark(MarkType.BLOCK, dimId(level), stand.getX() + 0.5D, stand.getY(), stand.getZ() + 0.5D, null,
                    stand.getX() + ", " + stand.getY() + ", " + stand.getZ());
        } else {
            msg(p, "nothing_to_mark");
            return;
        }

        if (!pay(p, HiraishinConfig.MARK_COST.get())) {
            return;
        }
        boolean added = addMark(d, mark);
        Vec3 at = new Vec3(mark.x, mark.y, mark.z);
        Fx.markSound(level, at);
        Fx.markGlyph(level, at);
        msg(p, added ? "marked" : "already_marked", mark.label.startsWith("label.") ? Component.translatable(mark.label) : Component.literal(mark.label));
        sync(p);
    }

    private static Mark entityMark(ServerLevel level, LivingEntity target) {
        return new Mark(MarkType.ENTITY, dimId(level), target.getX(), target.getY(), target.getZ(), target.getUUID(), target.getName().getString());
    }

    /** Chamado pela kunai quando fica fincada em um bloco. */
    public static void onKunaiStuck(ServerPlayer owner, HiraishinKunaiEntity kunai) {
        HiraishinData d = HiraishinData.of(owner);
        if (d == null || d.level < 1) {
            return;
        }
        Mark m = new Mark(MarkType.KUNAI, dimId(kunai.level()), kunai.getX(), kunai.getY(), kunai.getZ(), kunai.getUUID(), "label.narutoto_hiraishin.kunai");
        if (addMark(d, m)) {
            msg(owner, "kunai_marked");
            if (kunai.level() instanceof ServerLevel sl) {
                Fx.markSound(sl, kunai.position());
                Fx.markGlyph(sl, kunai.position());
            }
        }
        sync(owner);
    }

    /** Chamado pela kunai ao atingir uma criatura: marca o alvo (Nivel 2). */
    public static void onKunaiHitEntity(ServerPlayer owner, LivingEntity target) {
        HiraishinData d = HiraishinData.of(owner);
        if (d == null || d.level < 2 || target == owner) {
            return;
        }
        if (target instanceof Player && !HiraishinConfig.MARK_PLAYERS.get()) {
            return;
        }
        if (target.level() instanceof ServerLevel sl) {
            if (addMark(d, entityMark(sl, target))) {
                msg(owner, "marked", target.getName());
                Fx.markSound(sl, target.position());
                Fx.markGlyph(sl, target.position());
            }
        }
        sync(owner);
    }

    // ------------------------------------------------------------------ selecionar / remover

    private static void cycle(ServerPlayer p, int dir) {
        HiraishinData d = HiraishinData.of(p);
        if (d == null || !requireLearned(p, d, 1)) {
            return;
        }
        if (d.marks.isEmpty()) {
            msg(p, "no_marks");
            return;
        }
        d.selected = Math.floorMod(d.selected + dir, d.marks.size());
        Mark m = d.marks.get(d.selected);
        msg(p, "selected", d.selected + 1, d.marks.size(), m.label.startsWith("label.") ? Component.translatable(m.label) : Component.literal(m.label));
        sync(p);
    }

    private static void removeSelected(ServerPlayer p) {
        HiraishinData d = HiraishinData.of(p);
        if (d == null || d.marks.isEmpty()) {
            return;
        }
        d.clampSelected();
        d.marks.remove(d.selected);
        d.clampSelected();
        msg(p, "mark_removed");
        sync(p);
    }

    // ------------------------------------------------------------------ teleporte

    public static void teleport(ServerPlayer p) {
        HiraishinData d = HiraishinData.of(p);
        if (d == null || !requireLearned(p, d, 1) || genjutsu(p)) {
            return;
        }
        if (d.marks.isEmpty()) {
            msg(p, "no_marks");
            return;
        }
        d.clampSelected();
        Mark m = d.marks.get(d.selected);
        boolean l2 = d.level >= 2;
        if (m.type == MarkType.ENTITY && !l2) {
            msg(p, "need_level2_entity");
            return;
        }
        ServerLevel from = (ServerLevel) p.level();
        long now = from.getGameTime();
        boolean free = p.isCreative();
        if (!free && now < d.cooldownUntil) {
            msg(p, "cooldown", String.format("%.1f", (d.cooldownUntil - now) / 20.0D));
            return;
        }

        Resolved r = resolve(p.server, m);
        if (r.status() == Status.LOST) {
            d.marks.remove(d.selected);
            d.clampSelected();
            msg(p, "mark_lost");
            sync(p);
            return;
        }
        if (r.status() == Status.UNLOADED) {
            msg(p, "mark_unloaded");
            return;
        }
        ServerLevel destLevel = r.level();
        Vec3 targetPos = r.pos();
        boolean sameDim = destLevel == from;
        if (!sameDim && !HiraishinConfig.CROSS_DIMENSION.get()) {
            msg(p, "other_dimension");
            return;
        }
        double range = l2 ? HiraishinConfig.L2_RANGE.get() : HiraishinConfig.L1_RANGE.get();
        if (sameDim && p.position().distanceTo(targetPos) > range) {
            msg(p, "too_far", (int) range);
            return;
        }
        double cost = l2 ? HiraishinConfig.L2_COST.get() : HiraishinConfig.L1_COST.get();
        if (!free && !NarutotoBridge.hasChakra(p, cost)) {
            msg(p, "no_chakra", (int) cost);
            return;
        }

        // destino seguro (Nivel 2 contra inimigo marcado: chega atras dele)
        Vec3 dest;
        LivingEntity strikeTarget = null;
        float yaw = p.getYRot();
        float pitch = p.getXRot();
        if (l2 && m.type == MarkType.ENTITY && r.entity() instanceof LivingEntity le) {
            Vec3 face = le.getLookAngle();
            Vec3 flat = new Vec3(face.x, 0.0D, face.z);
            flat = flat.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 0.0D, 1.0D) : flat.normalize();
            Vec3 behind = le.position().subtract(flat.scale(1.6D));
            dest = SafeTeleport.findSafe(destLevel, behind, p);
            if (dest == null) {
                dest = SafeTeleport.findSafe(destLevel, le.position(), p);
            }
            strikeTarget = le;
        } else {
            dest = SafeTeleport.findSafe(destLevel, targetPos, p);
        }
        if (dest == null) {
            msg(p, "no_safe_space");
            return;
        }
        if (strikeTarget != null) {
            double dx = strikeTarget.getX() - dest.x;
            double dz = strikeTarget.getZ() - dest.z;
            yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            pitch = 0.0F;
        }

        if (!free) {
            if (!NarutotoBridge.spendChakra(p, cost)) {
                msg(p, "no_chakra", (int) cost);
                return;
            }
            d.cooldownUntil = now + (l2 ? HiraishinConfig.L2_COOLDOWN.get() : HiraishinConfig.L1_COOLDOWN.get());
        }

        Vec3 origin = p.position();
        Fx.flash(from, origin);
        Fx.teleportSound(from, origin);
        p.teleportTo(destLevel, dest.x, dest.y, dest.z, yaw, pitch);
        p.fallDistance = 0.0F;
        Fx.flash(destLevel, dest);
        Fx.teleportSound(destLevel, dest);
        if (sameDim) {
            Fx.trail(destLevel, origin, dest);
        }

        if (strikeTarget != null && strikeTarget.isAlive() && !p.isAlliedTo(strikeTarget)
                && (!(strikeTarget instanceof Player) || p.server.isPvpAllowed())) {
            strikeTarget.hurt(p.damageSources().playerAttack(p), HiraishinConfig.STRIKE_DAMAGE.get().floatValue());
            destLevel.playSound(null, strikeTarget.getX(), strikeTarget.getY(), strikeTarget.getZ(),
                    SoundEvents.PLAYER_ATTACK_SWEEP, net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.5F);
        }

        progress(p, d);
        sync(p);
    }

    private static void progress(ServerPlayer p, HiraishinData d) {
        d.teleports++;
        if (d.level == 1 && d.teleports >= HiraishinConfig.L2_TELEPORTS.get()) {
            d.level = 2;
            chat(p, "learned_2");
            Fx.flash((ServerLevel) p.level(), p.position());
        }
        if (d.level >= 2 && !d.dorai && d.teleports >= HiraishinConfig.DORAI_TELEPORTS.get()) {
            d.dorai = true;
            chat(p, "learned_dorai");
            Fx.flash((ServerLevel) p.level(), p.position());
        }
    }

    // ------------------------------------------------------------------ Dorai

    public static void castDorai(ServerPlayer p) {
        HiraishinData d = HiraishinData.of(p);
        if (d == null) {
            return;
        }
        if (!d.dorai) {
            msg(p, "dorai_locked");
            return;
        }
        if (genjutsu(p)) {
            return;
        }
        ServerLevel level = (ServerLevel) p.level();
        long now = level.getGameTime();
        if (!p.isCreative() && now < d.doraiCooldownUntil) {
            msg(p, "cooldown", String.format("%.1f", (d.doraiCooldownUntil - now) / 20.0D));
            return;
        }
        if (!pay(p, HiraishinConfig.DORAI_COST.get())) {
            return;
        }
        if (!p.isCreative()) {
            d.doraiCooldownUntil = now + HiraishinConfig.DORAI_COOLDOWN.get();
        }
        DoraiBarrier.create(p, HiraishinConfig.DORAI_RADIUS.get(), HiraishinConfig.DORAI_DURATION.get());
        sync(p);
    }

    // ------------------------------------------------------------------ aprendizado / admin

    /** Pergaminho: qualquer ninja aprende o Nivel 1, sem restricao de cla. Retorna true se o pergaminho deve ser consumido. */
    public static boolean learnFromScroll(ServerPlayer p) {
        HiraishinData d = HiraishinData.of(p);
        if (d == null) {
            return false;
        }
        if (d.level >= 1) {
            msg(p, "already_learned");
            return false;
        }
        if (HiraishinConfig.NINJA_REQUIRED.get() && !p.isCreative() && !NarutotoBridge.isNinja(p)) {
            msg(p, "need_ninja");
            return false;
        }
        d.level = 1;
        d.importedLegacy = true;
        chat(p, "learned_1");
        ServerLevel level = (ServerLevel) p.level();
        Fx.flash(level, p.position());
        Fx.sound(level, p.position(), "learn_jutsu", SoundEvents.PLAYER_LEVELUP, 1.0F, 1.0F);
        sync(p);
        return true;
    }

    public static void unlockAll(ServerPlayer p) {
        HiraishinData d = HiraishinData.of(p);
        if (d == null) {
            return;
        }
        d.level = 2;
        d.dorai = true;
        d.importedLegacy = true;
        d.teleports = Math.max(d.teleports, HiraishinConfig.DORAI_TELEPORTS.get());
        sync(p);
    }

    public static void unlockPart(ServerPlayer p, String part) {
        HiraishinData d = HiraishinData.of(p);
        if (d == null) {
            return;
        }
        d.importedLegacy = true;
        switch (part) {
            case "level1" -> d.level = Math.max(d.level, 1);
            case "level2" -> d.level = 2;
            case "dorai" -> {
                d.level = 2;
                d.dorai = true;
            }
            default -> {
            }
        }
        sync(p);
    }

    public static void reset(ServerPlayer p) {
        HiraishinData d = HiraishinData.of(p);
        if (d == null) {
            return;
        }
        d.reset();
        DoraiBarrier.remove(p.getUUID());
        sync(p);
    }

    @Nullable
    private static Item lookupItem(String ns, String path) {
        ResourceLocation id = new ResourceLocation(ns, path);
        return ForgeRegistries.ITEMS.containsKey(id) ? ForgeRegistries.ITEMS.getValue(id) : null;
    }

    /** Completa ate a quantidade alvo (nunca ultrapassa; nada e dropado no chao -> sem duplicacao por spam). */
    private static boolean topUp(ServerPlayer p, Item item, int target) {
        int need = target - p.getInventory().countItem(item);
        while (need > 0) {
            int n = Math.min(need, item.getMaxStackSize());
            ItemStack s = new ItemStack(item, n);
            p.getInventory().add(s);
            if (!s.isEmpty()) {
                return false;
            }
            need -= n;
        }
        return true;
    }

    /** Kit de testes: todas as kunais (nossa + originais do Narutoto), pergaminho e chakra cheio. */
    public static boolean giveKit(ServerPlayer p) {
        boolean ok = topUp(p, ModItems.HIRAISHIN_KUNAI.get(), 16);
        Item kunai = lookupItem("narutoto", "kunai_weapon");
        if (kunai != null) {
            ok &= topUp(p, kunai, 16);
        }
        Item hKunai = lookupItem("narutoto", "hiraishin_kunai_weapon");
        if (hKunai != null) {
            ok &= topUp(p, hKunai, 8);
        }
        ok &= topUp(p, ModItems.HIRAISHIN_SCROLL.get(), 1);
        NarutotoBridge.refillChakra(p);
        p.containerMenu.broadcastChanges();
        return ok;
    }

    private static boolean manualAllowed(ServerPlayer p) {
        Item manual = ModItems.TEST_MANUAL.get();
        boolean holds = p.getMainHandItem().is(manual) || p.getOffhandItem().is(manual);
        if (!holds) {
            return false;
        }
        return !HiraishinConfig.MANUAL_NEEDS_PERMISSION.get() || p.isCreative() || p.hasPermissions(2);
    }

    private static void manual(ServerPlayer p, int action) {
        if (!manualAllowed(p)) {
            msg(p, "manual_denied");
            return;
        }
        if (action == ActionPacket.MANUAL_UNLOCK || action == ActionPacket.MANUAL_ALL) {
            unlockAll(p);
            chat(p, "unlocked_all");
        }
        if (action == ActionPacket.MANUAL_KIT || action == ActionPacket.MANUAL_ALL) {
            chat(p, giveKit(p) ? "kit_given" : "kit_partial");
        }
        sync(p);
    }

    // ------------------------------------------------------------------ ciclo de vida / sincronizacao

    public static void onLogin(ServerPlayer p) {
        HiraishinData d = HiraishinData.of(p);
        if (d != null && d.level == 0 && !d.importedLegacy && legacyDone(p)) {
            d.level = 1;
            d.importedLegacy = true;
        }
        sync(p);
    }

    private static boolean legacyDone(ServerPlayer p) {
        try {
            var adv = p.server.getAdvancements().getAdvancement(LEGACY_ADVANCEMENT);
            return adv != null && p.getAdvancements().getOrStartProgress(adv).isDone();
        } catch (RuntimeException e) {
            return false;
        }
    }

    public static void serverPlayerTick(ServerPlayer p) {
        HiraishinData d = HiraishinData.of(p);
        if (d == null) {
            return;
        }
        int t = p.tickCount;
        if (t % 100 == 0 && d.level == 0 && !d.importedLegacy && legacyDone(p)) {
            d.level = 1;
            d.importedLegacy = true;
            chat(p, "legacy_imported");
            sync(p);
            return;
        }
        if (d.level > 0 && t % 20 == 0) {
            purgeLost(p, d);
            sync(p);
            if (t % 40 == 0) {
                aura(p, d);
            }
        }
    }

    private static void purgeLost(ServerPlayer p, HiraishinData d) {
        for (int i = d.marks.size() - 1; i >= 0; i--) {
            if (resolve(p.server, d.marks.get(i)).status() == Status.LOST) {
                d.marks.remove(i);
                msg(p, "mark_lost");
            }
        }
        d.clampSelected();
    }

    /** Brilho amarelo nas marcas, visivel so para o dono. */
    private static void aura(ServerPlayer p, HiraishinData d) {
        for (int i = 0; i < d.marks.size(); i++) {
            Mark m = d.marks.get(i);
            Resolved r = resolve(p.server, m);
            if (r.status() == Status.OK && r.level() == p.level()) {
                Vec3 pos = r.pos();
                double y = pos.y + (m.type == MarkType.BLOCK ? 0.2D : 1.0D);
                r.level().sendParticles(p, i == d.selected ? Fx.YELLOW : Fx.YELLOW_SMALL, true, pos.x, y, pos.z, 4, 0.25D, 0.4D, 0.25D, 0.0D);
            }
        }
    }

    public static void sync(ServerPlayer p) {
        HiraishinData d = HiraishinData.of(p);
        if (d == null) {
            return;
        }
        long now = p.level().getGameTime();
        CompoundTag t = d.save();
        t.putInt("cdLeft", (int) Math.max(0L, d.cooldownUntil - now));
        t.putInt("doraiCdLeft", (int) Math.max(0L, d.doraiCooldownUntil - now));
        t.putBoolean("barrier", DoraiBarrier.isActive(p.getUUID()));
        t.putInt("l2Req", HiraishinConfig.L2_TELEPORTS.get());
        t.putInt("doraiReq", HiraishinConfig.DORAI_TELEPORTS.get());
        ListTag list = t.getList("marks", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size() && i < d.marks.size(); i++) {
            CompoundTag mt = list.getCompound(i);
            Resolved r = resolve(p.server, d.marks.get(i));
            mt.putBoolean("valid", r.status() == Status.OK);
            mt.putBoolean("unloaded", r.status() == Status.UNLOADED);
            mt.putDouble("dist", r.status() == Status.OK && r.level() == p.level() ? p.position().distanceTo(r.pos()) : -1.0D);
        }
        ModNetwork.sendTo(p, new SyncPacket(t));
    }

    private HiraishinAbilities() {
    }
}
