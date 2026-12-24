package com.project.bai_app.ui.result

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.project.bai_app.databinding.ItemPatinetResultBinding
import com.project.bai_app.di.model.result.SessionResultResponse

/**
 * Displays per-session GAD-7 and HADS summary cards from /assessment/results.
 */
class SessionResultAdapter(
    private val onItemClick: ((SessionResultResponse) -> Unit)? = null
) : RecyclerView.Adapter<SessionResultAdapter.ViewHolder>() {

    private val items = mutableListOf<SessionResultResponse>()

    fun submitList(newItems: List<SessionResultResponse>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPatinetResultBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(
        private val bind: ItemPatinetResultBinding,
        private val onItemClick: ((SessionResultResponse) -> Unit)?
    ) : RecyclerView.ViewHolder(bind.root) {

        fun bind(item: SessionResultResponse) {
            val gad7 = item.gad7Result
            val hads = item.hadsResult
            val patientLabel = item.patientInfo?.name?.takeIf { it.isNotBlank() }
                ?: item.patientUsername?.takeIf { it.isNotBlank() }
                ?: "Pasien"

            bind.patientName.text = "$patientLabel • Session #${item.sessionId ?: "-"}"

            val dateText = item.completedAt?.take(10)
                ?: item.startedAt?.take(10)
                ?: "-"
            val hadsSummary = if (hads != null) {
                "HADS: A=${hads.anxietyScore ?: "-"}, D=${hads.depressionScore ?: "-"}"
            } else {
                "HADS: Belum disubmit"
            }
            bind.assessmentDate.text = "$dateText • $hadsSummary"

            bind.severityBadge.text = gad7?.interpretation ?: "Pending"
            bind.scoreText.text =
                "GAD-7: ${gad7?.totalScore ?: "-"}/21 • HADS: ${hads?.totalScore ?: "-"}/42"

            val commentsCount = item.commentsCount ?: 0
            bind.tvFeedbackStatus.visibility = View.VISIBLE
            if (commentsCount > 0) {
                bind.tvFeedbackStatus.text = "✓ Ada masukan psikolog ($commentsCount)"
                bind.tvFeedbackStatus.setTextColor(Color.parseColor("#047857"))
            } else {
                bind.tvFeedbackStatus.text = "Belum ada masukan psikolog"
                bind.tvFeedbackStatus.setTextColor(Color.parseColor("#6B7280"))
            }

            bind.root.setOnClickListener {
                onItemClick?.invoke(item)
            }
        }
    }
}
