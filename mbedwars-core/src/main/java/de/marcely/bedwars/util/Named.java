package de.marcely.bedwars.util;

import de.marcely.bedwars.tools.Pair;
import org.jspecify.annotations.Nullable;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nbt.ValueIO;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;

public final class Named extends Pair<String, ValueBase> {
   public Named(@Nullable String var1, @Nullable ValueBase var2) {
      super(var1, var2);
   }

   public void write(ExpandedDataOutputStream var1) {
      write(var1, this.getKey(), this.getValue());
   }

   public static void write(ExpandedDataOutputStream var0, String var1, ValueBase var2) {
      var0.writeString(var1);
      ValueIO.write(var2, var0);
   }

   public static Named read(ExpandedDataInputStream var0) {
      return new Named(var0.readString(), ValueIO.read(var0));
   }
}
