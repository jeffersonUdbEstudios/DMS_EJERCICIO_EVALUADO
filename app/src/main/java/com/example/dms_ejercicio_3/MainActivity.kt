package com.example.dms_ejercicio_3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.room.Room
import com.example.dms_ejercicio_3.data.local.AppDatabase
import com.example.dms_ejercicio_3.data.repository.*
import com.example.dms_ejercicio_3.data.remote.RetrofitInstance
import com.example.dms_ejercicio_3.domain.models.UserRole
import com.example.dms_ejercicio_3.presentation.auth.AuthViewModel
import com.example.dms_ejercicio_3.presentation.auth.LoginScreen
import com.example.dms_ejercicio_3.presentation.auth.RegisterScreen
import com.example.dms_ejercicio_3.presentation.main.MainScreen
import com.example.dms_ejercicio_3.presentation.main.MainViewModel
import com.example.dms_ejercicio_3.ui.theme.DMS_EJERCICIO_3Theme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first

class MainActivity : ComponentActivity() {
    
    private lateinit var auth: FirebaseAuth
    private lateinit var authViewModel: AuthViewModel
    private lateinit var database: AppDatabase
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        auth = FirebaseAuth.getInstance()
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "recruitment_db"
        ).build()
        
        val userRepository = UserRepository(database.userDao())
        val applicationRepository = ApplicationRepository(database.jobApplicationDao())
        val jobOfferRepository = JobOfferRepository(RetrofitInstance.jobOfferService)
        
        authViewModel = AuthViewModel(auth, userRepository)
        
        setContent {
            DMS_EJERCICIO_3Theme {
                AppContent(authViewModel, applicationRepository, jobOfferRepository)
            }
        }
    }
    
    @Composable
    fun AppContent(
        authViewModel: AuthViewModel,
        applicationRepository: ApplicationRepository,
        jobOfferRepository: JobOfferRepository
    ) {
        val authUser = auth.currentUser
        var showRegister by remember { mutableStateOf(false) }
        var isLoggedIn by remember { mutableStateOf(authUser != null) }
        
        LaunchedEffect(Unit) {
            auth.addAuthStateListener { _ ->
                isLoggedIn = auth.currentUser != null
            }
        }
        
        if (isLoggedIn && authUser != null) {
            val mainViewModel = remember {
                MainViewModel(jobOfferRepository, applicationRepository, auth)
            }
            
            val userRepository = remember { UserRepository(database.userDao()) }
            var userRole by remember { mutableStateOf(UserRole.CANDIDATE) }
            
            LaunchedEffect(authUser.uid) {
                val user = userRepository.getUserByIdFlow(authUser.uid).first()
                userRole = user?.role ?: UserRole.CANDIDATE
            }
            
            MainScreen(
                onLogout = {
                    authViewModel.signOut()
                    isLoggedIn = false
                    showRegister = false
                },
                viewModel = mainViewModel,
                userRole = userRole,
                currentUserId = authUser.uid
            )
        } else {
            if (showRegister) {
                RegisterScreen(
                    onNavigateBack = { showRegister = false },
                    onRegisterSuccess = {
                        isLoggedIn = true
                        showRegister = false
                    },
                    viewModel = authViewModel
                )
            } else {
                LoginScreen(
                    onNavigateToRegister = { showRegister = true },
                    onLoginSuccess = { isLoggedIn = true },
                    viewModel = authViewModel
                )
            }
        }
    }
}
