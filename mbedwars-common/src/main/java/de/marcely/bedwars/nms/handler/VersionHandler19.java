package de.marcely.bedwars.nms.handler;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Skin;
import java.net.URL;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.Skull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;

public abstract class VersionHandler19 extends VersionHandler18 {
   public VersionHandler19(int var1) {
      super(var1);
   }

   public abstract void playSoundWithSeed(Location var1, String var2, float var3, float var4, long var5);

   public abstract void playSoundWithSeed(Player var1, Location var2, String var3, float var4, float var5, long var6);

   public abstract void playSoundWithSeed(Location var1, Sound var2, float var3, float var4, long var5);

   public abstract void playSoundWithSeed(Player var1, Location var2, Sound var3, float var4, float var5, long var6);

   @Override
   public void setSkullTexture(Skull var1, String var2, UUID var3) {
      var1.setOwnerProfile(this.createPlayerProfile(var2, var3));
   }

   @Override
   public void setSkullTexture(SkullMeta var1, String var2, UUID var3) {
      var1.setOwnerProfile(this.createPlayerProfile(var2, var3));
   }

   @Nullable
   @Override
   public String getSkullTexture(Skull var1) {
      return this.getSkinTexture(var1.getOwnerProfile());
   }

   @Nullable
   @Override
   public String getSkullTexture(SkullMeta var1) {
      return this.getSkinTexture(var1.getOwnerProfile());
   }

   @Override
   public void forceRespawn(Player var1) {
      var1.spigot().respawn();
   }

   @Nullable
   private String getSkinTexture(PlayerProfile var1) {
      return var1 != null && var1.getTextures().getSkin() != null ? Skin.of(var1.getTextures().getSkin(), "").getTexture() : null;
   }

   @Nullable
   private PlayerProfile createPlayerProfile(String var1, UUID var2) {
      URL var3 = Skin.of(var1, "").getTextureURL();
      if (var3 == null) {
         return null;
      }

      PlayerProfile var4 = Bukkit.getServer().createPlayerProfile(var2, "UNDEFINED");
      var4.getTextures().setSkin(var3);
      return var4;
   }

   @Override
   public void fireworkBoost(Player var1, ItemStack var2) {
      var1.fireworkBoost(var2);
   }
}
