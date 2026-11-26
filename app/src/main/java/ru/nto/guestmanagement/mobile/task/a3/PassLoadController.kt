package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassScreenState

class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)
    val state: StateFlow<PassScreenState> = _state

    private var started = false
    private var loading = false

    fun start() {
        if (started || loading) return
        if (_state.value !is PassScreenState.InitialLoading) return
        started = true
        loadFirstTime()
    }

    fun retry() {
        if (loading) return
        if (_state.value !is PassScreenState.InitialError) return
        _state.value = PassScreenState.InitialLoading
        loadFirstTime()
    }

    fun refresh() {
        if (loading) return
        val current = _state.value
        if (current !is PassScreenState.Content) return

        _state.value = PassScreenState.Content(
            data = current.data,
            isRefreshing = true,
            isOffline = current.isOffline
        )
        loading = true

        scope.launch {
            val result = repository.load()
            loading = false
            if (result.isSuccess) {
                _state.value = PassScreenState.Content(
                    data = result.getOrThrow(),
                    isRefreshing = false,
                    isOffline = false
                )
            } else {
                _state.value = PassScreenState.Content(
                    data = current.data,
                    isRefreshing = false,
                    isOffline = true
                )
            }
        }
    }

    private fun loadFirstTime() {
        loading = true
        scope.launch {
            val result = repository.load()
            loading = false
            if (result.isSuccess) {
                _state.value = PassScreenState.Content(
                    data = result.getOrThrow(),
                    isRefreshing = false,
                    isOffline = false
                )
            } else {
                val errText = result.exceptionOrNull()?.message
                val msg = if (errText.isNullOrBlank()) "Не удалось загрузить пропуск" else errText
                _state.value = PassScreenState.InitialError(msg)
            }
        }
    }
}
