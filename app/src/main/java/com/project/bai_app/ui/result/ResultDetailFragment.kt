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
import com.project.bai_app.databinding.FragmentResultDetailBinding
import com.project.bai_app.di.model.result.AssessmentCommentDto
import com.project.bai_app.di.model.result.SessionResultResponse
import com.project.bai_app.utils.Helper
import com.project.bai_app.utils.SessionManager

class ResultDetailFragment : Fragment() {

    private var _binding: FragmentResultDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ResultViewModel by viewModels {
        ResultViewModelFactory.getInstance(requireContext())
    }

    private val answerAdapter = AnswerDetailAdapter()
    private lateinit var commentAdapter: CommentAdapter

    private var sessionId: Int = 0
    private var editingCommentId: Int? = null
    private var isAnswersExpanded: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResultDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionId = arguments?.getInt("session_id") ?: 0
        val sessionManager = SessionManager(requireContext())
        val isPsychologist = sessionManager.isPsychologist()
        val currentUserId = sessionManager.getUserId()

        setupUI(isPsychologist, currentUserId)
        setupObservers()

        if (sessionId > 0) {
            viewModel.loadSessionDetail(sessionId)
        } else {
            Toast.makeText(requireContext(), "Session ID tidak valid", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    private fun setupUI(isPsychologist: Boolean, currentUserId: Int) {
        binding.btnBackDetail.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.rvDetailAnswers.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDetailAnswers.adapter = answerAdapter

        binding.btnToggleAnswers.setOnClickListener {
            isAnswersExpanded = !isAnswersExpanded
            binding.layoutAnswersContainer.visibility =
                if (isAnswersExpanded) View.VISIBLE else View.GONE
            binding.btnToggleAnswers.text = if (isAnswersExpanded) {
                "Sembunyikan Rincian Jawaban Pasien ▲"
            } else {
                "Lihat Rincian Jawaban Pasien ▼"
            }
        }

        commentAdapter = CommentAdapter(
            canEdit = isPsychologist,
            currentUserId = currentUserId,
            onEditClick = { comment -> enterEditMode(comment) }
        )
        binding.rvComments.layoutManager = LinearLayoutManager(requireContext())
        binding.rvComments.adapter = commentAdapter

        binding.layoutPsychologistCommentForm.visibility =
            if (isPsychologist) View.VISIBLE else View.GONE

        binding.btnCancelEditComment.setOnClickListener {
            exitEditMode()
        }

        binding.btnSubmitComment.setOnClickListener {
            val text = binding.etCommentInput.text?.toString().orEmpty().trim()
            if (text.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "Tuliskan masukan atau rekomendasi terapi mandiri terlebih dahulu",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val editId = editingCommentId
            if (editId != null) {
                viewModel.updateComment(sessionId, editId, text)
            } else {
                viewModel.submitComment(sessionId, text)
            }
        }
    }

    private fun enterEditMode(comment: AssessmentCommentDto) {
        editingCommentId = comment.id
        binding.etCommentInput.setText(comment.comment.orEmpty())
        binding.etCommentInput.setSelection(binding.etCommentInput.text?.length ?: 0)
        binding.btnSubmitComment.text = "Simpan Perubahan"
        binding.btnCancelEditComment.visibility = View.VISIBLE
        binding.etCommentInput.requestFocus()
    }

    private fun exitEditMode() {
        editingCommentId = null
        binding.etCommentInput.setText("")
        binding.btnSubmitComment.text = "Kirim Masukan"
        binding.btnCancelEditComment.visibility = View.GONE
    }

    private fun setupObservers() {
        viewModel.sessionDetail.observe(viewLifecycleOwner) { result ->
            result ?: return@observe
            result.onSuccess { data ->
                bindDetail(data)
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Gagal memuat detail hasil: ${Helper.parseApiError(exception)}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        viewModel.isSubmittingComment.observe(viewLifecycleOwner) { submitting ->
            binding.btnSubmitComment.isEnabled = !submitting
            binding.btnCancelEditComment.isEnabled = !submitting
        }

        viewModel.commentActionResult.observe(viewLifecycleOwner) { result ->
            result ?: return@observe
            result.onSuccess {
                val message = if (editingCommentId != null) {
                    "Masukan terapi mandiri berhasil diperbarui"
                } else {
                    "Masukan terapi mandiri berhasil dikirim"
                }
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                exitEditMode()
                viewModel.consumeCommentActionResult()
                viewModel.loadSessionDetail(sessionId)
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Gagal menyimpan masukan: ${Helper.parseApiError(exception)}",
                    Toast.LENGTH_LONG
                ).show()
                viewModel.consumeCommentActionResult()
            }
        }
    }

    private fun bindDetail(data: SessionResultResponse) {
        binding.tvDetailSessionTitle.text = "Session #${data.sessionId ?: sessionId}"
        val dateText = data.completedAt?.replace("T", " ")?.take(16)
            ?: data.startedAt?.replace("T", " ")?.take(16)
            ?: "-"
        binding.tvDetailSessionDate.text = "Status: ${data.status ?: "-"} • $dateText"

        val patientInfo = data.patientInfo
        binding.tvDetailPatientName.text = patientInfo?.name?.takeIf { it.isNotBlank() }
            ?: data.patientUsername?.takeIf { it.isNotBlank() }
            ?: "Pasien"
        val meta = listOfNotNull(
            patientInfo?.birthDate?.takeIf { it.isNotBlank() },
            patientInfo?.gender?.takeIf { it.isNotBlank() }
        ).joinToString(" • ").ifEmpty { "-" }
        binding.tvDetailPatientMeta.text = meta
        binding.tvDetailPatientContact.text =
            "Kontak: ${patientInfo?.contact?.takeIf { it.isNotBlank() } ?: "-"}"

        val gad7 = data.gad7Result
        binding.tvDetailGad7Score.text = if (gad7?.totalScore != null) {
            "Total Score: ${gad7.totalScore} / 21"
        } else {
            "Total Score: Belum tersedia"
        }
        binding.tvDetailGad7Interpretation.text =
            "Interpretasi: ${gad7?.interpretation ?: "-"}"

        val hads = data.hadsResult
        binding.tvDetailHadsTotal.text = if (hads?.totalScore != null) {
            "Total Score: ${hads.totalScore} / 42"
        } else {
            "Total Score: Belum tersedia"
        }
        binding.tvDetailHadsAnxiety.text =
            "Anxiety Score: ${hads?.anxietyScore?.let { "$it / 21" } ?: "-"}"
        binding.tvDetailHadsDepression.text =
            "Depression Score: ${hads?.depressionScore?.let { "$it / 21" } ?: "-"}"
        binding.tvDetailHadsInterpretation.text =
            "Interpretasi: ${hads?.interpretation ?: "-"}"

        val allAnswers = data.gad7Answers.orEmpty() + data.hadsAnswers.orEmpty()
        answerAdapter.submitList(allAnswers)
        binding.btnToggleAnswers.isEnabled = allAnswers.isNotEmpty()
        if (allAnswers.isEmpty()) {
            binding.btnToggleAnswers.text = "Rincian jawaban belum tersedia"
        }

        val comments = data.comments.orEmpty()
        commentAdapter.submitList(comments)
        binding.tvEmptyComments.visibility = if (comments.isEmpty()) View.VISIBLE else View.GONE
        binding.rvComments.visibility = if (comments.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
