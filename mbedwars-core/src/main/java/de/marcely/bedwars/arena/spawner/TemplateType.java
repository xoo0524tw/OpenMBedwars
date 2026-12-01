package de.marcely.bedwars.arena.spawner;

import de.marcely.bedwars.arena.spawner.Template.Asset;
import de.marcely.bedwars.arena.spawner.Template.Dependency;
import de.marcely.bedwars.arena.spawner.Template.Asset.a_;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public enum TemplateType {
   MBEDWARS,
   HYPIXEL;

   @Nullable
   public Template createTemplate() {
      switch (this) {
         case HYPIXEL:
            return Template.builder()
               .type(HYPIXEL)
               .name("HyPixel")
               .dependencies(
                  new Dependency[]{
                     new Dependency("ExtraSpecialItems", "MetallicGoat", "https://mbedwars.com/product/extra-special-items/", "add-ons/Extra-Special-Items.jar"),
                     new Dependency("Gen-Splitter", "MetallicGoat", "https://mbedwars.com/product/generator-splitter/", "add-ons/Gen-Splitter.jar"),
                     new Dependency("MBedwarsTweaks", "MetallicGoat", "https://mbedwars.com/product/metallicgoats-tweaks/", "add-ons/MBedwarsTweaks.jar"),
                     new Dependency("MB-PunchToDeposit", "Hosairis", "https://mbedwars.com/product/punch-to-deposit/", "add-ons/MB-PunchToDeposit.jar"),
                     new Dependency("PlaceholderAPI", "HelpChat", "https://spigotmc.org/resources/6245/", "../PlaceholderAPI.jar")
                  }
               )
               .assets(
                  new Asset[]{
                     new Asset("config.yml"),
                     new Asset("messages.yml", a_.MESSAGES),
                     new Asset("lobby-hotbar.yml"),
                     new Asset("hologram-lines.yml"),
                     new Asset("shop.yml"),
                     new Asset("teams.yml"),
                     new Asset("sounds.yml"),
                     new Asset("spawners.yml"),
                     new Asset("spectator-hotbar.yml"),
                     new Asset("upgrade-shop.yml"),
                     new Asset("scoreboard-lobby.yml", "scoreboard-layouts/lobby.yml"),
                     new Asset("scoreboard-ingame.yml", "scoreboard-layouts/ingame.yml"),
                     new Asset("scoreboard-ingame.yml", "scoreboard-layouts/end-lobby.yml"),
                     new Asset("scoreboard-ingame.yml", "scoreboard-layouts/spectator.yml"),
                     new Asset("extraspecialitems_config.yml", "add-ons/ExtraSpecialItems/config.yml"),
                     new Asset("gensplitter_config.yml", "add-ons/Gen-Splitter/config.yml"),
                     new Asset("tweaks_config.yml", "add-ons/MBedwarsTweaks/config.yml"),
                     new Asset("tweaks_gen-tiers.yml", "add-ons/MBedwarsTweaks/gen-tiers.yml"),
                     new Asset("tweaks_swords-tools.yml", "add-ons/MBedwarsTweaks/swords-tools.yml")
                  }
               )
               .build();
         default:
            return null;
      }
   }
}
