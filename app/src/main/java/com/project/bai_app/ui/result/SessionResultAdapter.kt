package com.project.bai_app.ui.result

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.project.bai_app.databinding.ItemPatinetResultBinding
import com.project.bai_app.di.model.result.SessionResultResponse

/**
 * Displays per-session GAD-7 and HADS summary cards from /assessment/result/user/{user_id}.
 */
class SessionResultAdapter : RecyclerView.Adapter<SessionResultAdapter.ViewHolder>() {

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
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(
        private val bind: ItemPatinetResultBinding
    ) : RecyclerView.ViewHolder(bind.root) {

        fun bind(item: SessionResultResponse) {
            val gad7 = item.gad7Result
            val hads = item.hadsResult

            bind.patientName.text = "Session #${item.sessionId ?: "-"}"
            bind.assessmentDate.text = if (hads != null) {
                "HADS: A=${hads.anxietyScore ?: "-"}, D=${hads.depressionScore ?: "-"} (${hads.interpretation ?: "-"})"
            } else {
                "HADS: Belum disubmit"
            }
            bind.severityBadge.text = gad7?.interpretation ?: "Pending"
            bind.scoreText.text = "GAD-7: ${gad7?.totalScore ?: "-"}/21"
        }
    }
}
