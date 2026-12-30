package pw.smto.bhc.common;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.neoforged.fml.config.ModConfig.Type;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pw.smto.bhc.common.config.BHCConfig;
import pw.smto.bhc.common.config.ConfigHandler;

public class BaubleyHeartCanisters implements ModInitializer {
   public static final String MOD_ID = "bhc";
   public static final Logger LOGGER = LoggerFactory.getLogger("bhc");
   public static BHCConfig config;

   private void jsonSetup() {
      Gson gson = new GsonBuilder().setPrettyPrinting().create();
      File folder = Path.of(FabricLoader.getInstance().getConfigDir().toString(), "bhc").toFile();
      folder.mkdirs();
      File file = folder.toPath().resolve("drops.json").toFile();

      try {
         if (file.exists()) {
            config = (BHCConfig)gson.fromJson(new FileReader(file), BHCConfig.class);
            return;
         }

         config = new BHCConfig();
         config.addEntrytoMap("red", "hostile", 0.05);
         config.addEntrytoMap("yellow", "boss", 1.0);
         config.addEntrytoMap("green", "dragon", 1.0);
         config.addEntrytoMap("blue", "minecraft:warden", 1.0);
         String json = gson.toJson(config, BHCConfig.class);
         FileWriter writer = new FileWriter(file);
         writer.write(json);
         writer.flush();
         writer.close();
      } catch (IOException var6) {
         var6.printStackTrace();
      }
   }

   public void onInitialize() {
      NeoForgeConfigRegistry.INSTANCE.register("bhc", Type.COMMON, ConfigHandler.configSpec);
      NeoForgeConfigRegistry.INSTANCE.register("bhc", Type.SERVER, ConfigHandler.serverConfigSpec);
      Registry.registerAll();
      this.jsonSetup();
      EventHandler.init();
   }
}
