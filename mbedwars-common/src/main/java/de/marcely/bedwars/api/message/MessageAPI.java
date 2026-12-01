package de.marcely.bedwars.api.message;

import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import java.util.Collection;
import java.util.Set;

public interface MessageAPI {
   MessageProcessor getProcessor();

   void setProcessor(MessageProcessor var1);

   MessageProcessor getDefaultProcessor();

   PlayerLocaleFetcher getLocaleFetcher();

   void setLocaleFetcher(PlayerLocaleFetcher var1);

   PlayerLocaleFetcher getDefaultLocaleFetcher();

   Set<String> getStoredLocales();

   boolean registerDefaultMappings(DefaultMessageMappings var1);

   boolean unregisterDefaultMappings(DefaultMessageMappings var1);

   Collection<DefaultMessageMappings> getDefaultMappings();

   static MessageAPI get() {
      return BedwarsAPILayer.INSTANCE.getMessageAPI();
   }
}
