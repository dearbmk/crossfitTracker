package com.crossfit.tracker.`data`.db

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.crossfit.tracker.`data`.model.PersonalRecord
import javax.`annotation`.processing.Generated
import kotlin.Float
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
public class PrDao_Impl(
  __db: RoomDatabase,
) : PrDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfPersonalRecord: EntityInsertAdapter<PersonalRecord>

  private val __deleteAdapterOfPersonalRecord: EntityDeleteOrUpdateAdapter<PersonalRecord>

  private val __updateAdapterOfPersonalRecord: EntityDeleteOrUpdateAdapter<PersonalRecord>
  init {
    this.__db = __db
    this.__insertAdapterOfPersonalRecord = object : EntityInsertAdapter<PersonalRecord>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `personal_records` (`id`,`exerciseName`,`weight`,`reps`,`timeSeconds`,`date`,`notes`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PersonalRecord) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.exerciseName)
        statement.bindDouble(3, entity.weight.toDouble())
        statement.bindLong(4, entity.reps.toLong())
        val _tmpTimeSeconds: Int? = entity.timeSeconds
        if (_tmpTimeSeconds == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpTimeSeconds.toLong())
        }
        statement.bindLong(6, entity.date)
        statement.bindText(7, entity.notes)
      }
    }
    this.__deleteAdapterOfPersonalRecord = object : EntityDeleteOrUpdateAdapter<PersonalRecord>() {
      protected override fun createQuery(): String = "DELETE FROM `personal_records` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: PersonalRecord) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfPersonalRecord = object : EntityDeleteOrUpdateAdapter<PersonalRecord>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `personal_records` SET `id` = ?,`exerciseName` = ?,`weight` = ?,`reps` = ?,`timeSeconds` = ?,`date` = ?,`notes` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: PersonalRecord) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.exerciseName)
        statement.bindDouble(3, entity.weight.toDouble())
        statement.bindLong(4, entity.reps.toLong())
        val _tmpTimeSeconds: Int? = entity.timeSeconds
        if (_tmpTimeSeconds == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpTimeSeconds.toLong())
        }
        statement.bindLong(6, entity.date)
        statement.bindText(7, entity.notes)
        statement.bindLong(8, entity.id)
      }
    }
  }

  public override suspend fun insertPr(pr: PersonalRecord): Long = performSuspending(__db, false,
      true) { _connection ->
    val _result: Long = __insertAdapterOfPersonalRecord.insertAndReturnId(_connection, pr)
    _result
  }

  public override suspend fun deletePr(pr: PersonalRecord): Unit = performSuspending(__db, false,
      true) { _connection ->
    __deleteAdapterOfPersonalRecord.handle(_connection, pr)
  }

  public override suspend fun updatePr(pr: PersonalRecord): Unit = performSuspending(__db, false,
      true) { _connection ->
    __updateAdapterOfPersonalRecord.handle(_connection, pr)
  }

  public override fun getAllPrs(): Flow<List<PersonalRecord>> {
    val _sql: String = "SELECT * FROM personal_records ORDER BY date DESC"
    return createFlow(__db, false, arrayOf("personal_records")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfExerciseName: Int = getColumnIndexOrThrow(_stmt, "exerciseName")
        val _cursorIndexOfWeight: Int = getColumnIndexOrThrow(_stmt, "weight")
        val _cursorIndexOfReps: Int = getColumnIndexOrThrow(_stmt, "reps")
        val _cursorIndexOfTimeSeconds: Int = getColumnIndexOrThrow(_stmt, "timeSeconds")
        val _cursorIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _cursorIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: MutableList<PersonalRecord> = mutableListOf()
        while (_stmt.step()) {
          val _item: PersonalRecord
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpExerciseName: String
          _tmpExerciseName = _stmt.getText(_cursorIndexOfExerciseName)
          val _tmpWeight: Float
          _tmpWeight = _stmt.getDouble(_cursorIndexOfWeight).toFloat()
          val _tmpReps: Int
          _tmpReps = _stmt.getLong(_cursorIndexOfReps).toInt()
          val _tmpTimeSeconds: Int?
          if (_stmt.isNull(_cursorIndexOfTimeSeconds)) {
            _tmpTimeSeconds = null
          } else {
            _tmpTimeSeconds = _stmt.getLong(_cursorIndexOfTimeSeconds).toInt()
          }
          val _tmpDate: Long
          _tmpDate = _stmt.getLong(_cursorIndexOfDate)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_cursorIndexOfNotes)
          _item =
              PersonalRecord(_tmpId,_tmpExerciseName,_tmpWeight,_tmpReps,_tmpTimeSeconds,_tmpDate,_tmpNotes)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getPrsByExercise(name: String): Flow<List<PersonalRecord>> {
    val _sql: String =
        "SELECT * FROM personal_records WHERE exerciseName = ? ORDER BY weight DESC, date DESC"
    return createFlow(__db, false, arrayOf("personal_records")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, name)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfExerciseName: Int = getColumnIndexOrThrow(_stmt, "exerciseName")
        val _cursorIndexOfWeight: Int = getColumnIndexOrThrow(_stmt, "weight")
        val _cursorIndexOfReps: Int = getColumnIndexOrThrow(_stmt, "reps")
        val _cursorIndexOfTimeSeconds: Int = getColumnIndexOrThrow(_stmt, "timeSeconds")
        val _cursorIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _cursorIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: MutableList<PersonalRecord> = mutableListOf()
        while (_stmt.step()) {
          val _item: PersonalRecord
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpExerciseName: String
          _tmpExerciseName = _stmt.getText(_cursorIndexOfExerciseName)
          val _tmpWeight: Float
          _tmpWeight = _stmt.getDouble(_cursorIndexOfWeight).toFloat()
          val _tmpReps: Int
          _tmpReps = _stmt.getLong(_cursorIndexOfReps).toInt()
          val _tmpTimeSeconds: Int?
          if (_stmt.isNull(_cursorIndexOfTimeSeconds)) {
            _tmpTimeSeconds = null
          } else {
            _tmpTimeSeconds = _stmt.getLong(_cursorIndexOfTimeSeconds).toInt()
          }
          val _tmpDate: Long
          _tmpDate = _stmt.getLong(_cursorIndexOfDate)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_cursorIndexOfNotes)
          _item =
              PersonalRecord(_tmpId,_tmpExerciseName,_tmpWeight,_tmpReps,_tmpTimeSeconds,_tmpDate,_tmpNotes)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getBestPr(name: String): PersonalRecord? {
    val _sql: String =
        "SELECT * FROM personal_records WHERE exerciseName = ? ORDER BY weight DESC LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, name)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfExerciseName: Int = getColumnIndexOrThrow(_stmt, "exerciseName")
        val _cursorIndexOfWeight: Int = getColumnIndexOrThrow(_stmt, "weight")
        val _cursorIndexOfReps: Int = getColumnIndexOrThrow(_stmt, "reps")
        val _cursorIndexOfTimeSeconds: Int = getColumnIndexOrThrow(_stmt, "timeSeconds")
        val _cursorIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _cursorIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: PersonalRecord?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpExerciseName: String
          _tmpExerciseName = _stmt.getText(_cursorIndexOfExerciseName)
          val _tmpWeight: Float
          _tmpWeight = _stmt.getDouble(_cursorIndexOfWeight).toFloat()
          val _tmpReps: Int
          _tmpReps = _stmt.getLong(_cursorIndexOfReps).toInt()
          val _tmpTimeSeconds: Int?
          if (_stmt.isNull(_cursorIndexOfTimeSeconds)) {
            _tmpTimeSeconds = null
          } else {
            _tmpTimeSeconds = _stmt.getLong(_cursorIndexOfTimeSeconds).toInt()
          }
          val _tmpDate: Long
          _tmpDate = _stmt.getLong(_cursorIndexOfDate)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_cursorIndexOfNotes)
          _result =
              PersonalRecord(_tmpId,_tmpExerciseName,_tmpWeight,_tmpReps,_tmpTimeSeconds,_tmpDate,_tmpNotes)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getDistinctExercises(): Flow<List<String>> {
    val _sql: String =
        "SELECT DISTINCT exerciseName FROM personal_records ORDER BY exerciseName ASC"
    return createFlow(__db, false, arrayOf("personal_records")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: MutableList<String> = mutableListOf()
        while (_stmt.step()) {
          val _item: String
          _item = _stmt.getText(0)
          _result.add(_item)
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
