package de.marcely.bedwars.gui.arenas.element;

import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.api.arena.picker.condition.ArenaCondition;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import de.marcely.bedwars.tools.Helper;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.VarSound;
import de.marcely.bedwars.tools.gui.CenterFormat;
import de.marcely.bedwars.tools.gui.GUIItem;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.Generated;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.loop.ArenaRedrawEvent;
import de.marcely.bedwars.arena.ArenasGroup;
import de.marcely.bedwars.arena.ArenasGroupList;
import de.marcely.bedwars.arena.picker.CachedArenaCondition;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.LoadException;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.util.collection.Batch;
import de.marcely.bedwars.util.Distribution;
import de.marcely.bedwars.util.MathUtil;
import de.marcely.bedwars.util.StringUtil;

public final class ArenasCollectionElement implements DynamicElement {
   public static final String ID = "arenas-collection";
   private CachedArenaCondition condition = CachedArenaCondition.EMPTY;
   private Distribution distributionX;
   private Distribution distributionY;
   private int x1;
   private int y1;
   private int x2;
   private int y2;
   private VarSound clickSound;
   private ArenasCollectionElement.PaginatorButton prevPageButton;
   private ArenasCollectionElement.PaginatorButton nextPageButton;
   private ArenasGroupList groups;
   private List<ArenasCollectionElement.IconCondition> iconConditions;
   private ArenaCondition overrideCondition;
   private Batch lastBatch;
   private int page = 0;
   private boolean groupByDisplayName;

   public String getId() {
      return "arenas-collection";
   }

   public void setCondition(@Nullable ArenaCondition var1) {
      this.overrideCondition = var1;
      Stream<? extends RemoteArena> var2 = RemoteAPI.get().getArenas().stream();
      if (this.condition.getConditionGroup() != null || var1 != null) {
         var2 = var2.filter(this::matchesFilter);
      }

      this.groups = new ArenasGroupList(this.groupByDisplayName);
      this.groups.addAll(var2.collect(Collectors.toList()));
   }

   public boolean needsRedrawUpdates() {
      return true;
   }

   public boolean occupiesSlot(int var1, int var2, int var3) {
      return MathUtil.isPointInRect(this.x1, (this.y1 < 0 ? var3 : 0) + this.y1, this.x2, (this.y2 < 0 ? var3 : 0) + this.y2, var1, var2)
         || this.prevPageButton != null && this.prevPageButton.x == var1 && this.prevPageButton.y == var2
         || this.nextPageButton != null && this.nextPageButton.x == var1 && this.nextPageButton.y == var2;
   }

   public void loadConfig(ConfigurationSection var1) {
      if (!var1.contains("area")) {
         throw new LoadException("Missing \"area\" section");
      }

      if (!var1.isConfigurationSection("area")) {
         throw new LoadException("\"area\" is not a valid section");
      }

      ConfigurationSection var2 = var1.getConfigurationSection("area");
      if (var2.contains("distribution-x")) {
         this.distributionX = Distribution.parse(var2.getString("distribution-x"));
      } else {
         this.distributionX = Distribution.LEFT;
      }

      if (var2.contains("distribution-y")) {
         this.distributionY = Distribution.parse(var2.getString("distribution-y"));
      } else {
         this.distributionY = Distribution.TOP;
      }

      this.x1 = var2.getInt("x1");
      this.y1 = var2.getInt("y1");
      this.x2 = var2.getInt("x2");
      this.y2 = var2.getInt("y2");
      if (this.distributionX == null || !this.distributionX.matchesAxis(false)) {
         throw new LoadException("distribution-x of area is not valid");
      }

      if (this.distributionY == null || !this.distributionY.matchesAxis(true)) {
         throw new LoadException("distribution-y of area is not valid");
      }

      if (this.x1 < 0 || this.x1 >= 9) {
         throw new LoadException("x1 of area must be between 0 and 8");
      }

      if (this.y1 < -5 || this.y1 >= 6) {
         throw new LoadException("y1 of area must be between -5 and 5");
      }

      if (this.x2 < 0 || this.x2 >= 9) {
         throw new LoadException("x2 of area must be between 0 and 8");
      }

      if (this.y2 < -5 || this.y2 >= 6) {
         throw new LoadException("y2 of area must be between -5 and 5");
      }

      if (var1.contains("click-sound")) {
         try {
            this.clickSound = VarSound.parse(var1.getConfigurationSection("click-sound"));
         } catch (Exception var8) {
            throw new LoadException(var8.getMessage());
         }
      }

      this.iconConditions = new ArrayList<>();
      if (var1.contains("set-icon-when")) {
         for (Map var4 : var1.getMapList("set-icon-when")) {
            String var5 = (String)var4.get("condition");
            ArenasCollectionElement.IconCondition var6 = new ArenasCollectionElement.IconCondition();
            if (var5 == null) {
               throw new LoadException("An entry in \"set-icon-when\" is missing the condition");
            }

            var6.condition = new CachedArenaCondition(var5, var0 -> {
               throw new LoadException("set-icon-when: Failed to parse \"condition\": " + var0.getMessage());
            });
            if (var4.containsKey("set-material")) {
               var6.material = "" + var4.get("set-material");
            }

            if (var4.containsKey("set-durability")) {
               var6.durability = "" + var4.get("set-durability");
            }

            if (var4.containsKey("set-amount")) {
               var6.amount = "" + var4.get("set-amount");
            }

            if (var4.containsKey("set-nbt")) {
               var6.nbt = "" + var4.get("set-nbt");
            }

            if (var4.containsKey("set-click-sound")) {
               Object var7 = var4.get("set-click-sound");
               if (var7 instanceof ConfigurationSection) {
                  var6.soundSection = (ConfigurationSection)var7;
               } else {
                  var6.sound = var7.toString();
               }
            }

            this.iconConditions.add(var6);
         }
      }

      if (var1.contains("condition")) {
         if (!var1.isString("condition")) {
            throw new LoadException("\"condition\" is not a valid string");
         }

         this.condition = new CachedArenaCondition(
            var1.getString("condition"), var0 -> new LoadException("Failed to parse \"condition\": " + var0.getMessage()).printStackTrace()
         );
      }

      Function<ConfigurationSection, ArenasCollectionElement.PaginatorButton> var9 = var0 -> {
         if (!var0.contains("item")) {
            throw new LoadException("Paginator misses \"item\"");
         }

         if (!var0.isString("item")) {
            throw new LoadException("\"item\" in paginator isn't a string");
         }

         if (!var0.contains("x")) {
            throw new LoadException("Paginator misses \"x\"");
         }

         if (!var0.isInt("x")) {
            throw new LoadException("\"x\" in paginator isn't an int");
         }

         if (!var0.contains("y")) {
            throw new LoadException("Paginator misses \"y\"");
         }

         if (!var0.isInt("y")) {
            throw new LoadException("\"y\" in paginator isn't an int");
         }

         ArenasCollectionElement.PaginatorButton var1x = new ArenasCollectionElement.PaginatorButton();
         var1x.item = ItemStackUtil.parseItemStack(var0.getString("item"));
         var1x.x = var0.getInt("x");
         var1x.y = var0.getInt("y");
         if (var0.contains("click-sound")) {
            try {
               var1x.clickSound = VarSound.parse(var0.getConfigurationSection("click-sound"));
            } catch (Exception var3) {
               throw new LoadException(var3.getMessage());
            }
         }

         if (var1x.item == null || var1x.item.getItemMeta() == null) {
            throw new LoadException("\"item\" in paginator isn't valid");
         } else if (var1x.x < 0 || var1x.x >= 9) {
            throw new LoadException("\"x\" of paginator must be between 0 and 8");
         } else if (var1x.y >= -5 && var1x.y < 6) {
            return var1x;
         } else {
            throw new LoadException("\"y\" of paginator must be between -5 and 5");
         }
      };
      if (var1.contains("prev-page-button")) {
         if (!var1.isConfigurationSection("prev-page-button")) {
            throw new LoadException("\"prev-page-button\" isn't a section");
         }

         this.prevPageButton = (ArenasCollectionElement.PaginatorButton)var9.apply(var1.getConfigurationSection("prev-page-button"));
      }

      if (var1.contains("next-page-button")) {
         if (!var1.isConfigurationSection("next-page-button")) {
            throw new LoadException("\"next-page-button\" isn't a section");
         }

         this.nextPageButton = (ArenasCollectionElement.PaginatorButton)var9.apply(var1.getConfigurationSection("next-page-button"));
      }

      if (var1.contains("group-by-displayname")) {
         this.groupByDisplayName = var1.getBoolean("group-by-displayname", false);
      }
   }

   public void render(Batch var1) {
      this.lastBatch = var1;
      int var2 = var1.getHeight();
      int var3 = this.y1 < 0 ? var2 + this.y1 : this.y1;
      int var4 = this.y2 < 0 ? var2 + this.y2 : this.y2;
      int var5 = -100;
      int var6 = -100;
      boolean var7 = false;
      boolean var8 = false;
      int var9 = (this.x2 - this.x1 + 1) * (var4 - var3 + 1);
      int var10 = var9 * this.page;
      if (this.prevPageButton != null) {
         var5 = (this.prevPageButton.y < 0 ? var2 : 0) + this.prevPageButton.y;
         var7 = MathUtil.isPointInRect(this.x1, var3, this.x2, var4, this.prevPageButton.x, var5);
      }

      if (this.nextPageButton != null) {
         var6 = (this.nextPageButton.y < 0 ? var2 : 0) + this.nextPageButton.y;
         var8 = MathUtil.isPointInRect(this.x1, var3, this.x2, var4, this.nextPageButton.x, var6);
      }

      if (this.page >= 1 && var8) {
         var10 -= this.page;
      }

      if (this.page >= 2 && var7) {
         var10 -= this.page - 1;
      }

      if (this.page >= 1 && var7) {
         var9--;
      }

      boolean var11 = this.groups.size() > var10 + var9;
      boolean var12 = this.distributionX == Distribution.RIGHT;
      boolean var13 = this.distributionY == Distribution.BOTTOM;
      int var14 = var10;
      int var15 = var12 ? this.x2 : this.x1;
      int var16 = var15;
      int var17 = var13 ? var4 : var3;

      while (true) {
         if (var14 < this.groups.size()) {
            ArenasGroup var18 = (ArenasGroup)this.groups.groups.get(var14++);
            RemoteArena var19 = var18.pickBestArena();
            Pair var20 = this.buildArenaIcon(var19, var18, var1.getPlayer());
            var1.setItem((ItemStack)var20.getKey(), var16, var17, (var2x, var3x, var4x) -> {
               Service.joinManager.joinByCondition(CommandSenderWrapper.wrap(var2x), var18.toConditionGroup(), AddPlayerCause.ARENAS_GUI);
               if (var20.getValue() != null) {
                  ((VarSound)var20.getValue()).play(var2x);
               }
            });
         } else {
            var1.setItem((GUIItem)null, var16, var17);
         }

         if (var12 ? --var16 < this.x1 : ++var16 > this.x2) {
            var16 = var15;
            if (this.distributionX == Distribution.CENTER) {
               var1.formatRow(var17, CenterFormat.CENTRALIZED_EVEN, this.x1, this.x2);
            }

            if (var13 ? --var17 < var3 : ++var17 > var4) {
               if (this.distributionY == Distribution.CENTER) {
                  for (int var21 = this.x1; var21 <= this.x2; var21++) {
                     var1.formatColumn(var21, CenterFormat.CENTRALIZED_EVEN, var3, var4);
                  }
               }

               if (this.prevPageButton != null) {
                  if (this.page >= 1) {
                     var1.setItem(this.prevPageButton.item, this.prevPageButton.x, var5, (var2x, var3x, var4x) -> {
                        this.page--;
                        this.render(var1);
                        if (this.prevPageButton.clickSound != null) {
                           this.prevPageButton.clickSound.play(var2x);
                        }
                     });
                  } else {
                     var1.renderSlot(this.prevPageButton.x, var5);
                  }
               }

               if (this.nextPageButton != null) {
                  if (var11) {
                     var1.setItem(this.nextPageButton.item, this.nextPageButton.x, var6, (var2x, var3x, var4x) -> {
                        this.page++;
                        this.render(var1);
                        if (this.nextPageButton.clickSound != null) {
                           this.nextPageButton.clickSound.play(var2x);
                        }
                     });
                  } else {
                     var1.renderSlot(this.nextPageButton.x, var6);
                  }
               }

               return;
            }
         }
      }
   }

   public boolean renderSlot(Batch var1, int var2, int var3) {
      return false;
   }

   public void onArenaRedraw(RemoteArena var1, ArenaRedrawEvent var2) {
      if (this.lastBatch != null) {
         switch (var2) {
            case ADD:
               if (this.matchesFilter(var1)) {
                  this.groups.addArena(var1);
               }
               break;
            case REMOVE:
               this.groups.removeArena(var1);
               break;
            case RENAME:
               this.groups.updateArena(var1);
         }
      }
   }

   public void onRedrawComplete() {
      this.groups.sortGroups();
      this.render(this.lastBatch);
   }

   public ArenasCollectionElement copy() {
      try {
         ArenasCollectionElement var1 = (ArenasCollectionElement)super.clone();
         if (var1.groups != null) {
            var1.groups = var1.groups.copy();
         }

         if (var1.prevPageButton != null) {
            var1.prevPageButton.item = var1.prevPageButton.item.clone();
         }

         if (var1.nextPageButton != null) {
            var1.nextPageButton.item = var1.nextPageButton.item.clone();
         }

         return var1;
      } catch (CloneNotSupportedException var2) {
         var2.printStackTrace();
         return null;
      }
   }

   @Override
   public DynamicElement cloneElement() {
      return this.copy();
   }

   private Pair<ItemStack, VarSound> buildArenaIcon(RemoteArena var1, ArenasGroup var2, Player var3) {
      ItemStack var4 = var1.getIcon();
      if (this.iconConditions.isEmpty()) {
         return new Pair(var4, this.clickSound);
      }

      Iterator var5 = this.iconConditions.iterator();

      ArenasCollectionElement.IconCondition var6;
      while (true) {
         while (true) {
            while (true) {
               if (!var5.hasNext()) {
                  return new Pair(var4, this.clickSound);
               }

               var6 = (ArenasCollectionElement.IconCondition)var5.next();
               if (var6.condition.getConditionGroup() == null || var6.condition.getConditionGroup().check(var1)) {
                  if (var6.material == null) {
                     break;
                  }

                  String var7 = replacePlaceholders(var6.material, var1, var2, var3);
                  Material var8 = MaterialUtil.parseMaterial(var7);
                  if (var8 != null && var8 != Material.AIR) {
                     var4.setType(var8);
                     break;
                  }

                  Console.warnArenasGui("An error has occurred: \"" + var7 + "\" is not a valid material");
               }
            }

            if (var6.durability == null) {
               break;
            }

            String var10 = replacePlaceholders(var6.durability, var1, var2, var3);
            if (StringUtil.isInt(var10)) {
               var4.setDurability((short)StringUtil.parseInt(var10).intValue());
               break;
            }

            Console.warnArenasGui("An error has occurred: \"" + var10 + "\" is not a valid number");
         }

         if (var6.amount == null) {
            break;
         }

         String var11 = replacePlaceholders(var6.amount, var1, var2, var3);
         if (StringUtil.isInt(var11)) {
            var4.setAmount(Math.max(1, StringUtil.parseInt(var11)));
            break;
         }

         Console.warnArenasGui("An error has occurred: \"" + var11 + "\" is not a valid number");
      }

      if (var6.nbt != null) {
         var4 = ItemStackUtil.applyNbt(var4, replacePlaceholders(var6.nbt, var1, var2, var3));
      }

      VarSound var12 = null;
      if (var6.sound != null) {
         Sound var13 = BukkitUtil.parseSound(var6.sound);
         if (var13 != null) {
            var12 = VarSound.from(var13);
         } else {
            Console.warnArenasGui("An error has occurred: \"" + var6.sound + "\" is not a valid sound name");
         }
      } else if (var6.soundSection != null) {
         try {
            var12 = VarSound.parse(var6.soundSection);
         } catch (Exception var9) {
            Console.warnArenasGui("An error has occurred: An item's condition does not have a valid sound configuration");
         }
      }

      return new Pair(var4, var12);
   }

   private boolean matchesFilter(RemoteArena var1) {
      return this.condition.getConditionGroup() != null && !this.condition.getConditionGroup().check(var1) ? false : this.overrideCondition == null || this.overrideCondition.check(var1);
   }

   private static String replacePlaceholders(String var0, RemoteArena var1, ArenasGroup var2, Player var3) {
      var0 = PlaceholderReplacer.of(var0)
         .set("display-name", var1.getDisplayName())
         .set("name", var1.getName())
         .set("players", () -> StringUtil.formatNumber(var1.getPlayersCount()))
         .set("max-players", () -> StringUtil.formatNumber(var1.getMaxPlayers()))
         .set("teams", () -> StringUtil.formatNumber(var1.getEnabledTeams().size()))
         .set("players-per-team", () -> StringUtil.formatNumber(var1.getPlayersPerTeam()))
         .set("author", () -> var1.getDisplayedAuthors(var3))
         .set("grouped-arenas", () -> StringUtil.formatNumber(var2.arenas.size()))
         .done();
      return Helper.get().replacePAPIPlaceholders(var0, var3);
   }

   public static final class IconCondition {
      public CachedArenaCondition condition;
      public ConfigurationSection soundSection;
      public String sound;
      public String material;
      public String durability;
      public String amount;
      public String nbt;

      private IconCondition() {
      }

      @Generated
      @Override
      public String toString() {
         return "ArenasCollectionElement.IconCondition(condition="
            + this.condition
            + ", soundSection="
            + this.soundSection
            + ", sound="
            + this.sound
            + ", material="
            + this.material
            + ", durability="
            + this.durability
            + ", amount="
            + this.amount
            + ", nbt="
            + this.nbt
            + ")";
      }
   }

   public static final class PaginatorButton {
      public ItemStack item;
      public VarSound clickSound;
      public int x;
      public int y;

      private PaginatorButton() {
      }
   }
}
