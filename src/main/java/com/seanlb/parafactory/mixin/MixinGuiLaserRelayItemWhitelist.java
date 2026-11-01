package com.seanlb.parafactory.mixin;

import de.ellpeck.actuallyadditions.mod.inventory.ContainerLaserRelayItemWhitelist;
import de.ellpeck.actuallyadditions.mod.inventory.gui.AAScreen;
import de.ellpeck.actuallyadditions.mod.inventory.gui.FilterSettingsGui;
import de.ellpeck.actuallyadditions.mod.inventory.gui.GuiLaserRelayItemWhitelist;
import de.ellpeck.actuallyadditions.mod.network.PacketHandlerHelper;
import de.ellpeck.actuallyadditions.mod.tile.TileEntityLaserRelayItemAdvanced;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiLaserRelayItemWhitelist.class)  // Intentional remap = true. See MixinCothEffect.
public abstract class MixinGuiLaserRelayItemWhitelist extends AAScreen<ContainerLaserRelayItemWhitelist> {
    public MixinGuiLaserRelayItemWhitelist(ContainerLaserRelayItemWhitelist container, Inventory inventory, Component pTitle) { super(container, inventory, pTitle); throw new AssertionError(); }

    // See MixinTileEntityLaserRelayItemAdvanced notes.
    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    public void init(CallbackInfo callbackInfo) {
        super.init();
        this.leftFilter = new FilterSettingsGui(this.tile.leftFilter, this.leftPos + 3, this.topPos + 6, true, (x$0) -> {
            AbstractButton var10000 = (AbstractButton)this.addRenderableWidget(x$0);
        }, this::buttonClicked, 10);
        this.rightFilter = new FilterSettingsGui(this.tile.rightFilter, this.leftPos + 157, this.topPos + 6, true, (x$0) -> {
            AbstractButton var10000 = (AbstractButton)this.addRenderableWidget(x$0);
        }, this::buttonClicked, 20);
        this.buttonSmartWhitelistLeft = (Button)this.addRenderableWidget(Button.builder(Component.literal("S"), (button) -> PacketHandlerHelper.sendButtonPacket(this.tile, 2)).bounds(this.leftPos + 3, this.topPos + 79, 16, 16).build());
        this.buttonSmartWhitelistRight = (Button)this.addRenderableWidget(Button.builder(Component.literal("S"), (button) -> PacketHandlerHelper.sendButtonPacket(this.tile, 3)).bounds(this.leftPos + 157, this.topPos + 79, 16, 16).build());

        callbackInfo.cancel();
    }

    @Shadow private FilterSettingsGui leftFilter;
    @Shadow private FilterSettingsGui rightFilter;
    @Shadow public abstract void buttonClicked(int id);
    @Shadow private Button buttonSmartWhitelistLeft;
    @Shadow private Button buttonSmartWhitelistRight;
    @Shadow @Final private TileEntityLaserRelayItemAdvanced tile;
}
