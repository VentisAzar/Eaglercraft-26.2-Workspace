package com.seibel.distanthorizons.core.sql.repo;

import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.sql.DbConnectionClosedException;
import com.seibel.distanthorizons.core.sql.dto.ChunkHashDTO;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Map.Entry;
import org.jetbrains.annotations.Nullable;

public class ChunkHashRepo extends AbstractDhRepo<DhChunkPos, ChunkHashDTO> {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private final String upsertSqlTemplate = "INSERT INTO "
      + this.getTableName()
      + " (\n   ChunkPosX, ChunkPosZ, \n   ChunkHash, \n   LastModifiedUnixDateTime, CreatedUnixDateTime) \nVALUES( \n    ?, ?, \n    ?, \n    ?, ? \n) \nON CONFLICT(ChunkPosX, ChunkPosZ) DO UPDATE SET \n    ChunkHash = excluded.ChunkHash \n   ,LastModifiedUnixDateTime = excluded.LastModifiedUnixDateTime";

   public ChunkHashRepo(String databaseType, File databaseFile) throws SQLException, IOException {
      super(databaseType, databaseFile, ChunkHashDTO.class);
   }

   @Override
   public String getTableName() {
      return "ChunkHash";
   }

   @Override
   protected String CreateParameterizedWhereString() {
      return "ChunkPosX = ? AND ChunkPosZ = ?";
   }

   protected int setPreparedStatementWhereClause(PreparedStatement statement, int index, DhChunkPos pos) throws SQLException {
      statement.setInt(index++, pos.getX());
      statement.setInt(index++, pos.getZ());
      return index;
   }

   @Nullable
   public ChunkHashDTO convertResultSetToDto(ResultSet resultSet) throws ClassCastException, SQLException {
      int posX = resultSet.getInt("ChunkPosX");
      int posZ = resultSet.getInt("ChunkPosZ");
      int chunkHash = resultSet.getInt("ChunkHash");
      return new ChunkHashDTO(new DhChunkPos(posX, posZ), chunkHash);
   }

   public PreparedStatement createUpsertStatement(ChunkHashDTO dto) throws SQLException {
      PreparedStatement statement = this.createPreparedStatement(this.upsertSqlTemplate);
      if (statement == null) {
         return null;
      }

      int i = 1;
      statement.setObject(i++, dto.pos.getX());
      statement.setObject(i++, dto.pos.getZ());
      statement.setObject(i++, dto.chunkHash);
      statement.setObject(i++, System.currentTimeMillis());
      statement.setObject(i++, System.currentTimeMillis());
      return statement;
   }

   public void saveAll(Map<DhChunkPos, Integer> chunkHashByPos) {
      try {
         PreparedStatement statement = this.createPreparedStatement(this.upsertSqlTemplate);

         label106: {
            try {
               if (statement == null) {
                  break label106;
               }

               long unixTime = System.currentTimeMillis();

               for (Entry<DhChunkPos, Integer> entry : chunkHashByPos.entrySet()) {
                  int i = 1;
                  statement.setObject(i++, entry.getKey().getX());
                  statement.setObject(i++, entry.getKey().getZ());
                  statement.setObject(i++, entry.getValue());
                  statement.setObject(i++, unixTime);
                  statement.setObject(i++, unixTime);
                  statement.addBatch();
               }

               Connection dbConnection = statement.getConnection();
               dbConnection.setAutoCommit(false);

               try {
                  statement.executeBatch();
                  dbConnection.commit();
               } finally {
                  dbConnection.rollback();
                  dbConnection.setAutoCommit(true);
               }
            } catch (Throwable var15) {
               if (statement != null) {
                  try {
                     statement.close();
                  } catch (Throwable var13) {
                     var15.addSuppressed(var13);
                  }
               }

               throw var15;
            }

            if (statement != null) {
               statement.close();
            }

            return;
         }

         if (statement != null) {
            statement.close();
         }

         return;
      } catch (SQLException e) {
         if (!DbConnectionClosedException.isClosedException(e)) {
            LOGGER.error("Unexpected error saving [" + chunkHashByPos.size() + "] chunk hashes, error: [" + e.getMessage() + "].", e);
         }
      }
   }
}
