package com.apexscooters.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public abstract class BaseScooterEntity extends Entity {
    private static final EntityDataAccessor<Float> DATA_WHEELIE_PITCH =
            SynchedEntityData.defineId(BaseScooterEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_STEER_ANGLE =
            SynchedEntityData.defineId(BaseScooterEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SPEED =
            SynchedEntityData.defineId(BaseScooterEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_RIDE_MODE =
            SynchedEntityData.defineId(BaseScooterEntity.class, EntityDataSerializers.INT);

    // Estado fisico
    protected float currentSpeed = 0.0F;
    protected float wheeliePitch = 0.0F;
    protected float prevWheeliePitch = 0.0F;
    protected float wheelieAngularVel = 0.0F;
    protected float steerAngle = 0.0F;
    protected float prevSteerAngle = 0.0F;
    protected float wheelSpin = 0.0F;
    protected float prevWheelSpin = 0.0F;

    // Entradas del cliente local
    private boolean clientForward = false;
    private boolean clientBrake = false;
    private boolean clientLeft = false;
    private boolean clientRight = false;
    private boolean clientShift = false;
    private boolean pendingLoopOut = false;

    // Estado de control en servidor
    protected boolean serverHoldingForward = false;
    protected boolean allowDismountNow = false;

    // Interpolacion para otros jugadores en multijugador
    private int lerpSteps = 0;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYRot;

    public BaseScooterEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.blocksBuilding = true;
    }

    // Parametros base unicos por modelo de patinete (a potencia RACE)
    public abstract Item getDropItem();
    public abstract float getMaxSpeed();
    public abstract float getAcceleration();
    public abstract float getTurnSpeed();
    public abstract float getWheelieTorque();       // Fuerza de levantamiento con Shift+W
    public abstract float getBalancePointAngle();   // Angulo de equilibrio (grados)
    public abstract float getLoopOutAngle();        // Angulo de vuelco hacia atras
    public abstract boolean hasWheelieBar();        // Barra stunt trasera (Drift Phantom)
    public abstract float getStepHeightValue();     // Altura de bloque que sube solo
    public abstract double getDeckStandingHeight(); // Altura de los pies sobre la base
    public abstract float getHandlebarArmPitch();   // Inclinacion base de brazos del jugador

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_WHEELIE_PITCH, 0.0F);
        builder.define(DATA_STEER_ANGLE, 0.0F);
        builder.define(DATA_SPEED, 0.0F);
        builder.define(DATA_RIDE_MODE, RideMode.DRIVE.getId());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("RideMode")) {
            this.entityData.set(DATA_RIDE_MODE, RideMode.byId(tag.getInt("RideMode")).getId());
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("RideMode", this.getRideMode().getId());
    }

    public void setClientInputs(boolean forward, boolean brake, boolean left, boolean right, boolean shift) {
        this.clientForward = forward;
        this.clientBrake = brake;
        this.clientLeft = left;
        this.clientRight = right;
        this.clientShift = shift;
    }

    public void clearClientInputs() {
        this.clientForward = false;
        this.clientBrake = false;
        this.clientLeft = false;
        this.clientRight = false;
        this.clientShift = false;
    }

    public boolean consumePendingLoopOut() {
        boolean v = this.pendingLoopOut;
        this.pendingLoopOut = false;
        return v;
    }

    public void applyClientSync(float wheeliePitch, float steerAngle, float speed, boolean holdingForward, boolean triggerLoopOut, LivingEntity driver) {
        this.wheeliePitch = Mth.clamp(wheeliePitch, 0.0F, getLoopOutAngle() + 5.0F);
        this.steerAngle = Mth.clamp(steerAngle, -30.0F, 30.0F);
        this.currentSpeed = Mth.clamp(speed, -getMaxSpeed(), getMaxSpeed() * 1.15F);
        this.serverHoldingForward = holdingForward;

        this.entityData.set(DATA_WHEELIE_PITCH, this.wheeliePitch);
        this.entityData.set(DATA_STEER_ANGLE, this.steerAngle);
        this.entityData.set(DATA_SPEED, this.currentSpeed);

        if (triggerLoopOut && driver != null && this.hasPassenger(driver)) {
            triggerLoopOutOnServer(driver);
        }
    }

    public void forceDismount(LivingEntity rider) {
        if (!this.level().isClientSide && this.hasPassenger(rider)) {
            this.allowDismountNow = true;
            rider.stopRiding();
            this.allowDismountNow = false;
            this.serverHoldingForward = false;
        }
    }

    public boolean isAllowDismountNow() {
        return this.allowDismountNow;
    }

    public boolean shouldBlockShiftDismount(LivingEntity rider) {
        if (this.allowDismountNow) return false;
        // Solo bloqueamos el desmontaje instantaneo de Shift mientras el piloto esta vivo y usando Shift
        // para que Shift+W haga caballito sin tirarte; el desmontaje real lo dispara DismountScooterPayload
        // al soltar/pulsar Shift sin W.
        return rider.isAlive() && !this.isRemoved() && (this.serverHoldingForward || rider.zza > 0.05F || rider.isShiftKeyDown());
    }

    public RideMode getRideMode() {
        return RideMode.byId(this.entityData.get(DATA_RIDE_MODE));
    }

    public void setRideMode(RideMode mode) {
        this.entityData.set(DATA_RIDE_MODE, mode.getId());
    }

    public void cycleRideMode() {
        RideMode next = this.getRideMode().next();
        this.setRideMode(next);
        this.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.55F, 0.85F + next.getId() * 0.30F);
    }

    public float getEffectiveMaxSpeed() {
        return this.getMaxSpeed() * this.getRideMode().getSpeedMultiplier();
    }

    public float getEffectiveAcceleration() {
        return this.getAcceleration() * this.getRideMode().getAccelMultiplier();
    }

    public float getEffectiveWheelieTorque() {
        return this.getWheelieTorque() * this.getRideMode().getTorqueMultiplier();
    }

    public float getSpeedKmh() {
        return Math.abs(this.getSyncedSpeed()) * 88.0F;
    }

    public float getMaxSpeedKmh() {
        return this.getEffectiveMaxSpeed() * 88.0F;
    }

    public float getWheeliePitch() {
        return this.isControlledByLocalInstance() ? this.wheeliePitch : this.entityData.get(DATA_WHEELIE_PITCH);
    }

    public float getInterpolatedWheeliePitch(float partialTick) {
        return Mth.lerp(partialTick, this.prevWheeliePitch, this.getWheeliePitch());
    }

    public float getSteerAngle() {
        return this.isControlledByLocalInstance() ? this.steerAngle : this.entityData.get(DATA_STEER_ANGLE);
    }

    public float getInterpolatedSteerAngle(float partialTick) {
        return Mth.lerp(partialTick, this.prevSteerAngle, this.getSteerAngle());
    }

    public float getSyncedSpeed() {
        return this.isControlledByLocalInstance() ? this.currentSpeed : this.entityData.get(DATA_SPEED);
    }

    public float getInterpolatedWheelSpin(float partialTick) {
        return Mth.lerp(partialTick, this.prevWheelSpin, this.wheelSpin);
    }

    public boolean isWheelieActive() {
        return this.getWheeliePitch() > 8.0F;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public float maxUpStep() {
        return getStepHeightValue();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isShiftKeyDown()) {
            if (!this.level().isClientSide && this.getPassengers().isEmpty()) {
                this.spawnAtLocation(new ItemStack(getDropItem()));
                this.discard();
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (!this.level().isClientSide && canAddPassenger(player)) {
            player.startRiding(this);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) return false;
        if (!this.level().isClientSide && source.getEntity() instanceof Player player) {
            if (!player.getAbilities().instabuild) {
                this.spawnAtLocation(new ItemStack(getDropItem()));
            }
            this.discard();
            return true;
        }
        return false;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof LivingEntity living ? living : null;
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        float yawRad = this.getYRot() * ((float) Math.PI / 180F);
        double[][] candidates = new double[][] {
                { this.getX() + Mth.cos(yawRad) * 0.95, this.getY() + 0.1, this.getZ() + Mth.sin(yawRad) * 0.95 },
                { this.getX() - Mth.cos(yawRad) * 0.95, this.getY() + 0.1, this.getZ() - Mth.sin(yawRad) * 0.95 },
                { this.getX(), this.getY() + 0.5, this.getZ() }
        };
        for (double[] pos : candidates) {
            AABB moved = passenger.getBoundingBox().move(
                    pos[0] - passenger.getX(),
                    pos[1] - passenger.getY(),
                    pos[2] - passenger.getZ()
            );
            if (this.level().noCollision(passenger, moved)) {
                return new Vec3(pos[0], pos[1], pos[2]);
            }
        }
        return new Vec3(this.getX(), this.getY() + 0.6, this.getZ());
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        if (this.hasPassenger(passenger)) {
            float pitchRad = this.getWheeliePitch() * ((float) Math.PI / 180F);
            float yawRad = this.getYRot() * ((float) Math.PI / 180F);

            double backOffset = -0.10 - Math.sin(pitchRad) * 0.22;
            double liftOffset = Math.sin(pitchRad) * 0.18;

            double px = this.getX() - Mth.sin(yawRad) * backOffset;
            double pz = this.getZ() + Mth.cos(yawRad) * backOffset;
            callback.accept(passenger, px, this.getY() + getDeckStandingHeight() + liftOffset, pz);
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpYRot = yRot;
        this.lerpSteps = Math.max(steps, 1);
    }

    private void tickLerp() {
        if (this.isControlledByLocalInstance()) {
            this.lerpSteps = 0;
            this.syncPacketPositionCodec(this.getX(), this.getY(), this.getZ());
            return;
        }
        if (this.lerpSteps > 0) {
            this.lerpPositionAndRotationStep(this.lerpSteps, this.lerpX, this.lerpY, this.lerpZ, this.lerpYRot, 0.0);
            this.lerpSteps--;
        }
    }

    @Override
    public void tick() {
        this.prevWheeliePitch = this.getWheeliePitch();
        this.prevSteerAngle = this.getSteerAngle();
        this.prevWheelSpin = this.wheelSpin;

        super.tick();
        this.tickLerp();

        if (this.isControlledByLocalInstance()) {
            // El cliente del piloto calcula las fisicas directamente (como los barcos en vanilla)
            // y Minecraft envia ServerboundMoveVehiclePacket al servidor automaticamente!
            updateClientControlledPhysics();
            spawnClientEffects();
        } else if (!this.level().isClientSide) {
            if (this.getControllingPassenger() == null) {
                updateIdleServerPhysics();
                this.entityData.set(DATA_WHEELIE_PITCH, this.wheeliePitch);
                this.entityData.set(DATA_STEER_ANGLE, this.steerAngle);
                this.entityData.set(DATA_SPEED, this.currentSpeed);
            }
        } else {
            // Otros clientes ven los datos sincronizados del servidor
            this.wheeliePitch = this.entityData.get(DATA_WHEELIE_PITCH);
            this.steerAngle = this.entityData.get(DATA_STEER_ANGLE);
            this.currentSpeed = this.entityData.get(DATA_SPEED);
            spawnClientEffects();
        }

        this.wheelSpin += this.getSyncedSpeed() * 2.4F;
    }

    protected void updateClientControlledPhysics() {
        LivingEntity driver = getControllingPassenger();
        Vec3 motion = this.getDeltaMovement();

        float effectiveMaxSpeed = getEffectiveMaxSpeed();
        float effectiveAccel = getEffectiveAcceleration();
        float effectiveTorque = getEffectiveWheelieTorque();

        boolean pressingForward = this.clientForward;
        boolean pressingBrake = this.clientBrake;
        boolean pressingShift = this.clientShift;
        float strafe = (this.clientLeft ? 1.0F : 0.0F) - (this.clientRight ? 1.0F : 0.0F);

        // 1. Direccion y angulo del manillar
        float targetSteer = Mth.clamp(strafe * 26.0F, -26.0F, 26.0F);
        steerAngle = Mth.lerp(0.32F, steerAngle, targetSteer);

        if (Math.abs(strafe) > 0.05F) {
            float wheelieTurnFactor = wheeliePitch > 15.0F ? 0.65F : 1.0F;
            float speedTurnFactor = Mth.clamp(Math.abs(currentSpeed) / 0.16F, 0.45F, 1.0F);
            float yawDelta = strafe * getTurnSpeed() * wheelieTurnFactor * speedTurnFactor;
            this.setYRot(this.getYRot() - yawDelta);
            if (driver != null) {
                driver.setYRot(driver.getYRot() - yawDelta);
                driver.setYBodyRot(this.getYRot());
            }
        }

        // 2. Velocidad lineal adaptada al modo ECO / DRIVE / RACE
        if (pressingForward) {
            float accel = effectiveAccel;
            if (pressingShift && wheeliePitch < 20.0F) {
                accel *= 1.15F;
            }
            if (currentSpeed > effectiveMaxSpeed) {
                currentSpeed = Mth.lerp(0.08F, currentSpeed, effectiveMaxSpeed);
            } else {
                currentSpeed = Math.min(currentSpeed + accel, effectiveMaxSpeed);
            }
        } else if (pressingBrake) {
            if (currentSpeed > 0.04F) {
                currentSpeed = Math.max(0.0F, currentSpeed - getAcceleration() * 1.95F);
            } else {
                currentSpeed = Math.max(currentSpeed - effectiveAccel * 0.5F, -effectiveMaxSpeed * 0.25F);
            }
        } else {
            currentSpeed *= 0.94F;
            if (Math.abs(currentSpeed) < 0.004F) currentSpeed = 0.0F;
        }

        // 3. FISICAS REALISTAS DE CABALLITO (Centro de gravedad + Par motor + Freno trasero)
        float balancePoint = getBalancePointAngle();
        float angularAccel = 0.0F;

        boolean initiatingWheelie = pressingShift && pressingForward && this.onGround();
        boolean holdingThrottleInWheelie = pressingForward && wheeliePitch > 6.0F;

        if (initiatingWheelie || holdingThrottleInWheelie) {
            float speedRatio = Mth.clamp(currentSpeed / Math.max(0.05F, effectiveMaxSpeed), 0.0F, 1.0F);
            float torqueAvailability = 1.0F - (speedRatio * 0.45F);
            float torque = effectiveTorque * torqueAvailability;
            if (initiatingWheelie && wheeliePitch < 15.0F) {
                torque *= 1.45F;
            }
            angularAccel += torque;
        }

        if (pressingBrake && wheeliePitch > 0.0F) {
            angularAccel -= 5.8F;
        }

        if (wheeliePitch > 0.0F) {
            float deltaFromBalance = wheeliePitch - balancePoint;
            if (deltaFromBalance < 0.0F) {
                float gravityPull = Mth.clamp((-deltaFromBalance) / balancePoint, 0.15F, 1.0F) * 2.15F;
                angularAccel -= gravityPull;
            } else {
                float backwardPull = (deltaFromBalance / 28.0F) * 2.65F;
                angularAccel += backwardPull;
            }
        }

        wheelieAngularVel = (wheelieAngularVel + angularAccel) * 0.80F;
        wheeliePitch += wheelieAngularVel;

        if (wheeliePitch <= 0.0F) {
            wheeliePitch = 0.0F;
            if (wheelieAngularVel < -4.0F) {
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.ANVIL_STEP, this.getSoundSource(), 0.35F, 1.4F, false);
            }
            wheelieAngularVel = 0.0F;
        }

        if (hasWheelieBar() && wheeliePitch > getLoopOutAngle() - 6.0F && wheeliePitch < getLoopOutAngle()) {
            wheelieAngularVel *= 0.45F;
        }

        if (wheeliePitch >= getLoopOutAngle()) {
            this.pendingLoopOut = true;
            this.wheeliePitch = 0.0F;
            this.wheelieAngularVel = 0.0F;
            this.currentSpeed *= 0.35F;
        }

        float rad = this.getYRot() * ((float) Math.PI / 180F);
        double vx = -Mth.sin(rad) * currentSpeed;
        double vz = Mth.cos(rad) * currentSpeed;
        double vy = this.onGround() ? -0.04 : Math.max(motion.y - 0.08, -1.5);

        this.setDeltaMovement(vx, vy, vz);
        this.move(MoverType.SELF, this.getDeltaMovement());
    }

    protected void updateIdleServerPhysics() {
        Vec3 motion = this.getDeltaMovement();
        currentSpeed *= 0.82F;
        if (Math.abs(currentSpeed) < 0.005F) currentSpeed = 0.0F;
        steerAngle = Mth.lerp(0.25F, steerAngle, 0.0F);
        if (wheeliePitch > 0.0F) {
            wheelieAngularVel -= 2.2F;
            wheeliePitch = Math.max(0.0F, wheeliePitch + wheelieAngularVel);
            if (wheeliePitch == 0.0F) wheelieAngularVel = 0.0F;
        }

        float rad = this.getYRot() * ((float) Math.PI / 180F);
        double vx = -Mth.sin(rad) * currentSpeed;
        double vz = Mth.cos(rad) * currentSpeed;
        double vy = this.onGround() ? -0.04 : Math.max(motion.y - 0.08, -1.5);

        this.setDeltaMovement(vx, vy, vz);
        this.move(MoverType.SELF, this.getDeltaMovement());
    }

    protected void triggerLoopOutOnServer(LivingEntity driver) {
        this.playSound(SoundEvents.GENERIC_SMALL_FALL, 0.9F, 0.9F);
        this.allowDismountNow = true;
        driver.stopRiding();
        this.allowDismountNow = false;
        this.serverHoldingForward = false;

        float rad = this.getYRot() * ((float) Math.PI / 180F);
        driver.setDeltaMovement(Mth.sin(rad) * 0.45, 0.32, -Mth.cos(rad) * 0.45);
        driver.hurtMarked = true;

        this.wheeliePitch = 0.0F;
        this.wheelieAngularVel = 0.0F;
        this.currentSpeed *= 0.35F;
        this.entityData.set(DATA_WHEELIE_PITCH, 0.0F);
        this.entityData.set(DATA_SPEED, this.currentSpeed);
    }

    protected void spawnClientEffects() {
        float pitch = this.getWheeliePitch();
        float spd = this.getSyncedSpeed();
        float yawRad = this.getYRot() * ((float) Math.PI / 180F);
        double rearX = this.getX() + Mth.sin(yawRad) * 0.55;
        double rearZ = this.getZ() - Mth.cos(yawRad) * 0.55;

        if (hasWheelieBar() && pitch > getLoopOutAngle() - 9.0F && Math.abs(spd) > 0.15F) {
            this.level().addParticle(ParticleTypes.CRIT, rearX, this.getY() + 0.12, rearZ, 0.0, 0.08, 0.0);
            this.level().addParticle(ParticleTypes.FLAME, rearX, this.getY() + 0.08, rearZ, 0.0, 0.03, 0.0);
        } else if (pitch > getBalancePointAngle() - 6.0F && pitch < getBalancePointAngle() + 6.0F && Math.abs(spd) > 0.22F) {
            if (this.tickCount % 2 == 0) {
                this.level().addParticle(ParticleTypes.SMOKE, rearX, this.getY() + 0.1, rearZ, 0.0, 0.02, 0.0);
            }
        }
    }
}
