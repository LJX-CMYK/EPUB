package com.example.bookmanager.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.bookmanager.model.Book
import com.example.bookmanager.network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class BookViewModel : ViewModel() {
    private val _books = MutableLiveData<List<Book>>(emptyList())
    val books: LiveData<List<Book>> get() = _books

    private val _selectedBook = MutableLiveData<Book?>(null)
    val selectedBook: LiveData<Book?> get() = _selectedBook

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String?>(null)
    val errorMessage: LiveData<String?> get() = _errorMessage

    fun loadAllBooks() {
        _isLoading.value = true
        _errorMessage.value = null

        ApiClient.apiService.getAllBooks().enqueue(object : Callback<List<Book>> {
            override fun onResponse(call: Call<List<Book>>, response: Response<List<Book>>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _books.value = response.body() ?: emptyList()
                } else {
                    _errorMessage.value = "加载失败: ${response.message()}"
                }
            }

            override fun onFailure(call: Call<List<Book>>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "网络错误: ${t.message}"
            }
        })
    }

    fun searchBooks(query: String) {
        _isLoading.value = true
        _errorMessage.value = null

        ApiClient.apiService.searchBooks(query).enqueue(object : Callback<List<Book>> {
            override fun onResponse(call: Call<List<Book>>, response: Response<List<Book>>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _books.value = response.body() ?: emptyList()
                } else {
                    _errorMessage.value = "搜索失败: ${response.message()}"
                }
            }

            override fun onFailure(call: Call<List<Book>>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "网络错误: ${t.message}"
            }
        })
    }

    fun selectBook(book: Book) {
        _selectedBook.value = book
    }

    fun addBook(book: Book, callback: (Boolean) -> Unit) {
        _isLoading.value = true
        _errorMessage.value = null

        ApiClient.apiService.addBook(book).enqueue(object : Callback<Book> {
            override fun onResponse(call: Call<Book>, response: Response<Book>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    val updatedBooks = _books.value?.toMutableList() ?: mutableListOf()
                    updatedBooks.add(response.body()!!)
                    _books.value = updatedBooks
                    callback(true)
                } else {
                    _errorMessage.value = "添加失败: ${response.message()}"
                    callback(false)
                }
            }

            override fun onFailure(call: Call<Book>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "网络错误: ${t.message}"
                callback(false)
            }
        })
    }

    fun deleteBook(bookname: String, callback: (Boolean) -> Unit) {
        _isLoading.value = true
        _errorMessage.value = null

        ApiClient.apiService.deleteBook(bookname).enqueue(object : Callback<Unit> {
            override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    val updatedBooks = _books.value?.filter { it.bookname != bookname } ?: emptyList()
                    _books.value = updatedBooks
                    callback(true)
                } else {
                    _errorMessage.value = "删除失败: ${response.message()}"
                    callback(false)
                }
            }

            override fun onFailure(call: Call<Unit>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "网络错误: ${t.message}"
                callback(false)
            }
        })
    }

    fun updateBook(book: Book, callback: (Boolean) -> Unit) {
        _isLoading.value = true
        _errorMessage.value = null

        ApiClient.apiService.updateBook(
            bookname = book.bookname,
            newbookname = book.bookname,
            url = book.url,
            bookdata = book.bookdata,
            txt = book.txt
        ).enqueue(object : Callback<Unit> {
            override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    val updatedBooks = _books.value?.map { if (it.bookname == book.bookname) book else it } ?: emptyList()
                    _books.value = updatedBooks
                    _selectedBook.value = book
                    callback(true)
                } else {
                    _errorMessage.value = "更新失败: ${response.message()}"
                    callback(false)
                }
            }

            override fun onFailure(call: Call<Unit>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "网络错误: ${t.message}"
                callback(false)
            }
        })
    }
}