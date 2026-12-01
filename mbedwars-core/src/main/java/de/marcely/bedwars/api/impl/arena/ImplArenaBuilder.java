package de.marcely.bedwars.api.impl.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaBuilder;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.exception.ArenaBuildException;
import de.marcely.bedwars.tools.location.XYZ;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.World;
import de.marcely.bedwars.core.Service;

public final class ImplArenaBuilder implements ArenaBuilder {
   private RegenerationType regenerationType;
   private String name;
   private List<String> authors = new ArrayList<>();
   private World world;
   private XYZ location1;
   private XYZ location2;

   public ArenaBuilder setRegenerationType(RegenerationType var1) {
      this.regenerationType = var1;
      return this;
   }

   public ArenaBuilder setName(String var1) {
      this.name = var1;
      return this;
   }

   public ArenaBuilder addAuthor(String var1) {
      this.authors.add(var1);
      return this;
   }

   public ArenaBuilder setWorld(World var1) {
      this.world = var1;
      return this;
   }

   public ArenaBuilder setLocation1(XYZ var1) {
      this.location1 = var1;
      return this;
   }

   public ArenaBuilder setLocation2(XYZ var1) {
      this.location2 = var1;
      return this;
   }

   public Arena finish() { try {
      if (this.regenerationType == null) {
         throw new ArenaBuildException("Regeneration type hasn't been set");
      }

      if (this.name == null) {
         throw new ArenaBuildException("Name hasn't been set");
      }

      if (Service.arenasContainer.resolveLocalArena(this.name) != null) {
         throw new ArenaBuildException("There's already an arena with this name");
      }

      if (!de.marcely.bedwars.arena.Arena.isValidName(this.name)) {
         throw new ArenaBuildException("Name contains unsupported characters");
      }

      de.marcely.bedwars.arena.Arena var1 = new de.marcely.bedwars.arena.Arena();
      var1.setName(this.name);
      if (this.world != null) {
         var1.setWorld(this.world);
      }

      var1.setRegenerationType(this.regenerationType);
      var1.setAuthors(this.authors);
      if (this.regenerationType == RegenerationType.REGION && this.location1 != null && this.location2 != null) {
         var1.setRegionCorners(new XYZ(this.location1), new XYZ(this.location2));
      }

      Service.arenasContainer.registerArena(var1);
      var1.save();
      return var1.getApiArena();
    } catch (Throwable _st) { throw ImplArenaBuilder._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
