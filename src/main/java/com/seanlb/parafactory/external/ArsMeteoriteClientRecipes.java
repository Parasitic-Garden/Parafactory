package com.seanlb.parafactory.external;

import com.arsmeteorites.arsmeteorites.common.RecipeRegistry.MeteoriteType;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.Connection;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = Parafactory.MODID, value = Dist.CLIENT)
public class ArsMeteoriteClientRecipes {
    public static Connection snapshotConnection;
    public static List<MeteoriteType> snapshot = List.of();
    public static Consumer<List<MeteoriteType>> listener;

    public static void accept(Connection connection, List<MeteoriteType> recipes) {
        ClientPacketListener current = Minecraft.getInstance().getConnection();
        if (!connection.isConnected()) return;
        if (current != null && current.getConnection() != connection) return;

        snapshotConnection = connection;
        snapshot = List.copyOf(recipes);
        if (listener != null) currentSnapshot().ifPresent(listener);
    }

    public static Optional<List<MeteoriteType>> currentSnapshot() {
        ClientPacketListener current = Minecraft.getInstance().getConnection();
        return current != null && current.getConnection() == snapshotConnection
                ? Optional.of(snapshot) : Optional.empty();
    }

    static Runnable subscribe(Consumer<List<MeteoriteType>> updates) {
        currentSnapshot().ifPresent(updates);
        listener = updates;
        return () -> {
            if (listener == updates) listener = null;
        };
    }

    @SubscribeEvent
    public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        if (event.getConnection() == snapshotConnection && listener != null) {
            listener.accept(snapshot);
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        if (snapshotConnection == null || event.getConnection() != snapshotConnection) return;
        snapshotConnection = null;
        snapshot = List.of();
        if (listener != null) listener.accept(snapshot);
    }
}
