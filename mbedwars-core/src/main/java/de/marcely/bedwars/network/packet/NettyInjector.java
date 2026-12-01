package de.marcely.bedwars.network.packet;

public interface NettyInjector {
   String Wk = "MBedwars_NI";

   boolean inject();

   boolean uninject();
}
