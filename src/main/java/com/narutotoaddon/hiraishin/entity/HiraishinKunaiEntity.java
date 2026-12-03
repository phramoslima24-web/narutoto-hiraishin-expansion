package com.narutotoaddon.hiraishin.entity;

import com.narutotoaddon.hiraishin.HiraishinConfig;
import com.narutotoaddon.hiraishin.logic.HiraishinAbilities;
import com.narutotoaddon.hiraishin.registry.ModEntities;
import com.narutotoaddon.hiraishin.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Kunai de Hiraishin: ao fincar em um bloco vira uma MARCA do dono (teleporte Nivel 1);
 * ao atingir uma criatura marca-a (Nivel 2) e retorna como item. Some sozinha apos o tempo configurado.
 */
public class HiraishinKunaiEntity extends AbstractArrow {
    private int stuckAge;
    private boolean registered;

    public HiraishinKunaiEntity(EntityType<? extends HiraishinKunaiEntity> type, Level level) {
        super(type, level);
        this.setBaseDamage(3.0D);
    }

    public HiraishinKunaiEntity(Level level, LivingEntity shooter) {
        super(ModEntities.HIRAISHIN_KUNAI.get(), shooter, level);
        this.setBaseDamage(3.0D);
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ModItems.HIRAISHIN_KUNAI.get());
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        if (!this.level().isClientSide && !this.registered && this.getOwner() instanceof ServerPlayer sp) {
            this.registered = true;
            HiraishinAbilities.onKunaiStuck(sp, this);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (this.level().isClientSide) {
            return;
        }
        Entity target = hit.getEntity();
        Entity owner = this.getOwner();
        if (target == owner) {
            return;
        }
        DamageSource src = this.damageSources().arrow(this, owner == null ? this : owner);
        if (owner instanceof LivingEntity lo) {
            lo.setLastHurtMob(target);
        }
        target.hurt(src, (float) (this.getBaseDamage() * 2.0D));
        if (owner instanceof ServerPlayer sp && target instanceof LivingEntity le) {
            HiraishinAbilities.onKunaiHitEntity(sp, le);
        }
        this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.2F);
        if (this.pickup == AbstractArrow.Pickup.ALLOWED) {
            this.level().addFreshEntity(new ItemEntity(this.level(), target.getX(), target.getY() + 0.5D, target.getZ(), this.getPickupItem()));
        }
        this.discard();
    }

    @Override
    protected void tickDespawn() {
        this.stuckAge++;
        if (this.stuckAge >= HiraishinConfig.KUNAI_LIFETIME_SECONDS.get() * 20) {
            this.discard();
        }
    }
}
