package com.qumara.entity.goal;

import com.qumara.entity.QumaraEntity;
import com.qumara.registry.ModSounds;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

/**
 * Elige y ejecuta los 4 ataques de Qumara. Los tiempos (impactTick/totalTicks) estan sincronizados con las
 * animaciones del modelo (20 ticks = 1 segundo).
 *
 * OJO: los ataques son PROVISIONALES (basados en el modelo: garra, mordisco, lengua, raices).
 * Cuando me digas como eran los del DEDsafio 4, solo hay que tocar este archivo y las animaciones.
 */
public class QumaraAttackGoal extends Goal {

    public enum Attack {
        //            anim      impacto  total  sonido
        SWIPE ("swipe",  15, 22, ModSounds.SWIPE),
        BITE  ("bite",   16, 26, ModSounds.BITE),
        TONGUE("tongue", 12, 30, ModSounds.TONGUE),
        ROOTS ("roots",  16, 32, ModSounds.ROOTS);

        final String anim; final int impactTick, totalTicks; final SoundEvent sound;
        Attack(String anim, int impactTick, int totalTicks, SoundEvent sound) {
            this.anim = anim; this.impactTick = impactTick; this.totalTicks = totalTicks; this.sound = sound;
        }
    }

    private final QumaraEntity boss;
    private Attack current;
    private int timer;
    private int cooldown = 40;

    public QumaraAttackGoal(QumaraEntity boss) {
        this.boss = boss;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override public boolean canUse() { return boss.getTarget() != null && boss.getTarget().isAlive() && boss.isAlive(); }
    @Override public boolean canContinueToUse() { return canUse(); }
    @Override public void stop() { current = null; boss.attacking = false; boss.getNavigation().stop(); }

    @Override
    public void tick() {
        LivingEntity target = boss.getTarget();
        if (target == null) return;
        boss.getLookControl().setLookAt(target, 30f, 30f);

        if (boss.isSpawning()) { boss.getNavigation().stop(); return; }

        if (current == null) {
            boss.getNavigation().moveTo(target, 1.0);
            if (cooldown > 0) { cooldown--; return; }
            Attack next = choose(boss.distanceTo(target));
            if (next != null) begin(next);
            return;
        }

        boss.getNavigation().stop();
        timer++;
        if (timer == current.impactTick) execute(current, target);
        if (timer >= current.totalTicks) {
            current = null; boss.attacking = false;
            cooldown = 25 + boss.getRandom().nextInt(30);
        }
    }

    private Attack choose(float dist) {
        var r = boss.getRandom();
        if (dist <= 5.5f) {
            int n = r.nextInt(10);
            return n < 4 ? Attack.SWIPE : n < 8 ? Attack.BITE : Attack.ROOTS;
        }
        if (dist <= 18f) return r.nextInt(10) < 7 ? Attack.TONGUE : (dist <= 9f ? Attack.ROOTS : null);
        return null; // muy lejos: seguir persiguiendo
    }

    private void begin(Attack a) {
        current = a; timer = 0; boss.attacking = true;
        boss.triggerAnim("action", a.anim);
        boss.level().playSound(null, boss.blockPosition(), a.sound, SoundSource.HOSTILE, 3.0f, 1.0f);
    }

    // ------------------------------------------------------------------ efectos de cada ataque
    private void execute(Attack a, LivingEntity target) {
        double dmg = boss.getAttributeValue(Attributes.ATTACK_DAMAGE);
        switch (a) {
            case SWIPE -> hitCone(6.5, 0.2, dmg, 1.2);
            case BITE  -> hitCone(5.0, 0.55, dmg * 1.5, 0.8);
            case TONGUE -> {
                if (boss.distanceTo(target) > 20f) return;
                target.hurt(boss.damageSources().mobAttack(boss), (float) (dmg * 0.6));
                Vec3 pull = boss.position().subtract(target.position()).normalize().scale(1.7).add(0, 0.35, 0);
                target.setDeltaMovement(pull); target.hurtMarked = true;
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            }
            case ROOTS -> {
                double radius = 8.0;
                List<LivingEntity> list = boss.level().getEntitiesOfClass(LivingEntity.class,
                        boss.getBoundingBox().inflate(radius, 3, radius), e -> e != boss && e.isAlive());
                for (LivingEntity e : list) {
                    if (e.distanceTo(boss) > radius) continue;
                    e.hurt(boss.damageSources().mobAttack(boss), (float) dmg);
                    Vec3 out = e.position().subtract(boss.position()).multiply(1, 0, 1).normalize().scale(0.5);
                    e.setDeltaMovement(out.x, 0.9, out.z); e.hurtMarked = true;
                }
                if (boss.level() instanceof ServerLevel sl) {
                    var dirt = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState());
                    for (int i = 0; i < 48; i++) {
                        double ang = i * Math.PI * 2 / 48;
                        for (double d = 2; d <= radius; d += 2)
                            sl.sendParticles(dirt, boss.getX() + Math.cos(ang) * d, boss.getY() + 0.2,
                                    boss.getZ() + Math.sin(ang) * d, 2, 0.2, 0.3, 0.2, 0.05);
                    }
                }
            }
        }
    }

    /** Golpea a todos los que esten delante del jefe. minDot: 0.2 = cono ancho, 0.55 = cono estrecho. */
    private void hitCone(double range, double minDot, double damage, double knock) {
        Vec3 look = boss.getLookAngle().multiply(1, 0, 1).normalize();
        List<LivingEntity> list = boss.level().getEntitiesOfClass(LivingEntity.class,
                boss.getBoundingBox().inflate(range, 2, range), e -> e != boss && e.isAlive());
        for (LivingEntity e : list) {
            Vec3 to = e.position().subtract(boss.position()).multiply(1, 0, 1);
            if (to.length() > range) continue;
            if (to.length() > 0.01 && to.normalize().dot(look) < minDot) continue;
            e.hurt(boss.damageSources().mobAttack(boss), (float) damage);
            Vec3 push = to.normalize().scale(knock);
            e.setDeltaMovement(push.x, 0.35, push.z); e.hurtMarked = true;
        }
    }
}
