package com.example.contactsapplication.ui.theme

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.contactsapplication.ui.theme.room.Contact
import com.example.contactsapplication.ui.theme.room.ContactDatabase
import com.example.contactsapplication.ui.theme.room.ContactRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ContactsViewModel(application: Application): AndroidViewModel(application) {

    val repository: ContactRepository
    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts = _contacts.asStateFlow()

    init {
        val dao = ContactDatabase.getContactDatabaseInstance(application).getContactsDataObject()
         repository = ContactRepository(dao)
    }


    fun getAllContactsFromRepo(){
        viewModelScope.launch {
            _contacts.value = repository.getAllContacts().first()
        }
    }

    fun addContact(firstName: String,  lastName: String, phoneNumber: String ){
        val contact = Contact(0,firstName,lastName,phoneNumber)
        _contacts.update { it->
            it + contact
        }
        viewModelScope.launch {
            repository.addContactInDatabase(contact)
        }
    }


    fun deleteContact(contact: Contact){
        _contacts.update {
            it - contact
        }
        viewModelScope.launch {
            repository.deleteContact(contact)
        }
    }
}