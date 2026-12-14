package com.project.bai_app.ui.form

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.bai_app.di.model.gad7.GadRequest
import com.project.bai_app.di.model.gad7.GadResponse
import com.project.bai_app.di.model.hads.HadsRequest
import com.project.bai_app.di.model.hads.HadsResponse
import com.project.bai_app.di.model.questions.QuestionsResponseItem
import com.project.bai_app.di.model.repo.MainRepository
import com.project.bai_app.di.model.result.SessionResultResponse
import com.project.bai_app.di.model.session.Patient
import com.project.bai_app.di.model.session.SessionRequest
import com.project.bai_app.di.model.session.SessionResponse
import kotlinx.coroutines.launch

class AssessmentViewModel(private val repo: MainRepository) : ViewModel() {

    private val _patientInfo = MutableLiveData<Result<SessionResponse>?>()
    val patientInfo: LiveData<Result<SessionResponse>?> get() = _patientInfo

    private val _gad7Questions = MutableLiveData<Result<List<QuestionsResponseItem>>>()
    val gad7Questions: LiveData<Result<List<QuestionsResponseItem>>> get() = _gad7Questions

    private val _hadsQuestions = MutableLiveData<Result<List<QuestionsResponseItem>>>()
    val hadsQuestions: LiveData<Result<List<QuestionsResponseItem>>> get() = _hadsQuestions

    private val _gad7Result = MutableLiveData<Result<GadResponse>?>()
    val gad7Result: LiveData<Result<GadResponse>?> get() = _gad7Result

    private val _hadsResult = MutableLiveData<Result<HadsResponse>?>()
    val hadsResult: LiveData<Result<HadsResponse>?> get() = _hadsResult

    private val _sessionResult = MutableLiveData<Result<SessionResultResponse>?>()
    val sessionResult: LiveData<Result<SessionResultResponse>?> get() = _sessionResult

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> get() = _isLoading

    var currentSessionId: Int? = null
        private set

    var currentPatient: Patient? = null
        private set

    var lastGad7Response: GadResponse? = null
        private set

    var lastHadsResponse: HadsResponse? = null
        private set

    fun patientInfo(request: SessionRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repo.sessionAssessment(request)
                currentSessionId = response.sessionId
                currentPatient = request.patient
                _patientInfo.value = Result.success(response)
            } catch (e: Exception) {
                _patientInfo.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadGad7Questions() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val questions = repo.getQuestions(questionTypeId = 1)
                    .sortedBy { it.orderNumber ?: Int.MAX_VALUE }
                _gad7Questions.value = Result.success(questions)
            } catch (e: Exception) {
                _gad7Questions.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadHadsQuestions() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val questions = repo.getQuestions(questionTypeId = 2)
                _hadsQuestions.value = Result.success(questions)
            } catch (e: Exception) {
                _hadsQuestions.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun submitGad7(answers: List<com.project.bai_app.di.model.gad7.AnswersItem>) {
        val sessionId = currentSessionId
        if (sessionId == null) {
            _gad7Result.value = Result.failure(IllegalStateException("Session belum dimulai"))
            return
        }
        if (answers.size != 7) {
            _gad7Result.value = Result.failure(IllegalArgumentException("Form GAD-7 membutuhkan tepat 7 jawaban"))
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val request = GadRequest(answers = answers, sessionId = sessionId)
                val response = repo.postGad7(request)
                if (response.sessionId != null) {
                    currentSessionId = response.sessionId
                }
                lastGad7Response = response
                _gad7Result.value = Result.success(response)
            } catch (e: Exception) {
                _gad7Result.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun submitHads(answers: List<com.project.bai_app.di.model.hads.AnswersItem>) {
        val sessionId = currentSessionId
        if (sessionId == null) {
            _hadsResult.value = Result.failure(IllegalStateException("Session belum dimulai"))
            return
        }
        if (answers.size != 14) {
            _hadsResult.value = Result.failure(IllegalArgumentException("Form HADS membutuhkan tepat 14 jawaban"))
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val request = HadsRequest(answers = answers, sessionId = sessionId)
                val response = repo.postHads(request)
                if (response.sessionId != null) {
                    currentSessionId = response.sessionId
                }
                lastHadsResponse = response
                _hadsResult.value = Result.success(response)
            } catch (e: Exception) {
                _hadsResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadSessionResult(sessionId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repo.getSessionResult(sessionId)
                _sessionResult.value = Result.success(result)
            } catch (e: Exception) {
                _sessionResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun consumePatientInfoEvent() {
        _patientInfo.value = null
    }

    fun consumeGad7ResultEvent() {
        _gad7Result.value = null
    }

    fun consumeHadsResultEvent() {
        _hadsResult.value = null
    }

    fun consumeSessionResultEvent() {
        _sessionResult.value = null
    }

    fun clearCurrentSession() {
        currentSessionId = null
        currentPatient = null
        lastGad7Response = null
        lastHadsResponse = null
        _patientInfo.value = null
        _gad7Result.value = null
        _hadsResult.value = null
        _sessionResult.value = null
    }
}
