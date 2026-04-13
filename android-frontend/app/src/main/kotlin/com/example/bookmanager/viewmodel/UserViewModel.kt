package com.example.bookmanager.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.bookmanager.model.User
import com.example.bookmanager.network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class UserViewModel : ViewModel() {
    private val _user = MutableLiveData<User?>(null)
    val user: LiveData<User?> get() = _user

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String?>(null)
    val errorMessage: LiveData<String?> get() = _errorMessage

    fun login(account: String, password: String, callback: (Boolean) -> Unit) {
        _isLoading.value = true
        _errorMessage.value = null

        ApiClient.apiService.checkPasswordByAccount(account, password).enqueue(object : Callback<Boolean> {
            override fun onResponse(call: Call<Boolean>, response: Response<Boolean>) {
                _isLoading.value = false
                if (response.isSuccessful && response.body() == true) {
                    // 登录成功，获取用户信息
                    ApiClient.apiService.getUsernameByAccount(account).enqueue(object : Callback<String> {
                        override fun onResponse(call: Call<String>, response: Response<String>) {
                            if (response.isSuccessful) {
                                val username = response.body() ?: ""
                                _user.value = User(account = account, username = username)
                                callback(true)
                            } else {
                                _errorMessage.value = "获取用户信息失败"
                                callback(false)
                            }
                        }

                        override fun onFailure(call: Call<String>, t: Throwable) {
                            _errorMessage.value = "网络错误: ${t.message}"
                            callback(false)
                        }
                    })
                } else {
                    _errorMessage.value = "账号或密码错误"
                    callback(false)
                }
            }

            override fun onFailure(call: Call<Boolean>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "网络错误: ${t.message}"
                callback(false)
            }
        })
    }

    fun register(user: User, callback: (Boolean) -> Unit) {
        _isLoading.value = true
        _errorMessage.value = null

        ApiClient.apiService.checkAccountExist(user.account).enqueue(object : Callback<Boolean> {
            override fun onResponse(call: Call<Boolean>, response: Response<Boolean>) {
                if (response.isSuccessful && response.body() == true) {
                    _isLoading.value = false
                    _errorMessage.value = "账号已存在"
                    callback(false)
                } else {
                    // 账号不存在，可以注册
                    ApiClient.apiService.registerUser(user).enqueue(object : Callback<User> {
                        override fun onResponse(call: Call<User>, response: Response<User>) {
                            _isLoading.value = false
                            if (response.isSuccessful) {
                                _user.value = response.body()
                                callback(true)
                            } else {
                                _errorMessage.value = "注册失败: ${response.message()}"
                                callback(false)
                            }
                        }

                        override fun onFailure(call: Call<User>, t: Throwable) {
                            _isLoading.value = false
                            _errorMessage.value = "网络错误: ${t.message}"
                            callback(false)
                        }
                    })
                }
            }

            override fun onFailure(call: Call<Boolean>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "网络错误: ${t.message}"
                callback(false)
            }
        })
    }

    fun updateProfile(username: String, callback: (Boolean) -> Unit) {
        _isLoading.value = true
        _errorMessage.value = null

        val currentUser = _user.value ?: run {
            _isLoading.value = false
            _errorMessage.value = "用户未登录"
            callback(false)
            return
        }

        ApiClient.apiService.updateUsername(currentUser.account, username).enqueue(object : Callback<Unit> {
            override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _user.value = currentUser.copy(username = username)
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

    fun changePassword(oldPassword: String, newPassword: String, callback: (Boolean) -> Unit) {
        _isLoading.value = true
        _errorMessage.value = null

        val currentUser = _user.value ?: run {
            _isLoading.value = false
            _errorMessage.value = "用户未登录"
            callback(false)
            return
        }

        // 先验证旧密码
        ApiClient.apiService.checkPasswordByAccount(currentUser.account, oldPassword).enqueue(object : Callback<Boolean> {
            override fun onResponse(call: Call<Boolean>, response: Response<Boolean>) {
                if (response.isSuccessful && response.body() == true) {
                    // 旧密码正确，更新密码
                    ApiClient.apiService.updatePassword(currentUser.account, newPassword).enqueue(object : Callback<Unit> {
                        override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                            _isLoading.value = false
                            if (response.isSuccessful) {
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
                } else {
                    _isLoading.value = false
                    _errorMessage.value = "旧密码错误"
                    callback(false)
                }
            }

            override fun onFailure(call: Call<Boolean>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "网络错误: ${t.message}"
                callback(false)
            }
        })
    }

    fun logout() {
        _user.value = null
    }
}