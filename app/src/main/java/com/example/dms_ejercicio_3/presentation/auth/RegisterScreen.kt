package com.example.dms_ejercicio_3.presentation.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dms_ejercicio_3.domain.models.UserRole

@Composable
fun RegisterScreen(
    onNavigateBack: () -> Unit,
    onRegisterSuccess: () -> Unit,
    viewModel: AuthViewModel
) {
    var name by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var yearsExperience by remember { mutableStateOf("") }
    var academicDegree by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.CANDIDATE) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val authState by viewModel.authState.collectAsState()

    when (authState) {
        is AuthState.Loading -> isLoading = true
        is AuthState.Success -> {
            LaunchedEffect(Unit) {
                onRegisterSuccess()
            }
        }
        is AuthState.Error -> {
            errorMessage = (authState as AuthState.Error).message
            isLoading = false
        }
        else -> isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Registro",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = lastName,
            onValueChange = { lastName = it },
            label = { Text("Apellido") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = yearsExperience,
            onValueChange = { yearsExperience = it },
            label = { Text("Años de Experiencia") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = academicDegree,
            onValueChange = { academicDegree = it },
            label = { Text("Título Académico") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(modifier = Modifier.fillMaxWidth()) {
            RadioButton(
                selected = selectedRole == UserRole.CANDIDATE,
                onClick = { selectedRole = UserRole.CANDIDATE }
            )
            Text("Candidato", modifier = Modifier.padding(start = 8.dp, top = 12.dp))
            
            Spacer(modifier = Modifier.width(32.dp))
            
            RadioButton(
                selected = selectedRole == UserRole.INTERVIEWER,
                onClick = { selectedRole = UserRole.INTERVIEWER }
            )
            Text("Entrevistador", modifier = Modifier.padding(start = 8.dp, top = 12.dp))
        }
        
        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.error
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = {
                viewModel.clearError()
                viewModel.signUp(
                    email = email,
                    password = password,
                    name = name,
                    lastName = lastName,
                    role = selectedRole,
                    yearsExperience = yearsExperience.toIntOrNull() ?: 0,
                    academicDegree = academicDegree
                )
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else {
                Text("Registrar")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        TextButton(onClick = onNavigateBack) {
            Text("Volver al Login")
        }
    }
}

