package com.app.miniproject.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "TaskManager.db"
        private const val DATABASE_VERSION = 1

        // User table
        const val TABLE_USERS = "users"
        const val COLUMN_USER_ID = "user_id"
        const val COLUMN_USERNAME = "username"
        const val COLUMN_PASSWORD = "password"
        const val COLUMN_EMAIL = "email"

        // Task table
        const val TABLE_TASKS = "tasks"
        const val COLUMN_TASK_ID = "task_id"
        const val COLUMN_TASK_TITLE = "title"
        const val COLUMN_TASK_DESC = "description"
        const val COLUMN_TASK_STATUS = "status"
        const val COLUMN_TASK_USER_ID = "user_id"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USERNAME TEXT UNIQUE NOT NULL,
                $COLUMN_PASSWORD TEXT NOT NULL,
                $COLUMN_EMAIL TEXT
            )
        """.trimIndent()

        val createTasksTable = """
            CREATE TABLE $TABLE_TASKS (
                $COLUMN_TASK_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TASK_TITLE TEXT NOT NULL,
                $COLUMN_TASK_DESC TEXT,
                $COLUMN_TASK_STATUS TEXT DEFAULT 'Pending',
                $COLUMN_TASK_USER_ID INTEGER,
                FOREIGN KEY($COLUMN_TASK_USER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID)
            )
        """.trimIndent()

        db?.execSQL(createUsersTable)
        db?.execSQL(createTasksTable)

        // Insert default user
        val defaultUser = ContentValues().apply {
            put(COLUMN_USERNAME, "admin")
            put(COLUMN_PASSWORD, "admin123")
            put(COLUMN_EMAIL, "admin@taskmanager.com")
        }
        db?.insert(TABLE_USERS, null, defaultUser)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_TASKS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // User operations
    fun registerUser(username: String, password: String, email: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USERNAME, username)
            put(COLUMN_PASSWORD, password)
            put(COLUMN_EMAIL, email)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun loginUser(username: String, password: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_USER_ID),
            "$COLUMN_USERNAME = ? AND $COLUMN_PASSWORD = ?",
            arrayOf(username, password),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun getUserId(username: String): Int {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_USER_ID),
            "$COLUMN_USERNAME = ?",
            arrayOf(username),
            null, null, null
        )
        var userId = -1
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0)
        }
        cursor.close()
        return userId
    }

    // Task operations
    fun addTask(title: String, description: String, userId: Int): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TASK_TITLE, title)
            put(COLUMN_TASK_DESC, description)
            put(COLUMN_TASK_STATUS, "Pending")
            put(COLUMN_TASK_USER_ID, userId)
        }
        return db.insert(TABLE_TASKS, null, values)
    }

    fun getAllTasks(userId: Int): List<Task> {
        val tasks = mutableListOf<Task>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_TASKS,
            null,
            "$COLUMN_TASK_USER_ID = ?",
            arrayOf(userId.toString()),
            null, null, "$COLUMN_TASK_ID DESC"
        )

        while (cursor.moveToNext()) {
            val task = Task(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TASK_ID)),
                title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_TITLE)),
                description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_DESC)),
                status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_STATUS))
            )
            tasks.add(task)
        }
        cursor.close()
        return tasks
    }

    fun updateTask(taskId: Int, title: String, description: String, status: String): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TASK_TITLE, title)
            put(COLUMN_TASK_DESC, description)
            put(COLUMN_TASK_STATUS, status)
        }
        return db.update(TABLE_TASKS, values, "$COLUMN_TASK_ID = ?", arrayOf(taskId.toString()))
    }

    fun deleteTask(taskId: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_TASKS, "$COLUMN_TASK_ID = ?", arrayOf(taskId.toString()))
    }
}

data class Task(
    val id: Int,
    val title: String,
    val description: String,
    val status: String
)
