package com.example.dms_ejercicio_3.presentation.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dms_ejercicio_3.domain.models.ApplicationResult
import com.example.dms_ejercicio_3.domain.models.ApplicationWithCandidate
import com.example.dms_ejercicio_3.domain.models.JobOffer
import com.example.dms_ejercicio_3.domain.models.UserRole
import com.google.firebase.auth.FirebaseAuth

@Composable
fun MainScreen(
    onLogout: () -> Unit,
    viewModel: MainViewModel,
    userRole: UserRole,
    currentUserId: String
) {
    val jobOffers by viewModel.jobOffers.collectAsState()
    val applications by viewModel.applications.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    
    LaunchedEffect(Unit) {
        if (userRole == UserRole.CANDIDATE) {
            viewModel.loadJobOffers()
        } else {
            viewModel.loadApplications()
        }
    }
    
    LaunchedEffect(userRole) {
        if (userRole == UserRole.CANDIDATE) {
            viewModel.loadApplications()
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Aplicación de Reclutamiento",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            TextButton(onClick = onLogout) {
                Text("Cerrar Sesión")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (errorMessage != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = errorMessage!!,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
        
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            if (userRole == UserRole.CANDIDATE) {
                CandidateView(
                    jobOffers = jobOffers,
                    applications = applications,
                    currentUserId = currentUserId,
                    onApplyToJob = { offerId ->
                        viewModel.applyToJob(offerId, currentUserId)
                    },
                    onCancelApplication = { appId ->
                        viewModel.cancelApplication(appId)
                    }
                )
            } else {
                InterviewerView(
                    applications = applications,
                    onApprove = { app, obs ->
                        viewModel.approveApplication(app, obs)
                    },
                    onReject = { app, obs ->
                        viewModel.rejectApplication(app, obs)
                    }
                )
            }
        }
    }
}

@Composable
fun CandidateView(
    jobOffers: List<JobOffer>,
    applications: List<ApplicationWithCandidate>,
    currentUserId: String,
    onApplyToJob: (String) -> Unit,
    onCancelApplication: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    
    val myApplications = applications
        .filter { it.candidateId == currentUserId }
        .sortedByDescending { it.applicationDate }
    
    val appliedOffers = jobOffers.filter { offer ->
        applications.any { it.candidateId == currentUserId && it.offerId == offer.id }
    }.sortedByDescending { offer ->
        myApplications.find { it.offerId == offer.id }?.applicationDate ?: ""
    }
    
    val availableOffers = jobOffers.filter { offer ->
        !applications.any { it.candidateId == currentUserId && it.offerId == offer.id }
    }
    
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TabButton(
                text = "Por Aplicar (${availableOffers.size})",
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.weight(1f)
            )
            TabButton(
                text = "Mis Aplicaciones (${appliedOffers.size})",
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        when (selectedTab) {
            0 -> {
                if (availableOffers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No hay ofertas disponibles para aplicar")
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(availableOffers) { offer ->
                            JobOfferCard(
                                offer = offer,
                                onApply = { onApplyToJob(offer.id) }
                            )
                        }
                    }
                }
            }
            1 -> {
                if (appliedOffers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No has aplicado a ninguna oferta")
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(appliedOffers) { offer ->
                            val application = applications.find { 
                                it.candidateId == currentUserId && it.offerId == offer.id 
                            }
                            if (application != null) {
                                MyApplicationCard(
                                    offer = offer,
                                    application = application,
                                    onCancel = { onCancelApplication(application.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyApplicationCard(
    offer: JobOffer,
    application: ApplicationWithCandidate,
    onCancel: () -> Unit
) {
    val statusColor = when (application.result) {
        ApplicationResult.APPROVED -> MaterialTheme.colorScheme.primary
        ApplicationResult.REJECTED -> MaterialTheme.colorScheme.error
        ApplicationResult.PENDING -> MaterialTheme.colorScheme.secondary
    }
    
    val statusText = when (application.result) {
        ApplicationResult.APPROVED -> "APROBADA"
        ApplicationResult.REJECTED -> "RECHAZADA"
        ApplicationResult.PENDING -> "PENDIENTE"
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = offer.puesto,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = offer.empresa,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Estado: ", fontSize = 14.sp)
                    Text(
                        text = statusText,
                        fontSize = 14.sp,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text("Fecha de aplicación: ${application.applicationDate}")
            
            if (application.observations != null && application.observations.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "Observaciones del entrevistador:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = application.observations, fontSize = 12.sp)
                    }
                }
            }
            
            if (application.result == ApplicationResult.PENDING) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Cancelar Aplicación")
                }
            }
        }
    }
}

@Composable
fun TabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        shape = MaterialTheme.shapes.small
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Text(
                text = text,
                fontSize = 11.sp,
                maxLines = 2,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
fun InterviewerView(
    applications: List<ApplicationWithCandidate>,
    onApprove: (ApplicationWithCandidate, String?) -> Unit,
    onReject: (ApplicationWithCandidate, String?) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    
    val pendingApplications = applications
        .filter { it.result == ApplicationResult.PENDING }
        .sortedByDescending { it.applicationDate }
    val approvedApplications = applications
        .filter { it.result == ApplicationResult.APPROVED }
        .sortedByDescending { it.applicationDate }
    val rejectedApplications = applications
        .filter { it.result == ApplicationResult.REJECTED }
        .sortedByDescending { it.applicationDate }
    
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TabButton(
                text = "Pendientes (${pendingApplications.size})",
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.weight(1f)
            )
            TabButton(
                text = "Aprobadas (${approvedApplications.size})",
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.weight(1f)
            )
            TabButton(
                text = "Rechazadas (${rejectedApplications.size})",
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        when (selectedTab) {
            0 -> {
                if (pendingApplications.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No hay solicitudes pendientes")
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(pendingApplications) { app ->
                            ApplicationCard(
                                application = app,
                                onApprove = { onApprove(app, null) },
                                onReject = { onReject(app, null) }
                            )
                        }
                    }
                }
            }
            1 -> {
                if (approvedApplications.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No hay solicitudes aprobadas")
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(approvedApplications) { app ->
                            ApplicationCardReadOnly(
                                application = app,
                                statusColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
            2 -> {
                if (rejectedApplications.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No hay solicitudes rechazadas")
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(rejectedApplications) { app ->
                            ApplicationCardReadOnly(
                                application = app,
                                statusColor = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JobOfferCard(
    offer: JobOffer,
    onApply: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = offer.puesto,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = offer.empresa,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = offer.descripcion,
                fontSize = 14.sp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Salario: $${offer.salario}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onApply,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Aplicar")
            }
        }
    }
}

@Composable
fun JobOfferCardApplied(
    offer: JobOffer,
    onCancel: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = offer.puesto,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = offer.empresa,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = offer.descripcion,
                fontSize = 14.sp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Salario: $${offer.salario}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Ya aplicaste",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                
                OutlinedButton(
                    onClick = onCancel,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Cancelar Aplicación")
                }
            }
        }
    }
}

@Composable
fun ApplicationCard(
    application: ApplicationWithCandidate,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Solicitud #${application.id.take(8)}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text("Candidato: ${application.candidateName ?: "N/A"}")
            Text("Email: ${application.candidateEmail ?: "N/A"}")
            Text("ID Oferta: ${application.offerId}")
            Text("Estado: Pendiente")
            Text("Fecha: ${application.applicationDate}")
            
            if (application.observations != null && application.observations.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Observaciones: ${application.observations}")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onReject,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Rechazar")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onApprove) {
                    Text("Aprobar")
                }
            }
        }
    }
}

@Composable
fun ApplicationCardReadOnly(
    application: ApplicationWithCandidate,
    statusColor: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Solicitud #${application.id.take(8)}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text("Candidato: ${application.candidateName ?: "N/A"}")
            Text("Email: ${application.candidateEmail ?: "N/A"}")
            Text("ID Oferta: ${application.offerId}")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Estado: ")
                Text(
                    text = when(application.result) {
                        ApplicationResult.APPROVED -> "Aprobada"
                        ApplicationResult.REJECTED -> "Rechazada"
                        else -> "Pendiente"
                    },
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }
            Text("Fecha: ${application.applicationDate}")
            
            if (application.observations != null && application.observations.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("Observaciones:")
                        Text(application.observations)
                    }
                }
            }
        }
    }
}
