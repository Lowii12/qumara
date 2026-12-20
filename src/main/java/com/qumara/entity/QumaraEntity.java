package com.qumara.entity;

import com.qumara.entity.goal.QumaraAttackGoal;
import com.qumara.registry.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

public class QumaraEntity extends Monster implements GeoEntity {
    // Nombres de las animaciones: deben coincidir con las del .animation.json exportado de Blockbench
    public static final RawAnimation IDLE   = RawAnimation.begin().thenLoop("animation.qumara.idle");
    public static final RawAnimation WALK   = RawAnimation.begin().thenLoop("animation.qumara.walk");
    public static final RawAnimation DEATH  = RawAnimation.begin().thenPlayAndHold("animation.qumara.death");
    public static final RawAnimation SPAWN  = RawAnimation.begin().thenPlay("animation.qumara.spawn");
    public static final RawAnimation HURT   = RawAnimation.begin().thenPlay("animation.qumara.hurt");
    public static final RawAnimation SWIPE  = RawAnimation.begin().thenPlay("animation.qumara.attack_swipe");
    public static final RawAnimation BITE   = RawAnimation.begin().thenPlay("animation.qumara.attack_bite");
    public static final RawAnimation TONGUE = RawAnimation.begin().thenPlay("animation.qumara.attack_tongue");
    public static final RawAnimation ROOTS  = RawAnimation.begin().thenPlay("animation.qumara.attack_roots");

    public static final int SPAWN_TICKS = 50;   // 2.5 s
    public static final int DEATH_TICKS = 60;   // 3 s

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private boolean emerged = false;   // ya hizo la animacion de aparicion (se guarda en el mundo)
    private int spawnTimer = 0;
    private int lastHurtAnimTick = -100;
    public boolean attacking = false;  // lo maneja QumaraAttackGoal

    public QumaraEntity(EntityType<? extends QumaraEntity> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.noCulling = true;
    }

    /** Valores provisionales: ajusta vida/danio/velocidad a como era en el DEDsafio. */
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 500.0)
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ARMOR, 8.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new QumaraAttackGoal(this));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 24.0f));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public boolean isSpawning() { return spawnTimer > 0; }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide()) return;
        if (!emerged && tickCount >= 5) {           // esperar a que los clientes ya lo vean
            emerged = true;
            spawnTimer = SPAWN_TICKS;
            triggerAnim("action", "spawn");
            level().playSound(null, blockPosition(), ModSounds.SPAWN, SoundSource.HOSTILE, 4.0f, 1.0f);
        }
        if (spawnTimer > 0) spawnTimer--;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isSpawning() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        boolean result = super.hurt(source, amount);
        if (result && !level().isClientSide() && !attacking && tickCount - lastHurtAnimTick > 20 && isAlive()) {
            lastHurtAnimTick = tickCount;
            triggerAnim("action", "hurt");
        }
        return result;
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.deathTime >= DEATH_TICKS && !level().isClientSide() && !isRemoved()) {
            level().broadcastEntityEvent(this, (byte) 60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    @Override public boolean removeWhenFarAway(double distance) { return false; }

    // --- sonidos (los .ogg los pones tu, ver README) ---
    @Override protected SoundEvent getAmbientSound() { return ModSounds.AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.HURT; }
    @Override protected SoundEvent getDeathSound() { return ModSounds.DEATH; }
    @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(ModSounds.STEP, 1.2f, 1.0f); }
    @Override protected float getSoundVolume() { return 3.0f; }

    // --- guardado ---
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putBoolean("Emerged", emerged); }
    @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); emerged = tag.getBoolean("Emerged"); }

    // --- GeckoLib ---
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, state -> {
            if (isDeadOrDying()) return state.setAndContinue(DEATH);
            if (state.isMoving()) return state.setAndContinue(WALK);
            return state.setAndContinue(IDLE);
        }));
        controllers.add(new AnimationController<>(this, "action", 2, state -> PlayState.STOP)
                .triggerableAnim("spawn", SPAWN)
                .triggerableAnim("hurt", HURT)
                .triggerableAnim("swipe", SWIPE)
                .triggerableAnim("bite", BITE)
                .triggerableAnim("tongue", TONGUE)
                .triggerableAnim("roots", ROOTS));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
