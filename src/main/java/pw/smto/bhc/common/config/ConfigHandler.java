package pw.smto.bhc.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;

public class ConfigHandler {
   private static final Builder BUILDER = new Builder();
   private static final Builder SERVER_BUILDER = new Builder();
   public static final ConfigHandler.General general = new ConfigHandler.General(BUILDER);
   public static final ConfigHandler.BHCServer server = new ConfigHandler.BHCServer(SERVER_BUILDER);
   public static final ModConfigSpec configSpec = BUILDER.build();
   public static final ModConfigSpec serverConfigSpec = SERVER_BUILDER.build();

   public static class BHCServer {
      public final ConfigValue<Boolean> allowStartingHeathTweaks;
      public final ConfigValue<Integer> startingHealth;

      BHCServer(Builder builder) {
         builder.push("Server");
         this.allowStartingHeathTweaks = builder.comment("Allow Starting Health Tweaks").define("allowStartingHealthTweaks", false);
         this.startingHealth = builder.comment("Starting Health of Player (Default:20)").define("startingHealth", 20);
         builder.pop();
      }
   }

   public static class General {
      public final ConfigValue<Integer> heartStackSize;
      public final ConfigValue<Double> boneDropRate;
      public final ConfigValue<Double> echoShardDropRate;
      public final ConfigValue<Double> soulHeartReturnChance;

      General(Builder builder) {
         builder.push("General");
         this.heartStackSize = builder.comment(
               "The maximum stacksize for heart canisters, also the maximum amount of full hearts you can get per heart container type"
            )
            .define("heartStackSize", 10);
         this.boneDropRate = builder.comment("How often do wither bones Drop? (1.0 = 100 % and 0.0 means 0%)").define("boneDropRate", 0.15);
         this.echoShardDropRate = builder.comment("How often do echo shards drop from Warden? (1.0 = 100 % and 0.0 means 0%)").define("echoShardDropRate", 0.5);
         this.soulHeartReturnChance = builder.comment("Chance for the Soul Heart to return a Blue Heart Canister after being broken")
            .define("soulHeartReturnChance", 1.0);
         builder.pop();
      }
   }
}
