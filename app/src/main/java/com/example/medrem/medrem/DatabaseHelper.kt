package com.example.medrem

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "MedRemDB"
        private const val DATABASE_VERSION = 1

        // Users Table
        private const val TABLE_USERS = "users"
        private const val COL_USER_ID = "id"
        private const val COL_USER_NAME = "name"
        private const val COL_USER_EMAIL = "email"
        private const val COL_USER_PASSWORD = "password"

        // Medicines Table
        private const val TABLE_MEDICINES = "medicines"
        private const val COL_MED_ID = "id"
        private const val COL_MED_NAME = "name"
        private const val COL_MED_DOSAGE = "dosage"
        private const val COL_MED_FREQUENCY = "frequency"
        private const val COL_MED_USER_EMAIL = "user_email"

        // Reminders Table
        private const val TABLE_REMINDERS = "reminders"
        private const val COL_REM_ID = "id"
        private const val COL_REM_MEDICINE_NAME = "medicine_name"
        private const val COL_REM_TIME = "time"
        private const val COL_REM_DATE = "date"
        private const val COL_REM_USER_EMAIL = "user_email"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_NAME TEXT NOT NULL,
                $COL_USER_EMAIL TEXT UNIQUE NOT NULL,
                $COL_USER_PASSWORD TEXT NOT NULL
            )
        """.trimIndent()

        val createMedicinesTable = """
            CREATE TABLE $TABLE_MEDICINES (
                $COL_MED_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_MED_NAME TEXT NOT NULL,
                $COL_MED_DOSAGE TEXT NOT NULL,
                $COL_MED_FREQUENCY TEXT NOT NULL,
                $COL_MED_USER_EMAIL TEXT NOT NULL
            )
        """.trimIndent()

        val createRemindersTable = """
            CREATE TABLE $TABLE_REMINDERS (
                $COL_REM_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_REM_MEDICINE_NAME TEXT NOT NULL,
                $COL_REM_TIME TEXT NOT NULL,
                $COL_REM_DATE TEXT NOT NULL,
                $COL_REM_USER_EMAIL TEXT NOT NULL
            )
        """.trimIndent()

        db?.execSQL(createUsersTable)
        db?.execSQL(createMedicinesTable)
        db?.execSQL(createRemindersTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_MEDICINES")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_REMINDERS")
        onCreate(db)
    }

    // User Operations
    fun addUser(name: String, email: String, password: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_NAME, name)
            put(COL_USER_EMAIL, email)
            put(COL_USER_PASSWORD, password)
        }

        val result = db.insert(TABLE_USERS, null, values)
        db.close()
        return result != -1L
    }

    fun checkUser(email: String, password: String): Boolean {
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_USERS WHERE $COL_USER_EMAIL = ? AND $COL_USER_PASSWORD = ?"
        val cursor = db.rawQuery(query, arrayOf(email, password))
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    fun getUserName(email: String): String {
        val db = this.readableDatabase
        val query = "SELECT $COL_USER_NAME FROM $TABLE_USERS WHERE $COL_USER_EMAIL = ?"
        val cursor = db.rawQuery(query, arrayOf(email))
        var name = ""
        if(cursor.moveToFirst()) {
            name = cursor.getString(0)
        }
        cursor.close()
        db.close()
        return name
    }

    // Medicine Operations
    fun addMedicine(name: String, dosage: String, frequency: String, userEmail: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_MED_NAME, name)
            put(COL_MED_DOSAGE, dosage)
            put(COL_MED_FREQUENCY, frequency)
            put(COL_MED_USER_EMAIL, userEmail)
        }

        val result = db.insert(TABLE_MEDICINES, null, values)
        db.close()
        return result != -1L
    }

    fun getAllMedicines(userEmail: String): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_MEDICINES WHERE $COL_MED_USER_EMAIL = ?", arrayOf(userEmail))
    }

    fun deleteMedicine(id: Int): Boolean {
        val db = this.writableDatabase
        val result = db.delete(TABLE_MEDICINES, "$COL_MED_ID = ?", arrayOf(id.toString()))
        db.close()
        return result > 0
    }

    // Reminder Operations
    fun addReminder(medicineName: String, time: String, date: String, userEmail: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_REM_MEDICINE_NAME, medicineName)
            put(COL_REM_TIME, time)
            put(COL_REM_DATE, date)
            put(COL_REM_USER_EMAIL, userEmail)
        }

        val result = db.insert(TABLE_REMINDERS, null, values)
        db.close()
        return result != -1L
    }

    fun getAllReminders(userEmail: String): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_REMINDERS WHERE $COL_REM_USER_EMAIL = ?", arrayOf(userEmail))
    }

    fun deleteReminder(id: Int): Boolean {
        val db = this.writableDatabase
        val result = db.delete(TABLE_REMINDERS, "$COL_REM_ID = ?", arrayOf(id.toString()))
        db.close()
        return result > 0
    }
}

// Data Classes
data class Medicine(
    val id: Int,
    val name: String,
    val dosage: String,
    val frequency: String
)

data class Reminder(
    val id: Int,
    val medicineName: String,
    val time: String,
    val date: String
)