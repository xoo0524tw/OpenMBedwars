package de.marcely.bedwars.hologram;

import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramEquipment.Slot;
import de.marcely.bedwars.api.world.hologram.skin.EquippableSkin;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.Skin;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;
import java.util.Map.Entry;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.arena.stats.RankingCalculator;
import de.marcely.bedwars.compat.material.MItemStack;
import de.marcely.bedwars.compat.material.MMaterial;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.game.HologramLinesConfig;
import de.marcely.bedwars.config.SkullTexture;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.hook.placeholder.stats.PlaceholderReplacerStats;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.hologram.packet.PacketHologramController;
import de.marcely.bedwars.hologram.packet.PacketHologramFactory;
import de.marcely.bedwars.hologram.packet.PacketHologramType;

public final class RankingStatueController extends PacketHologramController implements de.marcely.bedwars.api.world.hologram.controller.RankingStatueController {
   private int place = 1;
   private Hologram labelHologram;

   @Override
   public HologramControllerType getType() {
      return HologramControllerType.RANKING_STATUE;
   }

   @Override
   public void handleInteract(Player var1) {
      PlayerStats var2 = RankingCalculator.TOP_STATS[this.place - 1];
      String var3 = RankingCalculator.TOP_NAMES[this.place - 1];
      if (var2 != null) {
         SubCommand var4 = Service.baseCommandExecutor.getCommandsCollection().getCommand("stats");
         if (var4 != null && var3 != null) {
            var4.getHandler().onFire(var1, "/mbedwars stats [player]", new String[]{var3});
         }
      }
   }

   @Override
   public void applyProperties() {
      if (this.getHologramImpl().getSkinImpl() instanceof EquippableSkin) {
         EquippableSkin var1 = (EquippableSkin)this.getHologramImpl().getSkinImpl();

         for (Entry var3 : this.getArmorForPlace().entrySet()) {
            var1.getEquipment().setItem((Slot)var3.getKey(), (ItemStack)var3.getValue());
         }

         PlayerStats var4 = RankingCalculator.TOP_STATS[this.place - 1];
         if (var4 == null) {
            var1.getEquipment().setItem(Slot.HELMET, SkullTexture.DARK_QUESTIONMARK.createItemStack());
            this.updateEmptyLines();
         } else {
            this.updateLinesForPlayer(RankingCalculator.TOP_NAMES[this.place - 1], var4);
            Service.skinFetcher.fetchAsync(Either.left(var4.getPlayerUUID()), var2 -> {
               if (var2.isPresent()) {
                  ItemStack var3x = MItemStack.create(MMaterial.PLAYER_HEAD_ITEM);
                  SkullMeta var4x = (SkullMeta)var3x.getItemMeta();
                  Version.getHandler().setSkullTexture(var4x, ((Skin)var2.get()).getTexture(), var4.getPlayerUUID());
                  var3x.setItemMeta(var4x);
                  var1.getEquipment().setItem(Slot.HELMET, var3x);
               } else {
                  var1.getEquipment().setItem(Slot.HELMET, SkullTexture.IRON_STEVE.createItemStack());
               }
            });
         }
      }
   }

   @Override
   public void onRemove() {
      if (this.labelHologram != null) {
         this.labelHologram.getHologramImpl().remove();
      }
   }

   @Override
   public void serialize(JsonObject var1) {
      var1.addProperty("place", this.place);
   }

   @Override
   public void deserialize(JsonObject var1) {
      this.setPlace(var1.get("place").getAsInt());
   }

   public void setPlace(int var1) {
      this.place = Math.max(1, Math.min(3, var1));
   }

   private Map<Slot, ItemStack> getArmorForPlace() {
      EnumMap var1 = new EnumMap(Slot.class);
      switch (this.place) {
         case 1:
            var1.put(Slot.CHESTPLATE, XMaterial.GOLDEN_CHESTPLATE.parseItem());
            var1.put(Slot.LEGGINGS, XMaterial.GOLDEN_LEGGINGS.parseItem());
            var1.put(Slot.BOOTS, XMaterial.GOLDEN_BOOTS.parseItem());
            break;
         case 2:
            var1.put(Slot.CHESTPLATE, XMaterial.IRON_CHESTPLATE.parseItem());
            var1.put(Slot.LEGGINGS, XMaterial.IRON_LEGGINGS.parseItem());
            var1.put(Slot.BOOTS, XMaterial.IRON_BOOTS.parseItem());
            break;
         case 3:
            var1.put(Slot.CHESTPLATE, XMaterial.LEATHER_CHESTPLATE.parseItem());
            var1.put(Slot.LEGGINGS, XMaterial.LEATHER_LEGGINGS.parseItem());
            var1.put(Slot.BOOTS, XMaterial.LEATHER_BOOTS.parseItem());
      }

      return var1;
   }

   private Hologram getOrCreateLabelHologram() {
      if (this.labelHologram != null) {
         return this.labelHologram;
      }

      Location var1 = this.getHologramImpl().getLocation();
      return this.labelHologram = (Hologram)PacketHologramFactory.spawn(PacketHologramType.HOLOGRAM, new HologramParameters(), var1.add(var1.getDirection())).getSkinImpl();
   }

   private void updateEmptyLines() {
      Hologram var1 = this.getOrCreateLabelHologram();
      ArrayList var2 = new ArrayList(HologramLinesConfig.RANKING_HOLOGRAM_LINES.size());

      for (Message var4 : HologramLinesConfig.RANKING_HOLOGRAM_LINES) {
         var4 = var4.withPlaceholder("player", "/").withPlaceholder("rank", "" + this.place);
         var2.add(PlaceholderReplacer.of(var4.done(false)).fallback(PlaceholderReplacerStats.createReplacer(null)).done());
      }

      var1.setLines(var2);
   }

   private void updateLinesForPlayer(String var1, PlayerStats var2) {
      Hologram var3 = this.getOrCreateLabelHologram();
      ArrayList var4 = new ArrayList(HologramLinesConfig.RANKING_HOLOGRAM_LINES.size());

      for (Message var6 : HologramLinesConfig.RANKING_HOLOGRAM_LINES) {
         var6 = var6.withPlaceholder("player", var1).withPlaceholder("rank", this.place);
         var4.add(PlaceholderReplacer.of(var6.done(false)).fallback(PlaceholderReplacerStats.createReplacer(var2)).done());
      }

      var3.setLines(var4);
   }

   @Generated
   public int getPlace() {
      return this.place;
   }
}
