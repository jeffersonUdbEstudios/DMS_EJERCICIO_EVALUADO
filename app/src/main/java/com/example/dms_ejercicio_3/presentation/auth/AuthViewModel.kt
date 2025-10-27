package com.example.dms_ejercicio_3.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dms_ejercicio_3.domain.models.User
import com.example.dms_ejercicio_3.domain.models.UserRole
import com.example.dms_ejercicio_3.data.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val auth: FirebaseAuth,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Initial)
    val authState: StateFlow<AuthState> = _authState

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    result.user?.let {
                        _authState.value = AuthState.Success(it.uid)
                    }
                }
                .addOnFailureListener { exception ->
                    _authState.value = AuthState.Error(exception.message ?: "Error al iniciar sesión")
                }
        }
    }

    fun signUp(
        email: String,
        password: String,
        name: String,
        lastName: String,
        role: UserRole,
        yearsExperience: Int,
        academicDegree: String
    ) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    result.user?.let { firebaseUser ->
                        val user = User(
                            id = firebaseUser.uid,
                            name = name,
                            lastName = lastName,
                            email = email,
                            role = role,
                            yearsExperience = yearsExperience,
                            academicDegree = academicDegree
                        )
                        viewModelScope.launch {
                            userRepository.insertUser(user)
                        }
                        _authState.value = AuthState.Success(firebaseUser.uid)
                    }
                }
                .addOnFailureListener { exception ->
                    _authState.value = AuthState.Error(exception.message ?: "Error al registrar usuario")
                }
        }
    }

    fun signOut() {
        auth.signOut()
        _authState.value = AuthState.SignedOut
    }

    fun clearError() {
        _authState.value = AuthState.Initial
    }
}

sealed class AuthState {
    object Initial : AuthState()
    object Loading : AuthState()
    data class Success(val userId: String) : AuthState()
    data class Error(val message: String) : AuthState()
    object SignedOut : AuthState()
}
