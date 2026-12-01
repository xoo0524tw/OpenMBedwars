package de.marcely.bedwars.storage.player;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public interface PlayerDataCallback<T extends AbstractPlayerData<?, ?>> {
   void onDataLoad(@Nullable T var1, boolean var2);
}
