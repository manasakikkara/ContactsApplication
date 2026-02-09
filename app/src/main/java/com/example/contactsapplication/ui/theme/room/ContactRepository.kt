package com.example.contactsapplication.ui.theme.room

import kotlinx.coroutines.flow.Flow

class ContactRepository(val dao: ContactsDataObject) {


    fun getAllContacts(): Flow<List<Contact>> {
       return  dao.getAllContacts()
    }

    suspend fun addContactInDatabase(contact: Contact){
        dao.insertContact(contact)
    }

    suspend fun deleteContact(contact: Contact){
        dao.deleteContact(contact)
    }

}