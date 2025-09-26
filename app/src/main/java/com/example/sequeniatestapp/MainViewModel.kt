package com.example.sequeniatestapp

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sequeniatestapp.entity.FilmInfo
import com.example.sequeniatestapp.data.api.RetrofitInstance
import com.example.sequeniatestapp.entity.Films
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class MainViewModel : ViewModel() {
    val currentRequest = MutableLiveData<List<Films>>()
    val errorMessage = MutableLiveData<String>() // Обычная MutableLiveData

    fun getFilmsModel() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Получаем данные с помощью Retrofit
                val response: Response<FilmInfo> = RetrofitInstance.searchFilmsApi.getFilmsInfo()

                // Проверяем успешность запроса
                if (response.isSuccessful) {
                    val films = response.body()?.films.orEmpty()
                    withContext(Dispatchers.Main) {
                        currentRequest.postValue(films)
                    }
                } else {
                    throw HttpException(response) // Исключение при неуспешном запросе
                }
            } catch (ioEx: IOException) {
                postErrorMessage("Ошибка подключения сети")
            } catch (httpEx: HttpException) {
                postErrorMessage("Ошибка подключения к серверу")
            } catch (e: Exception) {
                postErrorMessage("Что-то пошло не так")
            }
        }
    }

    private fun postErrorMessage(message: String) {
        errorMessage.postValue(message)
    }
}