package com.example.lab5.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab5.data.HtmlLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.net.MalformedURLException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class HtmlViewModel(
    private val loader: HtmlLoader = HtmlLoader()
) : ViewModel() {

    private val _uiState = MutableStateFlow<HtmlUiState>(HtmlUiState.Idle)
    val uiState: StateFlow<HtmlUiState> = _uiState.asStateFlow()

    fun load(url: String) {
        val trimmed = url.trim()

        // Валидация URL до сетевого запроса
        if (trimmed.isEmpty()) {
            _uiState.value = HtmlUiState.Error("Введите URL-адрес")
            return
        }
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            _uiState.value = HtmlUiState.Error("URL должен начинаться с http:// или https://")
            return
        }

        _uiState.value = HtmlUiState.Loading

        // Запуск в фоне: Dispatchers.IO
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val html = loader.loadHtml(trimmed)
                _uiState.value = HtmlUiState.Success(html)
            } catch (e: UnknownHostException) {
                _uiState.value = HtmlUiState.Error("Нет подключения к интернету или неверный адрес")
            } catch (e: SocketTimeoutException) {
                _uiState.value = HtmlUiState.Error("Таймаут соединения. Попробуйте снова")
            } catch (e: MalformedURLException) {
                _uiState.value = HtmlUiState.Error("Некорректный URL: ${e.message}")
            } catch (e: Exception) {
                _uiState.value = HtmlUiState.Error("Ошибка загрузки: ${e.message ?: "неизвестная ошибка"}")
            }
        }
    }

    fun reset() {
        _uiState.value = HtmlUiState.Idle
    }
}