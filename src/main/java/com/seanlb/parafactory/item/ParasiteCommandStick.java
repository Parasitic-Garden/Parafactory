package com.seanlb.parafactory.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.jetbrains.annotations.NotNull;
import org.tdddd.epca.impl.entity.IParasite;

// @note: This thing is used for precise commands.
// The other part that interferes with parasite ai is in MixinPlayer & MixinParasiteAttractionManager.
public class ParasiteCommandStick extends Item {
    public final String TAG_BOUND_PARASITES_LIST = "bound_parasites";
    public final String TAG_BOUND_PARASITES_LIST_IT = "uuid";

    public ParasiteCommandStick(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext useOnContext) {
        if (useOnContext.getLevel().isClientSide()) return InteractionResult.SUCCESS;

        var player = useOnContext.getPlayer();
        if (player == null) return InteractionResult.SUCCESS;

        var serverLevel = (ServerLevel)player.level();
        var gatherPosition = useOnContext.getClickedPos();

        var itemStack = useOnContext.getItemInHand();
        assert itemStack.is(this);
        var tag = itemStack.getTag();
        if (tag == null || !tag.contains(TAG_BOUND_PARASITES_LIST, Tag.TAG_LIST)) return InteractionResult.PASS;

        var boundParasiteUuidTagList = tag.getList(TAG_BOUND_PARASITES_LIST, Tag.TAG_COMPOUND);
        var parasiteGatherCount = 0;
        for (var it : boundParasiteUuidTagList) {
            var compoundTag = (CompoundTag)it;
            if (compoundTag == null) continue;
            var parasite = serverLevel.getEntity(compoundTag.getUUID(TAG_BOUND_PARASITES_LIST_IT));
            assert parasite instanceof IParasite;
            if (!(parasite instanceof PathfinderMob pathfinderMob)) continue;
            pathfinderMob.getNavigation().moveTo(gatherPosition.getX(), gatherPosition.getY(), gatherPosition.getZ(), 1);
            parasiteGatherCount++;
        }
        if (parasiteGatherCount == 0) player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.gather_failure"), true);
        else player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.gather_success", parasiteGatherCount), true);

        return InteractionResult.SUCCESS;
    }

    // @note: the first argument is not a pointer to the original stack, it is a copied one.
    @Override
    public @NotNull InteractionResult interactLivingEntity(@NotNull ItemStack copyStack, Player player, @NotNull LivingEntity entity, @NotNull InteractionHand hand) {
        var level = player.level();
        if (level.isClientSide()) return InteractionResult.PASS;
        if (!(player instanceof IParasite)) return InteractionResult.PASS;

        var itemStack = player.getItemInHand(hand);
        assert itemStack.is(this);

        var tag = itemStack.getTag();
        if (tag == null) {
            itemStack.addTagElement(TAG_BOUND_PARASITES_LIST, new CompoundTag());
            tag = itemStack.getTag();
        }
        assert tag.contains(TAG_BOUND_PARASITES_LIST, Tag.TAG_LIST);

        var boundParasiteUuidTagList = tag.getList(TAG_BOUND_PARASITES_LIST, Tag.TAG_COMPOUND);
        if (entity instanceof IParasite) {
            var parasiteUuid = entity.getUUID();

            if (player.isShiftKeyDown()) {  // remove a parasite from list
                if (boundParasiteUuidTagList.removeIf(t -> {
                    var compoundTag = (CompoundTag)t;
                    return compoundTag == null || (compoundTag.contains(TAG_BOUND_PARASITES_LIST_IT) && compoundTag.getUUID(TAG_BOUND_PARASITES_LIST_IT).equals(parasiteUuid));
                })) player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.clear_bound_specific", entity.getName().getString(), boundParasiteUuidTagList.size()), true);
                else player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.clear_bound_failure", entity.getName().getString(), boundParasiteUuidTagList.size()), true);
            }
            else {  // add a parasite to list
                if (boundParasiteUuidTagList.stream().anyMatch(t -> {
                    var compoundTag = (CompoundTag)t;
                    return compoundTag != null && compoundTag.contains(TAG_BOUND_PARASITES_LIST_IT) && compoundTag.getUUID(TAG_BOUND_PARASITES_LIST_IT).equals(parasiteUuid);
                })) player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.already_bound", entity.getName().getString(), boundParasiteUuidTagList.size()), true);
                else {
                    var compoundTag = new CompoundTag();
                    compoundTag.putUUID(TAG_BOUND_PARASITES_LIST_IT, parasiteUuid);
                    boundParasiteUuidTagList.add(compoundTag);
                    player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.add_bound_success", entity.getName().getString(), boundParasiteUuidTagList.size()), true);
                }
            }

            tag.put(TAG_BOUND_PARASITES_LIST, boundParasiteUuidTagList);  // @note: you need to copy this again lol.
        }
        else player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.clear_bound_failure", entity.getName().getString(), boundParasiteUuidTagList.size()), true);
//            tag.remove(TAG_BOUND_PARASITES_LIST);
//            player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.clear_bound"), true);

//            var boundParasiteUuidTagList = tag.getList(TAG_BOUND_PARASITES_LIST, Tag.TAG_COMPOUND);
//            for (var it : boundParasiteUuidTagList) {
//                var uuidHolder = (CompoundTag) it;
//                assert uuidHolder.contains(TAG_BOUND_PARASITES_LIST_IT);
//            }

        return InteractionResult.SUCCESS;
    }
}
