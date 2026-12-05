package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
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
    private var job: Job? = null

    fun start() {
        if (started) return
        started = true
        load(initial = true)
    }

    fun refresh() {
        val current = _state.value
        if (current !is PassScreenState.Content) return
        if (job?.isActive == true) return
        _state.value = current.copy(isRefreshing = true)
        load(initial = false)
    }

    fun retry() {
        if (_state.value !is PassScreenState.InitialError) return
        if (job?.isActive == true) return
        _state.value = PassScreenState.InitialLoading
        load(initial = true)
    }

    private fun load(initial: Boolean) {
        job = scope.launch {
            repository.load().fold(
                onSuccess = { data ->
                    _state.value = PassScreenState.Content(
                        data = data,
                        isRefreshing = false,
                        isOffline = false,
                    )
                },
                onFailure = { error ->
                    val message = error.message?.takeIf { it.isNotBlank() }
                        ?: "Не удалось загрузить пропуск"
                    _state.value = if (initial) {
                        PassScreenState.InitialError(message)
                    } else {
                        (_state.value as PassScreenState.Content).copy(
                            isRefreshing = false,
                            isOffline = true,
                        )
                    }
                },
            )
        }
    }
}