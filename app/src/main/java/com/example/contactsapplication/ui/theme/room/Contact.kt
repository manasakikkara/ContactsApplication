package com.example.contactsapplication.ui.theme.room

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "contacts")
data class Contact(@PrimaryKey(autoGenerate = true) val id:Int,val firstName: String, val lastName: String,
                   val phoneNumber: String, val email: String?=null, val imageUrl:String?=null)
