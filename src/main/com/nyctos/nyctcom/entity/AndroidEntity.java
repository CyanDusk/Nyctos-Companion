package com.nyctos.nyctcom.entity;

import com.nyctos.nyctcom.registry.ModEntities;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToSitGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class AndroidEntity extends TamableAnimal implements RangedAttackMob, MenuProvider {

    public static final int INVENTORY_SIZE = 54;
    private final SimpleContainer inventory = new SimpleContainer(INVENTORY_SIZE);

    public AndroidEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
        this.setTame(false, false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 40.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.30D)
            .add(Attributes.FOLLOW_RANGE, 32.0D)
            .add(Attributes.ARMOR, 6.0D)
            .add(Attributes.ATTACK_DAMAGE, 4.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SitWhenOrderedToSitGoal(this));
        this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0D, 20, 40, 18.0F));
        this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.1D, 8.0F, 3.0F));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        PlasmaBoltEntity bolt = new PlasmaBoltEntity(
            ModEntities.PLASMA_BOLT.get(),
            this,
            serverLevel,
            6.5F
        );

        double dx = target.getX() - this.getX();
        double dy = target.getEyeY() - bolt.getY();
        double dz = target.getZ() - this.getZ();
        double horizontalDist = Math.sqrt(dx * dx + dz * dz);

        bolt.shoot(dx, dy + horizontalDist * 0.03D, dz, 2.4F, 1.5F);
        serverLevel.addFreshEntity(bolt);
        this.playSound(SoundEvents.BLAZE_SHOOT, 0.9F, 1.4F);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide()) {
            return InteractionResult.sidedSuccess(true);
        }

        if (!this.isTame()) {
            this.tame(player);
            this.navigation.stop();
            this.setTarget(null);
            this.level().broadcastEntityEvent(this, (byte) 7);
            player.displayClientMessage(Component.literal("Androide vinculado."), true);
            return InteractionResult.CONSUME;
        }

        if (!this.isOwnedBy(player)) {
            return InteractionResult.PASS;
        }

        if (player.isShiftKeyDown()) {
            player.openMenu(this);
            return InteractionResult.CONSUME;
        }

        boolean nextOrderedToSit = !this.isOrderedToSit();
        this.setOrderedToSit(nextOrderedToSit);
        this.setInSittingPose(nextOrderedToSit);
        this.jumping = false;
        this.navigation.stop();
        this.setTarget(null);

        player.displayClientMessage(
            Component.literal(nextOrderedToSit ? "Androide: Posición mantenida." : "Androide: Siguiendo objetivo."),
            true
        );
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (this.getOwner() != null && target.getUUID().equals(this.getOwner().getUUID())) {
            return false;
        }
        if (target instanceof AndroidEntity other
            && this.getOwnerUUID() != null
            && this.getOwnerUUID().equals(other.getOwnerUUID())) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return null;
    }

    public SimpleContainer getInventory() {
        return this.inventory;
    }

    @Override
    public Component getDisplayName() {
        return this.hasCustomName() ? this.getCustomName() : Component.literal("Androide");
    }

    @Nullable
    @Override
    public ChestMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return ChestMenu.sixRows(containerId, playerInventory, this.inventory);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("OrderedToSit", this.isOrderedToSit());

        NonNullList<ItemStack> items = NonNullList.withSize(INVENTORY_SIZE, ItemStack.EMPTY);
        for (int i = 0; i < INVENTORY_SIZE; i++) {
            items.set(i, this.inventory.getItem(i));
        }
        ListTag listTag = new ListTag();
        ContainerHelper.saveAllItems(tag, items, this.registryAccess());
        tag.put("AndroidInventory", listTag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        boolean orderedToSit = tag.getBoolean("OrderedToSit");
        this.setOrderedToSit(orderedToSit);
        this.setInSittingPose(orderedToSit);

        NonNullList<ItemStack> items = NonNullList.withSize(INVENTORY_SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, this.registryAccess());
        for (int i = 0; i < INVENTORY_SIZE; i++) {
            this.inventory.setItem(i, items.get(i));
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, net.minecraft.world.damagesource.DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack stack = this.inventory.getItem(i);
            if (!stack.isEmpty()) {
                this.spawnAtLocation(stack);
            }
        }
        this.inventory.clearContent();
    }
}
