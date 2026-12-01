package de.marcely.bedwars.api.world.hologram.skin;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.api.world.hologram.HologramSkin;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface HolographicHologramSkin extends HologramSkin {
   @Nullable
   ItemStack getDisplayedItem();

   void setDisplayedItem(@Nullable ItemStack var1);

   Collection<String> getLines();

   void setLines(String... var1);

   void setLines(Collection<String> var1);

   void setPlayerSpecificLinesSupplier(@Nullable HolographicHologramSkin.PlayerSpecificLinesSupplier var1);

   boolean hasPlayerSpecificLinesSupplier();

   void updatePlayerSpecificLines();

   boolean updatePlayerSpecificLines(Player var1);

   @Nullable
   HolographicHologramSkin.PlayerSpecificLinesSupplier getPlayerSpecificLinesSupplier();

   Object[] getInternalEntities();

   static HolographicHologramSkin.InternalType getInternalType() {
      return BedwarsAPILayer.INSTANCE.getHolographInternalType();
   }

   enum InternalType {
      ARMOR_STANDS,
      DISPLAY;
   }

   interface PlayerSpecificLinesSupplier {
      void getLines(Player var1, Consumer<List<String>> var2);

      static HolographicHologramSkin.PlayerSpecificLinesSupplier of(Message var0) {
         return (var1, var2) -> var2.accept(Arrays.asList(var0.done(var1, false).split("\\\\n")));
      }

      static HolographicHologramSkin.PlayerSpecificLinesSupplier of(List<Message> var0) {
         return (var1, var2) -> {
            ArrayList var3 = new ArrayList(var0.size());

            for (Message var5 : var0) {
               var3.addAll(Arrays.asList(var5.done(var1, false).split("\\\\n")));
            }

            var2.accept(var3);
         };
      }

      static HolographicHologramSkin.PlayerSpecificLinesSupplier bedHologram(Team var0) {
         Validate.notNull(var0, "team");
         return (var1, var2) -> {
            String[] var3 = BedwarsAPILayer.INSTANCE.getBedHologramMessage(var0, var1);
            var2.accept(Arrays.asList(var3));
         };
      }
   }
}
