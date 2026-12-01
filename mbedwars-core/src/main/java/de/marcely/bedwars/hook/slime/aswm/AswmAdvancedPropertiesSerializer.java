package de.marcely.bedwars.hook.slime.aswm;

import com.flowpowered.nbt.CompoundTag;
import com.flowpowered.nbt.stream.NBTInputStream;
import com.flowpowered.nbt.stream.NBTOutputStream;
import com.infernalsuite.aswm.api.world.properties.SlimePropertyMap;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import de.marcely.bedwars.hook.slime.PropertiesSerializer;

public final class AswmAdvancedPropertiesSerializer extends PropertiesSerializer {
   public AswmAdvancedPropertiesSerializer(@Nullable Object var1) {
      super(var1);
   }

   @Override
   public boolean isSupported(Object var1) {
      return var1 instanceof SlimePropertyMap;
   }

   @Override
   public byte[] serialize() {
      if (!this.isPresent()) {
         return new byte[0];
      }

      ByteArrayOutputStream var1 = new ByteArrayOutputStream();
      NBTOutputStream var2 = new NBTOutputStream(var1);
      SlimePropertyMap var3 = (SlimePropertyMap)this.get();
      var2.writeTag(new CompoundTag("", var3.getProperties()));
      var2.close();
      return var1.toByteArray();
   }

   @Override
   public void deserialize(byte[] var1) {
      if (var1.length == 0) {
         this.set(null);
      } else {
         NBTInputStream var2 = new NBTInputStream(new ByteArrayInputStream(var1));
         CompoundTag var3 = (CompoundTag)var2.readTag();
         this.set(new SlimePropertyMap(var3.getValue()));
      }
   }
}
