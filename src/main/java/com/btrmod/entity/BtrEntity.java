package com.btrmod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * BTR - a rideable armored vehicle. Right click to climb on top and drive,
 * left click to fire a fireball in the direction you are looking.
 */
public class BtrEntity extends PathfinderMob {
    /** Ticks between shots. */
    private static final int FIRE_COOLDOWN_TICKS = 15;
    /** How high above the vehicle origin the rider sits (blocks). */
    private static final double SEAT_HEIGHT = 1.725D;
    /** How far behind the vehicle origin the rider sits (blocks). */
    private static final double SEAT_BACK_OFFSET = 1.0D;

    private int fireCooldown = 0;

    public BtrEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setMaxUpStep(1.0F);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.fireCooldown > 0) {
            this.fireCooldown--;
        }
    }

    // ------------------------------------------------------------------
    // Riding
    // ------------------------------------------------------------------

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide) {
            if (player.startRiding(this)) {
                player.displayClientMessage(Component.translatable("message.btrmod.controls"), true);
            }
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity first = this.getFirstPassenger();
        return first instanceof Player player ? player : null;
    }

    @Override
    public double getPassengersRidingOffset() {
        return SEAT_HEIGHT;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        float yawRad = this.getYRot() * ((float) Math.PI / 180F);
        double dx = Mth.sin(yawRad) * SEAT_BACK_OFFSET;
        double dz = -Mth.cos(yawRad) * SEAT_BACK_OFFSET;
        double y = this.getY() + this.getPassengersRidingOffset() + passenger.getMyRidingOffset();
        moveFunction.accept(passenger, this.getX() + dx, y, this.getZ() + dz);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isAlive()) {
            LivingEntity driver = this.getControllingPassenger();
            if (this.isVehicle() && driver != null) {
                // The vehicle turns to wherever the driver is looking.
                this.setYRot(driver.getYRot());
                this.yRotO = this.getYRot();
                this.setXRot(driver.getXRot());
                this.setRot(this.getYRot(), this.getXRot());
                this.yBodyRot = this.getYRot();
                this.yHeadRot = this.yBodyRot;

                float forward = driver.zza;
                if (forward <= 0.0F) {
                    forward *= 0.4F; // reverse is slower
                }

                if (this.isControlledByLocalInstance()) {
                    this.setSpeed((float) this.getAttributeValue(Attributes.MOVEMENT_SPEED));
                    super.travel(new Vec3(0.0D, travelVector.y, forward));
                } else if (driver instanceof Player) {
                    this.setDeltaMovement(Vec3.ZERO);
                }
                this.calculateEntityAnimation(false);
                return;
            }
        }
        super.travel(travelVector);
    }

    // ------------------------------------------------------------------
    // Weapon
    // ------------------------------------------------------------------

    /** Called on the server when the rider presses the fire button. */
    public void fire(Player shooter) {
        Level level = this.level();
        if (level.isClientSide || this.fireCooldown > 0) {
            return;
        }
        this.fireCooldown = FIRE_COOLDOWN_TICKS;

        Vec3 look = shooter.getLookAngle();
        Vec3 spawnPos = shooter.getEyePosition().add(look.scale(3.0D));

        LargeFireball fireball = new LargeFireball(level, shooter, look.x, look.y, look.z, 1);
        fireball.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        level.addFreshEntity(fireball);

        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.GHAST_SHOOT, SoundSource.HOSTILE, 1.5F, 0.9F);
    }

    // ------------------------------------------------------------------
    // Misc
    // ------------------------------------------------------------------

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Explosions caused by our own passenger's fireballs don't hurt the BTR.
        Entity cause = source.getEntity();
        if (source.is(DamageTypeTags.IS_EXPLOSION) && cause != null && this.hasPassenger(cause)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 0.6F, 0.7F);
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
