package com.project.bai_app.ui.gad7

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.project.bai_app.databinding.FragmentGad7Binding
import com.project.bai_app.ui.form.AssessmentContainerFragment
import com.project.bai_app.ui.form.AssessmentViewModel
import com.project.bai_app.ui.form.AssessmentViewModelFactory
import com.project.bai_app.utils.Helper

class Gad7Fragment : Fragment() {

    private var _bind: FragmentGad7Binding? = null
    private val bind get() = _bind!!

    private val sharedViewModel: AssessmentViewModel by viewModels({ requireParentFragment() }) {
        AssessmentViewModelFactory.getInstance(requireContext())
    }

    private val adapter = Gad7Adapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _bind = FragmentGad7Binding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bindHeaderInfo()
        setupRecycler()
        setupObservers()
        sharedViewModel.loadGad7Questions()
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

    private fun setupRecycler() {
        bind.gad7QuestionsRecycler.layoutManager = LinearLayoutManager(requireContext())
        bind.gad7QuestionsRecycler.adapter = adapter
    }

    private fun setupObservers() {
        sharedViewModel.gad7Questions.observe(viewLifecycleOwner) { result ->
            result.onSuccess { questions ->
                adapter.submitList(questions)
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Gagal memuat soal GAD-7: ${Helper.parseApiError(exception)}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        sharedViewModel.gad7Result.observe(viewLifecycleOwner) { result ->
            result ?: return@observe
            result.onSuccess { response ->
                Toast.makeText(
                    requireContext(),
                    "${response.message ?: "GAD-7 berhasil disubmit"} (Assessment ID: ${response.assessmentId})",
                    Toast.LENGTH_SHORT
                ).show()
                sharedViewModel.consumeGad7ResultEvent()
                (parentFragment as? AssessmentContainerFragment)?.goToHadsStep()
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Gagal submit GAD-7: ${Helper.parseApiError(exception)}",
                    Toast.LENGTH_LONG
                ).show()
                sharedViewModel.consumeGad7ResultEvent()
            }
        }
    }

    fun submitGad7() {
        val total = adapter.itemCount
        if (total == 0) {
            Toast.makeText(requireContext(), "Pertanyaan GAD-7 belum termuat", Toast.LENGTH_SHORT).show()
            sharedViewModel.loadGad7Questions()
            return
        }
        if (!adapter.isAllAnswered()) {
            Toast.makeText(
                requireContext(),
                "Mohon jawab semua $total pertanyaan GAD-7 (${adapter.getAnsweredCount()}/$total terjawab)",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        sharedViewModel.submitGad7(adapter.getAnswers())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _bind = null
    }
}
