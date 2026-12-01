package de.marcely.bedwars.libraries.configmanager2.objects;

@Deprecated
public class Comment extends Config {
   public Comment(Tree var1, String var2) {
      super(null, var1, var2);
   }

   @Override
   public byte getType() {
      return 2;
   }
}
