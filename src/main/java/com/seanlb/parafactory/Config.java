package com.seanlb.parafactory;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Forge's config APIs
@Mod.EventBusSubscriber(modid = Parafactory.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config
{
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue PARASITE_MUTUAL_HELP_EVOLUTION_STAGE = BUILDER
            .comment("At what evolution stage should parasites begin helping each other if one is hurt? (Inclusive)")
            .defineInRange("epca-options.parasiteMutualHelpEvolutionStage", 1, -114514, 114514);
    public static int parasiteMutualHelpEvolutionStage;

    public static final ForgeConfigSpec.IntValue CONFIGURATION_SPEC_ATTRACT_PARASITES_EVOLUTION_STAGE = BUILDER
            .comment("At what evolution stage are parasites able to follow player? (Inclusive)")
            .defineInRange("epca-options.attractParasitesEvolutionStage", 2, -114514, 114514);
    public static int attractParasitesEvolutionStage;

    public static final ForgeConfigSpec.IntValue CONFIGURATION_SPEC_PLAYER_COTH_SPREAD_EVOLUTION_STAGE = BUILDER
            .comment("At what evolution stage can the player spread Call of the Hive effect? (Inclusive)")
            .defineInRange("epca-options.playerCothSpreadEvolutionStage", 1, -114514, 114514);
    public static int playerCothSpreadEvolutionStage;

    public static final ForgeConfigSpec.IntValue CONFIGURATION_SPEC_PLAYER_HEAL_PARASITES_EVOLUTION_STAGE = BUILDER
            .comment("At what evolution stage can the player heal nearby parasites in 6-block radius? (Inclusive)")
            .defineInRange("epca-options.playerHealParasitesEvolutionStage", 7, -114514, 114514);
    public static int playerHealParasitesEvolutionStage;



    public static final ForgeConfigSpec.IntValue CONFIGURATION_SPEC_PARASITE_HELP_PLAYER_RADIUS = BUILDER
            .comment("Parasites from how far away should be called to help the player if the player is attacked / the player attacks a mob?")
            .defineInRange("epca-options.parasiteHelpPlayerRadius", 32, 0, Integer.MAX_VALUE);
    public static int parasiteHelpPlayerRadius;

    public static final ForgeConfigSpec.DoubleValue CONFIGURATION_SPEC_PARASITE_HELP_MOVE_SPEED = BUILDER
            .comment("How fast should parasites move when they are coming to help the player?")
            .defineInRange("epca-options.parasiteHelpPlayerMoveSpeed", 1.5, 0, Double.MAX_VALUE);
    public static double parasiteHelpPlayerMoveSpeed;

    public static final ForgeConfigSpec.IntValue CONFIGURATION_SPEC_PARASITE_COMMAND_STICK_PRIORITY = BUILDER
            .comment("How much priority should be given to the parasites when the parasite command stick is used?")
            .defineInRange("epca-options.commandStickPriority", 2, Integer.MIN_VALUE, Integer.MAX_VALUE);
    public static int parasiteCommandStickPriority;



    public static final ForgeConfigSpec.IntValue CONFIGURATION_SPEC_BECKON_BIOMASS_SHARE = BUILDER
            .comment("How much biomass does the player have to share with a beckon for it to spawn parasites immediately?")
            .defineInRange("epca-options.beckonBiomassShare", 300, Integer.MIN_VALUE, Integer.MAX_VALUE);
    public static int beckonBiomassShare;
    public static final ForgeConfigSpec.IntValue CONFIGURATION_SPEC_CLONE_INFESTED_SELF_BIOMASS_COST = BUILDER
            .comment("How much biomass does an infested player clone cost?")
            .defineInRange("epca-options.cloneInfestedSelfBiomassCost", 1000, Integer.MIN_VALUE, Integer.MAX_VALUE);
    public static int cloneInfestedSelfBiomassCost;



    @SubscribeEvent
    public static void onLoad(final ModConfigEvent event)
    {
        parasiteMutualHelpEvolutionStage = PARASITE_MUTUAL_HELP_EVOLUTION_STAGE.get();
        attractParasitesEvolutionStage = CONFIGURATION_SPEC_ATTRACT_PARASITES_EVOLUTION_STAGE.get();
        playerCothSpreadEvolutionStage = CONFIGURATION_SPEC_PLAYER_COTH_SPREAD_EVOLUTION_STAGE.get();
        playerHealParasitesEvolutionStage = CONFIGURATION_SPEC_PLAYER_HEAL_PARASITES_EVOLUTION_STAGE.get();

        parasiteHelpPlayerRadius = CONFIGURATION_SPEC_PARASITE_HELP_PLAYER_RADIUS.get();
        parasiteCommandStickPriority = CONFIGURATION_SPEC_PARASITE_COMMAND_STICK_PRIORITY.get();
        parasiteHelpPlayerMoveSpeed = CONFIGURATION_SPEC_PARASITE_HELP_MOVE_SPEED.get();

        beckonBiomassShare = CONFIGURATION_SPEC_BECKON_BIOMASS_SHARE.get();
        cloneInfestedSelfBiomassCost = CONFIGURATION_SPEC_CLONE_INFESTED_SELF_BIOMASS_COST.get();
    }


    public static final ForgeConfigSpec SPEC = BUILDER.build();
}
