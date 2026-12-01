package de.marcely.bedwars.libraries.com.google.gson;

import de.marcely.bedwars.libraries.com.google.gson.reflect.TypeToken;

public interface TypeAdapterFactory {
   <T> TypeAdapter<T> create(Gson var1, TypeToken<T> var2);
}
