package de.marcely.bedwars.libraries.configmanager2.objects;

import java.util.ArrayList;
import java.util.List;

@Deprecated
public class ListItem extends Config {
   public ListItem(String var1, Tree var2) {
      super(null, var2, var1);
   }

   @Override
   public byte getType() {
      return 5;
   }

   public static List<String> valuesToString1(List<ListItem> var0) {
      ArrayList var1 = new ArrayList();

      for (ListItem var3 : var0) {
         var1.add(var3.value);
      }

      return var1;
   }
}
