package com.nyctos.nyctcom.item;

import com.nyctos.nyctcom.entity.AndroidEntity;
import com.nyctos.nyctcom.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class AndroidCapsuleItem extends Item {

    private static final String STORED_ANDROID_TAG = "StoredAndroidData";
    private static final String STORED_NAME_TAG = "StoredAndroidName";

    public AndroidCapsuleItem(Properties properties) {
        super(properties);
    }

    public static boolean hasStoredAndroid(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        return customData != null && customData.copyTag().contains(STORED_ANDROID_TAG);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof AndroidEntity android)) {
            return InteractionResult.PASS;
        }

        if (!player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        if (player.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (!android.isTame() || !android.isOwnedBy(player)) {
            player.displayClientMessage(Component.literal("Este androide no te pertenece."), true);
            return InteractionResult.FAIL;
        }

        if (hasStoredAndroid(stack)) {
            player.displayClientMessage(Component.literal("La cápsula ya contiene un androide."), true);
            return InteractionResult.FAIL;
        }

        CompoundTag entityNbt = new CompoundTag();
        android.saveWithoutId(entityNbt);
        entityNbt.remove("UUID");
        entityNbt.remove("Pos");
        entityNbt.remove("Motion");
        entityNbt.remove("Rotation");

        CompoundTag itemTag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        itemTag.put(STORED_ANDROID_TAG, entityNbt);
        itemTag.putString(STORED_NAME_TAG, android.getDisplayName().getString());

        ItemStack targetStack = stack.getCount() > 1 ? stack.split(1) : stack;
        targetStack.set(DataComponents.CUSTOM_DATA, CustomData.of(itemTag));

        if (targetStack != stack && !player.getInventory().add(targetStack)) {
            player.drop(targetStack, false);
        }

        android.discard();

        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(
                null,
                player.blockPosition(),
                SoundEvents.BEACON_ACTIVATE,
                SoundSource.PLAYERS,
                0.8F,
                1.5F
            );
        }
        player.gameEvent(GameEvent.ENTITY_DISMOUNT, player);
        player.displayClientMessage(Component.literal("Androide almacenado en la cápsula."), true);

        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockPos clickedPos = context.getClickedPos();
        Direction clickedFace = context.getClickedFace();
        BlockPos spawnPos = level.getBlockState(clickedPos).getCollisionShape(level, clickedPos).isEmpty()
            ? clickedPos
            : clickedPos.relative(clickedFace);

        Vec3 exactPos = Vec3.atBottomCenterOf(spawnPos);

        if (level instanceof ServerLevel serverLevel) {
            AndroidEntity android = ModEntities.ANDROID.get().create(serverLevel);
            if (android == null) {
                return InteractionResult.FAIL;
            }

            if (hasStoredAndroid(stack)) {
                CompoundTag itemTag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
                CompoundTag entityNbt = itemTag.getCompound(STORED_ANDROID_TAG);

                android.load(entityNbt);
                android.moveTo(exactPos.x, exactPos.y, exactPos.z, player != null ? player.getYRot() : 0.0F, 0.0F);
                android.setYHeadRot(android.getYRot());
                android.setYBodyRot(android.getYRot());
                android.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(spawnPos), MobSpawnType.TRIGGERED, null);
                serverLevel.addFreshEntity(android);

                itemTag.remove(STORED_ANDROID_TAG);
                itemTag.remove(STORED_NAME_TAG);
                if (itemTag.isEmpty()) {
                    stack.remove(DataComponents.CUSTOM_DATA);
                } else {
                    stack.set(DataComponents.CUSTOM_DATA, CustomData.of(itemTag));
                }

                if (player != null) {
                    player.displayClientMessage(Component.literal("Androide desplegado."), true);
                }
            } else {
                android.moveTo(exactPos.x, exactPos.y, exactPos.z, player != null ? player.getYRot() : 0.0F, 0.0F);
                android.setYHeadRot(android.getYRot());
                android.setYBodyRot(android.getYRot());
                android.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(spawnPos), MobSpawnType.MOB_SUMMONED, null);
                if (player != null) {
                    android.tame(player);
                    player.displayClientMessage(Component.literal("Nuevo androide ensamblado y vinculado."), true);
                }
                serverLevel.addFreshEntity(android);

                if (player != null && !player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }

            serverLevel.playSound(null, spawnPos, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8F, 1.2F);
            level.gameEvent(player, GameEvent.ENTITY_PLACE, spawnPos);
        }

        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext tooltipContext, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if (hasStoredAndroid(stack)) {
            CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            String storedName = tag.getString(STORED_NAME_TAG);
            String label = storedName.isEmpty() ? "Androide" : storedName;
            tooltipComponents.add(Component.literal("Contiene: " + label).withStyle(ChatFormatting.AQUA));
            tooltipComponents.add(Component.literal("Clic derecho en bloque para desplegar").withStyle(ChatFormatting.GRAY));
        } else {
            tooltipComponents.add(Component.literal("Cápsula vacía").withStyle(ChatFormatting.DARK_GRAY));
            tooltipComponents.add(Component.literal("Shift + Clic derecho en tu androide para guardar").withStyle(ChatFormatting.GRAY));
        }
    }
}
