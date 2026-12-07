package com.nyctos.nyctcom.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class PlasmaBoltEntity extends ThrowableProjectile {

    private float damage = 6.0F;
    private int maxLifeTicks = 80;

    public PlasmaBoltEntity(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public PlasmaBoltEntity(EntityType<? extends ThrowableProjectile> entityType, LivingEntity shooter, Level level, float damage) {
        super(entityType, shooter, level);
        this.damage = damage;
        this.setNoGravity(true);
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.15, shooter.getZ());
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();

        if (this.tickCount >= this.maxLifeTicks) {
            this.discard();
            return;
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = this.position();
            serverLevel.sendParticles(
                ParticleTypes.ELECTRIC_SPARK,
                pos.x, pos.y, pos.z,
                2, 0.02, 0.02, 0.02, 0.01
            );
            serverLevel.sendParticles(
                ParticleTypes.END_ROD,
                pos.x, pos.y, pos.z,
                1, 0.0, 0.0, 0.0, 0.0
            );
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide()) {
            return;
        }

        if (result.getEntity() instanceof LivingEntity target) {
            if (this.getOwner() != null) {
                if (target.getUUID().equals(this.getOwner().getUUID())) {
                    return;
                }
                if (target instanceof AndroidEntity otherAndroid
                    && this.getOwner().getUUID().equals(otherAndroid.getOwnerUUID())) {
                    return;
                }
            }

            target.hurt(this.damageSources().indirectMagic(this, this.getOwner()), this.damage);
            this.playHitEffects();
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide()) {
            this.playHitEffects();
            this.discard();
        }
    }

    private void playHitEffects() {
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 loc = this.position();
            serverLevel.sendParticles(
                ParticleTypes.ELECTRIC_SPARK,
                loc.x, loc.y, loc.z,
                10, 0.1, 0.1, 0.1, 0.08
            );
            serverLevel.playSound(
                null,
                this.blockPosition(),
                SoundEvents.BEACON_DEACTIVATE,
                SoundSource.NEUTRAL,
                0.7F,
                1.6F
            );
        }
    }
}
