package com.seibel.distanthorizons.core.sql.repo;

import com.seibel.distanthorizons.core.api.internal.ClientApi;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.jar.EPlatform;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.sql.DatabaseUpdater;
import com.seibel.distanthorizons.core.sql.DbConnectionClosedException;
import com.seibel.distanthorizons.core.sql.DbCorruptedException;
import com.seibel.distanthorizons.core.sql.dto.IBaseDTO;
import com.seibel.distanthorizons.core.sql.repo.phantoms.AutoClosableTrackingWrapper;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractDhRepo<TKey, TDTO extends IBaseDTO<TKey>> implements AutoCloseable {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   public static final String DEFAULT_DATABASE_TYPE = "jdbc:dh_sqlite";
   public static final int TIMEOUT_SECONDS = 600;
   private static final ConcurrentHashMap<AbstractDhRepo<?, ?>, String> ACTIVE_CONNECTION_STRINGS_BY_REPO = new ConcurrentHashMap<>();
   private static final Set<String> CORRUPTED_DB_PATHS = Collections.newSetFromMap(new ConcurrentHashMap<>());
   private static final boolean USE_MEMORY_DATABASE = false;
   private final String connectionString;
   private final ConcurrentHashMap<Thread, Connection> connectionByThread = new ConcurrentHashMap<>();
   public final String databaseType;
   public final File databaseFile;
   public final Set<AutoClosableTrackingWrapper> openClosables = ConcurrentHashMap.newKeySet();
   public final Class<? extends TDTO> dtoClass;
   private final AtomicBoolean databaseCorruptedRef = new AtomicBoolean(false);
   private final AtomicBoolean repoClosedRef = new AtomicBoolean(false);
   private String selectSqlTemplate = null;
   private String existsSqlTemplate = null;
   private String deleteSqlTemplate = null;

   private final String getConnectionString() {
      return this.connectionString;
   }

   public AbstractDhRepo(String databaseType, File databaseFile, Class<? extends TDTO> dtoClass) throws SQLException, IOException {
      this.databaseType = databaseType;
      this.databaseFile = databaseFile;
      this.dtoClass = dtoClass;

      try {
         Class.forName("dh_sqlite.JDBC");
      } catch (ClassNotFoundException e) {
         throw new RuntimeException(e);
      }

      if (!databaseFile.exists()) {
         File parentFolder = databaseFile.getParentFile();
         if (parentFolder != null && !parentFolder.exists() && !parentFolder.mkdirs()) {
            throw new IOException("Unable to create the necessary parent folders for the database file at location [" + databaseFile.getPath() + "].");
         }

         if (!databaseFile.exists()) {
            try {
               boolean windowsLongFileWarning = databaseFile.createNewFile();
            } catch (IOException e) {
               throw new IOException("Unable to create database file at location [" + databaseFile.getPath() + "] due to error: [" + e.getMessage() + "]", e);
            }
         }
      }

      if (!databaseFile.exists()) {
         String databaseFilePath = databaseFile.getPath();
         String windowsLongFileWarning = "";
         if (databaseFilePath.length() > 250 && EPlatform.get() == EPlatform.WINDOWS) {
            String message = "§4Distant Horizons: File Path Length Issue.§r\nA file path was ["
               + databaseFilePath.length()
               + "] characters long. \nWindows only supports file paths up to 260 chars normally. \nPlease enable long file paths in Windows. \n";
            ClientApi.INSTANCE.queueSlowChatMessage(message);
            windowsLongFileWarning = "Potential fix: enable long file paths in Windows.";
         }

         throw new IOException(
            "Unable to create database file at location ["
               + databaseFile.getPath()
               + "], please make sure the folder and file has the correct permissions. "
               + windowsLongFileWarning
         );
      } else {
         if (!databaseFile.canRead()) {
            throw new IOException(
               "Unable to read database file at location [" + databaseFile.getPath() + "], please make sure the folder and file has the correct permissions."
            );
         }

         if (!databaseFile.canWrite()) {
            throw new IOException(
               "Unable to write database file at location [" + databaseFile.getPath() + "], please make sure the folder and file aren't set to read-only."
            );
         }

         this.connectionString = this.databaseType + ":" + this.databaseFile.getPath();
         ACTIVE_CONNECTION_STRINGS_BY_REPO.put(this, this.connectionString);
         DatabaseUpdater.runAutoUpdateScripts(this);
      }
   }

   public abstract String getTableName();

   @Nullable
   public abstract TDTO convertResultSetToDto(ResultSet var1) throws ClassCastException, IOException, SQLException;

   protected abstract String CreateParameterizedWhereString();

   protected void setPreparedStatementWhereClause(PreparedStatement statement, TKey key) throws SQLException {
      this.setPreparedStatementWhereClause(statement, 1, key);
   }

   protected abstract int setPreparedStatementWhereClause(PreparedStatement var1, int var2, TKey var3) throws SQLException;

   @Nullable
   public abstract PreparedStatement createUpsertStatement(TDTO var1) throws SQLException;

   public TDTO getByKey(TKey primaryKey) {
      try {
         PreparedStatement statement = this.createSelectStatementByKey(primaryKey);

         IBaseDTO var4;
         label89: {
            try {
               ResultSet resultSet = this.query(statement);

               label91: {
                  try {
                     if (resultSet == null || !resultSet.next()) {
                        var4 = null;
                        break label91;
                     }

                     var4 = this.convertResultSetToDto(resultSet);
                  } catch (Throwable var8) {
                     if (resultSet != null) {
                        try {
                           resultSet.close();
                        } catch (Throwable var7) {
                           var8.addSuppressed(var7);
                        }
                     }

                     throw var8;
                  }

                  if (resultSet != null) {
                     resultSet.close();
                  }
                  break label89;
               }

               if (resultSet != null) {
                  resultSet.close();
               }
            } catch (Throwable var9) {
               if (statement != null) {
                  try {
                     statement.close();
                  } catch (Throwable var6) {
                     var9.addSuppressed(var6);
                  }
               }

               throw var9;
            }

            if (statement != null) {
               statement.close();
            }

            return (TDTO)var4;
         }

         if (statement != null) {
            statement.close();
         }

         return (TDTO)var4;
      } catch (SQLException | IOException e) {
         if (!(e instanceof SQLException) || !DbConnectionClosedException.isClosedException((SQLException)e)) {
            LOGGER.warn(
               "Unexpected issue deserializing DTO ["
                  + this.dtoClass.getSimpleName()
                  + "] with primary key ["
                  + primaryKey
                  + "]. Error: ["
                  + e.getMessage()
                  + "].",
               e
            );
         }

         return null;
      }
   }

   public void save(TDTO dto) {
      try {
         PreparedStatement statement = this.createUpsertStatement(dto);

         try {
            ResultSet result = this.query(statement);
            if (result != null) {
               result.close();
            }
         } catch (Throwable var6) {
            if (statement != null) {
               try {
                  statement.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (statement != null) {
            statement.close();
         }
      } catch (DbConnectionClosedException var7) {
      } catch (SQLException e) {
         String message = "Unexpected DTO save error: [" + e.getMessage() + "].";
         LOGGER.error(message);
         throw new RuntimeException(message, e);
      }
   }

   public void delete(TDTO dto) {
      this.deleteWithKey(dto.getKey());
   }

   public void deleteWithKey(TKey key) {
      try {
         PreparedStatement statement = this.createDeleteStatementByKey(key);

         try {
            ResultSet result = this.query(statement);
            if (result != null) {
               result.close();
            }
         } catch (Throwable var6) {
            if (statement != null) {
               try {
                  statement.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (statement != null) {
            statement.close();
         }
      } catch (SQLException e) {
         throw new RuntimeException(e);
      }
   }

   public void deleteAll() {
      String sql = "DELETE FROM " + this.getTableName();

      try {
         PreparedStatement statement = this.createPreparedStatement(sql);

         try {
            ResultSet result = this.query(statement);
            if (result != null) {
               result.close();
            }
         } catch (Throwable var6) {
            if (statement != null) {
               try {
                  statement.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (statement != null) {
            statement.close();
         }
      } catch (SQLException e) {
         throw new RuntimeException(e);
      }
   }

   public boolean exists(TDTO dto) {
      return this.existsWithKey(dto.getKey());
   }

   public boolean existsWithKey(TKey key) {
      try {
         PreparedStatement statement = this.createExistsStatementByKey(key);

         boolean var4;
         try {
            ResultSet result = this.query(statement);

            try {
               var4 = result != null && result.getInt("existingCount") != 0;
            } catch (Throwable var8) {
               if (result != null) {
                  try {
                     result.close();
                  } catch (Throwable var7) {
                     var8.addSuppressed(var7);
                  }
               }

               throw var8;
            }

            if (result != null) {
               result.close();
            }
         } catch (Throwable var9) {
            if (statement != null) {
               try {
                  statement.close();
               } catch (Throwable var6) {
                  var9.addSuppressed(var6);
               }
            }

            throw var9;
         }

         if (statement != null) {
            statement.close();
         }

         return var4;
      } catch (SQLException e) {
         return false;
      }
   }

   @Nullable
   public Map<String, Object> queryDictionaryFirst(String sql) {
      try {
         List<Map<String, Object>> objectList = this.queryDictionary(sql);
         return !objectList.isEmpty() ? objectList.get(0) : null;
      } catch (DbConnectionClosedException e) {
         return null;
      }
   }

   private List<Map<String, Object>> queryDictionary(String sql) throws RuntimeException, DbConnectionClosedException {
      Connection connection = this.getConnection();
      if (connection == null) {
         return new ArrayList<>();
      }

      try {
         Statement statement = connection.createStatement();

         List var6;
         try {
            statement.setQueryTimeout(600);
            boolean resultSetPresent = statement.execute(sql);
            ResultSet resultSet = AutoClosableTrackingWrapper.wrap(ResultSet.class, statement.getResultSet(), this.openClosables);

            try {
               var6 = this.convertResultSetToDictionaryList(resultSet, resultSetPresent);
            } catch (Throwable var10) {
               if (resultSet != null) {
                  try {
                     resultSet.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (resultSet != null) {
               resultSet.close();
            }
         } catch (Throwable var11) {
            if (statement != null) {
               try {
                  statement.close();
               } catch (Throwable var8) {
                  var11.addSuppressed(var8);
               }
            }

            throw var11;
         }

         if (statement != null) {
            statement.close();
         }

         return var6;
      } catch (SQLException e) {
         if (DbConnectionClosedException.isClosedException(e)) {
            return new ArrayList<>();
         }

         String message = "Unexpected Query error: [" + e.getMessage() + "], for script: [" + sql + "].";
         LOGGER.error(message, e);
         throw new RuntimeException(message, e);
      }
   }

   @Nullable
   public ResultSet query(@Nullable PreparedStatement statement) throws RuntimeException {
      if (this.databaseCorruptedRef.get()) {
         return null;
      }

      if (statement == null) {
         return null;
      }

      if (this.repoClosedRef.get()) {
         return null;
      }

      try {
         statement.setQueryTimeout(600);
         boolean resultSetPresent = statement.execute();
         if (resultSetPresent) {
            ResultSet resultSet = statement.getResultSet();
            return AutoClosableTrackingWrapper.wrap(ResultSet.class, resultSet, this.openClosables);
         } else {
            return null;
         }
      } catch (SQLException var6) {
         SQLException e = var6;
         if (DbConnectionClosedException.isClosedException(var6)) {
            return null;
         }

         if (DbCorruptedException.isCorruptedException(var6)) {
            synchronized (this) {
               if (!this.databaseCorruptedRef.getAndSet(true) && CORRUPTED_DB_PATHS.add(this.databaseFile.getPath())) {
                  LOGGER.error(
                     "DH database file at ["
                        + this.databaseFile.getPath()
                        + "] is corrupted. \nAll operations to this DB are disabled, DH may behave strangely if you continue playing. \nPlease leave the world and delete the corrupted database file to fix. \nError: ["
                        + e.getMessage()
                        + "]",
                     e
                  );
                  ClientApi.INSTANCE
                     .queueSlowChatMessage(
                        "§4§lDH database is corrupted.§r\nDH will behave strangely if your continue playing. \nPlease leave the world and delete the corrupted database file at: \n§e"
                           + this.databaseFile.getPath()
                           + "§r"
                           + "\nto resolve the issue. \n"
                     );
               }

               return null;
            }
         } else {
            String message = "Unexpected Query error: [" + var6.getMessage() + "], for prepared statement: [" + statement + "].";
            LOGGER.error(message, var6);
            throw new RuntimeException(message, var6);
         }
      }
   }

   @Nullable
   public PreparedStatement createPreparedStatement(String sql) throws RuntimeException {
      if (this.repoClosedRef.get()) {
         return null;
      }

      try {
         PreparedStatement statement = this.getConnection().prepareStatement(sql);
         statement.setQueryTimeout(600);
         return AutoClosableTrackingWrapper.wrap(PreparedStatement.class, statement, this.openClosables);
      } catch (SQLException e) {
         if (DbConnectionClosedException.isClosedException(e)) {
            return null;
         }

         String message = "Unexpected error: [" + e.getMessage() + "], preparing statement: [" + sql + "].";
         LOGGER.error(message);
         throw new RuntimeException(message, e);
      }
   }

   @Nullable
   public Connection getConnection() {
      if (this.repoClosedRef.get()) {
         return null;
      }

      Thread thread = Thread.currentThread();
      return this.connectionByThread.computeIfAbsent(thread, newThread -> {
         try {
            Connection connection = DriverManager.getConnection(this.getConnectionString());
            Statement statement = connection.createStatement();

            try {
               statement.setQueryTimeout(600);
               int syncMode = Config.Common.LodBuilding.databaseSyncMode.get().value;
               statement.execute("PRAGMA synchronous = " + syncMode + ";");
            } catch (Throwable t$) {
               if (statement != null) {
                  try {
                     statement.close();
                  } catch (Throwable x2) {
                     t$.addSuppressed(x2);
                  }
               }

               throw t$;
            }

            if (statement != null) {
               statement.close();
            }

            return connection;
         } catch (SQLException e) {
            LOGGER.error("Failed to get connection for thread [" + newThread.getName() + "] with connection string [" + this.getConnectionString() + "].", e);
            throw new RuntimeException(e);
         }
      });
   }

   @Override
   public void close() {
      this.repoClosedRef.set(true);

      try {
         Enumeration<Thread> threads = this.connectionByThread.keys();

         while (threads.hasMoreElements()) {
            Thread thread = threads.nextElement();
            Connection connection = this.connectionByThread.remove(thread);
            if (connection != null) {
               int waitCount = 0;

               while (this.openClosables.size() != 0 && waitCount < 10) {
                  waitCount++;

                  try {
                     Thread.sleep(100L);
                  } catch (Exception var12) {
                  }
               }

               int openClosableCount = this.openClosables.size();
               if (openClosableCount != 0) {
                  LOGGER.warn(
                     "["
                        + openClosableCount
                        + "] objects not closed for repo ["
                        + this.getClass().getSimpleName()
                        + "]-["
                        + this.getTableName()
                        + "] with connection: ["
                        + this.connectionString
                        + "]. A memory leak may be present and closing this connection may take longer than normal."
                  );
                  StringBuilder stringBuilder = new StringBuilder();
                  stringBuilder.append("Unclosed objects: \n");
                  HashMap<String, AtomicInteger> unclosedObjectCountsByString = this.getUnclosedObjectStringsAndCounts();

                  for (String objString : unclosedObjectCountsByString.keySet()) {
                     AtomicInteger countRef = unclosedObjectCountsByString.get(objString);
                     if (countRef != null) {
                        stringBuilder.append("[" + countRef.get() + "] - [" + objString + "] \n");
                     }
                  }

                  LOGGER.warn(stringBuilder.toString());
               }

               try {
                  if (!connection.isClosed()) {
                     LOGGER.debug("Closing database connection: [" + this.connectionString + "]-[" + thread.getName() + "]...");
                     connection.close();
                     LOGGER.debug("Finished closing database connection: [" + this.connectionString + "]-[" + thread.getName() + "].");
                  }
               } catch (SQLException e) {
                  LOGGER.error("Unable to close the connection [" + this.connectionString + "], error: [" + e.getMessage() + "]");
               }
            }
         }
      } catch (Exception e) {
         LOGGER.error("Unexpected issue closing repo with connection [" + this.connectionString + "], error: [" + e.getMessage() + "]");
         throw new RuntimeException(e);
      }

      ACTIVE_CONNECTION_STRINGS_BY_REPO.remove(this);
   }

   public static void closeAllConnections() {
      LOGGER.info("Closing all [" + ACTIVE_CONNECTION_STRINGS_BY_REPO.size() + "] databases...");
      Enumeration<AbstractDhRepo<?, ?>> repos = ACTIVE_CONNECTION_STRINGS_BY_REPO.keys();

      while (repos.hasMoreElements()) {
         AbstractDhRepo<?, ?> repo = repos.nextElement();
         ACTIVE_CONNECTION_STRINGS_BY_REPO.remove(repo);

         try {
            repo.close();
         } catch (Exception e) {
            LOGGER.error("Unable to close the repo [" + repo.connectionString + "], error: [" + e.getMessage() + "]");
         }
      }

      ACTIVE_CONNECTION_STRINGS_BY_REPO.clear();
      CORRUPTED_DB_PATHS.clear();
   }

   private List<Map<String, Object>> convertResultSetToDictionaryList(ResultSet resultSet, boolean resultSetPresent) throws SQLException {
      if (resultSetPresent) {
         List<Map<String, Object>> resultList = convertResultSetToDictionaryList(resultSet);
         resultSet.close();
         return resultList;
      }

      if (resultSet != null) {
         resultSet.close();
      }

      return new ArrayList<>();
   }

   private static List<Map<String, Object>> convertResultSetToDictionaryList(ResultSet resultSet) throws SQLException {
      List<Map<String, Object>> list = new ArrayList<>();
      ResultSetMetaData resultMetaData = resultSet.getMetaData();
      int resultColumnCount = resultMetaData.getColumnCount();

      while (resultSet.next()) {
         HashMap<String, Object> object = new HashMap<>();

         for (int columnIndex = 1; columnIndex <= resultColumnCount; columnIndex++) {
            String columnName = resultMetaData.getColumnName(columnIndex);
            if (columnName == null || columnName.isEmpty()) {
               throw new RuntimeException(
                  "SQL result set is missing a column name for column [" + resultMetaData.getTableName(columnIndex) + "." + columnIndex + "]."
               );
            }

            String columnType = resultMetaData.getColumnTypeName(columnIndex).toUpperCase();
            Object columnValue;
            switch (columnType) {
               case "BIGINT":
                  columnValue = resultSet.getLong(columnIndex);
                  break;
               case "SMALLINT":
                  columnValue = resultSet.getShort(columnIndex);
                  break;
               case "TINYINT":
                  columnValue = resultSet.getByte(columnIndex);
                  break;
               default:
                  columnValue = resultSet.getObject(columnIndex);
            }

            object.put(columnName, columnValue);
         }

         list.add(object);
      }

      return list;
   }

   public HashMap<String, AtomicInteger> getUnclosedObjectStringsAndCounts() {
      HashMap<String, AtomicInteger> closableCountsByToString = new HashMap<>();

      for (AutoClosableTrackingWrapper closableWrapper : this.openClosables) {
         String str = closableWrapper.wrappedClosable.getClass().getSimpleName();
         if (closableWrapper.wrappedClosable instanceof ResultSet) {
            str = str + " @ " + closableWrapper.wrappedClosable.toString();
         } else if (closableWrapper.wrappedClosable instanceof PreparedStatement) {
            String sql = closableWrapper.wrappedClosable.toString();
            int parametersIndex = sql.indexOf("\n parameters=");
            if (parametersIndex != -1) {
               sql = sql.substring(0, parametersIndex);
            }

            str = str + " @ " + sql;
         } else {
            str = str + " @ " + closableWrapper.wrappedClosable.toString();
         }

         closableCountsByToString.compute(str, (stringVal, countRef) -> {
            if (countRef == null) {
               countRef = new AtomicInteger(0);
            }

            countRef.incrementAndGet();
            return (AtomicInteger)countRef;
         });
      }

      return closableCountsByToString;
   }

   public PreparedStatement createSelectStatementByKey(TKey key) throws SQLException {
      if (this.selectSqlTemplate == null) {
         this.selectSqlTemplate = "SELECT * FROM " + this.getTableName() + " WHERE " + this.CreateParameterizedWhereString();
      }

      PreparedStatement statement = this.createPreparedStatement(this.selectSqlTemplate);
      if (statement == null) {
         return null;
      }

      this.setPreparedStatementWhereClause(statement, key);
      return statement;
   }

   public PreparedStatement createExistsStatementByKey(TKey key) throws SQLException {
      if (this.existsSqlTemplate == null) {
         this.existsSqlTemplate = "SELECT EXISTS(SELECT 1 FROM "
            + this.getTableName()
            + " WHERE "
            + this.CreateParameterizedWhereString()
            + ") as 'existingCount'";
      }

      PreparedStatement statement = this.createPreparedStatement(this.existsSqlTemplate);
      if (statement == null) {
         return null;
      }

      this.setPreparedStatementWhereClause(statement, key);
      return statement;
   }

   public PreparedStatement createDeleteStatementByKey(TKey key) throws SQLException {
      if (this.deleteSqlTemplate == null) {
         this.deleteSqlTemplate = "DELETE FROM " + this.getTableName() + " WHERE " + this.CreateParameterizedWhereString();
      }

      PreparedStatement statement = this.createPreparedStatement(this.deleteSqlTemplate);
      if (statement == null) {
         return null;
      }

      this.setPreparedStatementWhereClause(statement, key);
      return statement;
   }
}
