package de.marcely.bedwars.libraries.com.zaxxer.hikari.pool;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.RowIdLifetime;
import java.sql.SQLException;
import java.sql.Wrapper;

public final class HikariProxyDatabaseMetaData extends ProxyDatabaseMetaData implements DatabaseMetaData, Wrapper {
   @Override
   public boolean isWrapperFor(Class var1) { try {
      try {
         return super.delegate.isWrapperFor(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean allProceduresAreCallable() { try {
      try {
         return super.delegate.allProceduresAreCallable();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean allTablesAreSelectable() { try {
      try {
         return super.delegate.allTablesAreSelectable();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getURL() { try {
      try {
         return super.delegate.getURL();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getUserName() { try {
      try {
         return super.delegate.getUserName();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean isReadOnly() { try {
      try {
         return super.delegate.isReadOnly();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean nullsAreSortedHigh() { try {
      try {
         return super.delegate.nullsAreSortedHigh();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean nullsAreSortedLow() { try {
      try {
         return super.delegate.nullsAreSortedLow();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean nullsAreSortedAtStart() { try {
      try {
         return super.delegate.nullsAreSortedAtStart();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean nullsAreSortedAtEnd() { try {
      try {
         return super.delegate.nullsAreSortedAtEnd();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getDatabaseProductName() { try {
      try {
         return super.delegate.getDatabaseProductName();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getDatabaseProductVersion() { try {
      try {
         return super.delegate.getDatabaseProductVersion();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getDriverName() { try {
      try {
         return super.delegate.getDriverName();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getDriverVersion() { try {
      try {
         return super.delegate.getDriverVersion();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getDriverMajorVersion() {
      return super.delegate.getDriverMajorVersion();
   }

   @Override
   public int getDriverMinorVersion() {
      return super.delegate.getDriverMinorVersion();
   }

   @Override
   public boolean usesLocalFiles() { try {
      try {
         return super.delegate.usesLocalFiles();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean usesLocalFilePerTable() { try {
      try {
         return super.delegate.usesLocalFilePerTable();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsMixedCaseIdentifiers() { try {
      try {
         return super.delegate.supportsMixedCaseIdentifiers();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean storesUpperCaseIdentifiers() { try {
      try {
         return super.delegate.storesUpperCaseIdentifiers();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean storesLowerCaseIdentifiers() { try {
      try {
         return super.delegate.storesLowerCaseIdentifiers();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean storesMixedCaseIdentifiers() { try {
      try {
         return super.delegate.storesMixedCaseIdentifiers();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsMixedCaseQuotedIdentifiers() { try {
      try {
         return super.delegate.supportsMixedCaseQuotedIdentifiers();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean storesUpperCaseQuotedIdentifiers() { try {
      try {
         return super.delegate.storesUpperCaseQuotedIdentifiers();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean storesLowerCaseQuotedIdentifiers() { try {
      try {
         return super.delegate.storesLowerCaseQuotedIdentifiers();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean storesMixedCaseQuotedIdentifiers() { try {
      try {
         return super.delegate.storesMixedCaseQuotedIdentifiers();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getIdentifierQuoteString() { try {
      try {
         return super.delegate.getIdentifierQuoteString();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getSQLKeywords() { try {
      try {
         return super.delegate.getSQLKeywords();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getNumericFunctions() { try {
      try {
         return super.delegate.getNumericFunctions();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getStringFunctions() { try {
      try {
         return super.delegate.getStringFunctions();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getSystemFunctions() { try {
      try {
         return super.delegate.getSystemFunctions();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getTimeDateFunctions() { try {
      try {
         return super.delegate.getTimeDateFunctions();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getSearchStringEscape() { try {
      try {
         return super.delegate.getSearchStringEscape();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getExtraNameCharacters() { try {
      try {
         return super.delegate.getExtraNameCharacters();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsAlterTableWithAddColumn() { try {
      try {
         return super.delegate.supportsAlterTableWithAddColumn();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsAlterTableWithDropColumn() { try {
      try {
         return super.delegate.supportsAlterTableWithDropColumn();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsColumnAliasing() { try {
      try {
         return super.delegate.supportsColumnAliasing();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean nullPlusNonNullIsNull() { try {
      try {
         return super.delegate.nullPlusNonNullIsNull();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsConvert() { try {
      try {
         return super.delegate.supportsConvert();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsConvert(int var1, int var2) { try {
      try {
         return super.delegate.supportsConvert(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsTableCorrelationNames() { try {
      try {
         return super.delegate.supportsTableCorrelationNames();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsDifferentTableCorrelationNames() { try {
      try {
         return super.delegate.supportsDifferentTableCorrelationNames();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsExpressionsInOrderBy() { try {
      try {
         return super.delegate.supportsExpressionsInOrderBy();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsOrderByUnrelated() { try {
      try {
         return super.delegate.supportsOrderByUnrelated();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsGroupBy() { try {
      try {
         return super.delegate.supportsGroupBy();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsGroupByUnrelated() { try {
      try {
         return super.delegate.supportsGroupByUnrelated();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsGroupByBeyondSelect() { try {
      try {
         return super.delegate.supportsGroupByBeyondSelect();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsLikeEscapeClause() { try {
      try {
         return super.delegate.supportsLikeEscapeClause();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsMultipleResultSets() { try {
      try {
         return super.delegate.supportsMultipleResultSets();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsMultipleTransactions() { try {
      try {
         return super.delegate.supportsMultipleTransactions();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsNonNullableColumns() { try {
      try {
         return super.delegate.supportsNonNullableColumns();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsMinimumSQLGrammar() { try {
      try {
         return super.delegate.supportsMinimumSQLGrammar();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsCoreSQLGrammar() { try {
      try {
         return super.delegate.supportsCoreSQLGrammar();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsExtendedSQLGrammar() { try {
      try {
         return super.delegate.supportsExtendedSQLGrammar();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsANSI92EntryLevelSQL() { try {
      try {
         return super.delegate.supportsANSI92EntryLevelSQL();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsANSI92IntermediateSQL() { try {
      try {
         return super.delegate.supportsANSI92IntermediateSQL();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsANSI92FullSQL() { try {
      try {
         return super.delegate.supportsANSI92FullSQL();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsIntegrityEnhancementFacility() { try {
      try {
         return super.delegate.supportsIntegrityEnhancementFacility();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsOuterJoins() { try {
      try {
         return super.delegate.supportsOuterJoins();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsFullOuterJoins() { try {
      try {
         return super.delegate.supportsFullOuterJoins();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsLimitedOuterJoins() { try {
      try {
         return super.delegate.supportsLimitedOuterJoins();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getSchemaTerm() { try {
      try {
         return super.delegate.getSchemaTerm();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getProcedureTerm() { try {
      try {
         return super.delegate.getProcedureTerm();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getCatalogTerm() { try {
      try {
         return super.delegate.getCatalogTerm();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean isCatalogAtStart() { try {
      try {
         return super.delegate.isCatalogAtStart();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public String getCatalogSeparator() { try {
      try {
         return super.delegate.getCatalogSeparator();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsSchemasInDataManipulation() { try {
      try {
         return super.delegate.supportsSchemasInDataManipulation();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsSchemasInProcedureCalls() { try {
      try {
         return super.delegate.supportsSchemasInProcedureCalls();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsSchemasInTableDefinitions() { try {
      try {
         return super.delegate.supportsSchemasInTableDefinitions();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsSchemasInIndexDefinitions() { try {
      try {
         return super.delegate.supportsSchemasInIndexDefinitions();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsSchemasInPrivilegeDefinitions() { try {
      try {
         return super.delegate.supportsSchemasInPrivilegeDefinitions();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsCatalogsInDataManipulation() { try {
      try {
         return super.delegate.supportsCatalogsInDataManipulation();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsCatalogsInProcedureCalls() { try {
      try {
         return super.delegate.supportsCatalogsInProcedureCalls();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsCatalogsInTableDefinitions() { try {
      try {
         return super.delegate.supportsCatalogsInTableDefinitions();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsCatalogsInIndexDefinitions() { try {
      try {
         return super.delegate.supportsCatalogsInIndexDefinitions();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsCatalogsInPrivilegeDefinitions() { try {
      try {
         return super.delegate.supportsCatalogsInPrivilegeDefinitions();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsPositionedDelete() { try {
      try {
         return super.delegate.supportsPositionedDelete();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsPositionedUpdate() { try {
      try {
         return super.delegate.supportsPositionedUpdate();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsSelectForUpdate() { try {
      try {
         return super.delegate.supportsSelectForUpdate();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsStoredProcedures() { try {
      try {
         return super.delegate.supportsStoredProcedures();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsSubqueriesInComparisons() { try {
      try {
         return super.delegate.supportsSubqueriesInComparisons();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsSubqueriesInExists() { try {
      try {
         return super.delegate.supportsSubqueriesInExists();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsSubqueriesInIns() { try {
      try {
         return super.delegate.supportsSubqueriesInIns();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsSubqueriesInQuantifieds() { try {
      try {
         return super.delegate.supportsSubqueriesInQuantifieds();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsCorrelatedSubqueries() { try {
      try {
         return super.delegate.supportsCorrelatedSubqueries();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsUnion() { try {
      try {
         return super.delegate.supportsUnion();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsUnionAll() { try {
      try {
         return super.delegate.supportsUnionAll();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsOpenCursorsAcrossCommit() { try {
      try {
         return super.delegate.supportsOpenCursorsAcrossCommit();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsOpenCursorsAcrossRollback() { try {
      try {
         return super.delegate.supportsOpenCursorsAcrossRollback();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsOpenStatementsAcrossCommit() { try {
      try {
         return super.delegate.supportsOpenStatementsAcrossCommit();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsOpenStatementsAcrossRollback() { try {
      try {
         return super.delegate.supportsOpenStatementsAcrossRollback();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxBinaryLiteralLength() { try {
      try {
         return super.delegate.getMaxBinaryLiteralLength();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxCharLiteralLength() { try {
      try {
         return super.delegate.getMaxCharLiteralLength();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxColumnNameLength() { try {
      try {
         return super.delegate.getMaxColumnNameLength();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxColumnsInGroupBy() { try {
      try {
         return super.delegate.getMaxColumnsInGroupBy();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxColumnsInIndex() { try {
      try {
         return super.delegate.getMaxColumnsInIndex();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxColumnsInOrderBy() { try {
      try {
         return super.delegate.getMaxColumnsInOrderBy();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxColumnsInSelect() { try {
      try {
         return super.delegate.getMaxColumnsInSelect();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxColumnsInTable() { try {
      try {
         return super.delegate.getMaxColumnsInTable();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxConnections() { try {
      try {
         return super.delegate.getMaxConnections();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxCursorNameLength() { try {
      try {
         return super.delegate.getMaxCursorNameLength();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxIndexLength() { try {
      try {
         return super.delegate.getMaxIndexLength();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxSchemaNameLength() { try {
      try {
         return super.delegate.getMaxSchemaNameLength();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxProcedureNameLength() { try {
      try {
         return super.delegate.getMaxProcedureNameLength();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxCatalogNameLength() { try {
      try {
         return super.delegate.getMaxCatalogNameLength();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxRowSize() { try {
      try {
         return super.delegate.getMaxRowSize();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean doesMaxRowSizeIncludeBlobs() { try {
      try {
         return super.delegate.doesMaxRowSizeIncludeBlobs();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxStatementLength() { try {
      try {
         return super.delegate.getMaxStatementLength();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxStatements() { try {
      try {
         return super.delegate.getMaxStatements();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxTableNameLength() { try {
      try {
         return super.delegate.getMaxTableNameLength();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxTablesInSelect() { try {
      try {
         return super.delegate.getMaxTablesInSelect();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getMaxUserNameLength() { try {
      try {
         return super.delegate.getMaxUserNameLength();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getDefaultTransactionIsolation() { try {
      try {
         return super.delegate.getDefaultTransactionIsolation();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsTransactions() { try {
      try {
         return super.delegate.supportsTransactions();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsTransactionIsolationLevel(int var1) { try {
      try {
         return super.delegate.supportsTransactionIsolationLevel(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsDataDefinitionAndDataManipulationTransactions() { try {
      try {
         return super.delegate.supportsDataDefinitionAndDataManipulationTransactions();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsDataManipulationTransactionsOnly() { try {
      try {
         return super.delegate.supportsDataManipulationTransactionsOnly();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean dataDefinitionCausesTransactionCommit() { try {
      try {
         return super.delegate.dataDefinitionCausesTransactionCommit();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean dataDefinitionIgnoredInTransactions() { try {
      try {
         return super.delegate.dataDefinitionIgnoredInTransactions();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getProcedures(String var1, String var2, String var3) { try {
      try { if (false) throw (SQLException)null;
         return super.getProcedures(var1, var2, var3);
      } catch (SQLException var5) {
         throw this.checkException(var5);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getProcedureColumns(String var1, String var2, String var3, String var4) { try {
      try { if (false) throw (SQLException)null;
         return super.getProcedureColumns(var1, var2, var3, var4);
      } catch (SQLException var6) {
         throw this.checkException(var6);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getTables(String var1, String var2, String var3, String[] var4) { try {
      try { if (false) throw (SQLException)null;
         return super.getTables(var1, var2, var3, var4);
      } catch (SQLException var6) {
         throw this.checkException(var6);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getSchemas() { try {
      try { if (false) throw (SQLException)null;
         return super.getSchemas();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getCatalogs() { try {
      try { if (false) throw (SQLException)null;
         return super.getCatalogs();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getTableTypes() { try {
      try { if (false) throw (SQLException)null;
         return super.getTableTypes();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getColumns(String var1, String var2, String var3, String var4) { try {
      try { if (false) throw (SQLException)null;
         return super.getColumns(var1, var2, var3, var4);
      } catch (SQLException var6) {
         throw this.checkException(var6);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getColumnPrivileges(String var1, String var2, String var3, String var4) { try {
      try { if (false) throw (SQLException)null;
         return super.getColumnPrivileges(var1, var2, var3, var4);
      } catch (SQLException var6) {
         throw this.checkException(var6);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getTablePrivileges(String var1, String var2, String var3) { try {
      try { if (false) throw (SQLException)null;
         return super.getTablePrivileges(var1, var2, var3);
      } catch (SQLException var5) {
         throw this.checkException(var5);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getBestRowIdentifier(String var1, String var2, String var3, int var4, boolean var5) { try {
      try { if (false) throw (SQLException)null;
         return super.getBestRowIdentifier(var1, var2, var3, var4, var5);
      } catch (SQLException var7) {
         throw this.checkException(var7);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getVersionColumns(String var1, String var2, String var3) { try {
      try { if (false) throw (SQLException)null;
         return super.getVersionColumns(var1, var2, var3);
      } catch (SQLException var5) {
         throw this.checkException(var5);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getPrimaryKeys(String var1, String var2, String var3) { try {
      try { if (false) throw (SQLException)null;
         return super.getPrimaryKeys(var1, var2, var3);
      } catch (SQLException var5) {
         throw this.checkException(var5);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getImportedKeys(String var1, String var2, String var3) { try {
      try { if (false) throw (SQLException)null;
         return super.getImportedKeys(var1, var2, var3);
      } catch (SQLException var5) {
         throw this.checkException(var5);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getExportedKeys(String var1, String var2, String var3) { try {
      try { if (false) throw (SQLException)null;
         return super.getExportedKeys(var1, var2, var3);
      } catch (SQLException var5) {
         throw this.checkException(var5);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getCrossReference(String var1, String var2, String var3, String var4, String var5, String var6) { try {
      try { if (false) throw (SQLException)null;
         return super.getCrossReference(var1, var2, var3, var4, var5, var6);
      } catch (SQLException var8) {
         throw this.checkException(var8);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getTypeInfo() { try {
      try { if (false) throw (SQLException)null;
         return super.getTypeInfo();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getIndexInfo(String var1, String var2, String var3, boolean var4, boolean var5) { try {
      try { if (false) throw (SQLException)null;
         return super.getIndexInfo(var1, var2, var3, var4, var5);
      } catch (SQLException var7) {
         throw this.checkException(var7);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsResultSetType(int var1) { try {
      try {
         return super.delegate.supportsResultSetType(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsResultSetConcurrency(int var1, int var2) { try {
      try {
         return super.delegate.supportsResultSetConcurrency(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean ownUpdatesAreVisible(int var1) { try {
      try {
         return super.delegate.ownUpdatesAreVisible(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean ownDeletesAreVisible(int var1) { try {
      try {
         return super.delegate.ownDeletesAreVisible(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean ownInsertsAreVisible(int var1) { try {
      try {
         return super.delegate.ownInsertsAreVisible(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean othersUpdatesAreVisible(int var1) { try {
      try {
         return super.delegate.othersUpdatesAreVisible(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean othersDeletesAreVisible(int var1) { try {
      try {
         return super.delegate.othersDeletesAreVisible(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean othersInsertsAreVisible(int var1) { try {
      try {
         return super.delegate.othersInsertsAreVisible(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean updatesAreDetected(int var1) { try {
      try {
         return super.delegate.updatesAreDetected(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean deletesAreDetected(int var1) { try {
      try {
         return super.delegate.deletesAreDetected(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean insertsAreDetected(int var1) { try {
      try {
         return super.delegate.insertsAreDetected(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsBatchUpdates() { try {
      try {
         return super.delegate.supportsBatchUpdates();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getUDTs(String var1, String var2, String var3, int[] var4) { try {
      try { if (false) throw (SQLException)null;
         return super.getUDTs(var1, var2, var3, var4);
      } catch (SQLException var6) {
         throw this.checkException(var6);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsSavepoints() { try {
      try {
         return super.delegate.supportsSavepoints();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsNamedParameters() { try {
      try {
         return super.delegate.supportsNamedParameters();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsMultipleOpenResults() { try {
      try {
         return super.delegate.supportsMultipleOpenResults();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsGetGeneratedKeys() { try {
      try {
         return super.delegate.supportsGetGeneratedKeys();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getSuperTypes(String var1, String var2, String var3) { try {
      try { if (false) throw (SQLException)null;
         return super.getSuperTypes(var1, var2, var3);
      } catch (SQLException var5) {
         throw this.checkException(var5);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getSuperTables(String var1, String var2, String var3) { try {
      try { if (false) throw (SQLException)null;
         return super.getSuperTables(var1, var2, var3);
      } catch (SQLException var5) {
         throw this.checkException(var5);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getAttributes(String var1, String var2, String var3, String var4) { try {
      try { if (false) throw (SQLException)null;
         return super.getAttributes(var1, var2, var3, var4);
      } catch (SQLException var6) {
         throw this.checkException(var6);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsResultSetHoldability(int var1) { try {
      try {
         return super.delegate.supportsResultSetHoldability(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getResultSetHoldability() { try {
      try {
         return super.delegate.getResultSetHoldability();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getDatabaseMajorVersion() { try {
      try {
         return super.delegate.getDatabaseMajorVersion();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getDatabaseMinorVersion() { try {
      try {
         return super.delegate.getDatabaseMinorVersion();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getJDBCMajorVersion() { try {
      try {
         return super.delegate.getJDBCMajorVersion();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getJDBCMinorVersion() { try {
      try {
         return super.delegate.getJDBCMinorVersion();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public int getSQLStateType() { try {
      try {
         return super.delegate.getSQLStateType();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean locatorsUpdateCopy() { try {
      try {
         return super.delegate.locatorsUpdateCopy();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsStatementPooling() { try {
      try {
         return super.delegate.supportsStatementPooling();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public RowIdLifetime getRowIdLifetime() { try {
      try {
         return super.delegate.getRowIdLifetime();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getSchemas(String var1, String var2) { try {
      try { if (false) throw (SQLException)null;
         return super.getSchemas(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsStoredFunctionsUsingCallSyntax() { try {
      try {
         return super.delegate.supportsStoredFunctionsUsingCallSyntax();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean autoCommitFailureClosesAllResultSets() { try {
      try {
         return super.delegate.autoCommitFailureClosesAllResultSets();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getClientInfoProperties() { try {
      try { if (false) throw (SQLException)null;
         return super.getClientInfoProperties();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getFunctions(String var1, String var2, String var3) { try {
      try { if (false) throw (SQLException)null;
         return super.getFunctions(var1, var2, var3);
      } catch (SQLException var5) {
         throw this.checkException(var5);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getFunctionColumns(String var1, String var2, String var3, String var4) { try {
      try { if (false) throw (SQLException)null;
         return super.getFunctionColumns(var1, var2, var3, var4);
      } catch (SQLException var6) {
         throw this.checkException(var6);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public ResultSet getPseudoColumns(String var1, String var2, String var3, String var4) { try {
      try { if (false) throw (SQLException)null;
         return super.getPseudoColumns(var1, var2, var3, var4);
      } catch (SQLException var6) {
         throw this.checkException(var6);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean generatedKeyAlwaysReturned() { try {
      try {
         return super.delegate.generatedKeyAlwaysReturned();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public long getMaxLogicalLobSize() { try {
      try {
         return super.delegate.getMaxLogicalLobSize();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   @Override
   public boolean supportsRefCursors() { try {
      try {
         return super.delegate.supportsRefCursors();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyDatabaseMetaData._sneakyThrow(_st); } }

   HikariProxyDatabaseMetaData(ProxyConnection var1, DatabaseMetaData var2) {
      super(var1, var2);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
