package com.project.bai_app.ui.hads

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.project.bai_app.databinding.FragmentHadsBinding
import com.project.bai_app.ui.form.AssessmentContainerFragment
import com.project.bai_app.ui.form.AssessmentViewModel
import com.project.bai_app.ui.form.AssessmentViewModelFactory
import com.project.bai_app.utils.Helper

class HadsFragment : Fragment() {

    private var _bind: FragmentHadsBinding? = null
    private val bind get() = _bind!!

    private val sharedViewModel: AssessmentViewModel by viewModels({ requireParentFragment() }) {
        AssessmentViewModelFactory.getInstance(requireContext())
    }

    private lateinit var adapter: HadsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _bind = FragmentHadsBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bindHeaderInfo()
        setupRecyclerAndTabs()
        setupObservers()
        updateProgressBanner()
        sharedViewModel.loadHadsQuestions()
    }

    private fun bindHeaderInfo() {
        val sessionId = sharedViewModel.currentSessionId
        bind.sessionBadge.text = if (sessionId != null) "Session #$sessionId" else "Session -"

        val patient = sharedViewModel.currentPatient
        bind.patientName.text = patient?.name ?: "Patient"
        bind.patientDetails.text = listOfNotNull(
            patient?.birthDate?.takeIf { it.isNotBlank() },
            patient?.gender?.takeIf { it.isNotBlank() }
        ).joinToString(" • ").ifEmpty { "-" }
    }

    private fun setupRecyclerAndTabs() {
        adapter = HadsAdapter {
            if (_bind != null) {
                updateProgressBanner()
            }
        }
        bind.hadsQuestionsRecycler.layoutManager = LinearLayoutManager(requireContext())
        bind.hadsQuestionsRecycler.adapter = adapter
        bind.hadsQuestionsRecycler.visibility = View.VISIBLE

        bind.hadsTabs.visibility = View.VISIBLE
        bind.hadsTabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                val category = if (tab.position == 0) "Anxiety" else "Depression"
                adapter.filterBySubCategory(category)
            }

            override fun onTabUnselected(tab: TabLayout.Tab) = Unit

            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })
    }

    private fun updateProgressBanner() {
        val total = adapter.getTotalCount()
        val answered = adapter.getAnsweredCount()
        val anxAnswered = adapter.getSubCategoryAnsweredCount("Anxiety")
        val anxTotal = adapter.getSubCategoryTotalCount("Anxiety")
        val depAnswered = adapter.getSubCategoryAnsweredCount("Depression")
        val depTotal = adapter.getSubCategoryTotalCount("Depression")

        bind.tvHadsStageInfo.text =
            "Progress HADS: $answered/$total terjawab (Anxiety: $anxAnswered/$anxTotal • Depression: $depAnswered/$depTotal)"
    }

    private fun setupObservers() {
        sharedViewModel.hadsQuestions.observe(viewLifecycleOwner) { result ->
            result.onSuccess { questions ->
                adapter.submitAllQuestions(questions)
                val selectedPos = bind.hadsTabs.selectedTabPosition
                adapter.filterBySubCategory(if (selectedPos == 1) "Depression" else "Anxiety")
                updateProgressBanner()
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Gagal memuat soal HADS: ${Helper.parseApiError(exception)}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        sharedViewModel.hadsResult.observe(viewLifecycleOwner) { result ->
            result ?: return@observe
            result.onSuccess { response ->
                Toast.makeText(
                    requireContext(),
                    response.message ?: "HADS submitted successfully",
                    Toast.LENGTH_SHORT
                ).show()
                sharedViewModel.consumeHadsResultEvent()
                (parentFragment as? AssessmentContainerFragment)?.goToSessionResultStep()
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Gagal submit HADS: ${Helper.parseApiError(exception)}",
                    Toast.LENGTH_LONG
                ).show()
                sharedViewModel.consumeHadsResultEvent()
            }
        }
    }

    fun submitHads() {
        val total = adapter.getTotalCount()
        if (total == 0) {
            Toast.makeText(requireContext(), "Pertanyaan HADS belum termuat", Toast.LENGTH_SHORT).show()
            sharedViewModel.loadHadsQuestions()
            return
        }
        if (!adapter.isAllAnswered()) {
            val anxCount = adapter.getSubCategoryAnsweredCount("Anxiety")
            val anxTotal = adapter.getSubCategoryTotalCount("Anxiety")
            val depCount = adapter.getSubCategoryAnsweredCount("Depression")
            val depTotal = adapter.getSubCategoryTotalCount("Depression")
            Toast.makeText(
                requireContext(),
                "Mohon jawab seluruh $total pertanyaan HADS (Anxiety: $anxCount/$anxTotal, Depression: $depCount/$depTotal)",
                Toast.LENGTH_LONG
            ).show()
            return
        }
        sharedViewModel.submitHads(adapter.getAnswers())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _bind = null
    }
}
