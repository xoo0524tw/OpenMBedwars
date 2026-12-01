package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.api.exception.ArenaBuildException;
import de.marcely.bedwars.tools.location.XYZ;
import org.bukkit.World;

public interface ArenaBuilder {
   ArenaBuilder setRegenerationType(RegenerationType var1);

   ArenaBuilder setName(String var1);

   ArenaBuilder addAuthor(String var1);

   ArenaBuilder setWorld(World var1);

   ArenaBuilder setLocation1(XYZ var1);

   ArenaBuilder setLocation2(XYZ var1);

   Arena finish() throws ArenaBuildException;
}
