package de.marcely.bedwars.game;

@Deprecated
public enum Team {
   Yellow,
   Orange,
   Red,
   Blue,
   Light_Blue,
   Cyan,
   Light_Green,
   Green,
   Purple,
   Pink,
   White,
   Light_Gray,
   Gray,
   Brown,
   Black;

   public de.marcely.bedwars.api.arena.Team convert() {
      switch (this) {
         case Yellow:
            return de.marcely.bedwars.api.arena.Team.YELLOW;
         case Orange:
            return de.marcely.bedwars.api.arena.Team.ORANGE;
         case Red:
            return de.marcely.bedwars.api.arena.Team.RED;
         case Blue:
            return de.marcely.bedwars.api.arena.Team.BLUE;
         case Light_Blue:
            return de.marcely.bedwars.api.arena.Team.LIGHT_BLUE;
         case Cyan:
            return de.marcely.bedwars.api.arena.Team.CYAN;
         case Light_Green:
            return de.marcely.bedwars.api.arena.Team.LIGHT_GREEN;
         case Green:
            return de.marcely.bedwars.api.arena.Team.GREEN;
         case Purple:
            return de.marcely.bedwars.api.arena.Team.PURPLE;
         case Pink:
            return de.marcely.bedwars.api.arena.Team.PINK;
         case White:
            return de.marcely.bedwars.api.arena.Team.WHITE;
         case Light_Gray:
            return de.marcely.bedwars.api.arena.Team.LIGHT_GRAY;
         case Gray:
            return de.marcely.bedwars.api.arena.Team.GRAY;
         case Brown:
            return de.marcely.bedwars.api.arena.Team.BROWN;
         case Black:
            return de.marcely.bedwars.api.arena.Team.BLACK;
         default:
            return null;
      }
   }
}
