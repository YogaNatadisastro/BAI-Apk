package com.project.bai_app.ui.result

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.project.bai_app.di.model.repo.MainRepository
import com.project.bai_app.di.model.result.AssessmentCommentDto
import com.project.bai_app.di.model.result.SessionResultResponse
import com.project.bai_app.di.model.result.SessionResultsListResponse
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
class ResultViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: MainRepository
    private lateinit var viewModel: ResultViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        viewModel = ResultViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadAccessibleResults emits list from repository`() {
        val list = listOf(SessionResultResponse(sessionId = 1, userId = 2, commentsCount = 1))
        coEvery { repository.getAssessmentResults() } returns SessionResultsListResponse(results = list)

        val observer = mockk<Observer<List<SessionResultResponse>>>(relaxed = true)
        viewModel.userResults.observeForever(observer)

        viewModel.loadAccessibleResults()
        testDispatcher.scheduler.advanceUntilIdle()

        verify { observer.onChanged(list) }
    }

    @Test
    fun `loadSessionDetail emits detail result`() {
        val detail = SessionResultResponse(sessionId = 7, userId = 3, comments = emptyList())
        coEvery { repository.getSessionResult(7) } returns detail

        val observer = mockk<Observer<Result<SessionResultResponse>?>>(relaxed = true)
        viewModel.sessionDetail.observeForever(observer)

        viewModel.loadSessionDetail(7)
        testDispatcher.scheduler.advanceUntilIdle()

        verify { observer.onChanged(Result.success(detail)) }
    }

    @Test
    fun `submitComment sends trimmed comment and emits success`() {
        val saved = AssessmentCommentDto(
            id = 9,
            sessionId = 7,
            psychiatristId = 1,
            psychiatristUsername = "dr_sari",
            comment = "Latihan napas 4-7-8"
        )
        coEvery { repository.postSessionComment(7, "Latihan napas 4-7-8") } returns saved

        val observer = mockk<Observer<Result<AssessmentCommentDto>?>>(relaxed = true)
        viewModel.commentActionResult.observeForever(observer)

        viewModel.submitComment(7, "  Latihan napas 4-7-8  ")
        testDispatcher.scheduler.advanceUntilIdle()

        verify { observer.onChanged(Result.success(saved)) }
    }

    @Test
    fun `updateComment sends updated comment and emits success`() {
        val updated = AssessmentCommentDto(
            id = 9,
            sessionId = 7,
            psychiatristId = 1,
            psychiatristUsername = "dr_sari",
            comment = "Grounding 5-4-3-2-1"
        )
        coEvery { repository.updateSessionComment(7, 9, "Grounding 5-4-3-2-1") } returns updated

        val observer = mockk<Observer<Result<AssessmentCommentDto>?>>(relaxed = true)
        viewModel.commentActionResult.observeForever(observer)

        viewModel.updateComment(7, 9, "Grounding 5-4-3-2-1")
        testDispatcher.scheduler.advanceUntilIdle()

        verify { observer.onChanged(Result.success(updated)) }
    }
}
