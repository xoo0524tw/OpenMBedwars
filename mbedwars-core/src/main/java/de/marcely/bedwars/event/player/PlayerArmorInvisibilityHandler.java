package de.marcely.bedwars.event.player;

import com.google.common.collect.Sets;
import de.marcely.bedwars.util.TeamInfo.VisibilityRule;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.world.hologram.HologramEquipment.Slot;
import java.util.Collection;
import java.util.EnumMap;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.TeamInfo;

public final class PlayerArmorInvisibilityHandler {
   private final Collection<Player> hiddenPlayers = Sets.newConcurrentHashSet();

   private Collection<Player> getNearbyPlayers(Player var1, Arena var2) {
      Location var3 = var1.getLocation();
      Set var4 = FastUtil.newObjectSet();
      var2.getAllParticipants().forEach(var4::add);
      Collection var5 = Version.getHandler().getPlayersTrackingChunk(var3.getWorld(), var3.getBlockX() >> 4, var3.getBlockZ() >> 4);
      if (var5 != null) {
         var4.addAll(var5);
      }

      return var4;
   }

   public void showArmor(Player var1, Arena var2) {
      this.showArmor(var1, this.getNearbyPlayers(var1, var2));
      Team var3 = var2.getPlayersHandler().getTeam(var1);
      if (var3 != null) {
         var2.updateTeamColors(var3);
      }
   }

   public void showArmor(Player var1, Collection<Player> var2) {
      if (var2 != null && (var2.size() != 1 || var2.iterator().next() != var1)) {
         EntityEquipment var3 = var1.getEquipment();
         EnumMap var4 = new EnumMap(Slot.class);
         var4.put(Slot.HELMET, var3.getHelmet());
         var4.put(Slot.CHESTPLATE, var3.getChestplate());
         var4.put(Slot.LEGGINGS, var3.getLeggings());
         var4.put(Slot.BOOTS, var3.getBoots());
         Object[] var5 = Version.getHandler().createEquipmentPackets(var1.getEntityId(), var4);

         for (Player var7 : var2) {
            if (var7 != var1) {
               for (Object var11 : var5) {
                  Version.getHandler().sendPacket(var7, var11);
               }
            }
         }

         if (this.hiddenPlayers.remove(var1)) {
            this.sendTeamCollisionPacket(var2, this.hiddenPlayers);
         }
      }
   }

   public void hideArmor(Player var1, Arena var2) {
      this.hideArmor(var1, this.getNearbyPlayers(var1, var2));
   }

   public void hideArmor(Player var1, Collection<Player> var2) {
      if (var2 != null && (var2.size() != 1 || var2.iterator().next() != var1)) {
         ItemStack var3 = new ItemStack(Material.AIR);
         EnumMap var4 = new EnumMap(Slot.class);
         var4.put(Slot.HELMET, var3);
         var4.put(Slot.CHESTPLATE, var3);
         var4.put(Slot.LEGGINGS, var3);
         var4.put(Slot.BOOTS, var3);
         Object[] var5 = Version.getHandler().createEquipmentPackets(var1.getEntityId(), var4);

         for (Player var7 : var2) {
            if (var7 != var1) {
               for (Object var11 : var5) {
                  Version.getHandler().sendPacket(var7, var11);
               }
            }
         }

         if (this.hiddenPlayers.add(var1)) {
            this.sendTeamCollisionPacket(var2, this.hiddenPlayers);
         }
      }
   }

   public void removePlayer(Player var1) {
      this.hiddenPlayers.remove(var1);
   }

   public boolean isActive() {
      return ConfigValue.invisibility_hides_armor;
   }

   private void sendTeamCollisionPacket(Collection<Player> var1, Collection<Player> var2) {
      TeamInfo var3 = new TeamInfo();
      var3.setName(TeamInfo.formatTeamName("pv"));
      var3.setNameTagVisibility(VisibilityRule.NEVER);
      var3.setEntriesFromPlayers(var2);
      Version.getHandler().sendScoreboardTeam(var1, var3);
   }
}
