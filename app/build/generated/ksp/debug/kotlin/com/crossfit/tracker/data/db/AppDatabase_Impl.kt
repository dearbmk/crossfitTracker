package com.crossfit.tracker.`data`.db

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AppDatabase_Impl : AppDatabase() {
  private val _wodDao: Lazy<WodDao> = lazy {
    WodDao_Impl(this)
  }


  private val _prDao: Lazy<PrDao> = lazy {
    PrDao_Impl(this)
  }


  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "dd32cba3135ba708a2f2ab822b0b584c", "6d55e098476f88d5b144a17f6ddab2c7") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `wod_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` INTEGER NOT NULL, `wodType` TEXT NOT NULL, `wodName` TEXT NOT NULL, `description` TEXT NOT NULL, `timeSeconds` INTEGER, `rounds` INTEGER, `reps` INTEGER, `notes` TEXT NOT NULL, `completed` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `personal_records` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `exerciseName` TEXT NOT NULL, `weight` REAL NOT NULL, `reps` INTEGER NOT NULL, `timeSeconds` INTEGER, `date` INTEGER NOT NULL, `notes` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'dd32cba3135ba708a2f2ab822b0b584c')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `wod_entries`")
        connection.execSQL("DROP TABLE IF EXISTS `personal_records`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsWodEntries: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsWodEntries.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWodEntries.put("date", TableInfo.Column("date", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWodEntries.put("wodType", TableInfo.Column("wodType", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWodEntries.put("wodName", TableInfo.Column("wodName", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWodEntries.put("description", TableInfo.Column("description", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWodEntries.put("timeSeconds", TableInfo.Column("timeSeconds", "INTEGER", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWodEntries.put("rounds", TableInfo.Column("rounds", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWodEntries.put("reps", TableInfo.Column("reps", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWodEntries.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWodEntries.put("completed", TableInfo.Column("completed", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysWodEntries: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesWodEntries: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoWodEntries: TableInfo = TableInfo("wod_entries", _columnsWodEntries,
            _foreignKeysWodEntries, _indicesWodEntries)
        val _existingWodEntries: TableInfo = read(connection, "wod_entries")
        if (!_infoWodEntries.equals(_existingWodEntries)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |wod_entries(com.crossfit.tracker.data.model.WodEntry).
              | Expected:
              |""".trimMargin() + _infoWodEntries + """
              |
              | Found:
              |""".trimMargin() + _existingWodEntries)
        }
        val _columnsPersonalRecords: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPersonalRecords.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("exerciseName", TableInfo.Column("exerciseName", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("weight", TableInfo.Column("weight", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("reps", TableInfo.Column("reps", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("timeSeconds", TableInfo.Column("timeSeconds", "INTEGER", false,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("date", TableInfo.Column("date", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPersonalRecords: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPersonalRecords: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoPersonalRecords: TableInfo = TableInfo("personal_records", _columnsPersonalRecords,
            _foreignKeysPersonalRecords, _indicesPersonalRecords)
        val _existingPersonalRecords: TableInfo = read(connection, "personal_records")
        if (!_infoPersonalRecords.equals(_existingPersonalRecords)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |personal_records(com.crossfit.tracker.data.model.PersonalRecord).
              | Expected:
              |""".trimMargin() + _infoPersonalRecords + """
              |
              | Found:
              |""".trimMargin() + _existingPersonalRecords)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "wod_entries",
        "personal_records")
  }

  public override fun clearAllTables() {
    super.performClear(false, "wod_entries", "personal_records")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(WodDao::class, WodDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(PrDao::class, PrDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun wodDao(): WodDao = _wodDao.value

  public override fun prDao(): PrDao = _prDao.value
}
