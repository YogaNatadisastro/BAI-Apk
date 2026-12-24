package com.project.bai_app.ui.form

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.project.bai_app.di.model.gad7.AnswersItem as GadAnswerItem
import com.project.bai_app.di.model.gad7.GadResponse
import com.project.bai_app.di.model.hads.AnswersItem as HadsAnswerItem
import com.project.bai_app.di.model.hads.HadsResponse
import com.project.bai_app.di.model.repo.MainRepository
import com.project.bai_app.di.model.session.Patient
import com.project.bai_app.di.model.session.SessionRequest
import com.project.bai_app.di.model.session.SessionResponse
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class AssessmentViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: MainRepository
    private lateinit var viewModel: AssessmentViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        viewModel = AssessmentViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `submitGad7 should update session ID and emit success`() {
        coEvery { repository.sessionAssessment(any()) } returns SessionResponse(sessionId = 123)
        viewModel.patientInfo(
            SessionRequest(
                userId = 10,
                patient = Patient(
                    name = "Patient A",
                    gender = "female",
                    birthDate = "1995-06-15",
                    contact = "081234567890"
                )
            )
        )
        testDispatcher.scheduler.advanceUntilIdle()

        val gadAnswers = (1..7).map { GadAnswerItem(questionId = it, scoreValue = 1) }
        val gadResponse = GadResponse(sessionId = 123, message = "Success")
        coEvery { repository.postGad7(match { it.sessionId == 123 && it.answers?.size == 7 }) } returns gadResponse

        val observer = mockk<Observer<Result<GadResponse>?>>(relaxed = true)
        viewModel.gad7Result.observeForever(observer)

        viewModel.submitGad7(gadAnswers)
        testDispatcher.scheduler.advanceUntilIdle()

        verify { observer.onChanged(Result.success(gadResponse)) }
    }

    @Test
    fun `submitHads should emit success using current session ID`() {
        coEvery { repository.sessionAssessment(any()) } returns SessionResponse(sessionId = 456)
        viewModel.patientInfo(
            SessionRequest(
                userId = 10,
                patient = Patient(
                    name = "Patient A",
                    gender = "female",
                    birthDate = "1995-06-15",
                    contact = "081234567890"
                )
            )
        )
        testDispatcher.scheduler.advanceUntilIdle()

        val hadsAnswers = (8..21).map { HadsAnswerItem(questionId = it, scoreValue = 1) }
        val hadsResponse = HadsResponse(sessionId = 456, message = "Success HADS")
        coEvery { repository.postHads(match { it.sessionId == 456 && it.answers?.size == 14 }) } returns hadsResponse

        val observer = mockk<Observer<Result<HadsResponse>?>>(relaxed = true)
        viewModel.hadsResult.observeForever(observer)

        viewModel.submitHads(hadsAnswers)
        testDispatcher.scheduler.advanceUntilIdle()

        verify { observer.onChanged(Result.success(hadsResponse)) }
    }
}
