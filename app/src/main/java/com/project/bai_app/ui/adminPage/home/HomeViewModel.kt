package com.project.bai_app.ui.adminPage.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.bai_app.di.model.general.PsychologistPatientCount
import com.project.bai_app.di.model.repo.MainRepository
import com.project.bai_app.di.model.result.UserSessionResultsResponse
import kotlinx.coroutines.launch
import retrofit2.HttpException

class HomeViewModel(private val repo: MainRepository) : ViewModel() {

    private val _psychologistCounts = MutableLiveData<Result<List<PsychologistPatientCount>>>()
    val psychologistCounts: LiveData<Result<List<PsychologistPatientCount>>> get() = _psychologistCounts

    private val _userResults = MutableLiveData<Result<UserSessionResultsResponse>>()
    val userResults: LiveData<Result<UserSessionResultsResponse>> get() = _userResults

    fun loadDashboard(userId: Int) {
        viewModelScope.launch {
            try {
                val counts = repo.getPsychologistPatientCounts()
                _psychologistCounts.value = Result.success(counts)
            } catch (e: Exception) {
                _psychologistCounts.value = Result.failure(e)
            }
        }

        if (userId > 0) {
            viewModelScope.launch {
                try {
                    val results = repo.getUserResults(userId)
                    _userResults.value = Result.success(results)
                } catch (e: HttpException) {
                    if (e.code() == 404) {
                        _userResults.value = Result.success(UserSessionResultsResponse(userId, emptyList()))
                    } else {
                        _userResults.value = Result.failure(e)
                    }
                } catch (e: Exception) {
                    _userResults.value = Result.failure(e)
                }
            }
        }
    }
}
