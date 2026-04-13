package com.example.bookmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.bookmanager.model.Book
import com.example.bookmanager.ui.*
import com.example.bookmanager.viewmodel.BookViewModel
import com.example.bookmanager.viewmodel.UserViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val userViewModel = UserViewModel()
        val bookViewModel = BookViewModel()

        setContent {
            var currentScreen by remember { mutableStateOf(Screen.Login) }
            var selectedBook by remember { mutableStateOf<Book?>(null) }

            Surface(
                modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                when (currentScreen) {
                    Screen.Login -> {
                        LoginScreen(
                            userViewModel = userViewModel,
                            onLoginSuccess = { currentScreen = Screen.BookList },
                            onNavigateToRegister = { currentScreen = Screen.Register }
                        )
                    }
                    Screen.Register -> {
                        RegisterScreen(
                            userViewModel = userViewModel,
                            onRegisterSuccess = { currentScreen = Screen.Login },
                            onNavigateToLogin = { currentScreen = Screen.Login }
                        )
                    }
                    Screen.BookList -> {
                        BookListScreen(
                            bookViewModel = bookViewModel,
                            onBookClick = { book ->
                                selectedBook = book
                                currentScreen = Screen.BookDetail
                            },
                            onAddBook = { currentScreen = Screen.AddBook }
                        )
                    }
                    Screen.BookDetail -> {
                        selectedBook?.let {\ book ->
                            BookDetailScreen(
                                book = book,
                                bookViewModel = bookViewModel,
                                onBack = { currentScreen = Screen.BookList },
                                onEdit = { bookToEdit ->
                                    selectedBook = bookToEdit
                                    currentScreen = Screen.BookEdit
                                }
                            )
                        }
                    }
                    Screen.BookEdit -> {
                        BookEditScreen(
                            book = selectedBook,
                            bookViewModel = bookViewModel,
                            onSave = { currentScreen = Screen.BookList }
                        )
                    }
                    Screen.AddBook -> {
                        BookEditScreen(
                            book = null,
                            bookViewModel = bookViewModel,
                            onSave = { currentScreen = Screen.BookList }
                        )
                    }
                }
            }
        }
    }
}

enum class Screen {
    Login,
    Register,
    BookList,
    BookDetail,
    BookEdit,
    AddBook
}
