package de.marcely.bedwars.libraries.com.zaxxer.hikari;

import java.sql.SQLException;

public interface SQLExceptionOverride {
   default SQLExceptionOverride.Override adjudicate(SQLException var1) {
      return SQLExceptionOverride.Override.CONTINUE_EVICT;
   }

   enum Override {
      CONTINUE_EVICT,
      DO_NOT_EVICT;
   }
}
