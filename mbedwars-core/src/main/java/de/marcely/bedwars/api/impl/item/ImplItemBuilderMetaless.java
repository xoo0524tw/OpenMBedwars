package de.marcely.bedwars.api.impl.item;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.tools.ItemBuilder;
import java.util.List;
import java.util.function.UnaryOperator;
import lombok.Generated;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class ImplItemBuilderMetaless implements ItemBuilder {
   private ItemStack Er;

   public ItemBuilder name(String var1) {
      return this;
   }

   public ItemBuilder emptyName() {
      return this;
   }

   public String name() {
      return "";
   }

   public boolean hasName() {
      return false;
   }

   public ItemBuilder amount(int var1) {
      this.Er.setAmount(var1);
      return this;
   }

   public int amount() {
      return this.Er.getAmount();
   }

   public ItemBuilder lore(String... var1) {
      return this;
   }

   public ItemBuilder lore(List<String> var1) {
      return this;
   }

   public ItemBuilder addLore(String var1) {
      return this;
   }

   public ItemBuilder addLoreNLable(String var1) {
      return this;
   }

   public ItemBuilder addLore(String... var1) {
      return this;
   }

   public ItemBuilder addLore(List<String> var1) {
      return this;
   }

   public ItemBuilder addLoreNLable(List<String> var1) {
      return this;
   }

   public ItemBuilder addEmptyLore() {
      return this;
   }

   public ItemBuilder replaceLore(int var1, String var2) {
      return this;
   }

   public ItemBuilder computeLoreComponents(UnaryOperator<String> var1) {
      return this;
   }

   public ItemBuilder clearLore() {
      return this;
   }

   public boolean hasLore() {
      return false;
   }

   public int loreLines() {
      return 0;
   }

   public ItemBuilder friendlyDescription(String var1, ChatColor var2) {
      return this;
   }

   public ItemBuilder addEnchant(Enchantment var1, int var2, boolean var3) {
      return this;
   }

   public int enchantLevel(Enchantment var1) {
      return 0;
   }

   public ItemBuilder dye(DyeColor var1) {
      return this;
   }

   public ItemBuilder dye(Team var1) {
      return this;
   }

   public ItemBuilder hideAttributes() {
      return this;
   }

   public ItemBuilder glowing() {
      return this;
   }

   public ItemBuilder unbreakable() {
      return this;
   }

   public ItemBuilder maxStackLimit() {
      return this;
   }

   public ItemBuilder cloned() {
      this.Er = this.Er.clone();
      return this;
   }

   public ItemStack build() {
      return this.Er;
   }

   public ItemMeta getInternalMeta() {
      return null;
   }

   public boolean isMetaless() {
      return true;
   }

   @Generated
   public ImplItemBuilderMetaless(ItemStack var1) {
      this.Er = var1;
   }
}
