package com.github.eterdelta.broomsmod.entity;

import com.github.eterdelta.broomsmod.registry.BroomsEnchantments;
import com.github.eterdelta.broomsmod.registry.BroomsEntities;
import com.github.eterdelta.broomsmod.registry.BroomsItems;
import com.github.eterdelta.broomsmod.registry.BroomsSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class WoodenBroomEntity extends VehicleEntity {
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(WoodenBroomEntity.class, EntityDataSerializers.ITEM_STACK);
    public int hoverTime;
    public boolean canHover;
    public boolean seaBreezing;
    protected boolean inputLeft;
    protected boolean inputRight;
    protected boolean inputUp;
    protected boolean inputDown;
    protected boolean inputJump;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYRot;
    private double lerpXRot;

    public WoodenBroomEntity(EntityType<? extends WoodenBroomEntity> entityType, Level level) {
        super(entityType, level);
        this.blocksBuilding = true;
        this.canHover = true;
        this.hoverTime = this.getMaxHoverTime();
    }

    public WoodenBroomEntity(ItemStack itemStack, Level level, double x, double y, double z) {
        this(BroomsEntities.WOODEN_BROOM.get(), level);
        this.setItem(itemStack.copy());
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ITEM, ItemStack.EMPTY);
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isInvulnerableToBase(source)) {
            return false;
        } else if (!this.isRemoved()) {
            this.setHurtDir(-this.getHurtDir());
            this.setHurtTime(10);
            this.setDamage(this.getDamage() + amount * 10.0F);
            this.markHurt();
            this.gameEvent(GameEvent.ENTITY_DAMAGE, source.getEntity());
            boolean flag = source.getEntity() instanceof Player && ((Player) source.getEntity()).getAbilities().instabuild;
            if (flag || this.getDamage() > 40.0F) {
                if (!flag && level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                    this.spawnBroomItem();
                }
                this.discard();
            }
            return true;
        } else {
            return true;
        }
    }

    @Override
    public void push(Entity entity) {
        if (entity instanceof WoodenBroomEntity) {
            if (entity.getBoundingBox().minY < this.getBoundingBox().maxY) {
                super.push(entity);
            }
        } else if (entity.getBoundingBox().minY <= this.getBoundingBox().minY) {
            super.push(entity);
        }
    }

    @Override
    public void animateHurt(float amount) {
        this.setHurtDir(-this.getHurtDir());
        this.setHurtTime(10);
        this.setDamage(this.getDamage() * 11.0F);
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public void lerpTo(double p_38299_, double p_38300_, double p_38301_, float p_38302_, float p_38303_, int p_38304_) {
        this.lerpX = p_38299_;
        this.lerpY = p_38300_;
        this.lerpZ = p_38301_;
        this.lerpYRot = p_38302_;
        this.lerpXRot = p_38303_;
        this.lerpSteps = p_38304_;
    }

    @Override
    public Direction getMotionDirection() {
        return this.getDirection().getClockWise();
    }

    @Override
    public void tick() {
        super.tick();
        this.tickLerp();

        this.setDeltaMovement(this.getDeltaMovement().multiply(0.8D, 0.9D, 0.8D));

        if (!this.onGround() && !this.seaBreezing) {
            if (this.hoverTime > 0) {
                this.canHover = true;
                this.hoverTime--;

                if (this.hoverTime == 5) {
                    this.playSound(BroomsSounds.BROOM_FALL.get(), 1.0F, 1.0F);
                }
            } else {
                this.canHover = false;
            }
        } else if (this.hoverTime != this.getMaxHoverTime()) {
            this.canHover = true;
            this.hoverTime = this.getMaxHoverTime();
        }

        if (!this.isNoGravity()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.03D, 0.0D));
        }

        if (this.getHurtTime() > 0) {
            this.setHurtTime(this.getHurtTime() - 1);
        }

        if (this.getDamage() > 0.0F) {
            this.setDamage(this.getDamage() - 1.0F);
        }

        if (this.isVehicle()) {
            this.setYRot(this.getControllingPassenger().getYRot());
        }

        if (this.isControlledByLocalInstance()) {
            if (this.level().isClientSide) {
                this.handleInputs();
            }
            this.move(MoverType.SELF, this.getDeltaMovement());
        } else {
            this.setDeltaMovement(Vec3.ZERO);
        }

        if (this.level().getBlockState(this.blockPosition().below()).is(Blocks.WATER)
                && BroomsEnchantments.getLevel(this.level(), this.getItem(), BroomsEnchantments.SEA_BREEZE) > 0) {
            this.seaBreezing = true;
            if (this.getDeltaMovement().y() < 0) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.9D, 0.3D, 0.9D));
            }
        } else {
            this.seaBreezing = false;
        }

        List<Entity> list = this.level().getEntities(this, this.getBoundingBox().inflate(0.2F, -0.01F, 0.2F), EntitySelector.pushableBy(this));
        if (!list.isEmpty()) {
            boolean flag = !this.level().isClientSide && !(this.getControllingPassenger() instanceof Player);

            for (Entity entity : list) {
                if (!entity.hasPassenger(this)) {
                    if (flag && this.getPassengers().size() < 2 && !entity.isPassenger() && entity.getBbWidth() < this.getBbWidth() && entity instanceof LivingEntity && !(entity instanceof WaterAnimal) && !(entity instanceof Player)) {
                        entity.startRiding(this);
                    } else {
                        this.push(entity);
                    }
                }
            }
        }

        if (this.isInWaterOrBubble()) {
            this.playSound(BroomsSounds.BROOM_DESTROY.get(), 0.8F, 1.0F);
            this.spawnBroomItem();
            this.discard();
        }
    }

    private void tickLerp() {
        if (this.isControlledByLocalInstance()) {
            this.lerpSteps = 0;
            this.syncPacketPositionCodec(this.getX(), this.getY(), this.getZ());
        }

        if (this.lerpSteps > 0) {
            double stepX = this.getX() + (this.lerpX - this.getX()) / (double) this.lerpSteps;
            double stepY = this.getY() + (this.lerpY - this.getY()) / (double) this.lerpSteps;
            double stepZ = this.getZ() + (this.lerpZ - this.getZ()) / (double) this.lerpSteps;
            float stepYRot = (float) (this.getYRot() + Mth.wrapDegrees(this.lerpYRot - this.getYRot()) / this.lerpSteps);
            float stepXRot = this.getXRot() + (float) (this.lerpXRot - (double) this.getXRot()) / (float) this.lerpSteps;

            this.setYRot(stepYRot);
            this.setXRot(stepXRot);
            --this.lerpSteps;
            this.setPos(stepX, stepY, stepZ);
            this.setRot(this.getYRot(), this.getXRot());
        }
    }

    private void handleInputs() {
        if (this.isVehicle()) {
            LivingEntity controller = (LivingEntity) this.getControllingPassenger();
            Vec3 inputVector = broomInputVector(new Vec3(controller.xxa * 0.8F, 0.0D, controller.zza), this.getSpeed(), this.getYRot());

            if (this.inputLeft || this.inputRight || this.inputUp || this.inputDown) {
                this.setDeltaMovement(this.getDeltaMovement().add(inputVector));
            }

            if (this.inputJump && this.canHover) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0D, this.getHoverSpeed(), 0.0D));
            }
        }
    }

    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction moveFunction) {
        super.positionRider(rider, moveFunction);
        if (rider instanceof Player player) {
            player.setYBodyRot(player.getYHeadRot());
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        compoundTag.put("Item", this.getItem().save(this.registryAccess()));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        CompoundTag itemTag = compoundTag.getCompound("Item");
        ItemStack.parse(this.registryAccess(), itemTag).ifPresent(this::setItem);
    }

    @Override
    public InteractionResult interact(Player p_38330_, InteractionHand p_38331_) {
        if (p_38330_.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        } else {
            if (!this.level().isClientSide) {
                return p_38330_.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
            } else {
                return InteractionResult.SUCCESS;
            }
        }
    }

    @Override
    protected void checkFallDamage(double p_19911_, boolean p_19912_, BlockState p_19913_, BlockPos p_19914_) {
        this.fallDistance = 0.0F;
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof LivingEntity living ? living : null;
    }

    public void setInputs(boolean left, boolean right, boolean up, boolean down, boolean jumping) {
        this.inputLeft = left;
        this.inputRight = right;
        this.inputUp = up;
        this.inputDown = down;
        this.inputJump = jumping;
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (this.isControlledByLocalInstance() && this.lerpSteps > 0) {
            this.lerpSteps = 0;
            this.absMoveTo(this.lerpX, this.lerpY, this.lerpZ, (float) this.lerpYRot, (float) this.lerpXRot);
        }
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(BroomsItems.WOODEN_BROOM.get());
    }

    public static Vec3 broomInputVector(Vec3 movement, float speed, float angle) {
        double length = movement.lengthSqr();
        if (length < 1.0E-7D) {
            return Vec3.ZERO;
        } else {
            Vec3 vec3 = (length > 1.0D ? movement.normalize() : movement).scale(speed);
            float f = Mth.sin(angle * ((float) Math.PI / 180F));
            float f1 = Mth.cos(angle * ((float) Math.PI / 180F));
            return new Vec3(vec3.x * (double) f1 - vec3.z * (double) f, vec3.y, vec3.z * (double) f1 + vec3.x * (double) f);
        }
    }

    public void spawnBroomItem() {
        if (!this.getItem().isEmpty()) {
            if (this.level() instanceof ServerLevel level) {
                this.spawnAtLocation(level, this.getItem());
            }
        } else {
            if (this.level() instanceof ServerLevel level) {
                this.spawnAtLocation(level, new ItemStack(BroomsItems.WOODEN_BROOM.get()));
            }
        }
    }

    @Override
    protected void destroy(ServerLevel level, DamageSource source) {
        if (level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            this.spawnBroomItem();
        }
        this.discard();
    }

    public float getDamage() {
        return super.getDamage();
    }

    public void setDamage(float p_38312_) {
        super.setDamage(p_38312_);
    }

    public int getHurtTime() {
        return super.getHurtTime();
    }

    public void setHurtTime(int p_38355_) {
        super.setHurtTime(p_38355_);
    }

    public int getHurtDir() {
        return super.getHurtDir();
    }

    public void setHurtDir(int p_38363_) {
        super.setHurtDir(p_38363_);
    }

    public ItemStack getItem() {
        return this.entityData.get(ITEM);
    }

    public void setItem(ItemStack itemStack) {
        this.entityData.set(ITEM, itemStack);
    }

    public double getHoverSpeed() {
        return 0.09D;
    }

    public float getSpeed() {
        if (this.onGround()) {
            return 0.08F + (0.08F * BroomsEnchantments.getLevel(this.level(), this.getItem(), BroomsEnchantments.LAND_SKILLS) * 20 / 100.0F);
        } else {
            return 0.08F + (0.08F * BroomsEnchantments.getLevel(this.level(), this.getItem(), BroomsEnchantments.AIR_SKILLS) * 20 / 100.0F);
        }
    }

    public int getMaxHoverTime() {
        return (int) (100 + (100 * BroomsEnchantments.getLevel(this.level(), this.getItem(), BroomsEnchantments.HOVERING) * 25 / 100.0F));
    }

    @Override
    protected Item getDropItem() {
        return BroomsItems.WOODEN_BROOM.get();
    }
}
