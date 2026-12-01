package de.marcely.bedwars.libraries.com.google.gson;

import de.marcely.bedwars.libraries.com.google.gson.stream.JsonReader;
import java.io.IOException;

public interface ToNumberStrategy {
   Number readNumber(JsonReader var1) throws IOException;
}
