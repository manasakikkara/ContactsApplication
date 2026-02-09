package com.example.contactsapplication

import android.annotation.SuppressLint
import android.graphics.drawable.Icon
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.contactsapplication.ui.theme.ContactsViewModel
import com.example.contactsapplication.ui.theme.room.Contact
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    val viewModel: ContactsViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            viewModel.getAllContactsFromRepo()

            val contacts    = viewModel.contacts.collectAsState().value

            val navController = rememberNavController()
            NavHost(navController, startDestination = "main screen") {
                composable("main screen") {
                    MainScreen(contacts, navController)
                }
                composable("details screen/{id}") { backStackEntry ->
                    val id = backStackEntry.arguments?.getString("id")?.toInt() ?: 1
                    val contact = contacts.first { it.id == id }
                    DetailsScreen(contact,navController)
                }
                composable("add contact screen"){
                    AddContactScreen( {
                        navController.popBackStack()
                    },navController)
                }
            }

        }
    }


    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @Composable
    fun MainScreen(contacts: List<Contact>, navController: NavHostController) {
        Scaffold(modifier = Modifier.fillMaxSize(),
            floatingActionButtonPosition = FabPosition.End, floatingActionButton = {
                FloatingActionButton(onClick = {
                    navController.navigate("add contact screen") }, shape = CircleShape){
                    Icon(Icons.Default.Add,"add")
                }
        }, content =  {

            Column(modifier = Modifier) {
                if (contacts.isEmpty()) {
                    Text(
                        text = "contacts list is empty.Please try to add contact",
                        modifier = Modifier.padding(top = 20.dp)
                            .background(color = Color.LightGray),
                        fontSize = 20.sp
                    )
                }

                LazyColumn(modifier = Modifier.padding(top = 30.dp, start = 20.dp, end = 20.dp)) {
                    itemsIndexed(contacts) { index, contact ->
                        Text(
                            text = contact.firstName,
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                                .background(color = Color.LightGray)
                                .clickable(enabled = true, onClick = {
                                    navController.navigate("details screen/${contact.id}")
                                }),
                            textAlign = TextAlign.Center,
                            fontSize = 30.sp
                        )
                    }
                }
            }
        })


    }

    @Composable
    fun DetailsScreen(contact: Contact,navController: NavController) {
        Column(modifier = Modifier.fillMaxWidth().padding(top = 30.dp, start = 20.dp, end = 20.dp)) {
            Text(
                text = "First Name : " + contact.firstName + " " + contact.lastName,
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp).background(color = Color.LightGray),
                fontSize = 20.sp
            )
            Text(
                text = "Phone Number : " + contact.phoneNumber,
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp).background(color = Color.LightGray),
                fontSize = 20.sp
            )
            Text(
                text =  contact.email ?: "",
                modifier = Modifier.padding(top = 20.dp).background(color = Color.LightGray),
                fontSize = 20.sp
            )
            Button(onClick = {
                viewModel.deleteContact(contact)
                Toast.makeText(
                    this@MainActivity,
                    "contact deleted", Toast.LENGTH_LONG
                ).show()
                navController.popBackStack()

            }, modifier = Modifier.padding(start = 10.dp)) {
                Text("delete", fontSize = 20.sp)
            }

        }

    }

    @Composable
    fun AddContactScreen(onBackButtonClicked:()-> Unit,navController: NavController) {
        var firstName by remember { mutableStateOf("") }
        var lastName by remember {mutableStateOf("")}
        var phoneNumber by remember { mutableStateOf("") }
        Column {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 30.dp, start = 20.dp, end = 20.dp)
            ) {
                TextField(
                    value = firstName,
                    onValueChange = { firstName = it }, modifier = Modifier.padding(top = 20.dp),
                    placeholder = {
                        Text(text = "First Name")
                    }
                )
                TextField(value = lastName, onValueChange = {
                    lastName = it
                }, modifier = Modifier.padding(top = 20.dp),placeholder = {
                    Text(text = "Last Name")
                })
                TextField(value = phoneNumber, onValueChange = {
                    phoneNumber = it
                }, modifier = Modifier.padding(top = 20.dp),placeholder = {
                    Text(text = "Phone number")
                })
            }
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.padding(top = 100.dp, start = 20.dp, end = 20.dp)
            ) {
                Button(onClick = {
                    viewModel.addContact(firstName, lastName, phoneNumber)
                    Toast.makeText(
                        this@MainActivity,
                        "contact added", Toast.LENGTH_LONG
                    ).show()
                    navController.popBackStack()
                }, modifier = Modifier.padding(start = 10.dp)) {
                    Text("save", fontSize = 20.sp)
                }
                Button(onClick = onBackButtonClicked, modifier = Modifier.padding(start = 10.dp)) {
                    Text("back", fontSize = 20.sp)
                }

            }
        }


    }


    @Preview(showBackground = true)
    @Composable
    fun GreetingPreview() {

    }
}