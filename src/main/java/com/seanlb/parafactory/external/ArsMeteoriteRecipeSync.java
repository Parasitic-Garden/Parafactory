package com.seanlb.parafactory.external;

import com.arsmeteorites.arsmeteorites.common.RecipeRegistry;
import com.arsmeteorites.arsmeteorites.common.RecipeRegistry.MeteoriteType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

// @warn: ALL FOUR CLASSES IN THIS PACKAGE are gippity. I am not bothered to spend my life on this nonsense.
// @ref:  https://github.com/Parasitic-Garden/Parasitic-Garden-additions/commit/53b355af702ae06dd583f320fcabbf7077b801b2
//
//        This should, and must be, the job of the dev(s) of Ars Meteorites, and I should not be the one responsible for fixing this.
//        It is very sad to see how software development deteriorate to the point where I, as a modpack creator, has to fix these shit...
public final class ArsMeteoriteRecipeSync {
    public static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.parse("parafactory:meteorite_recipes_sync_channel"), () -> VERSION,
            NetworkRegistry.acceptMissingOr(VERSION), NetworkRegistry.acceptMissingOr(VERSION));

    public static void register() {
        CHANNEL.messageBuilder(Snapshot.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(Snapshot::encode).decoder(Snapshot::decode)
                .consumerMainThread((snapshot, context) -> {
                    var connection = context.get().getNetworkManager();
                    if (ModList.get().isLoaded("jei")) {
                        DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                                () -> () -> ArsMeteoriteClientRecipes.accept(connection, snapshot.recipes()));
                    }
                }).add();
        MinecraftForge.EVENT_BUS.addListener(ArsMeteoriteRecipeSync::onSync);
    }

    public static void onSync(OnDatapackSyncEvent event) {
        var recipients = event.getPlayers().stream()
                .filter(player -> CHANNEL.isRemotePresent(player.connection.connection)).toList();
        if (recipients.isEmpty()) return;
        var snapshot = new Snapshot(List.copyOf(RecipeRegistry.getAllTypes()));
        for (var player : recipients) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), snapshot);
        }
    }

    public record Snapshot(List<MeteoriteType> recipes) {
        void encode(FriendlyByteBuf buf) {
            buf.writeCollection(recipes, (out, recipe) -> {
                out.writeUtf(recipe.id());
                out.writeId(BuiltInRegistries.ITEM, recipe.input());
                out.writeDouble(recipe.source());
                out.writeVarInt(recipe.model());
                out.writeId(BuiltInRegistries.ITEM, recipe.consumeitem());
                out.writeVarIntArray(Arrays.stream(recipe.meteorites()).mapToInt(BuiltInRegistries.BLOCK::getId).toArray());
                out.writeVarIntArray(recipe.weights());
                out.writeVarInt(recipe.totalWeight());
                out.writeNullable(recipe.layer(), FriendlyByteBuf::writeVarIntArray);
            });
        }

        static Snapshot decode(FriendlyByteBuf buf) {
            return new Snapshot(buf.readCollection(FriendlyByteBuf.limitValue(ArrayList::new, buf.readableBytes() / 10),
                    in -> {
                        String id = in.readUtf();
                        var input = Objects.requireNonNull(in.readById(BuiltInRegistries.ITEM));
                        double source = in.readDouble();
                        int model = in.readVarInt();
                        var catalyst = Objects.requireNonNull(in.readById(BuiltInRegistries.ITEM));
                        Block[] blocks = Arrays.stream(in.readVarIntArray())
                                .mapToObj(key -> Objects.requireNonNull(BuiltInRegistries.BLOCK.byId(key))).toArray(Block[]::new);
                        return new MeteoriteType(id, input, source, model, catalyst, blocks, in.readVarIntArray(),
                                in.readVarInt(), in.readNullable(FriendlyByteBuf::readVarIntArray));
                    }));
        }
    }
}
