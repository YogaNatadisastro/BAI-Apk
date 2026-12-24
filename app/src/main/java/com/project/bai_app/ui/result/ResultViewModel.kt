package com.project.bai_app.ui.result

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.bai_app.di.model.repo.MainRepository
import com.project.bai_app.di.model.result.AssessmentCommentDto
import com.project.bai_app.di.model.result.SessionResultResponse
import kotlinx.coroutines.launch
import retrofit2.HttpException

class ResultViewModel(private val repo: MainRepository) : ViewModel() {

    private val _userResults = MutableLiveData<List<SessionResultResponse>>()
    val userResults: LiveData<List<SessionResultResponse>> get() = _userResults

    private val _sessionDetail = MutableLiveData<Result<SessionResultResponse>?>()
    val sessionDetail: LiveData<Result<SessionResultResponse>?> get() = _sessionDetail

    private val _commentActionResult = MutableLiveData<Result<AssessmentCommentDto>?>()
    val commentActionResult: LiveData<Result<AssessmentCommentDto>?> get() = _commentActionResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _isSubmittingComment = MutableLiveData(false)
    val isSubmittingComment: LiveData<Boolean> get() = _isSubmittingComment

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    fun loadAccessibleResults() {
        _isLoading.value = true
        _errorMessage.value = null
        viewModelScope.launch {
            try {
                val response = repo.getAssessmentResults()
                _userResults.value = response.results.orEmpty()
            } catch (e: HttpException) {
                if (e.code() == 404) {
                    _userResults.value = emptyList()
                } else {
                    _errorMessage.value = e.message ?: "HTTP ${e.code()}"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "An unknown error occurred"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadUserResults(userId: Int) {
        if (userId <= 0) {
            _userResults.value = emptyList()
            return
        }
        _isLoading.value = true
        _errorMessage.value = null
        viewModelScope.launch {
            try {
                val response = repo.getUserResults(userId)
                _userResults.value = response.results.orEmpty()
            } catch (e: HttpException) {
                if (e.code() == 404) {
                    _userResults.value = emptyList()
                } else {
                    _errorMessage.value = e.message ?: "HTTP ${e.code()}"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "An unknown error occurred"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadSessionDetail(sessionId: Int) {
        if (sessionId <= 0) {
            _sessionDetail.value = Result.failure(IllegalArgumentException("Session ID tidak valid"))
            return
        }
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val detail = repo.getSessionResult(sessionId)
                _sessionDetail.value = Result.success(detail)
            } catch (e: Exception) {
                _sessionDetail.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun submitComment(sessionId: Int, comment: String) {
        val cleaned = comment.trim()
        if (cleaned.isEmpty()) {
            _commentActionResult.value =
                Result.failure(IllegalArgumentException("Komentar tidak boleh kosong"))
            return
        }
        _isSubmittingComment.value = true
        viewModelScope.launch {
            try {
                val saved = repo.postSessionComment(sessionId, cleaned)
                _commentActionResult.value = Result.success(saved)
            } catch (e: Exception) {
                _commentActionResult.value = Result.failure(e)
            } finally {
                _isSubmittingComment.value = false
            }
        }
    }

    fun updateComment(sessionId: Int, commentId: Int, comment: String) {
        val cleaned = comment.trim()
        if (cleaned.isEmpty()) {
            _commentActionResult.value =
                Result.failure(IllegalArgumentException("Komentar tidak boleh kosong"))
            return
        }
        _isSubmittingComment.value = true
        viewModelScope.launch {
            try {
                val updated = repo.updateSessionComment(sessionId, commentId, cleaned)
                _commentActionResult.value = Result.success(updated)
            } catch (e: Exception) {
                _commentActionResult.value = Result.failure(e)
            } finally {
                _isSubmittingComment.value = false
            }
        }
    }

    fun consumeCommentActionResult() {
        _commentActionResult.value = null
    }
}
