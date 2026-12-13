package com.seibel.distanthorizons.core.sql.repo;

import com.seibel.distanthorizons.api.enums.config.EDhApiDataCompressionMode;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.sql.DbConnectionClosedException;
import com.seibel.distanthorizons.core.sql.dto.FullDataSourceV2DTO;
import com.seibel.distanthorizons.core.util.BoolUtil;
import com.seibel.distanthorizons.core.util.ListUtil;
import com.seibel.distanthorizons.core.util.objects.dataStreams.DhDataInputStream;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListCheckout;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

public class FullDataSourceV2Repo extends AbstractDhRepo<Long, FullDataSourceV2DTO> {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private final String getAdjForDirectionSqlTemplate = "SELECT \n   DataChecksum, \n   ColumnGenerationStep, ColumnWorldCompressionMode, Mapping, \n   DataFormatVersion, CompressionMode, ApplyToParent, ApplyToChildren, Regenerate, \n   LastModifiedUnixDateTime, CreatedUnixDateTime, \n   DIRECTION_ENUM as AdjData \nFROM "
      + this.getTableName()
      + "\n   WHERE DetailLevel = ? AND PosX = ? AND PosZ = ?; \n";
   private final String getAdjForNorthDirTemplate = this.getAdjForDirectionSqlTemplate.replace("DIRECTION_ENUM", "NorthAdjData");
   private final String getAdjForSouthDirTemplate = this.getAdjForDirectionSqlTemplate.replace("DIRECTION_ENUM", "SouthAdjData");
   private final String getAdjForEastDirTemplate = this.getAdjForDirectionSqlTemplate.replace("DIRECTION_ENUM", "EastAdjData");
   private final String getAdjForWestDirTemplate = this.getAdjForDirectionSqlTemplate.replace("DIRECTION_ENUM", "WestAdjData");
   private final String setApplyToParentSql = "UPDATE " + this.getTableName() + " \nSET ApplyToParent = ? \nWHERE DetailLevel = ? AND PosX = ? AND PosZ = ?";
   private final String setApplyToChildrenSql = "UPDATE "
      + this.getTableName()
      + " \nSET ApplyToChildren = ? \nWHERE DetailLevel = ? AND PosX = ? AND PosZ = ?";
   private final String setRegenerateToChildrenSql = "UPDATE "
      + this.getTableName()
      + " \nSET Regenerate = ? \nWHERE DetailLevel = ? AND PosX = ? AND PosZ = ?";
   private final String getParentPositionsToUpdateSql = "SELECT DetailLevel, PosX, PosZ,    abs((PosX << (6 + DetailLevel)) - ?) + abs((PosZ << (6 + DetailLevel)) - ?) AS Distance FROM "
      + this.getTableName()
      + " WHERE ApplyToParent = 1 ORDER BY Distance ASC LIMIT ?; ";
   private final String getChildPositionsToUpdateSql = "SELECT DetailLevel, PosX, PosZ,    abs((PosX << (6 + DetailLevel)) - ?) + abs((PosZ << (6 + DetailLevel)) - ?) AS Distance FROM "
      + this.getTableName()
      + " WHERE ApplyToChildren = 1 ORDER BY Distance ASC LIMIT ?; ";
   private final String getRegenPositionsToUpdateSql = "SELECT DetailLevel, PosX, PosZ,    abs((PosX << (6 + DetailLevel)) - ?) + abs((PosZ << (6 + DetailLevel)) - ?) AS Distance FROM "
      + this.getTableName()
      + " WHERE Regenerate = 1    AND Distance <= ? ORDER BY Distance ASC LIMIT ?; ";
   private final String getColumnGenerationStepSql = "select ColumnGenerationStep, CompressionMode, DataFormatVersion from "
      + this.getTableName()
      + " WHERE DetailLevel = ? AND PosX = ? AND PosZ = ?";
   private final String getRegenChunkCountLimitedSql = "SELECT SUM(power(2, RegenList.SectionDetailLevel + 6)) as ChunkCount \nFROM \n( \n   select DetailLevel as SectionDetailLevel, \n       abs((PosX << (6 + DetailLevel)) - ?) + abs((PosZ << (6 + DetailLevel)) - ?) AS Distance \n   FROM "
      + this.getTableName()
      + " \n   WHERE Regenerate = 1 \n       AND Distance <= ? \n) as RegenList;";
   private final String getTimestampForPosSql = "SELECT LastModifiedUnixDateTime FROM "
      + this.getTableName()
      + " WHERE DetailLevel = ? AND PosX = ? AND PosZ = ?;";
   private final String getTimestampForRangeSql = "SELECT PosX, PosZ, LastModifiedUnixDateTime FROM "
      + this.getTableName()
      + " WHERE DetailLevel = ? AND PosX BETWEEN ? AND ? AND PosZ BETWEEN ? AND ?;";
   private final String getAllPositionsSql = "select DetailLevel, PosX, PosZ from " + this.getTableName() + "; ";
   private final String getDataSizeInBytesSql = "select LENGTH(Data) as dataSize from "
      + this.getTableName()
      + " WHERE DetailLevel = ? AND PosX = ? AND PosZ = ?";
   private final String getTotalDataSizeInBytesSql = "select SUM(LENGTH(Data)) as dataSize from " + this.getTableName() + "; ";

   public FullDataSourceV2Repo(String databaseType, File databaseFile) throws SQLException, IOException {
      super(databaseType, databaseFile, FullDataSourceV2DTO.class);
   }

   @Override
   public String getTableName() {
      return "FullData";
   }

   @Override
   protected String CreateParameterizedWhereString() {
      return "DetailLevel = ? AND PosX = ? AND PosZ = ?";
   }

   protected int setPreparedStatementWhereClause(PreparedStatement statement, int index, Long pos) throws SQLException {
      int detailLevel = DhSectionPos.getDetailLevel(pos) - 6;
      statement.setInt(index++, detailLevel);
      statement.setInt(index++, DhSectionPos.getX(pos));
      statement.setInt(index++, DhSectionPos.getZ(pos));
      return index;
   }

   @Nullable
   public FullDataSourceV2DTO convertResultSetToDto(ResultSet resultSet) throws ClassCastException, IOException, SQLException {
      return this.convertResultSetToDto(resultSet, true);
   }

   public FullDataSourceV2DTO convertResultSetToDto(ResultSet resultSet, boolean includeAdjacent) throws ClassCastException, IOException, SQLException {
      byte detailLevel = resultSet.getByte("DetailLevel");
      byte sectionDetailLevel = (byte)(detailLevel + 6);
      int posX = resultSet.getInt("PosX");
      int posZ = resultSet.getInt("PosZ");
      long pos = DhSectionPos.encode(sectionDetailLevel, posX, posZ);
      int dataChecksum = resultSet.getInt("DataChecksum");
      byte dataFormatVersion = resultSet.getByte("DataFormatVersion");
      byte compressionModeValue = resultSet.getByte("CompressionMode");
      boolean applyToParent = resultSet.getInt("ApplyToParent") == 1;
      boolean applyToChildren = resultSet.getInt("ApplyToChildren") == 1;
      boolean regenerate = resultSet.getInt("Regenerate") == 1;
      long lastModifiedUnixDateTime = resultSet.getLong("LastModifiedUnixDateTime");
      long createdUnixDateTime = resultSet.getLong("CreatedUnixDateTime");
      FullDataSourceV2DTO dto = FullDataSourceV2DTO.CreateEmptyDataSourceForDecoding();
      dto.compressedDataByteArray = putAllBytes(resultSet.getBinaryStream("Data"), dto.compressedDataByteArray);
      dto.compressedColumnGenStepByteArray = putAllBytes(resultSet.getBinaryStream("ColumnGenerationStep"), dto.compressedColumnGenStepByteArray);
      dto.compressedWorldCompressionModeByteArray = putAllBytes(
         resultSet.getBinaryStream("ColumnWorldCompressionMode"), dto.compressedWorldCompressionModeByteArray
      );
      dto.compressedMappingByteArray = putAllBytes(resultSet.getBinaryStream("Mapping"), dto.compressedMappingByteArray);
      if (includeAdjacent) {
         dto.compressedNorthAdjDataByteArray = putAllBytes(resultSet.getBinaryStream("NorthAdjData"), dto.compressedNorthAdjDataByteArray);
         dto.compressedSouthAdjDataByteArray = putAllBytes(resultSet.getBinaryStream("SouthAdjData"), dto.compressedSouthAdjDataByteArray);
         dto.compressedEastAdjDataByteArray = putAllBytes(resultSet.getBinaryStream("EastAdjData"), dto.compressedEastAdjDataByteArray);
         dto.compressedWestAdjDataByteArray = putAllBytes(resultSet.getBinaryStream("WestAdjData"), dto.compressedWestAdjDataByteArray);
      }

      dto.pos = pos;
      dto.dataChecksum = dataChecksum;
      dto.dataFormatVersion = dataFormatVersion;
      dto.compressionModeValue = compressionModeValue;
      dto.lastModifiedUnixDateTime = lastModifiedUnixDateTime;
      dto.createdUnixDateTime = createdUnixDateTime;
      dto.applyToParent = applyToParent;
      dto.applyToChildren = applyToChildren;
      dto.regenerate = regenerate;
      return dto;
   }

   @Nullable
   public FullDataSourceV2DTO convertResultSetToAdjDto(long pos, ResultSet resultSet) throws ClassCastException, IOException, SQLException {
      int dataChecksum = resultSet.getInt("DataChecksum");
      byte dataFormatVersion = resultSet.getByte("DataFormatVersion");
      byte compressionModeValue = resultSet.getByte("CompressionMode");
      boolean applyToParent = resultSet.getInt("ApplyToParent") == 1;
      boolean applyToChildren = resultSet.getInt("ApplyToChildren") == 1;
      boolean regenerate = resultSet.getInt("Regenerate") == 1;
      long lastModifiedUnixDateTime = resultSet.getLong("LastModifiedUnixDateTime");
      long createdUnixDateTime = resultSet.getLong("CreatedUnixDateTime");
      FullDataSourceV2DTO dto = FullDataSourceV2DTO.CreateEmptyDataSourceForDecoding();
      dto.compressedDataByteArray = putAllBytes(resultSet.getBinaryStream("AdjData"), dto.compressedDataByteArray);
      dto.compressedColumnGenStepByteArray = putAllBytes(resultSet.getBinaryStream("ColumnGenerationStep"), dto.compressedColumnGenStepByteArray);
      dto.compressedWorldCompressionModeByteArray = putAllBytes(
         resultSet.getBinaryStream("ColumnWorldCompressionMode"), dto.compressedWorldCompressionModeByteArray
      );
      dto.compressedMappingByteArray = putAllBytes(resultSet.getBinaryStream("Mapping"), dto.compressedMappingByteArray);
      dto.pos = pos;
      dto.dataChecksum = dataChecksum;
      dto.dataFormatVersion = dataFormatVersion;
      dto.compressionModeValue = compressionModeValue;
      dto.lastModifiedUnixDateTime = lastModifiedUnixDateTime;
      dto.createdUnixDateTime = createdUnixDateTime;
      dto.applyToParent = applyToParent;
      dto.applyToChildren = applyToChildren;
      dto.regenerate = regenerate;
      return dto;
   }

   public PreparedStatement createUpsertStatement(FullDataSourceV2DTO dto) throws SQLException {
      String upsertSqlTemplate = ("INSERT INTO "
            + this.getTableName()
            + " (\n   DetailLevel, PosX, PosZ, \n   MinY, DataChecksum, \n   Data, ColumnGenerationStep, ColumnWorldCompressionMode, Mapping, \n   NorthAdjData, SouthAdjData, EastAdjData, WestAdjData, \n   DataFormatVersion, CompressionMode, ApplyToParent, ApplyToChildren, Regenerate, \n   LastModifiedUnixDateTime, CreatedUnixDateTime) \nVALUES( \n    ?, ?, ?, \n    ?, ?, \n    ?, ?, ?, ?, \n    ?, ?, ?, ?, \n    ?, ?, ?, ?, ?, \n    ?, ? \n) \nON CONFLICT(DetailLevel, PosX, PosZ) DO UPDATE SET \n    DataChecksum = excluded.DataChecksum \n   ,Data = excluded.Data \n   ,ColumnGenerationStep = excluded.ColumnGenerationStep \n   ,ColumnWorldCompressionMode = excluded.ColumnWorldCompressionMode \n   ,Mapping = excluded.Mapping \n   ,NorthAdjData = excluded.NorthAdjData, SouthAdjData = excluded.SouthAdjData \n   ,EastAdjData = excluded.EastAdjData, WestAdjData = excluded.WestAdjData \n   ,DataFormatVersion = excluded.DataFormatVersion \n   ,CompressionMode = excluded.CompressionMode \n"
            + (dto.applyToParent != null ? "   ,ApplyToParent = excluded.ApplyToParent \n" : "")
            + (dto.applyToChildren != null ? "   ,ApplyToChildren = excluded.ApplyToChildren \n" : "")
            + (dto.regenerate != null ? "   ,Regenerate = excluded.Regenerate \n" : "")
            + "   ,LastModifiedUnixDateTime = excluded.LastModifiedUnixDateTime \n")
         .intern();
      PreparedStatement statement = this.createPreparedStatement(upsertSqlTemplate);
      if (statement == null) {
         return null;
      }

      int i = 1;
      statement.setInt(i++, DhSectionPos.getDetailLevel(dto.pos) - 6);
      statement.setInt(i++, DhSectionPos.getX(dto.pos));
      statement.setInt(i++, DhSectionPos.getZ(dto.pos));
      statement.setInt(i++, 0);
      statement.setInt(i++, dto.dataChecksum);
      statement.setBinaryStream(i++, new ByteArrayInputStream(dto.compressedDataByteArray.elements()), dto.compressedDataByteArray.size());
      statement.setBinaryStream(i++, new ByteArrayInputStream(dto.compressedColumnGenStepByteArray.elements()), dto.compressedColumnGenStepByteArray.size());
      statement.setBinaryStream(
         i++, new ByteArrayInputStream(dto.compressedWorldCompressionModeByteArray.elements()), dto.compressedWorldCompressionModeByteArray.size()
      );
      statement.setBinaryStream(i++, new ByteArrayInputStream(dto.compressedMappingByteArray.elements()), dto.compressedMappingByteArray.size());
      statement.setBinaryStream(i++, new ByteArrayInputStream(dto.compressedNorthAdjDataByteArray.elements()), dto.compressedNorthAdjDataByteArray.size());
      statement.setBinaryStream(i++, new ByteArrayInputStream(dto.compressedSouthAdjDataByteArray.elements()), dto.compressedSouthAdjDataByteArray.size());
      statement.setBinaryStream(i++, new ByteArrayInputStream(dto.compressedEastAdjDataByteArray.elements()), dto.compressedEastAdjDataByteArray.size());
      statement.setBinaryStream(i++, new ByteArrayInputStream(dto.compressedWestAdjDataByteArray.elements()), dto.compressedWestAdjDataByteArray.size());
      statement.setByte(i++, dto.dataFormatVersion);
      statement.setByte(i++, dto.compressionModeValue);
      statement.setBoolean(i++, BoolUtil.falseIfNull(dto.applyToParent));
      statement.setBoolean(i++, BoolUtil.falseIfNull(dto.applyToChildren));
      statement.setBoolean(i++, BoolUtil.falseIfNull(dto.regenerate));
      statement.setLong(i++, System.currentTimeMillis());
      statement.setLong(i++, System.currentTimeMillis());
      return statement;
   }

   public FullDataSourceV2DTO getAdjByPosAndDirection(long pos, EDhDirection direction) {
      String sql;
      switch (direction) {
         case NORTH:
            sql = this.getAdjForNorthDirTemplate;
            break;
         case SOUTH:
            sql = this.getAdjForSouthDirTemplate;
            break;
         case EAST:
            sql = this.getAdjForEastDirTemplate;
            break;
         case WEST:
            sql = this.getAdjForWestDirTemplate;
            break;
         default:
            throw new IllegalArgumentException();
      }

      try {
         PreparedStatement statement = this.createPreparedStatement(sql);

         Object var18;
         label112: {
            FullDataSourceV2DTO var8;
            label113: {
               try {
                  if (statement == null) {
                     var18 = null;
                     break label112;
                  }

                  int i = 1;
                  statement.setInt(i++, DhSectionPos.getDetailLevel(pos) - 6);
                  statement.setInt(i++, DhSectionPos.getX(pos));
                  statement.setInt(i++, DhSectionPos.getZ(pos));
                  ResultSet resultSet = this.query(statement);

                  label115: {
                     try {
                        if (resultSet == null || !resultSet.next()) {
                           var8 = null;
                           break label115;
                        }

                        var8 = this.convertResultSetToAdjDto(pos, resultSet);
                     } catch (Throwable var12) {
                        if (resultSet != null) {
                           try {
                              resultSet.close();
                           } catch (Throwable var11) {
                              var12.addSuppressed(var11);
                           }
                        }

                        throw var12;
                     }

                     if (resultSet != null) {
                        resultSet.close();
                     }
                     break label113;
                  }

                  if (resultSet != null) {
                     resultSet.close();
                  }
               } catch (Throwable var13) {
                  if (statement != null) {
                     try {
                        statement.close();
                     } catch (Throwable var10) {
                        var13.addSuppressed(var10);
                     }
                  }

                  throw var13;
               }

               if (statement != null) {
                  statement.close();
               }

               return var8;
            }

            if (statement != null) {
               statement.close();
            }

            return var8;
         }

         if (statement != null) {
            statement.close();
         }

         return (FullDataSourceV2DTO)var18;
      } catch (SQLException | IOException e) {
         if (!(e instanceof SQLException) || !DbConnectionClosedException.isClosedException((SQLException)e)) {
            LOGGER.warn(
               "Unexpected issue deserializing DTO ["
                  + this.dtoClass.getSimpleName()
                  + "] with pos ["
                  + DhSectionPos.toString(pos)
                  + "] and direction ["
                  + direction
                  + "]. Error: ["
                  + e.getMessage()
                  + "].",
               e
            );
         }

         return null;
      }
   }

   public void setApplyToParent(long pos, boolean applyToParent) {
      this.setApplyToFlag(pos, applyToParent, this.setApplyToParentSql);
   }

   public void setApplyToChild(long pos, boolean applyToChild) {
      this.setApplyToFlag(pos, applyToChild, this.setApplyToChildrenSql);
   }

   public void setRegenerate(long pos, boolean regenerate) {
      this.setApplyToFlag(pos, regenerate, this.setRegenerateToChildrenSql);
   }

   private void setApplyToFlag(long pos, boolean applyFlag, String sql) {
      try {
         PreparedStatement statement = this.createPreparedStatement(sql);

         label49: {
            try {
               if (statement == null) {
                  break label49;
               }

               int i = 1;
               statement.setBoolean(i++, applyFlag);
               int detailLevel = DhSectionPos.getDetailLevel(pos) - 6;
               statement.setInt(i++, detailLevel);
               statement.setInt(i++, DhSectionPos.getX(pos));
               statement.setInt(i++, DhSectionPos.getZ(pos));
               ResultSet result = this.query(statement);
               if (result != null) {
                  result.close();
               }
            } catch (Throwable var10) {
               if (statement != null) {
                  try {
                     statement.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (statement != null) {
               statement.close();
            }

            return;
         }

         if (statement != null) {
            statement.close();
         }
      } catch (SQLException e) {
         throw new RuntimeException(e);
      }
   }

   public LongArrayList getParentPositionsToUpdate(int targetBlockPosX, int targetBlockPosZ, int returnCount) {
      return this.getPositionsToUpdate(targetBlockPosX, targetBlockPosZ, returnCount, this.getParentPositionsToUpdateSql);
   }

   public LongArrayList getChildPositionsToUpdate(int targetBlockPosX, int targetBlockPosZ, int returnCount) {
      return this.getPositionsToUpdate(targetBlockPosX, targetBlockPosZ, returnCount, this.getChildPositionsToUpdateSql);
   }

   private LongArrayList getPositionsToUpdate(int targetBlockPosX, int targetBlockPosZ, int returnCount, String sql) {
      LongArrayList list = new LongArrayList();

      try {
         PreparedStatement statement = this.createPreparedStatement(sql);

         LongArrayList var23;
         label79: {
            LongArrayList var24;
            try {
               if (statement == null) {
                  var23 = list;
                  break label79;
               }

               int i = 1;
               statement.setInt(i++, targetBlockPosX);
               statement.setInt(i++, targetBlockPosZ);
               statement.setInt(i++, returnCount);
               ResultSet result = this.query(statement);

               try {
                  while (result != null && result.next()) {
                     byte detailLevel = result.getByte("DetailLevel");
                     byte sectionDetailLevel = (byte)(detailLevel + 6);
                     int posX = result.getInt("PosX");
                     int posZ = result.getInt("PosZ");
                     long pos = DhSectionPos.encode(sectionDetailLevel, posX, posZ);
                     list.add(pos);
                  }
               } catch (Throwable var17) {
                  if (result != null) {
                     try {
                        result.close();
                     } catch (Throwable var16) {
                        var17.addSuppressed(var16);
                     }
                  }

                  throw var17;
               }

               if (result != null) {
                  result.close();
               }

               var24 = list;
            } catch (Throwable var18) {
               if (statement != null) {
                  try {
                     statement.close();
                  } catch (Throwable var15) {
                     var18.addSuppressed(var15);
                  }
               }

               throw var18;
            }

            if (statement != null) {
               statement.close();
            }

            return var24;
         }

         if (statement != null) {
            statement.close();
         }

         return var23;
      } catch (SQLException e) {
         throw new RuntimeException(e);
      }
   }

   public LongArrayList getChildPositionsToRegen(int targetBlockPosX, int targetBlockPosZ, int maxBlockDistanceFromTarget, int returnCount) {
      LongArrayList list = new LongArrayList();

      try {
         PreparedStatement statement = this.createPreparedStatement(this.getRegenPositionsToUpdateSql);

         LongArrayList var24;
         label84: {
            LongArrayList var25;
            try {
               if (statement == null) {
                  var24 = list;
                  break label84;
               }

               int i = 1;
               statement.setInt(i++, targetBlockPosX);
               statement.setInt(i++, targetBlockPosZ);
               if (maxBlockDistanceFromTarget < 0) {
                  statement.setLong(i++, Long.MAX_VALUE);
               } else {
                  statement.setInt(i++, maxBlockDistanceFromTarget);
               }

               statement.setInt(i++, returnCount);
               ResultSet result = this.query(statement);

               try {
                  while (result != null && result.next()) {
                     byte detailLevel = result.getByte("DetailLevel");
                     byte sectionDetailLevel = (byte)(detailLevel + 6);
                     int posX = result.getInt("PosX");
                     int posZ = result.getInt("PosZ");
                     long pos = DhSectionPos.encode(sectionDetailLevel, posX, posZ);
                     list.add(pos);
                  }
               } catch (Throwable var17) {
                  if (result != null) {
                     try {
                        result.close();
                     } catch (Throwable var16) {
                        var17.addSuppressed(var16);
                     }
                  }

                  throw var17;
               }

               if (result != null) {
                  result.close();
               }

               var25 = list;
            } catch (Throwable var18) {
               if (statement != null) {
                  try {
                     statement.close();
                  } catch (Throwable var15) {
                     var18.addSuppressed(var15);
                  }
               }

               throw var18;
            }

            if (statement != null) {
               statement.close();
            }

            return var25;
         }

         if (statement != null) {
            statement.close();
         }

         return var24;
      } catch (SQLException e) {
         throw new RuntimeException(e);
      }
   }

   public void getColumnGenerationStepForPos(long pos, ByteArrayList outputByteArray) {
      try {
         PreparedStatement statement = this.createPreparedStatement(this.getColumnGenerationStepSql);

         label143: {
            label144: {
               try {
                  ResultSet result;
                  label146: {
                     if (statement == null) {
                        break label143;
                     }

                     int detailLevel = DhSectionPos.getDetailLevel(pos) - 6;
                     int i = 1;
                     statement.setInt(i++, detailLevel);
                     statement.setInt(i++, DhSectionPos.getX(pos));
                     statement.setInt(i++, DhSectionPos.getZ(pos));
                     result = this.query(statement);

                     try {
                        if (result == null || !result.next()) {
                           break label146;
                        }

                        byte compressionModeEnumValue = result.getByte("CompressionMode");
                        EDhApiDataCompressionMode compressionModeEnum = EDhApiDataCompressionMode.getFromValue(compressionModeEnumValue);
                        byte dataFormatVersion = result.getByte("DataFormatVersion");

                        try {
                           ByteArrayList byteArrayList = new ByteArrayList();
                           putAllBytes(result.getBinaryStream("ColumnGenerationStep"), byteArrayList);
                           PhantomArrayListCheckout checkout = FullDataSourceV2DTO.ARRAY_LIST_POOL.checkoutByteArrays(1);

                           try {
                              DhDataInputStream compressedIn = DhDataInputStream.create(byteArrayList, compressionModeEnum, checkout);

                              try {
                                 putAllBytes(compressedIn, outputByteArray);
                              } catch (Throwable var20) {
                                 if (compressedIn != null) {
                                    try {
                                       compressedIn.close();
                                    } catch (Throwable var19) {
                                       var20.addSuppressed(var19);
                                    }
                                 }

                                 throw var20;
                              }

                              if (compressedIn != null) {
                                 compressedIn.close();
                              }
                           } catch (Throwable var21) {
                              if (checkout != null) {
                                 try {
                                    checkout.close();
                                 } catch (Throwable var18) {
                                    var21.addSuppressed(var18);
                                 }
                              }

                              throw var21;
                           }

                           if (checkout != null) {
                              checkout.close();
                           }

                           FullDataSourceV2DTO.convertOldGenerationSteps(outputByteArray, dataFormatVersion);
                        } catch (IOException e) {
                           LOGGER.warn(
                              "Decompression issue when getting column gen steps for pos: [" + DhSectionPos.toString(pos) + "], deleting corrupted data.", e
                           );
                           this.deleteWithKey(pos);
                           ListUtil.clearAndSetSize(outputByteArray, 4096);
                        }
                     } catch (Throwable var23) {
                        if (result != null) {
                           try {
                              result.close();
                           } catch (Throwable var17) {
                              var23.addSuppressed(var17);
                           }
                        }

                        throw var23;
                     }

                     if (result != null) {
                        result.close();
                     }
                     break label144;
                  }

                  if (result != null) {
                     result.close();
                  }
               } catch (Throwable var24) {
                  if (statement != null) {
                     try {
                        statement.close();
                     } catch (Throwable var16) {
                        var24.addSuppressed(var16);
                     }
                  }

                  throw var24;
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
         }

         if (statement != null) {
            statement.close();
         }
      } catch (SQLException e) {
         if (!DbConnectionClosedException.isClosedException(e)) {
            throw new RuntimeException(e);
         }
      }
   }

   public long getRegenChunkCount(int targetBlockPosX, int targetBlockPosZ, int maxBlockDistanceFromTarget) {
      try {
         PreparedStatement statement = this.createPreparedStatement(this.getRegenChunkCountLimitedSql);

         long var20;
         label104: {
            long var9;
            label105: {
               long chunkCount;
               try {
                  if (statement == null) {
                     var20 = 0L;
                     break label104;
                  }

                  int i = 1;
                  statement.setInt(i++, targetBlockPosX);
                  statement.setInt(i++, targetBlockPosZ);
                  if (maxBlockDistanceFromTarget < 0) {
                     statement.setLong(i++, Long.MAX_VALUE);
                  } else {
                     statement.setInt(i++, maxBlockDistanceFromTarget);
                  }

                  ResultSet result = this.query(statement);

                  label107: {
                     try {
                        if (result == null || !result.next()) {
                           chunkCount = 0L;
                           break label107;
                        }

                        chunkCount = result.getLong("ChunkCount");
                        var9 = chunkCount;
                     } catch (Throwable var13) {
                        if (result != null) {
                           try {
                              result.close();
                           } catch (Throwable var12) {
                              var13.addSuppressed(var12);
                           }
                        }

                        throw var13;
                     }

                     if (result != null) {
                        result.close();
                     }
                     break label105;
                  }

                  if (result != null) {
                     result.close();
                  }
               } catch (Throwable var14) {
                  if (statement != null) {
                     try {
                        statement.close();
                     } catch (Throwable var11) {
                        var14.addSuppressed(var11);
                     }
                  }

                  throw var14;
               }

               if (statement != null) {
                  statement.close();
               }

               return chunkCount;
            }

            if (statement != null) {
               statement.close();
            }

            return var9;
         }

         if (statement != null) {
            statement.close();
         }

         return var20;
      } catch (SQLException e) {
         if (DbConnectionClosedException.isClosedException(e)) {
            return 0L;
         } else {
            throw new RuntimeException(e);
         }
      }
   }

   @Nullable
   public Long getTimestampForPos(long pos) {
      try {
         PreparedStatement preparedStatement = this.createPreparedStatement(this.getTimestampForPosSql);

         Object var17;
         label100: {
            Long var6;
            label101: {
               try {
                  if (preparedStatement == null) {
                     var17 = null;
                     break label100;
                  }

                  int i = 1;
                  preparedStatement.setInt(i++, DhSectionPos.getDetailLevel(pos) - 6);
                  preparedStatement.setInt(i++, DhSectionPos.getX(pos));
                  preparedStatement.setInt(i++, DhSectionPos.getZ(pos));
                  ResultSet result = this.query(preparedStatement);

                  label103: {
                     try {
                        if (result == null || !result.next()) {
                           var6 = null;
                           break label103;
                        }

                        var6 = result.getLong("LastModifiedUnixDateTime");
                     } catch (Throwable var10) {
                        if (result != null) {
                           try {
                              result.close();
                           } catch (Throwable var9) {
                              var10.addSuppressed(var9);
                           }
                        }

                        throw var10;
                     }

                     if (result != null) {
                        result.close();
                     }
                     break label101;
                  }

                  if (result != null) {
                     result.close();
                  }
               } catch (Throwable var11) {
                  if (preparedStatement != null) {
                     try {
                        preparedStatement.close();
                     } catch (Throwable var8) {
                        var11.addSuppressed(var8);
                     }
                  }

                  throw var11;
               }

               if (preparedStatement != null) {
                  preparedStatement.close();
               }

               return var6;
            }

            if (preparedStatement != null) {
               preparedStatement.close();
            }

            return var6;
         }

         if (preparedStatement != null) {
            preparedStatement.close();
         }

         return (Long)var17;
      } catch (DbConnectionClosedException e) {
         return null;
      } catch (SQLException e) {
         throw new RuntimeException(e);
      }
   }

   public Map<Long, Long> getTimestampsForRange(byte detailLevel, int startPosX, int startPosZ, int endPosX, int endPosZ) {
      try {
         PreparedStatement preparedStatement = this.createPreparedStatement(this.getTimestampForRangeSql);

         HashMap var24;
         label84: {
            HashMap var25;
            try {
               if (preparedStatement == null) {
                  var24 = new HashMap();
                  break label84;
               }

               int i = 1;
               preparedStatement.setInt(i++, detailLevel - 6);
               preparedStatement.setInt(i++, startPosX);
               preparedStatement.setInt(i++, endPosX - 1);
               preparedStatement.setInt(i++, startPosZ);
               preparedStatement.setInt(i++, endPosZ - 1);
               ResultSet result = this.query(preparedStatement);

               try {
                  HashMap<Long, Long> returnMap = new HashMap<>();

                  while (result != null && result.next()) {
                     long key = DhSectionPos.encode(detailLevel, result.getInt("PosX"), result.getInt("PosZ"));
                     long value = result.getLong("LastModifiedUnixDateTime");
                     returnMap.put(key, value);
                  }

                  var25 = returnMap;
               } catch (Throwable var16) {
                  if (result != null) {
                     try {
                        result.close();
                     } catch (Throwable var15) {
                        var16.addSuppressed(var15);
                     }
                  }

                  throw var16;
               }

               if (result != null) {
                  result.close();
               }
            } catch (Throwable var17) {
               if (preparedStatement != null) {
                  try {
                     preparedStatement.close();
                  } catch (Throwable var14) {
                     var17.addSuppressed(var14);
                  }
               }

               throw var17;
            }

            if (preparedStatement != null) {
               preparedStatement.close();
            }

            return var25;
         }

         if (preparedStatement != null) {
            preparedStatement.close();
         }

         return var24;
      } catch (SQLException e) {
         throw new RuntimeException(e);
      }
   }

   public LongArrayList getAllPositions() {
      LongArrayList list = new LongArrayList();

      try {
         PreparedStatement statement = this.createPreparedStatement(this.getAllPositionsSql);

         LongArrayList var15;
         label79: {
            LongArrayList var16;
            try {
               if (statement == null) {
                  var15 = list;
                  break label79;
               }

               ResultSet result = this.query(statement);

               try {
                  while (true) {
                     if (result == null || !result.next()) {
                        var16 = list;
                        break;
                     }

                     byte detailLevel = result.getByte("DetailLevel");
                     byte sectionDetailLevel = (byte)(detailLevel + 6);
                     int posX = result.getInt("PosX");
                     int posZ = result.getInt("PosZ");
                     long pos = DhSectionPos.encode(sectionDetailLevel, posX, posZ);
                     list.add(pos);
                  }
               } catch (Throwable var12) {
                  if (result != null) {
                     try {
                        result.close();
                     } catch (Throwable var11) {
                        var12.addSuppressed(var11);
                     }
                  }

                  throw var12;
               }

               if (result != null) {
                  result.close();
               }
            } catch (Throwable var13) {
               if (statement != null) {
                  try {
                     statement.close();
                  } catch (Throwable var10) {
                     var13.addSuppressed(var10);
                  }
               }

               throw var13;
            }

            if (statement != null) {
               statement.close();
            }

            return var16;
         }

         if (statement != null) {
            statement.close();
         }

         return var15;
      } catch (SQLException e) {
         throw new RuntimeException(e);
      }
   }

   public long getDataSizeInBytes(long pos) {
      int detailLevel = DhSectionPos.getDetailLevel(pos) - 6;

      try {
         PreparedStatement statement = this.createPreparedStatement(this.getDataSizeInBytesSql);

         long var17;
         label97: {
            long var7;
            label98: {
               try {
                  if (statement == null) {
                     var17 = 0L;
                     break label97;
                  }

                  int i = 1;
                  statement.setInt(i++, detailLevel);
                  statement.setInt(i++, DhSectionPos.getX(pos));
                  statement.setInt(i++, DhSectionPos.getZ(pos));
                  ResultSet result = this.query(statement);

                  label100: {
                     try {
                        if (result == null || !result.next()) {
                           var7 = 0L;
                           break label100;
                        }

                        var7 = result.getLong("dataSize");
                     } catch (Throwable var11) {
                        if (result != null) {
                           try {
                              result.close();
                           } catch (Throwable var10) {
                              var11.addSuppressed(var10);
                           }
                        }

                        throw var11;
                     }

                     if (result != null) {
                        result.close();
                     }
                     break label98;
                  }

                  if (result != null) {
                     result.close();
                  }
               } catch (Throwable var12) {
                  if (statement != null) {
                     try {
                        statement.close();
                     } catch (Throwable var9) {
                        var12.addSuppressed(var9);
                     }
                  }

                  throw var12;
               }

               if (statement != null) {
                  statement.close();
               }

               return var7;
            }

            if (statement != null) {
               statement.close();
            }

            return var7;
         }

         if (statement != null) {
            statement.close();
         }

         return var17;
      } catch (SQLException e) {
         throw new RuntimeException(e);
      }
   }

   public long getTotalDataSizeInBytes() {
      try {
         PreparedStatement statement = this.createPreparedStatement(this.getTotalDataSizeInBytesSql);

         long var3;
         label80: {
            try {
               ResultSet result = this.query(statement);

               label82: {
                  try {
                     if (result == null || !result.next()) {
                        var3 = 0L;
                        break label82;
                     }

                     var3 = result.getLong("dataSize");
                  } catch (Throwable var7) {
                     if (result != null) {
                        try {
                           result.close();
                        } catch (Throwable var6) {
                           var7.addSuppressed(var6);
                        }
                     }

                     throw var7;
                  }

                  if (result != null) {
                     result.close();
                  }
                  break label80;
               }

               if (result != null) {
                  result.close();
               }
            } catch (Throwable var8) {
               if (statement != null) {
                  try {
                     statement.close();
                  } catch (Throwable var5) {
                     var8.addSuppressed(var5);
                  }
               }

               throw var8;
            }

            if (statement != null) {
               statement.close();
            }

            return var3;
         }

         if (statement != null) {
            statement.close();
         }

         return var3;
      } catch (SQLException e) {
         throw new RuntimeException(e);
      }
   }

   private static ByteArrayList putAllBytes(@Nullable InputStream inputStream, @Nullable ByteArrayList existingArrayList) throws IOException {
      if (existingArrayList == null) {
         existingArrayList = new ByteArrayList(64);
      } else {
         existingArrayList.clear();
      }

      try {
         if (inputStream != null) {
            for (int nextByte = inputStream.read(); nextByte != -1; nextByte = inputStream.read()) {
               existingArrayList.add((byte)nextByte);
            }
         }
      } catch (EOFException var3) {
      }

      return existingArrayList;
   }
}
