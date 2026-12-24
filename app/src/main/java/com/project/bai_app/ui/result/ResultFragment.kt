package com.project.bai_app.ui.result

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
import com.project.bai_app.databinding.FragmentResultBinding
import com.project.bai_app.utils.SessionManager

class ResultFragment : Fragment() {

    private var _binding: FragmentResultBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ResultViewModel by viewModels {
        ResultViewModelFactory.getInstance(requireContext())
    }

    private val adapter = SessionResultAdapter { session ->
        val sessionId = session.sessionId ?: return@SessionResultAdapter
        val args = Bundle().apply {
            putInt("session_id", sessionId)
        }
        findNavController().navigate(R.id.resultDetailFragment, args)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val isPsychologist = SessionManager(requireContext()).isPsychologist()
        binding.tvResultSubtitle.text = if (isPsychologist) {
            "Tinjau seluruh hasil BAI Assessment pasien dan berikan masukan terapi mandiri"
        } else {
            "Lihat riwayat hasil BAI Assessment Anda beserta masukan terapi mandiri dari psikolog"
        }

        binding.resultRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.resultRecycler.adapter = adapter

        setupObservers()
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadAccessibleResults()
    }

    private fun setupObservers() {
        viewModel.userResults.observe(viewLifecycleOwner) { results ->
            adapter.submitList(results)
            val isEmpty = results.isEmpty()
            binding.emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
            binding.resultRecycler.visibility = if (isEmpty) View.GONE else View.VISIBLE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            if (!error.isNullOrBlank()) {
                Toast.makeText(requireContext(), "Gagal memuat hasil: $error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
