package com.seanlb.parafactory.mixin;

import com.google.gson.Gson;
import it.mralxart.exolith.Exolith;
import it.mralxart.exolith.config.SpaceConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.io.File;
import java.io.FileReader;
import java.nio.file.Path;

@Mixin(value = SpaceConfig.class, remap = false)
public abstract class MixinSpaceConfig {
    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite
    public static SpaceConfig loadOrCreate() {
        try {
            if (!CONFIG_DIR.toFile().exists()) {
                CONFIG_DIR.toFile().mkdirs();
            }

            SpaceConfig def = createDefaultConfig();
            if (CONFIG_FILE.exists()) {
                try (FileReader reader = new FileReader(CONFIG_FILE)) {
                    SpaceConfig cfg = (SpaceConfig)GSON.fromJson(reader, SpaceConfig.class);
                    if (cfg != null && cfg.systems != null && !cfg.systems.isEmpty()) {
//                        if (merge(cfg, def)) {  // @changed: Why?? I just want my own system... :sob:
//                            save(cfg);
//                        }

                        return cfg;
                    }
                }
            }

            save(def);
            return def;
        } catch (Exception e) {
            Exolith.LOGGER.error("Failed to load systems.json, loading defaults", e);
            return createDefaultConfig();
        }
    }

    @Shadow @Final private static Path CONFIG_DIR;
    @Shadow @Final private static File CONFIG_FILE;
    @Shadow private static SpaceConfig createDefaultConfig() { throw new UnsupportedOperationException("Implemented via mixin"); }
    @Shadow @Final private static Gson GSON;
    @Shadow private static void save(SpaceConfig cfg) { throw new UnsupportedOperationException("Implemented via mixin"); }
}
