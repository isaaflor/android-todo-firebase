package com.example.todolist.ui.feature.addedit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.TodoRepository
import com.example.todolist.ui.UiEvent
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface AddEditEvent {
    data class TitleChanged(val title: String) : AddEditEvent
    data class DescriptionChanged(val description: String) : AddEditEvent
    object Save : AddEditEvent
}

class AddEditViewModel(
    private val todoId: String?,
    private val repository: TodoRepository,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    var title by mutableStateOf("")
        private set

    var description by mutableStateOf<String?>(null)
        private set

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        todoId?.let { id ->
            if (id.isNotBlank()) {
                viewModelScope.launch {
                    try {
                        val todo = repository.getBy(id)
                        title = todo?.title ?: ""
                        description = todo?.description
                    } catch (e: Exception) {
                        _uiEvent.send(UiEvent.ShowSnackbar("Failed to load task details."))
                    }
                }
            }
        }
    }

    fun onEvent(event: AddEditEvent) {
        when (event) {
            is AddEditEvent.TitleChanged -> title = event.title
            is AddEditEvent.DescriptionChanged -> description = event.description
            is AddEditEvent.Save -> saveTodo()
        }
    }

    /** Gemini - início
     * Prompt: Save todo using Repository.
     * Uses try-catch to handle network failures and provides snackbar feedback.
     *
     */
    private fun saveTodo() {
        viewModelScope.launch {
            if (title.isBlank()) {
                _uiEvent.send(UiEvent.ShowSnackbar("Title cannot be empty"))
                return@launch
            }

            try {
                repository.insert(title, description, todoId)
                _uiEvent.send(UiEvent.NavigateBack)
            } catch (e: Exception) {
                _uiEvent.send(UiEvent.ShowSnackbar("Save failed. Check your internet."))
            }
        }
    }
    /** Gemini - final */
}

class AddEditViewModelFactory(
    private val todoId: String?,
    private val repository: TodoRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddEditViewModel::class.java)) {
            return AddEditViewModel(todoId, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}