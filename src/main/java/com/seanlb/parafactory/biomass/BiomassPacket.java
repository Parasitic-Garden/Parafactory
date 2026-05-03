package com.seanlb.parafactory.biomass;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class BiomassPacket {
    public BiomassPacketType type = BiomassPacketType.ServerToClient_UpdateBiomassValue;
    public int biomassValue = -1;

    public BiomassPacket() {}

    public BiomassPacket(FriendlyByteBuf buffer) {
        this.type = buffer.readEnum(BiomassPacketType.class);
        this.biomassValue = buffer.readInt();
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeEnum(this.type);
        buffer.writeInt(this.biomassValue);
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        contextSupplier.get().enqueueWork(() -> {
            var context = contextSupplier.get();
            var direction = context.getDirection();
            var isDirectionServerToClient = direction.getReceptionSide().isClient();

            switch (this.type) {
                case ServerToClient_UpdateBiomassValue -> {
                    assert isDirectionServerToClient;
                    var player = Minecraft.getInstance().player;
                    assert player != null;
                    var capabilityOptional = player.getCapability(BiomassCapability.TYPE);
                    capabilityOptional.ifPresent(capability -> capability.biomass = this.biomassValue);
                }

                default -> { assert false; }
            }
        });
        contextSupplier.get().setPacketHandled(true);
    }

    public enum BiomassPacketType {
        ServerToClient_UpdateBiomassValue
    }
}
