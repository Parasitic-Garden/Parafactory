package com.seanlb.parafactory.ability;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

// This is the only packet in this mod.
// This is a fat struct (which means that it contains everything even if some fields are not applicable).
//
// Now, we are sending everything inside the class whenever a packet is created. This is obviously not necessary.
// But it's only a couple of ints and take up way, way less space than even a short string.
// If this significantly tanks network latency, we will change ParafactoryPacket::toBytes and Parafactory::fromBytes (<init>)
// to let them send / receive different fields based on the ParafactoryPacket::Type.
public class ParafactoryPacket {
    public ParafactoryPacketType type = ParafactoryPacketType.Undefined;
    public int biomass = -1;
    public int maxBiomass = 64;

    public ParafactoryPacket() {}

    public ParafactoryPacket(FriendlyByteBuf buffer) {
        this.type = buffer.readEnum(ParafactoryPacketType.class);
        this.biomass = buffer.readInt();
        this.maxBiomass = buffer.readInt();
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeEnum(this.type);
        buffer.writeInt(this.biomass);
        buffer.writeInt(this.maxBiomass);
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        contextSupplier.get().enqueueWork(() -> {
            var context = contextSupplier.get();
            var direction = context.getDirection();
            var isDirectionServerToClient = direction.getReceptionSide().isClient();

            switch (this.type) {
                case ServerToClient_Initialize: {
                    assert isDirectionServerToClient;
                    var player = Minecraft.getInstance().player;
                    assert player != null;
                    var capabilityOptional = player.getCapability(BiomassCapability.TYPE);
                    capabilityOptional.ifPresent(capability ->
                    {
                        capability.biomass = this.biomass;
                        capability.maxBiomass = this.maxBiomass;
                    });
                    break;
                }

                case ServerToClient_UpdateBiomass: {
                    assert isDirectionServerToClient;
                    var player = Minecraft.getInstance().player;
                    assert player != null;
                    var capabilityOptional = player.getCapability(BiomassCapability.TYPE);
                    capabilityOptional.ifPresent(capability -> capability.biomass = this.biomass);
                    break;
                }

                case ServerToClient_UpdateMaxBiomass: {
                    assert isDirectionServerToClient;
                    var player = Minecraft.getInstance().player;
                    assert player != null;
                    var capabilityOptional = player.getCapability(BiomassCapability.TYPE);
                    capabilityOptional.ifPresent(capability -> capability.maxBiomass = this.maxBiomass);
                    break;
                }

                case Undefined: default: { assert false; }
            }
        });
        contextSupplier.get().setPacketHandled(true);
    }

    public enum ParafactoryPacketType {
        Undefined,

        ServerToClient_Initialize,  // @note: We don't really need this? Can't we spam small packets?

        ServerToClient_UpdateBiomass,
        ServerToClient_UpdateMaxBiomass,
    }
}
