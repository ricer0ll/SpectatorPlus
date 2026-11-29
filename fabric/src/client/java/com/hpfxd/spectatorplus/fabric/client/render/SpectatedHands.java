package com.hpfxd.spectatorplus.fabric.client.render;

import com.hpfxd.spectatorplus.fabric.client.SpectatorClientMod;
import com.hpfxd.spectatorplus.fabric.client.mixin.LivingEntityAccessor;
import com.hpfxd.spectatorplus.fabric.client.util.SpecUtil;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState.HandRenderSelection;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * First-person hand state for the player being spectated.
 * <p>
 * Vanilla keeps this state in {@code LocalPlayer.firstPersonHandsAndItems()} and only ever extracts it for the local
 * player. This class mirrors {@link net.minecraft.client.player.FirstPersonHandsAndItems} for an arbitrary
 * {@link AbstractClientPlayer}, and additionally tracks view bobbing and hand sway, which vanilla only updates for the
 * local player.
 * <p>
 * Each frame, {@link #extract} builds a complete {@link PlayerRenderState} for the spectated player and attaches it to
 * vanilla's state under {@link #SPECTATED_PLAYER_STATE}. The hand renderer then draws it in place of the local
 * player's state, so the skin, sleeves, invisibility, main arm, swing and lighting all come from the spectated player.
 */
public final class SpectatedHands {
    public static final RenderStateDataKey<PlayerRenderState> SPECTATED_PLAYER_STATE = RenderStateDataKey.create(() -> "spectatorplus:spectated_player");

    private static final PlayerRenderState RENDER_STATE = new PlayerRenderState();

    private static @Nullable AbstractClientPlayer spectated;

    // Equip animation (see FirstPersonHandsAndItems)
    private static ItemStack mainHandItem = ItemStack.EMPTY;
    private static ItemStack offHandItem = ItemStack.EMPTY;
    private static float mainHandHeight;
    private static float oMainHandHeight;
    private static float offHandHeight;
    private static float oOffHandHeight;

    // View bobbing (see ClientAvatarState). Remote players never accumulate walk distance.
    private static float walkDist;
    private static float walkDistO;
    private static float bob;
    private static float bobO;

    // Hand sway (see LocalPlayer.xBob/yBob)
    private static float xBob;
    private static float yBob;
    private static float xBobO;
    private static float yBobO;

    private SpectatedHands() {
    }

    public static void tick(Minecraft minecraft) {
        final AbstractClientPlayer player = SpecUtil.getCameraPlayer(minecraft);
        if (player == null) {
            spectated = null;
            walkDist = walkDistO = bob = bobO = xBob = yBob = xBobO = yBobO = 0;
            return;
        }

        tickBobbing(player);
        tickEquipAnimation(minecraft, player);
    }

    private static void tickBobbing(AbstractClientPlayer player) {
        // get horizontal distance between current and last pos
        final Vec3 pos = player.position().with(Direction.Axis.Y, 0);
        final Vec3 posO = player.getPosition(0F).with(Direction.Axis.Y, 0);
        final float deltaMovement = (float) posO.distanceTo(pos);

        walkDistO = walkDist;
        walkDist += deltaMovement * 0.6F;

        bobO = bob;
        if (player.isPassenger() || !player.onGround() || player.isDeadOrDying() || player.isSwimming()) {
            bob = 0.0F;
        } else {
            bob += (Math.min(0.1F, deltaMovement) - bob) * 0.4F;
        }

        yBobO = yBob;
        xBobO = xBob;
        xBob += Mth.degreesDifference(xBob, player.getXRot()) * 0.5F;
        yBob += Mth.degreesDifference(yBob, player.getYRot()) * 0.5F;
    }

    private static void tickEquipAnimation(Minecraft minecraft, AbstractClientPlayer player) {
        final ItemStack nextMainHand = player.getMainHandItem();
        final ItemStack nextOffHand = player.getOffhandItem();

        if (spectated != player) {
            if (spectated != null && spectated.getUUID().equals(player.getUUID())) {
                // The same player was re-created on the client, which happens when the server untracks and re-tracks
                // them after a long-distance teleport. The new entity's attack and item swap tickers start at 0, which
                // would lower their hands as if they had just swapped items, and the hands stay down for as long as
                // the new entity isn't ticked. Carry the tickers over so the hands stay as they were.
                final LivingEntityAccessor oldEntity = (LivingEntityAccessor) spectated;
                final LivingEntityAccessor newEntity = (LivingEntityAccessor) player;
                newEntity.setAttackStrengthTicker(oldEntity.getAttackStrengthTicker());
                newEntity.setItemSwapTicker(oldEntity.getItemSwapTicker());
            }

            // First tick of spectating a new player: show their items fully raised without an equip animation
            spectated = player;
            mainHandItem = nextMainHand;
            offHandItem = nextOffHand;
            mainHandHeight = oMainHandHeight = 1F;
            offHandHeight = oOffHandHeight = 1F;
            return;
        }

        oMainHandHeight = mainHandHeight;
        oOffHandHeight = offHandHeight;

        if (shouldInstantlyReplaceVisibleItem(minecraft, mainHandItem, nextMainHand)) {
            mainHandItem = nextMainHand;
        }

        if (shouldInstantlyReplaceVisibleItem(minecraft, offHandItem, nextOffHand)) {
            offHandItem = nextOffHand;
        }

        final float swapScale = player.getItemSwapScale(1.0F);
        final float mainHandTargetHeight = mainHandItem != nextMainHand ? 0.0F : swapScale * swapScale * swapScale;
        final float offHandTargetHeight = offHandItem != nextOffHand ? 0.0F : 1.0F;
        mainHandHeight += Mth.clamp(mainHandTargetHeight - mainHandHeight, -0.4F, 0.4F);
        offHandHeight += Mth.clamp(offHandTargetHeight - offHandHeight, -0.4F, 0.4F);

        if (mainHandHeight < 0.1F) {
            mainHandItem = nextMainHand;
        }

        if (offHandHeight < 0.1F) {
            offHandItem = nextOffHand;
        }
    }

    private static boolean shouldInstantlyReplaceVisibleItem(Minecraft minecraft, ItemStack currentlyVisible, ItemStack expected) {
        return ItemStack.matchesIgnoringComponents(currentlyVisible, expected, DataComponentType::ignoreSwapAnimation)
                || !minecraft.getItemModelResolver().shouldPlaySwapAnimation(expected);
    }

    /**
     * Called at the end of vanilla's player state extraction. Attaches the spectated player's state to
     * {@code vanillaState}, or clears it if the spectated player's hands should not be rendered.
     */
    public static void extract(Minecraft minecraft, DeltaTracker deltaTracker, PlayerRenderState vanillaState) {
        vanillaState.setData(SPECTATED_PLAYER_STATE, extractSpectated(minecraft, deltaTracker));
    }

    private static @Nullable PlayerRenderState extractSpectated(Minecraft minecraft, DeltaTracker deltaTracker) {
        final AbstractClientPlayer player = SpecUtil.getCameraPlayer(minecraft);
        if (!SpectatorClientMod.config.renderArms || player == null || player != spectated || player.isSpectator() || minecraft.level == null) {
            return null;
        }

        final float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(!minecraft.level.tickRateManager().isEntityFrozen(player));
        if (!(minecraft.getEntityRenderDispatcher().extractEntity(player, partialTicks) instanceof final AvatarRenderState avatarRenderState)) {
            return null;
        }

        RENDER_STATE.reset();
        RENDER_STATE.hasPlayer = true;
        RENDER_STATE.avatarRenderState = avatarRenderState;
        extractHands(minecraft, player, partialTicks, RENDER_STATE.firstPersonHandsAndItems);
        return RENDER_STATE;
    }

    private static void extractHands(Minecraft minecraft, AbstractClientPlayer player, float partialTicks, FirstPersonHandsAndItemsRenderState state) {
        final LivingEntity.SwingDescription currentSwing = player.getCurrentSwing();
        state.attackHand = currentSwing == null ? InteractionHand.MAIN_HAND : currentSwing.hand();
        state.viewXRot = player.getViewXRot(partialTicks);
        state.viewYRot = player.getViewYRot(partialTicks);
        state.xBob = Mth.lerp(partialTicks, xBobO, xBob);
        state.yBob = Mth.lerp(partialTicks, yBobO, yBob);
        state.isScoping = player.isScoping();
        state.useItemRemainingTicks = player.getUseItemRemainingTicks();
        state.handRenderSelection = evaluateWhichHandsToRender(player);
        state.mainHandItem = mainHandItem;
        state.offHandItem = offHandItem;
        state.mainHandHeight = mainHandHeight;
        state.oldMainHandHeight = oMainHandHeight;
        state.offHandHeight = offHandHeight;
        state.oldOffHandHeight = oOffHandHeight;

        final boolean isMainHandRight = player.getMainArm() == HumanoidArm.RIGHT;
        final ItemDisplayContext mainHandDisplayContext = isMainHandRight ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        final ItemDisplayContext offHandDisplayContext = isMainHandRight ? ItemDisplayContext.FIRST_PERSON_LEFT_HAND : ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        minecraft.getItemModelResolver().updateForTopItem(state.mainHandRenderState, state.mainHandItem, mainHandDisplayContext, player.level(), player, player.getId() + mainHandDisplayContext.ordinal());
        minecraft.getItemModelResolver().updateForTopItem(state.offHandRenderState, state.offHandItem, offHandDisplayContext, player.level(), player, player.getId() + offHandDisplayContext.ordinal());

        state.mainHandUseDuration = state.mainHandItem.getUseDuration(player);
        state.offHandUseDuration = state.offHandItem.getUseDuration(player);
        state.mainHandChargeDuration = CrossbowItem.getChargeDuration(state.mainHandItem, player);
        state.offHandChargeDuration = CrossbowItem.getChargeDuration(state.offHandItem, player);
        state.mainHandSwapScale = minecraft.getItemModelResolver().swapAnimationScale(state.mainHandItem);
        state.offHandSwapScale = minecraft.getItemModelResolver().swapAnimationScale(state.offHandItem);
        state.hasMainHandMapData = extractMapRenderState(minecraft, player, state.mainHandItem, state.mainHandMapRenderState);
        state.hasOffHandMapData = extractMapRenderState(minecraft, player, state.offHandItem, state.offHandMapRenderState);
    }

    private static boolean extractMapRenderState(Minecraft minecraft, AbstractClientPlayer player, ItemStack stack, MapRenderState state) {
        final MapId mapId = stack.get(DataComponents.MAP_ID);
        final MapItemSavedData mapData = mapId == null ? null : MapItem.getSavedData(mapId, player.level());
        if (mapData == null) {
            return false;
        }

        minecraft.getMapRenderer().extractRenderState(mapId, mapData, state);
        return true;
    }

    /**
     * Copy of {@code FirstPersonHandsAndItems#evaluateWhichHandsToRender}, which only accepts a {@code LocalPlayer}.
     */
    private static HandRenderSelection evaluateWhichHandsToRender(AbstractClientPlayer player) {
        final ItemStack mainHand = player.getMainHandItem();
        final ItemStack offHand = player.getOffhandItem();
        final boolean holdsBow = mainHand.is(Items.BOW) || offHand.is(Items.BOW);
        final boolean holdsCrossbow = mainHand.is(Items.CROSSBOW) || offHand.is(Items.CROSSBOW);

        if (!holdsBow && !holdsCrossbow) {
            return HandRenderSelection.RENDER_BOTH_HANDS;
        } else if (!player.isUsingItem()) {
            return isChargedCrossbow(mainHand) ? HandRenderSelection.RENDER_MAIN_HAND_ONLY : HandRenderSelection.RENDER_BOTH_HANDS;
        }

        final ItemStack usedItem = player.getUseItem();
        final InteractionHand usedHand = player.getUsedItemHand();
        if (!usedItem.is(Items.BOW) && !usedItem.is(Items.CROSSBOW)) {
            return usedHand == InteractionHand.MAIN_HAND && isChargedCrossbow(offHand)
                    ? HandRenderSelection.RENDER_MAIN_HAND_ONLY
                    : HandRenderSelection.RENDER_BOTH_HANDS;
        }

        return HandRenderSelection.onlyForHand(usedHand);
    }

    private static boolean isChargedCrossbow(ItemStack stack) {
        return stack.is(Items.CROSSBOW) && CrossbowItem.isCharged(stack);
    }

    public static float getBackwardsInterpolatedWalkDistance(float partialTicks) {
        return -(walkDist + (walkDist - walkDistO) * partialTicks);
    }

    public static float getInterpolatedBob(float partialTicks) {
        return Mth.lerp(partialTicks, bobO, bob);
    }
}
