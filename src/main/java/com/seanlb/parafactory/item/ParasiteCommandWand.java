package com.seanlb.parafactory.item;

import com.seanlb.parafactory.Config;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.tdddd.epca.impl.overworld.registry.entities.IParasite;
import org.tdddd.epca.impl.overworld.registry.entities.entity.link.StageIBeckon;
import org.tdddd.epca.impl.overworld.registry.entities.entity.link.StageIIBeckon;

// Used for precise coordination of parasites. Parasite helping player code belong to Mixin and event handlers.
//
// This is also referenced in PlayerParasiticAbilityEventHandler::onAttackEntity.
public class ParasiteCommandWand extends Item {
    public static final String TAG_BOUND_PARASITES_LIST = "bound_parasites";
    public static final String TAG_BOUND_PARASITES_LIST_IT = "uuid";

    public ParasiteCommandWand(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext useOnContext) {
        if (useOnContext.getLevel().isClientSide()) return InteractionResult.SUCCESS;

        var player = useOnContext.getPlayer();
        if (player == null) return InteractionResult.SUCCESS;
        assert player instanceof IParasite;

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
            if (parasite == null) continue;
            assert parasite instanceof IParasite;
            if (!(parasite instanceof PathfinderMob pathfinderMob)) continue;
            pathfinderMob.getNavigation().moveTo(gatherPosition.getX(), gatherPosition.getY(), gatherPosition.getZ(), Config.parasiteHelpPlayerMoveSpeed);
            parasiteGatherCount++;
        }
        if (parasiteGatherCount == 0) player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.gather_failure"), true);
        else player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.gather_success", parasiteGatherCount), true);

        serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS);

        return InteractionResult.SUCCESS;
    }

    @Override
    public @NotNull InteractionResult interactLivingEntity(@NotNull ItemStack copyStack, Player player, @NotNull LivingEntity entity, @NotNull InteractionHand hand) {
        var level = player.level();
        if (level.isClientSide()) return InteractionResult.PASS;
        assert player instanceof IParasite;

        var itemStack = player.getItemInHand(hand);  // The first argument is not a pointer to the original stack, it is a copied one.
        assert itemStack.is(this);

        if (entity instanceof StageIBeckon || entity instanceof StageIIBeckon) {
            // This is a 2-bit data. Default is 0b00.
            // value & 0b10 == 0 -> parasite spawning.
            // value & 0b01 == 0 -> block conversion.
            var configurationData = entity.getPersistentData().contains("parafactory_beckon_configuration") ? entity.getPersistentData().getInt("parafactory_beckon_configuration") : 0;
            configurationData++;
            configurationData %= 0b100;
            entity.getPersistentData().putInt("parafactory_beckon_configuration", configurationData);

            player.displayClientMessage(Component.translatable("message.parafactory.beckon_configuration_" + configurationData), true);
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS);
            return InteractionResult.SUCCESS;
        }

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
            else {                          // add a parasite to list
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
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS);

            tag.put(TAG_BOUND_PARASITES_LIST, boundParasiteUuidTagList);  // tag is not a pointer. It's a deep copy.
        }
        else player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.add_bound_failure", entity.getName().getString(), boundParasiteUuidTagList.size()), true);

        return InteractionResult.SUCCESS;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        assert player instanceof IParasite;
        var itemStack = player.getItemInHand(hand);
        assert itemStack.is(this);
        if (level.isClientSide()) return InteractionResultHolder.success(itemStack);

        if (player.isShiftKeyDown()) {  // remove all parasites from list
            var tag = itemStack.getTag();
            if (tag != null) tag.remove(TAG_BOUND_PARASITES_LIST);
            player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.clear_bound_all"), true);
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS);

            return InteractionResultHolder.consume(itemStack);
        }

        return super.use(level, player, hand);
    }
}
