package com.example.todolist.ui.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.ui.UiEvent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _user = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val user: StateFlow<FirebaseUser?> = _user.asStateFlow()

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    /** Gemini - início
     * Prompt: Implement login logic using FirebaseAuth signInWithEmailAndPassword.
     * Emit navigation event on success or snackbar on failure.
     *
     */
    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            viewModelScope.launch { _uiEvent.send(UiEvent.ShowSnackbar("Email and Password required")) }
            return
        }

        auth.signInWithEmailAndPassword(email, pass)
            .addOnSuccessListener {
                _user.value = it.user
                viewModelScope.launch { _uiEvent.send(UiEvent.ShowSnackbar("Login Successful")) }
            }
            .addOnFailureListener {
                viewModelScope.launch { _uiEvent.send(UiEvent.ShowSnackbar(it.message ?: "Login Failed")) }
            }
    }
    /** Gemini - final */

    /** Gemini - início
     * Prompt: Implement registration logic using FirebaseAuth createUserWithEmailAndPassword.
     *
     */
    fun signUp(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            viewModelScope.launch { _uiEvent.send(UiEvent.ShowSnackbar("Email and Password required")) }
            return
        }

        auth.createUserWithEmailAndPassword(email, pass)
            .addOnSuccessListener {
                _user.value = it.user
                viewModelScope.launch { _uiEvent.send(UiEvent.ShowSnackbar("Account Created")) }
            }
            .addOnFailureListener {
                viewModelScope.launch { _uiEvent.send(UiEvent.ShowSnackbar(it.message ?: "Sign Up Failed")) }
            }
    }
    /** Gemini - final */

    fun logout() {
        auth.signOut()
        _user.value = null
    }
}