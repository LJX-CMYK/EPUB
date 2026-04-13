package com.example.bookmanager.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookmanager.model.Book
import com.example.bookmanager.viewmodel.BookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookEditScreen(
    book: Book?, // 为null时表示添加新图书
    bookViewModel: BookViewModel,
    onSave: () -> Unit
) {
    var bookname by remember { mutableStateOf(book?.bookname ?: "") }
    var url by remember { mutableStateOf(book?.url ?: "") }
    var bookdata by remember { mutableStateOf(book?.bookdata ?: "") }
    var txt by remember { mutableStateOf(book?.txt ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (book == null) "添加图书" else "编辑图书",
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        TextField(
            value = bookname,
            onValueChange = { bookname = it },
            label = { Text("图书名称") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )

        TextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("封面URL") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
        )

        TextField(
            value = bookdata,
            onValueChange = { bookdata = it },
            label = { Text("图书信息") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )

        TextField(
            value = txt,
            onValueChange = { txt = it },
            label = { Text("图书内容") },
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(bottom = 24.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            maxLines = Int.MAX_VALUE
        )

        Button(
            onClick = {
                val updatedBook = Book(
                    id = book?.id,
                    bookname = bookname,
                    url = url,
                    bookdata = bookdata,
                    txt = txt
                )
                if (book == null) {
                    bookViewModel.addBook(updatedBook) { success ->
                        if (success) {
                            onSave()
                        }
                    }
                } else {
                    bookViewModel.updateBook(updatedBook) { success ->
                        if (success) {
                            onSave()
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !bookViewModel.isLoading.value
        ) {
            if (bookViewModel.isLoading.value) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White
                )
            } else {
                Text(if (book == null) "添加" else "保存")
            }
        }

        bookViewModel.errorMessage.value?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}
