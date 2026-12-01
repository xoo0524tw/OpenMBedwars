package de.marcely.bedwars.gui.editor.page;

import de.marcely.bedwars.api.arena.ArenaTimeType;
import de.marcely.bedwars.api.arena.ArenaWeatherType;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import org.apache.commons.lang.WordUtils;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.gui.editor.SetupPage;

public final class ArenaEditorPropertiesSubPage extends ArenaEditorSubPage {
   private ArenaTimeType timeType;
   private ArenaWeatherType weatherType;

   private ArenaEditorPropertiesSubPage(Player var1, Arena var2, @Nullable SetupPage var3) {
      super(var1, var2.getApiArena(), var3, Message.of(Messages.SetupGUI_Button_Properties).done(var1));
      this.timeType = var2.getTimeType();
      this.weatherType = var2.getWeatherType();
   }

   public static ArenaEditorPropertiesSubPage create(Player var0, Arena var1, @Nullable SetupPage var2) {
      ArenaEditorPropertiesSubPage var3 = new ArenaEditorPropertiesSubPage(var0, var1, var2);
      var3.addCloseListener(var3::saveOnClose);
      return var3;
   }

   @Override
   protected int getPageHeight() {
      return 4;
   }

   @Override
   protected void draw() {
      this.setHeight(this.getPageHeight());
      ItemStack var1 = ItemBuilder.of(XMaterial.BLACK_STAINED_GLASS_PANE).emptyName().build();

      for (int var2 = 2; var2 < this.getHeight(); var2++) {
         this.setItem(var1, 1, var2);
      }

      var1 = ItemBuilder.of(XMaterial.CLOCK)
         .friendlyDescription(
            "" + ChatColor.GOLD + ChatColor.BOLD + Message.of(Messages.SetupGUI_Category_Time).withPlaceholder("time", WordUtils.capitalize(this.timeType.name().toLowerCase())).done(this.player),
            ChatColor.GRAY
         )
         .build();
      this.setItem(var1, 0, 2);
      int var10 = 2;

      for (ArenaTimeType var5 : ArenaTimeType.values()) {
         boolean var6 = var5 == this.timeType;
         String var7 = WordUtils.capitalize(var5.name().toLowerCase());
         ItemStack var8 = this.buildOptionItem(var5.getIcon(), var7, var6, ConfigValue.always_day && var5 == ArenaTimeType.UNTOUCHED, "always-day");
         this.setItem(var8, var10++, 2, (var2x, var3, var4) -> {
            if (this.timeType != var5) {
               this.timeType = var5;
               Sounds.SETUPGUI_CLICK_PRIMARY.play(var2x);
               this.draw();
            }
         });
      }

      var1 = ItemBuilder.of(XMaterial.SNOWBALL)
         .friendlyDescription(
            "" + ChatColor.GOLD + ChatColor.BOLD + Message.of(Messages.SetupGUI_Category_Weather).withPlaceholder("weather", WordUtils.capitalize(this.weatherType.name().toLowerCase())).done(this.player),
            ChatColor.GRAY
         )
         .build();
      this.setItem(var1, 0, 3);
      int var12 = 2;

      for (ArenaWeatherType var17 : ArenaWeatherType.values()) {
         boolean var18 = var17 == this.weatherType;
         String var19 = WordUtils.capitalize(var17.name().toLowerCase());
         ItemStack var20 = this.buildOptionItem(var17.getIcon(), var19, var18, ConfigValue.no_rain && var17 == ArenaWeatherType.UNTOUCHED, "no-rain");
         this.setItem(var20, var12++, 3, (var2x, var3, var4) -> {
            if (this.weatherType != var17) {
               this.weatherType = var17;
               Sounds.SETUPGUI_CLICK_PRIMARY.play(var2x);
               this.draw();
            }
         });
      }
   }

   private ItemStack buildOptionItem(ItemStack var1, String var2, boolean var3, boolean var4, String var5) {
      ItemBuilder var6 = ItemBuilder.of(var1);
      if (var3) {
         var6.name(ChatColor.GREEN + ChatColor.UNDERLINE.toString() + var2).glowing();
      } else {
         var6.name(ChatColor.YELLOW.toString() + var2);
      }

      if (var4) {
         var6.lore(StringUtil.wrapLines(StringUtil.splitNewlines(Message.of(Messages.SetupGUI_Config_Affect).withPlaceholder("config", var5).withPlaceholder("toggle", var2).done(this.player)), ChatColor.RED));
      }

      return var6.build();
   }

   private void saveOnClose(Player var1) {
      Arena var2 = (Arena)this.remoteArena.getLocal().getNative();
      boolean var3 = false;
      if (var2.getTimeType() != this.timeType) {
         var2.setTimeType(this.timeType);
         var3 = true;
      }

      if (var2.getWeatherType() != this.weatherType) {
         var2.setWeatherType(this.weatherType);
         var3 = true;
      }

      if (var3) {
         var2.save();
         Message.of(Messages.Saved_Arena).withPlaceholder("arena", var2.getName()).send(var1);
      }
   }
}
