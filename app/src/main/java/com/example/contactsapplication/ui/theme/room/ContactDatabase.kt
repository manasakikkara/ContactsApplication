package com.example.contactsapplication.ui.theme.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


@Database(entities = [Contact::class], version = 1)
abstract class ContactDatabase: RoomDatabase() {

    abstract fun  getContactsDataObject(): ContactsDataObject
    companion object{
        var instance:ContactDatabase? = null


        fun getContactDatabaseInstance(context: Context):ContactDatabase{
            return instance?:synchronized(this){
                Room.databaseBuilder(context,
                    ContactDatabase::class.java,"contacts_database")
                    .build().also { instance = it }
            }
        }

    }

}