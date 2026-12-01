package de.marcely.bedwars.libraries.configmanager2.objects;

@Deprecated
public class EmptyLine extends Config {
   public EmptyLine(Tree var1) {
      super(null, var1, null);
   }

   @Override
   public byte getType() {
      return 3;
   }
}
