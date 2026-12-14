package com.project.bai_app.ui.result

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.project.bai_app.databinding.FragmentSessionResultBinding
import com.project.bai_app.ui.form.AssessmentViewModel
import com.project.bai_app.ui.form.AssessmentViewModelFactory
import com.project.bai_app.utils.Helper

class SessionResultFragment : Fragment() {

    private var _bind: FragmentSessionResultBinding? = null
    private val bind get() = _bind!!

    private val sharedViewModel: AssessmentViewModel by viewModels({ requireParentFragment() }) {
        AssessmentViewModelFactory.getInstance(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _bind = FragmentSessionResultBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bindPatientSummary()
        setupObservers()

        val sessionId = sharedViewModel.currentSessionId
        if (sessionId != null) {
            bind.tvResultSessionId.text = "Session #$sessionId"
            sharedViewModel.loadSessionResult(sessionId)
        } else {
            Toast.makeText(requireContext(), "Session ID tidak tersedia", Toast.LENGTH_SHORT).show()
        }
    }

    private fun bindPatientSummary() {
        val patient = sharedViewModel.currentPatient
        if (patient != null) {
            bind.tvResultPatientInfo.text = listOfNotNull(
                patient.name,
                patient.birthDate,
                patient.gender
            ).joinToString(" • ")
        }
    }

    private fun setupObservers() {
        sharedViewModel.sessionResult.observe(viewLifecycleOwner) { result ->
            result ?: return@observe
            result.onSuccess { data ->
                bind.tvResultSessionId.text = "Session #${data.sessionId ?: sharedViewModel.currentSessionId ?: "-"}"

                val gad7 = data.gad7Result
                bind.tvGad7Score.text = if (gad7?.totalScore != null) {
                    "Total Score: ${gad7.totalScore} / 21"
                } else {
                    "Total Score: Belum tersedia"
                }
                bind.tvGad7Interpretation.text =
                    "Interpretation: ${gad7?.interpretation ?: "-"}"

                val hads = data.hadsResult
                bind.tvHadsTotalScore.text = if (hads?.totalScore != null) {
                    "Total Score: ${hads.totalScore} / 42"
                } else {
                    "Total Score: Belum tersedia"
                }
                bind.tvHadsAnxietyScore.text =
                    "Anxiety Score: ${hads?.anxietyScore?.let { "$it / 21" } ?: "-"}"
                bind.tvHadsDepressionScore.text =
                    "Depression Score: ${hads?.depressionScore?.let { "$it / 21" } ?: "-"}"
                bind.tvHadsInterpretation.text =
                    "Interpretation: ${hads?.interpretation ?: "-"}"

                sharedViewModel.consumeSessionResultEvent()
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Gagal memuat hasil sesi: ${Helper.parseApiError(exception)}",
                    Toast.LENGTH_LONG
                ).show()
                sharedViewModel.consumeSessionResultEvent()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _bind = null
    }
}
