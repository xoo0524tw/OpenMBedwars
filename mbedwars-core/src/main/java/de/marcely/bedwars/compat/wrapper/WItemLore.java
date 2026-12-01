package de.marcely.bedwars.compat.wrapper;

import java.util.List;
import java.util.function.UnaryOperator;

public interface WItemLore {
   void add(String var1);

   void addAll(List<String> var1);

   void addEmptyLine();

   void setLine(int var1, String var2);

   void transformLines(UnaryOperator<String> var1);

   boolean hasLore();

   int size();

   void apply();
}
