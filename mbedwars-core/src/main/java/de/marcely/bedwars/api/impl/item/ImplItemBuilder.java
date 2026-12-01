package de.marcely.bedwars.api.impl.item;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.Validate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.UnaryOperator;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.compat.wrapper.WItemLore;
import de.marcely.bedwars.compat.wrapper.Wrappers;
import de.marcely.bedwars.util.StringUtil;

public final class ImplItemBuilder implements ItemBuilder {
   private ItemStack Er;
   private ItemMeta Es;
   private WItemLore Et;

   public ImplItemBuilder(ItemStack var1) {
      this.Er = var1;
   }

   public ItemBuilder name(String var1) {
      Validate.notNull(var1, "name");
      this.getOrCreateMeta().setDisplayName(var1);
      return this;
   }

   public ItemBuilder emptyName() {
      this.getOrCreateMeta().setDisplayName(" ");
      return this;
   }

   public String name() {
      return this.getOrCreateMeta().getDisplayName();
   }

   public boolean hasName() {
      return this.getOrCreateMeta().hasDisplayName();
   }

   public ItemBuilder amount(int var1) {
      this.Er.setAmount(var1);
      return this;
   }

   public int amount() {
      return this.Er.getAmount();
   }

   public ItemBuilder lore(String... var1) {
      Validate.notNull(var1, "lore");
      this.Et = Wrappers.createEmptyLore(this.getOrCreateMeta());

      for (String var5 : var1) {
         this.Et.add(var5);
      }

      return this;
   }

   public ItemBuilder lore(List<String> var1) {
      Validate.notNull(var1, "lore");
      this.Et = Wrappers.createEmptyLore(this.getOrCreateMeta());
      this.Et.addAll(var1);
      return this;
   }

   public ItemBuilder addLore(String var1) {
      Validate.notNull(var1, "line");
      this.getOrCreateLore().add(var1);
      return this;
   }

   public ItemBuilder addLoreNLable(String var1) {
      Validate.notNull(var1, "line");
      return this.addLore(StringUtil.splitNewlines(var1));
   }

   public ItemBuilder addLore(String... var1) {
      Validate.notNull(var1, "loreLines");
      this.getOrCreateLore().addAll(Arrays.asList(var1));
      return this;
   }

   public ItemBuilder addLore(List<String> var1) {
      Validate.notNull(var1, "loreLines");
      this.getOrCreateLore().addAll(var1);
      return this;
   }

   public ItemBuilder addLoreNLable(List<String> var1) {
      Validate.notNull(var1, "loreLines");

      for (String var3 : var1) {
         this.addLore(StringUtil.splitNewlines(var3));
      }

      return this;
   }

   public ItemBuilder addEmptyLore() {
      this.getOrCreateLore().addEmptyLine();
      return this;
   }

   public ItemBuilder replaceLore(int var1, String var2) {
      Validate.notNull(var2, "replacement");
      this.getOrCreateLore().setLine(var1, var2);
      return this;
   }

   public ItemBuilder computeLoreComponents(UnaryOperator<String> var1) {
      Validate.notNull(var1, "lineOperator");
      this.getOrCreateLore().transformLines(var1);
      return this;
   }

   public ItemBuilder clearLore() {
      this.Et = null;
      this.getOrCreateMeta().setLore(Collections.emptyList());
      return this;
   }

   public boolean hasLore() {
      return this.Et != null ? this.Et.hasLore() : this.getOrCreateMeta().hasLore();
   }

   public int loreLines() {
      return this.getOrCreateLore().size();
   }

   public ItemBuilder friendlyDescription(String var1, ChatColor var2) {
      Validate.notNull(var1, "description");
      Validate.notNull(var2, "lineColor");
      String[] var3 = StringUtil.splitNewlines(var1);
      List var4 = StringUtil.wrapLines(Arrays.copyOfRange(var3, 1, var3.length), var2);
      this.name(var3[0]);
      this.lore(var4);
      return this;
   }

   public ItemBuilder addEnchant(Enchantment var1, int var2, boolean var3) {
      this.getOrCreateMeta().addEnchant(var1, var2, var3);
      return this;
   }

   public int enchantLevel(Enchantment var1) {
      return this.getOrCreateMeta().getEnchantLevel(var1);
   }

   public ItemBuilder dye(DyeColor var1) {
      Validate.notNull(var1, "color");
      ItemStackUtil.applyDyeColor(this.Er, this::getOrCreateMeta, var1);
      return this;
   }

   public ItemBuilder dye(Team var1) {
      Validate.notNull(var1, "team");
      ItemStackUtil.applyDyeColor(this.Er, this::getOrCreateMeta, var1.getDyeColor());
      return this;
   }

   public ItemBuilder hideAttributes() {
      ItemStackUtil.hideAllFlags(this.getOrCreateMeta());
      return this;
   }

   public ItemBuilder glowing() {
      ItemStackUtil.setGlowing(this.Er, this::getOrCreateMeta);
      return this;
   }

   public ItemBuilder unbreakable() {
      ItemStackUtil.setUnbreakable(this.getOrCreateMeta(), true);
      return this;
   }

   public ItemBuilder maxStackLimit() {
      ItemStackUtil.setMaxStackSize99(this.getOrCreateMeta());
      return this;
   }

   public ItemBuilder cloned() {
      this.Er = this.Er.clone();
      return this;
   }

   public ItemStack build() {
      if (this.Et != null) {
         this.Et.apply();
      }

      if (this.Es != null) {
         this.Er.setItemMeta(this.Es);
      }

      return this.Er;
   }

   public ItemMeta getInternalMeta() {
      return this.getOrCreateMeta();
   }

   public boolean isMetaless() {
      return false;
   }

   private ItemMeta getOrCreateMeta() {
      if (this.Es == null) {
         this.Es = this.Er.getItemMeta();
      }

      return this.Es;
   }

   private WItemLore getOrCreateLore() {
      if (this.Et == null) {
         this.Et = Wrappers.wrapLore(this.getOrCreateMeta());
      }

      return this.Et;
   }
}
