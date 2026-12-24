package com.project.bai_app.ui.adminPage.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.bai_app.di.model.general.PsychologistPatientCount
import com.project.bai_app.di.model.repo.MainRepository
import com.project.bai_app.di.model.result.SessionResultResponse
import kotlinx.coroutines.launch

class HomeViewModel(private val repo: MainRepository) : ViewModel() {

    private val _psychologistCounts = MutableLiveData<Result<List<PsychologistPatientCount>>>()
    val psychologistCounts: LiveData<Result<List<PsychologistPatientCount>>> get() = _psychologistCounts

    private val _assessmentResults = MutableLiveData<Result<List<SessionResultResponse>>>()
    val assessmentResults: LiveData<Result<List<SessionResultResponse>>> get() = _assessmentResults

    fun loadDashboard() {
        viewModelScope.launch {
            try {
                val counts = repo.getPsychologistPatientCounts()
                _psychologistCounts.value = Result.success(counts)
            } catch (e: Exception) {
                _psychologistCounts.value = Result.failure(e)
            }
        }

        viewModelScope.launch {
            try {
                val response = repo.getAssessmentResults()
                _assessmentResults.value = Result.success(response.results.orEmpty())
            } catch (e: Exception) {
                _assessmentResults.value = Result.failure(e)
            }
        }
    }
}
