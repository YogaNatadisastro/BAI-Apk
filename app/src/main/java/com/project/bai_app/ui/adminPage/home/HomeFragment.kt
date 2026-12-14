package com.project.bai_app.ui.adminPage.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.project.bai_app.databinding.FragmentHomeBinding
import com.project.bai_app.ui.result.SessionResultAdapter
import com.project.bai_app.utils.Helper
import com.project.bai_app.utils.SessionManager

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        HomeViewModelFactory.getInstance(requireContext())
    }

    private val sessionResultAdapter = SessionResultAdapter()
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
        val userId = SessionManager(requireContext()).getUserId()
        viewModel.loadDashboard(userId)
    }

    private fun setupRecyclerViews() {
        binding.latestResultsRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.latestResultsRecycler.adapter = sessionResultAdapter

        binding.currentIssuesRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.currentIssuesRecycler.adapter = psychologistCountAdapter
    }

    private fun setupObservers() {
        val currentUserId = SessionManager(requireContext()).getUserId()

        viewModel.psychologistCounts.observe(viewLifecycleOwner) { result ->
            result.onSuccess { list ->
                val ownCount = list.firstOrNull { it.userId == currentUserId }?.totalPatients
                    ?: list.sumOf { it.totalPatients ?: 0 }
                binding.totalPatientsCount.text = ownCount.toString()
                psychologistCountAdapter.submitList(list)
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Gagal memuat data psikolog: ${Helper.parseApiError(exception)}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        viewModel.userResults.observe(viewLifecycleOwner) { result ->
            result.onSuccess { response ->
                val sessions = response.results.orEmpty()
                binding.thisWeekCount.text = sessions.size.toString()
                sessionResultAdapter.submitList(sessions)
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Gagal memuat riwayat sesi: ${Helper.parseApiError(exception)}",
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
