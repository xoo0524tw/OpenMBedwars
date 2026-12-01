package de.marcely.bedwars.gui.arenas.element;

import org.bukkit.configuration.ConfigurationSection;
import de.marcely.bedwars.util.collection.Batch;

public interface Element extends Cloneable {
   String getId();

   boolean occupiesSlot(int var1, int var2, int var3);

   void loadConfig(ConfigurationSection var1);

   void render(Batch var1);

   boolean renderSlot(Batch var1, int var2, int var3);
}
