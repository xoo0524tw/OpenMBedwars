package de.marcely.bedwars.compat.material;

public enum MaterialType {
   BLOCK,
   ITEM,
   BLOCK_AND_ITEM;

   public boolean isItem() {
      return this == ITEM || this == BLOCK_AND_ITEM;
   }

   public boolean isBlock() {
      return this == BLOCK || this == BLOCK_AND_ITEM;
   }
}
