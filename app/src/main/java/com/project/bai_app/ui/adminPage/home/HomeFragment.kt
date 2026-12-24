package com.project.bai_app.ui.adminPage.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.project.bai_app.R
import com.project.bai_app.databinding.FragmentHomeBinding
import com.project.bai_app.ui.result.SessionResultAdapter
import com.project.bai_app.utils.Helper

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        HomeViewModelFactory.getInstance(requireContext())
    }

    private val sessionResultAdapter = SessionResultAdapter { session ->
        val sessionId = session.sessionId ?: return@SessionResultAdapter
        val args = Bundle().apply {
            putInt("session_id", sessionId)
        }
        findNavController().navigate(R.id.resultDetailFragment, args)
    }
    private val psychologistCountAdapter = PsychologistCountAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerViews()
        setupObservers()
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadDashboard()
    }

    private fun setupRecyclerViews() {
        binding.latestResultsRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.latestResultsRecycler.adapter = sessionResultAdapter

        binding.currentIssuesRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.currentIssuesRecycler.adapter = psychologistCountAdapter
    }

    private fun setupObservers() {
        viewModel.psychologistCounts.observe(viewLifecycleOwner) { result ->
            result.onSuccess { list ->
                psychologistCountAdapter.submitList(list)
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Gagal memuat data psikolog: ${Helper.parseApiError(exception)}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        viewModel.assessmentResults.observe(viewLifecycleOwner) { result ->
            result.onSuccess { sessions ->
                val distinctPatients = sessions.mapNotNull { it.userId }.distinct().size
                binding.totalPatientsCount.text =
                    (if (distinctPatients > 0) distinctPatients else sessions.size).toString()
                binding.thisWeekCount.text = sessions.size.toString()
                sessionResultAdapter.submitList(sessions)
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Gagal memuat hasil pasien: ${Helper.parseApiError(exception)}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
