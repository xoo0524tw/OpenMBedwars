package de.marcely.bedwars.libraries.configmanager2.objects;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;

@Deprecated
public class Config {
   public static final byte TYPE_TREE = 0;
   public static final byte TYPE_CONFIG = 1;
   public static final byte TYPE_COMMENT = 2;
   public static final byte TYPE_EMPTYLINE = 3;
   public static final byte TYPE_DESCRIPTION = 4;
   public static final byte TYPE_LISTITEM = 5;
   private final String name;
   private final Tree parent;
   String value;

   public Config(String var1, Tree var2) {
      this(var1, var2, null);
   }

   public Config(String var1, Tree var2, String var3) {
      this.name = var1;
      this.parent = var2;
      this.value = var3;
   }

   public byte getType() {
      return 1;
   }

   public String getAbsolutePath() {
      return this.parent != null ? this.parent.getAbsolutePath() + (!this.parent.getAbsolutePath().isEmpty() ? "." : "") + this.name : "";
   }

   @Nullable
   private static Boolean getBoolean(String var0) {
      return Boolean.valueOf(var0);
   }

   public static List<String> valuesToString(List<Config> var0) {
      ArrayList var1 = new ArrayList();

      for (Config var3 : var0) {
         var1.add(var3.value);
      }

      return var1;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public Tree getParent() {
      return this.parent;
   }

   @Generated
   public String getValue() {
      return this.value;
   }

   @Generated
   public void setValue(String var1) {
      this.value = var1;
   }
}
