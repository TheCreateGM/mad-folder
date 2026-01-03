package com.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

/**
 * Complete SQLiteOpenHelper Example for Student Database
 * This class demonstrates all CRUD operations
 */
public class DatabaseHelper extends SQLiteOpenHelper {
    
    // Database Information
    private static final String DATABASE_NAME = "StudentDB";
    private static final int DATABASE_VERSION = 1;
    
    // Table Information
    private static final String TABLE_STUDENTS = "students";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_AGE = "age";
    private static final String COLUMN_EMAIL = "email";
    
    // Create Table SQL
    private static final String CREATE_TABLE = 
        "CREATE TABLE " + TABLE_STUDENTS + " (" +
        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_NAME + " TEXT NOT NULL, " +
        COLUMN_AGE + " INTEGER, " +
        COLUMN_EMAIL + " TEXT UNIQUE" +
        ")";
    
    // Constructor
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    // Called when database is created for the first time
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }
    
    // Called when database version is upgraded
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        onCreate(db);
    }
    
    // ==================== CREATE ====================
    /**
     * Insert a new student into the database
     * @return row ID of newly inserted student, -1 if error
     */
    public long insertStudent(String name, int age, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_AGE, age);
        values.put(COLUMN_EMAIL, email);
        
        long id = db.insert(TABLE_STUDENTS, null, values);
        db.close();
        
        return id;
    }
    
    // ==================== READ ====================
    /**
     * Get all students from database
     * @return List of all students
     */
    public List<Student> getAllStudents() {
        List<Student> studentList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(
            TABLE_STUDENTS,
            new String[]{COLUMN_ID, COLUMN_NAME, COLUMN_AGE, COLUMN_EMAIL},
            null, null, null, null,
            COLUMN_NAME + " ASC"
        );
        
        if (cursor.moveToFirst()) {
            do {
                Student student = new Student();
                student.setId(cursor.getInt(0));
                student.setName(cursor.getString(1));
                student.setAge(cursor.getInt(2));
                student.setEmail(cursor.getString(3));
                studentList.add(student);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return studentList;
    }
    
    /**
     * Get a single student by ID
     * @return Student object or null if not found
     */
    public Student getStudent(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(
            TABLE_STUDENTS,
            new String[]{COLUMN_ID, COLUMN_NAME, COLUMN_AGE, COLUMN_EMAIL},
            COLUMN_ID + "=?",
            new String[]{String.valueOf(id)},
            null, null, null
        );
        
        Student student = null;
        if (cursor != null && cursor.moveToFirst()) {
            student = new Student();
            student.setId(cursor.getInt(0));
            student.setName(cursor.getString(1));
            student.setAge(cursor.getInt(2));
            student.setEmail(cursor.getString(3));
            cursor.close();
        }
        
        db.close();
        return student;
    }
    
    /**
     * Get count of all students
     * @return Total number of students
     */
    public int getStudentCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_STUDENTS, null);
        
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        
        cursor.close();
        db.close();
        return count;
    }
    
    // ==================== UPDATE ====================
    /**
     * Update an existing student
     * @return Number of rows affected
     */
    public int updateStudent(int id, String name, int age, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_AGE, age);
        values.put(COLUMN_EMAIL, email);
        
        int rowsAffected = db.update(
            TABLE_STUDENTS,
            values,
            COLUMN_ID + " = ?",
            new String[]{String.valueOf(id)}
        );
        
        db.close();
        return rowsAffected;
    }
    
    // ==================== DELETE ====================
    /**
     * Delete a student by ID
     * @return Number of rows deleted
     */
    public int deleteStudent(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        int rowsDeleted = db.delete(
            TABLE_STUDENTS,
            COLUMN_ID + " = ?",
            new String[]{String.valueOf(id)}
        );
        
        db.close();
        return rowsDeleted;
    }
    
    /**
     * Delete all students
     */
    public void deleteAllStudents() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_STUDENTS, null, null);
        db.close();
    }
}

/**
 * Student Model Class
 */
class Student {
    private int id;
    private String name;
    private int age;
    private String email;
    
    public Student() {}
    
    public Student(int id, String name, int age, String email) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.email = email;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
