package com.seanlb.parafactory.ability;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

// This is the only packet in this mod.
// This is a fat struct (which means that it contains everything even if some fields are not applicable).
//
// Now, we are allocating memory for & sending/receiving everything inside the class whenever a packet is created. This is obviously not necessary.
// If this significantly tanks network latency, we will change ParafactoryPacket::toBytes and Parafactory::fromBytes (<init>)
// to let them send / receive different fields based on the ParafactoryPacket::Type.
public class ParafactoryPacket {
    public ParafactoryPacketType type = ParafactoryPacketType.Undefined;
    public int biomass = -1;
    public int maxBiomass = 64;
    public Map<ResourceLocation, Float> damageAdaption = new HashMap<ResourceLocation, Float>();

    public ParafactoryPacket() {}

    public ParafactoryPacket(FriendlyByteBuf buffer) {
        this.type = buffer.readEnum(ParafactoryPacketType.class);
        this.biomass = buffer.readInt();
        this.maxBiomass = buffer.readInt();

        var damageAdaptionEntryCount = buffer.readInt();
        for (int i = 0; i < damageAdaptionEntryCount; i++) this.damageAdaption.put(buffer.readResourceLocation(), buffer.readFloat());
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeEnum(this.type);
        buffer.writeInt(this.biomass);
        buffer.writeInt(this.maxBiomass);

        buffer.writeInt(this.damageAdaption.size());
        for (var it : this.damageAdaption.entrySet()) {
            buffer.writeResourceLocation(it.getKey());
            buffer.writeFloat(it.getValue());
        }
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        contextSupplier.get().enqueueWork(() -> {
            var context = contextSupplier.get();
            var direction = context.getDirection();
            var isDirectionServerToClient = direction.getReceptionSide().isClient();

            switch (this.type) {
                case ServerToClient_Initialize: {  // remember to edit PlayerEventHandler::onPlayerLoggedIn.
                    assert isDirectionServerToClient;
                    var player = Minecraft.getInstance().player;
                    assert player != null;
                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                    capabilityOptional.ifPresent(capability ->
                    {
                        capability.biomass = this.biomass;
                        capability.maxBiomass = this.maxBiomass;
                        capability.damageAdaption = this.damageAdaption;
                    });
                    break;
                }

                case ServerToClient_UpdateBiomass: {
                    assert isDirectionServerToClient;
                    var player = Minecraft.getInstance().player;
                    assert player != null;
                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                    capabilityOptional.ifPresent(capability -> capability.biomass = this.biomass);
                    break;
                }

                case ServerToClient_UpdateMaxBiomass: {
                    assert isDirectionServerToClient;
                    var player = Minecraft.getInstance().player;
                    assert player != null;
                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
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
