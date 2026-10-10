package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.Parafactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;



// This mixin exists because exolith & ethecore is trying to load a class with client-only references on server.
// BAD!!!

// @gippity
@Mixin(
        value = it.mralxart.ethecore.systems.network.Networking.class,
        remap = false
)
public abstract class MixinNetworking {

    @Redirect(
            method = "lambda$init$6",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/lang/Class;forName(Ljava/lang/String;)Ljava/lang/Class;"
            ),
            require = 1,
            remap = false
    )
    private static Class<?> parafactory$skipParticlePacket(String className)
            throws ClassNotFoundException {
        Parafactory.LOGGER.info("Exolith is trying to load a class with name {}", className);

        if (className.equals("it.mralxart.exolith.networking.packets.ParticlePacket")
                || className.equals("it.mralxart.exolith.networking.packets.SyncOrbitalDataPacket")) {
            // Object does not implement IPacket, so Ethecore skips registration.
            return Object.class;
        }

        return Class.forName(className);
    }
}