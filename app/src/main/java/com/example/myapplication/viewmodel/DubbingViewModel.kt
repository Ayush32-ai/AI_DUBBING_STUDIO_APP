package com.example.myapplication.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.DubbingJob
import com.example.myapplication.data.model.JobLog
import com.example.myapplication.data.remote.DubbingApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import javax.inject.Inject

@HiltViewModel
class DubbingViewModel @Inject constructor(
    private val api: DubbingApi
) : ViewModel() {

    private val _uiState = MutableStateFlow<DubbingUiState>(DubbingUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _jobs = MutableStateFlow<List<DubbingJob>>(emptyList())
    val jobs = _jobs.asStateFlow()

    private val _currentJob = MutableStateFlow<DubbingJob?>(null)
    val currentJob = _currentJob.asStateFlow()

    private val _activeJobLogs = MutableStateFlow<List<JobLog>>(emptyList())
    val activeJobLogs = _activeJobLogs.asStateFlow()

    init {
        fetchJobs()
        startPeriodicRefresh()
    }

    private fun startPeriodicRefresh() {
        viewModelScope.launch {
            while (true) {
                delay(5000) // Shorter refresh interval (5s) for better responsiveness
                fetchJobs()
                
                // If we have any pending/processing jobs, fetch their logs too
                _jobs.value.forEach { job ->
                    if (job.status.lowercase() == "processing" || job.status.lowercase() == "pending") {
                        // Silent update for each active job
                        try {
                            val updatedJob = api.getJob(job.id)
                            _jobs.value = _jobs.value.map { if (it.id == job.id) updatedJob else it }
                        } catch (e: Exception) {
                            // Ignore periodic sync errors
                        }
                    }
                }
            }
        }
    }

    fun fetchJobs() {
        viewModelScope.launch {
            try {
                Log.d("DubbingViewModel", "Fetching jobs...")
                val response = api.listJobs()
                _jobs.value = response.jobs
                Log.d("DubbingViewModel", "Jobs fetched: ${_jobs.value.size}")
            } catch (e: Exception) {
                handleError("fetchJobs", e)
            }
        }
    }

    fun createJob(videoPart: MultipartBody.Part, title: String, sourceLang: String, targetLang: String) {
        viewModelScope.launch {
            _uiState.value = DubbingUiState.Loading
            try {
                Log.d("DubbingViewModel", "Creating job: $title")
                
                // Create plain text RequestBodies to avoid extra quotes in multipart parts
                val titleBody = title.toRequestBody("text/plain".toMediaTypeOrNull())
                val sourceBody = sourceLang.toRequestBody("text/plain".toMediaTypeOrNull())
                val targetBody = targetLang.toRequestBody("text/plain".toMediaTypeOrNull())

                val job = api.createJob(videoPart, titleBody, sourceBody, targetBody)
                Log.d("DubbingViewModel", "Job created successfully: ${job.id}")
                _uiState.value = DubbingUiState.Idle // Reset global state after successful upload
                fetchJobs() 
                startPollingJob(job.id)
            } catch (e: Exception) {
                handleError("createJob", e)
            }
        }
    }

    fun fetchLogs(jobId: String) {
        viewModelScope.launch {
            try {
                _activeJobLogs.value = api.getJobLogs(jobId)
            } catch (e: Exception) {
                Log.e("DubbingViewModel", "Error fetching logs for $jobId", e)
            }
        }
    }

    fun fetchJobDetails(jobId: String) {
        if (jobId.startsWith("mock-")) return
        viewModelScope.launch {
            try {
                _currentJob.value = api.getJob(jobId)
            } catch (e: Exception) {
                Log.e("DubbingViewModel", "Error fetching job details", e)
            }
        }
    }

    fun startPollingJob(jobId: String) {
        if (jobId.startsWith("mock-")) return // Don't poll for mock data

        viewModelScope.launch {
            while (true) {
                try {
                    fetchLogs(jobId)
                    val job = api.getJob(jobId)
                    Log.d("DubbingViewModel", "Poll for $jobId: Status=${job.status}, Progress=${job.progressPercentage}%")
                    _currentJob.value = job
                    
                    // Immediately update the job in the main list so Dashboard reflects changes instantly
                    _jobs.value = _jobs.value.map { if (it.id == jobId) job else it }
                    
                    if (job.status.lowercase() == "completed") {
                        _uiState.value = DubbingUiState.Success(job)
                        break
                    } else if (job.status.lowercase() == "failed") {
                        _uiState.value = DubbingUiState.Error(job.errorMessage ?: "Dubbing failed")
                        break
                    }
                    _uiState.value = DubbingUiState.Processing(job)
                } catch (e: Exception) {
                    Log.e("DubbingViewModel", "Error polling progress for $jobId", e)
                    if (e is retrofit2.HttpException && e.code() == 404) break
                }
                delay(3000)
            }
        }
    }

    private fun handleError(action: String, e: Exception) {
        val errorMessage = if (e is HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            Log.e("DubbingViewModel", "HTTP Error in $action: ${e.code()} - $errorBody")
            "Server Error (${e.code()}): ${errorBody ?: e.message()}"
        } else {
            Log.e("DubbingViewModel", "Error in $action", e)
            e.message ?: "Unknown error occurred"
        }
        _uiState.value = DubbingUiState.Error(errorMessage)
    }
    
    fun resetError() {
        _uiState.value = DubbingUiState.Idle
    }
}

sealed class DubbingUiState {
    object Idle : DubbingUiState()
    object Loading : DubbingUiState()
    data class Processing(val job: DubbingJob) : DubbingUiState()
    data class Success(val job: DubbingJob) : DubbingUiState()
    data class Error(val message: String) : DubbingUiState()
}
