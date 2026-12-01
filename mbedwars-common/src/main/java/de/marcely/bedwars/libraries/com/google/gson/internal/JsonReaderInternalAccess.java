package de.marcely.bedwars.libraries.com.google.gson.internal;

import de.marcely.bedwars.libraries.com.google.gson.stream.JsonReader;

public abstract class JsonReaderInternalAccess {
   public static volatile JsonReaderInternalAccess INSTANCE;

   public abstract void promoteNameToValue(JsonReader var1);
}
