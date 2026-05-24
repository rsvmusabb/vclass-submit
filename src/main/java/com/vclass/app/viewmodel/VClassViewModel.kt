package com.vclass.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vclass.app.data.model.*
import com.vclass.app.data.repository.MoodleRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VClassViewModel : ViewModel() {

    val repository = MoodleRepository()

    private val _selectedAssignment = MutableStateFlow<Assignment?>(null)
    val selectedAssignment: StateFlow<Assignment?> = _selectedAssignment.asStateFlow()

    private val _selectionCounter = MutableStateFlow(0)
    val selectionCounter: StateFlow<Int> = _selectionCounter.asStateFlow()

    private val _selectedSubmissionStatus = MutableStateFlow<SubmissionStatusResponse?>(null)
    val selectedSubmissionStatus: StateFlow<SubmissionStatusResponse?> =
        _selectedSubmissionStatus.asStateFlow()

    private var submissionRefreshJob: Job? = null

    fun selectAssignment(assignment: Assignment) {
        _selectedAssignment.value = assignment
        _selectionCounter.value++
        fetchAndSyncSubmissionStatus(assignment.id)
        restartSubmissionStatusRefresh()
    }

    fun clearSelectedAssignment() {
        _selectedAssignment.value = null
        _selectedSubmissionStatus.value = null
        submissionRefreshJob?.cancel()
    }

    private fun startSubmissionStatusRefresh() {
        submissionRefreshJob?.cancel()
        submissionRefreshJob = viewModelScope.launch {
            while (isActive) {
                delay(10_000)
                _selectedAssignment.value?.let { refreshSubmissionStatus(it.id) }
            }
        }
    }

    private fun restartSubmissionStatusRefresh() { startSubmissionStatusRefresh() }

    private fun refreshSubmissionStatus(assignmentId: Int) {
        viewModelScope.launch {
            repository.getSubmissionStatus(assignmentId).onSuccess {
                _selectedSubmissionStatus.value = it
            }
        }
    }

    fun refreshSelectedSubmissionStatus() {
        _selectedAssignment.value?.id?.let { refreshSubmissionStatus(it) }
    }

    fun fetchAndSyncSubmissionStatus(assignmentId: Int) { refreshSubmissionStatus(assignmentId) }

    fun revertSubmission(assignmentId: Int, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val result = repository.revertSubmissionToDraft(assignmentId)
            if (result.isSuccess) {
                fetchAndSyncSubmissionStatus(assignmentId)
                onResult(true, null)
            } else {
                onResult(false, result.exceptionOrNull()?.message)
            }
        }
    }
}
