package com.seanlb.parafactory.keybind;

import com.mojang.blaze3d.platform.InputConstants;
import com.seanlb.parafactory.Parafactory;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.common.util.Lazy;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = Parafactory.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)  // You need to do bus = ... in order to let this thing register. Weird.
public class KeybindRegisterHandler {
    public static final Lazy<KeyMapping> KEYMAPPING_OPEN_ADAPTION_CONFIGURATION = Lazy.of(() -> new KeyMapping(
            "key.parafactory.open_adaption_configuration_screen",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_BACKSLASH,
            "key.categories.parafactory"
    ));
    public static final Lazy<KeyMapping> KEYMAPPING_HIVEMIND_TARGET = Lazy.of(() -> new KeyMapping(
            "key.parafactory.hivemind_target",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            "key.categories.parafactory"
    ));
    public static final Lazy<KeyMapping> KEYMAPPING_ATTRACT_PARASITES = Lazy.of(() -> new KeyMapping(
            "key.parafactory.attract_parasites",
            KeyConflictContext.IN_GAME,
            KeyModifier.CONTROL,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            "key.categories.parafactory"
    ));
    public static final Lazy<KeyMapping> KEYMAPPING_CONSUME_ENTITY = Lazy.of(() -> new KeyMapping(
            "key.parafactory.consume_entity",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "key.categories.parafactory"
    ));
    public static final Lazy<KeyMapping> KEYMAPPING_CLONE_INFESTED_SELF = Lazy.of(() -> new KeyMapping(
            "key.parafactory.clone_infested_self",
            KeyConflictContext.IN_GAME,
            KeyModifier.CONTROL,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "key.categories.parafactory"
    ));

    @SubscribeEvent
    public static void registerBindings(RegisterKeyMappingsEvent event) {
        event.register(KEYMAPPING_OPEN_ADAPTION_CONFIGURATION.get());
        event.register(KEYMAPPING_HIVEMIND_TARGET.get());
        event.register(KEYMAPPING_ATTRACT_PARASITES.get());
        event.register(KEYMAPPING_CONSUME_ENTITY.get());
        event.register(KEYMAPPING_CLONE_INFESTED_SELF.get());
    }
}
