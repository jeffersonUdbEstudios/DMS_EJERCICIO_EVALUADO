package com.example.dms_ejercicio_3.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dms_ejercicio_3.data.repository.ApplicationRepository
import com.example.dms_ejercicio_3.data.repository.JobOfferRepository
import com.example.dms_ejercicio_3.domain.models.ApplicationResult
import com.example.dms_ejercicio_3.domain.models.ApplicationWithCandidate
import com.example.dms_ejercicio_3.domain.models.JobApplication
import com.example.dms_ejercicio_3.domain.models.JobOffer
import com.example.dms_ejercicio_3.domain.models.UserRole
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel(
    private val jobOfferRepository: JobOfferRepository,
    private val applicationRepository: ApplicationRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _jobOffers = MutableStateFlow<List<JobOffer>>(emptyList())
    val jobOffers: StateFlow<List<JobOffer>> = _jobOffers

    private val _applications = MutableStateFlow<List<ApplicationWithCandidate>>(emptyList())
    val applications: StateFlow<List<ApplicationWithCandidate>> = _applications

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun loadJobOffers() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            jobOfferRepository.getJobOffers()
                .onSuccess { offers ->
                    _jobOffers.value = offers
                }
                .onFailure { e ->
                    _errorMessage.value = "Error al cargar ofertas: ${e.message}"
                }
            _isLoading.value = false
        }
    }

    fun loadApplications() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            applicationRepository.getAllApplications()
                .collect { apps ->
                    _applications.value = apps
                    _isLoading.value = false
                }
        }
    }

    fun applyToJob(offerId: String, candidateId: String) {
        viewModelScope.launch {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val application = JobApplication(
                candidateId = candidateId,
                offerId = offerId,
                result = ApplicationResult.PENDING,
                applicationDate = dateFormat.format(Date()),
                observations = null
            )
            applicationRepository.insertApplication(application)
            loadApplications()
        }
    }

    fun approveApplication(application: ApplicationWithCandidate, observations: String?) {
        viewModelScope.launch {
            val appToUpdate = JobApplication(
                id = application.id,
                candidateId = application.candidateId,
                offerId = application.offerId,
                result = ApplicationResult.PENDING,
                applicationDate = application.applicationDate,
                observations = null
            )
            val updated = appToUpdate.copy(
                result = ApplicationResult.APPROVED,
                observations = observations
            )
            applicationRepository.updateApplication(updated)
            loadApplications()
        }
    }

    fun rejectApplication(application: ApplicationWithCandidate, observations: String?) {
        viewModelScope.launch {
            val appToUpdate = JobApplication(
                id = application.id,
                candidateId = application.candidateId,
                offerId = application.offerId,
                result = ApplicationResult.PENDING,
                applicationDate = application.applicationDate,
                observations = null
            )
            val updated = appToUpdate.copy(
                result = ApplicationResult.REJECTED,
                observations = observations
            )
            applicationRepository.updateApplication(updated)
            loadApplications()
        }
    }

    fun cancelApplication(applicationId: String) {
        viewModelScope.launch {
            val app = _applications.value.find { it.id == applicationId }
            if (app != null) {
                val appToDelete = JobApplication(
                    id = app.id,
                    candidateId = app.candidateId,
                    offerId = app.offerId,
                    result = app.result,
                    applicationDate = app.applicationDate,
                    observations = app.observations
                )
                applicationRepository.deleteApplication(appToDelete)
                loadApplications()
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}

