package com.crossfit.tracker.`data`.db

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.crossfit.tracker.`data`.model.WodEntry
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class WodDao_Impl(
  __db: RoomDatabase,
) : WodDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfWodEntry: EntityInsertAdapter<WodEntry>

  private val __deleteAdapterOfWodEntry: EntityDeleteOrUpdateAdapter<WodEntry>

  private val __updateAdapterOfWodEntry: EntityDeleteOrUpdateAdapter<WodEntry>
  init {
    this.__db = __db
    this.__insertAdapterOfWodEntry = object : EntityInsertAdapter<WodEntry>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `wod_entries` (`id`,`date`,`wodType`,`wodName`,`description`,`timeSeconds`,`rounds`,`reps`,`notes`,`completed`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: WodEntry) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.date)
        statement.bindText(3, entity.wodType)
        statement.bindText(4, entity.wodName)
        statement.bindText(5, entity.description)
        val _tmpTimeSeconds: Int? = entity.timeSeconds
        if (_tmpTimeSeconds == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpTimeSeconds.toLong())
        }
        val _tmpRounds: Int? = entity.rounds
        if (_tmpRounds == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmpRounds.toLong())
        }
        val _tmpReps: Int? = entity.reps
        if (_tmpReps == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmpReps.toLong())
        }
        statement.bindText(9, entity.notes)
        val _tmp: Int = if (entity.completed) 1 else 0
        statement.bindLong(10, _tmp.toLong())
      }
    }
    this.__deleteAdapterOfWodEntry = object : EntityDeleteOrUpdateAdapter<WodEntry>() {
      protected override fun createQuery(): String = "DELETE FROM `wod_entries` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: WodEntry) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfWodEntry = object : EntityDeleteOrUpdateAdapter<WodEntry>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `wod_entries` SET `id` = ?,`date` = ?,`wodType` = ?,`wodName` = ?,`description` = ?,`timeSeconds` = ?,`rounds` = ?,`reps` = ?,`notes` = ?,`completed` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: WodEntry) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.date)
        statement.bindText(3, entity.wodType)
        statement.bindText(4, entity.wodName)
        statement.bindText(5, entity.description)
        val _tmpTimeSeconds: Int? = entity.timeSeconds
        if (_tmpTimeSeconds == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpTimeSeconds.toLong())
        }
        val _tmpRounds: Int? = entity.rounds
        if (_tmpRounds == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmpRounds.toLong())
        }
        val _tmpReps: Int? = entity.reps
        if (_tmpReps == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmpReps.toLong())
        }
        statement.bindText(9, entity.notes)
        val _tmp: Int = if (entity.completed) 1 else 0
        statement.bindLong(10, _tmp.toLong())
        statement.bindLong(11, entity.id)
      }
    }
  }

  public override suspend fun insertWod(wod: WodEntry): Long = performSuspending(__db, false, true)
      { _connection ->
    val _result: Long = __insertAdapterOfWodEntry.insertAndReturnId(_connection, wod)
    _result
  }

  public override suspend fun deleteWod(wod: WodEntry): Unit = performSuspending(__db, false, true)
      { _connection ->
    __deleteAdapterOfWodEntry.handle(_connection, wod)
  }

  public override suspend fun updateWod(wod: WodEntry): Unit = performSuspending(__db, false, true)
      { _connection ->
    __updateAdapterOfWodEntry.handle(_connection, wod)
  }

  public override fun getAllWods(): Flow<List<WodEntry>> {
    val _sql: String = "SELECT * FROM wod_entries ORDER BY date DESC"
    return createFlow(__db, false, arrayOf("wod_entries")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _cursorIndexOfWodType: Int = getColumnIndexOrThrow(_stmt, "wodType")
        val _cursorIndexOfWodName: Int = getColumnIndexOrThrow(_stmt, "wodName")
        val _cursorIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _cursorIndexOfTimeSeconds: Int = getColumnIndexOrThrow(_stmt, "timeSeconds")
        val _cursorIndexOfRounds: Int = getColumnIndexOrThrow(_stmt, "rounds")
        val _cursorIndexOfReps: Int = getColumnIndexOrThrow(_stmt, "reps")
        val _cursorIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _cursorIndexOfCompleted: Int = getColumnIndexOrThrow(_stmt, "completed")
        val _result: MutableList<WodEntry> = mutableListOf()
        while (_stmt.step()) {
          val _item: WodEntry
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpDate: Long
          _tmpDate = _stmt.getLong(_cursorIndexOfDate)
          val _tmpWodType: String
          _tmpWodType = _stmt.getText(_cursorIndexOfWodType)
          val _tmpWodName: String
          _tmpWodName = _stmt.getText(_cursorIndexOfWodName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_cursorIndexOfDescription)
          val _tmpTimeSeconds: Int?
          if (_stmt.isNull(_cursorIndexOfTimeSeconds)) {
            _tmpTimeSeconds = null
          } else {
            _tmpTimeSeconds = _stmt.getLong(_cursorIndexOfTimeSeconds).toInt()
          }
          val _tmpRounds: Int?
          if (_stmt.isNull(_cursorIndexOfRounds)) {
            _tmpRounds = null
          } else {
            _tmpRounds = _stmt.getLong(_cursorIndexOfRounds).toInt()
          }
          val _tmpReps: Int?
          if (_stmt.isNull(_cursorIndexOfReps)) {
            _tmpReps = null
          } else {
            _tmpReps = _stmt.getLong(_cursorIndexOfReps).toInt()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_cursorIndexOfNotes)
          val _tmpCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_cursorIndexOfCompleted).toInt()
          _tmpCompleted = _tmp != 0
          _item =
              WodEntry(_tmpId,_tmpDate,_tmpWodType,_tmpWodName,_tmpDescription,_tmpTimeSeconds,_tmpRounds,_tmpReps,_tmpNotes,_tmpCompleted)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getWodsForDay(startOfDay: Long, endOfDay: Long): Flow<List<WodEntry>> {
    val _sql: String = "SELECT * FROM wod_entries WHERE date >= ? AND date < ? ORDER BY date DESC"
    return createFlow(__db, false, arrayOf("wod_entries")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, startOfDay)
        _argIndex = 2
        _stmt.bindLong(_argIndex, endOfDay)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _cursorIndexOfWodType: Int = getColumnIndexOrThrow(_stmt, "wodType")
        val _cursorIndexOfWodName: Int = getColumnIndexOrThrow(_stmt, "wodName")
        val _cursorIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _cursorIndexOfTimeSeconds: Int = getColumnIndexOrThrow(_stmt, "timeSeconds")
        val _cursorIndexOfRounds: Int = getColumnIndexOrThrow(_stmt, "rounds")
        val _cursorIndexOfReps: Int = getColumnIndexOrThrow(_stmt, "reps")
        val _cursorIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _cursorIndexOfCompleted: Int = getColumnIndexOrThrow(_stmt, "completed")
        val _result: MutableList<WodEntry> = mutableListOf()
        while (_stmt.step()) {
          val _item: WodEntry
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpDate: Long
          _tmpDate = _stmt.getLong(_cursorIndexOfDate)
          val _tmpWodType: String
          _tmpWodType = _stmt.getText(_cursorIndexOfWodType)
          val _tmpWodName: String
          _tmpWodName = _stmt.getText(_cursorIndexOfWodName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_cursorIndexOfDescription)
          val _tmpTimeSeconds: Int?
          if (_stmt.isNull(_cursorIndexOfTimeSeconds)) {
            _tmpTimeSeconds = null
          } else {
            _tmpTimeSeconds = _stmt.getLong(_cursorIndexOfTimeSeconds).toInt()
          }
          val _tmpRounds: Int?
          if (_stmt.isNull(_cursorIndexOfRounds)) {
            _tmpRounds = null
          } else {
            _tmpRounds = _stmt.getLong(_cursorIndexOfRounds).toInt()
          }
          val _tmpReps: Int?
          if (_stmt.isNull(_cursorIndexOfReps)) {
            _tmpReps = null
          } else {
            _tmpReps = _stmt.getLong(_cursorIndexOfReps).toInt()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_cursorIndexOfNotes)
          val _tmpCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_cursorIndexOfCompleted).toInt()
          _tmpCompleted = _tmp != 0
          _item =
              WodEntry(_tmpId,_tmpDate,_tmpWodType,_tmpWodName,_tmpDescription,_tmpTimeSeconds,_tmpRounds,_tmpReps,_tmpNotes,_tmpCompleted)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getWodById(id: Long): WodEntry? {
    val _sql: String = "SELECT * FROM wod_entries WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _cursorIndexOfWodType: Int = getColumnIndexOrThrow(_stmt, "wodType")
        val _cursorIndexOfWodName: Int = getColumnIndexOrThrow(_stmt, "wodName")
        val _cursorIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _cursorIndexOfTimeSeconds: Int = getColumnIndexOrThrow(_stmt, "timeSeconds")
        val _cursorIndexOfRounds: Int = getColumnIndexOrThrow(_stmt, "rounds")
        val _cursorIndexOfReps: Int = getColumnIndexOrThrow(_stmt, "reps")
        val _cursorIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _cursorIndexOfCompleted: Int = getColumnIndexOrThrow(_stmt, "completed")
        val _result: WodEntry?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpDate: Long
          _tmpDate = _stmt.getLong(_cursorIndexOfDate)
          val _tmpWodType: String
          _tmpWodType = _stmt.getText(_cursorIndexOfWodType)
          val _tmpWodName: String
          _tmpWodName = _stmt.getText(_cursorIndexOfWodName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_cursorIndexOfDescription)
          val _tmpTimeSeconds: Int?
          if (_stmt.isNull(_cursorIndexOfTimeSeconds)) {
            _tmpTimeSeconds = null
          } else {
            _tmpTimeSeconds = _stmt.getLong(_cursorIndexOfTimeSeconds).toInt()
          }
          val _tmpRounds: Int?
          if (_stmt.isNull(_cursorIndexOfRounds)) {
            _tmpRounds = null
          } else {
            _tmpRounds = _stmt.getLong(_cursorIndexOfRounds).toInt()
          }
          val _tmpReps: Int?
          if (_stmt.isNull(_cursorIndexOfReps)) {
            _tmpReps = null
          } else {
            _tmpReps = _stmt.getLong(_cursorIndexOfReps).toInt()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_cursorIndexOfNotes)
          val _tmpCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_cursorIndexOfCompleted).toInt()
          _tmpCompleted = _tmp != 0
          _result =
              WodEntry(_tmpId,_tmpDate,_tmpWodType,_tmpWodName,_tmpDescription,_tmpTimeSeconds,_tmpRounds,_tmpReps,_tmpNotes,_tmpCompleted)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getTotalWodCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM wod_entries"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
