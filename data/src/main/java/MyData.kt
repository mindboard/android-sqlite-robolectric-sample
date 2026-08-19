@file:Suppress("InvalidPackageDeclaration")
package com.example.data

import android.content.Context
import android.database.sqlite.SQLiteOpenHelper
import android.database.sqlite.SQLiteDatabase
import android.provider.BaseColumns._ID

import android.content.ContentValues
import androidx.annotation.WorkerThread
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class User(val id: Long, val name: String)

val DB_NAME = "mydata.db"
val DB_VERSION = 1

class MyData(context: Context): SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION){
    override fun onCreate(db: SQLiteDatabase?) {
        val sb = StringBuilder()
        sb.append("CREATE TABLE users (")
        sb.append("${_ID} INTEGER PRIMARY KEY AUTOINCREMENT, ")
        sb.append("name TEXT NOT NULL")
        sb.append(");")
        db?.execSQL(sb.toString())
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldV: Int, newV: Int) {
        db?.execSQL("DROP TABLE IF EXISTS users;")
        onCreate(db)
    }


    @WorkerThread
    suspend fun addUser(userName: String){
        withContext(Dispatchers.IO){
            val values = ContentValues()
            values.put("name", userName)
            writableDatabase.insert("users", null, values)
        }
    }

    @WorkerThread
    suspend fun getUsers(): List<User>{
        return withContext(Dispatchers.IO){
            val users = mutableListOf<User>()

            readableDatabase.query("users", arrayOf(_ID, "name"), null, null, null,null, null).use { cursor ->
                val idIndex   = cursor.getColumnIndexOrThrow(_ID)
                val nameIndex = cursor.getColumnIndexOrThrow("name")
                if (cursor.moveToFirst()) {
                    do {
                        val id = cursor.getLong(idIndex)
                        val name = cursor.getString(nameIndex)
                        users.add(User(id, name))
                    } while (cursor.moveToNext())
                }
            }

            users
        }
    }
}
