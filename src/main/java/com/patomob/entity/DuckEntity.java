package com.patomob.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

public class DuckEntity extends HostileEntity {
    /** Duración total de la animación de cabezazo (ticks). */
    public static final int ATTACK_TICKS = 14;
    /** Tick de la animación en el que el cabezazo realmente conecta. */
    private static final int HIT_DELAY = 6;

    private int attackTicksLeft;
    private int hitDelay;
    private LivingEntity pendingTarget;

    public DuckEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createDuckAttributes() {
        return net.minecraft.entity.mob.MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5.0)
                .add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 0.8)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        this.goalSelector.add(4, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    /**
     * En vez de pegar al instante, arranca la animación y aplica el daño
     * cuando la cabeza llega abajo (HIT_DELAY ticks después).
     */
    @Override
    public boolean tryAttack(Entity target) {
        if (this.attackTicksLeft > 0) {
            return false;
        }
        this.attackTicksLeft = ATTACK_TICKS;
        this.getWorld().sendEntityStatus(this, (byte) 4);
        if (target instanceof LivingEntity living) {
            this.pendingTarget = living;
            this.hitDelay = HIT_DELAY;
        }
        this.playSound(SoundEvents.ENTITY_CHICKEN_AMBIENT, 1.0f, 0.6f);
        return true;
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (this.attackTicksLeft > 0) {
            this.attackTicksLeft--;
        }
        if (!this.getWorld().isClient && this.hitDelay > 0) {
            this.hitDelay--;
            if (this.hitDelay == 0) {
                LivingEntity t = this.pendingTarget;
                if (t != null && t.isAlive() && this.distanceTo(t) < 3.0f) {
                    super.tryAttack(t);
                    this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK, 1.0f, 1.2f);
                }
                this.pendingTarget = null;
            }
        }
    }

    @Override
    public void handleStatus(byte status) {
        if (status == 4) {
            this.attackTicksLeft = ATTACK_TICKS;
        } else {
            super.handleStatus(status);
        }
    }

    /** 0 = sin ataque, 0..1 = progreso de la animación. */
    public float getAttackProgress(float tickDelta) {
        if (this.attackTicksLeft <= 0) {
            return 0.0f;
        }
        float p = (ATTACK_TICKS - (this.attackTicksLeft - tickDelta)) / ATTACK_TICKS;
        return Math.max(0.0f, Math.min(1.0f, p));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_CHICKEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.entity.damage.DamageSource source) {
        return SoundEvents.ENTITY_CHICKEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_CHICKEN_DEATH;
    }

    @Override
    protected void playStepSound(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        this.playSound(SoundEvents.ENTITY_CHICKEN_STEP, 0.15f, 1.0f);
    }
}
