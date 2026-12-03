package com.example.lab5.ui

sealed interface HtmlUiState {

    /** Пустой экран, ничего не загружено. */
    data object Idle : HtmlUiState

    /** Идёт загрузка */
    data object Loading : HtmlUiState

    /** Успех, показываем HTML. */
    data class Success(val html: String) : HtmlUiState

    /** Ошибка, показываем сообщение. */
    data class Error(val message: String) : HtmlUiState
}