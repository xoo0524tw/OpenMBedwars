package de.marcely.bedwars.libraries.com.google.gson;

import java.lang.reflect.Type;

public interface InstanceCreator<T> {
   T createInstance(Type var1);
}
