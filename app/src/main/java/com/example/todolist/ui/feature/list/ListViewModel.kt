package com.example.todolist.ui.feature.list

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.TodoRepository
import com.example.todolist.domain.Todo
import com.example.todolist.navigation.AddEditRoute
import com.example.todolist.ui.UiEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ListEvent {
    data class Delete(val id: String) : ListEvent
    data class CompleteChanged(val id: String, val isCompleted: Boolean) : ListEvent
    data class AddEdit(val id: String?) : ListEvent
}

class ListViewModel(
    private val repository: TodoRepository
) : ViewModel() {

    private val TAG = "ListViewModel"

    val todos: StateFlow<List<Todo>> = repository.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onEvent(event: ListEvent) {
        when (event) {
            is ListEvent.Delete -> delete(event.id)
            is ListEvent.CompleteChanged -> completeChanged(event.id, event.isCompleted)
            is ListEvent.AddEdit -> {
                viewModelScope.launch {
                    _uiEvent.send(UiEvent.Navigate(AddEditRoute(event.id)))
                }
            }
        }
    }

    private fun delete(id: String) {
        viewModelScope.launch {
            try {
                repository.delete(id)
            } catch (e: Exception) {
                _uiEvent.send(UiEvent.ShowSnackbar("Delete failed. Check connection."))
            }
        }
    }

    /** Gemini - início
     * Prompt: Update completion with Logcat monitoring.
     */
    private fun completeChanged(id: String, isCompleted: Boolean) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "UI requested toggle for ID: $id to $isCompleted")
                repository.updateCompleted(id, isCompleted)
            } catch (e: Exception) {
                Log.e(TAG, "Completion toggle failed", e)
                _uiEvent.send(UiEvent.ShowSnackbar("Sync failed. Are you offline?"))
            }
        }
    }
    /** Gemini - final */
}