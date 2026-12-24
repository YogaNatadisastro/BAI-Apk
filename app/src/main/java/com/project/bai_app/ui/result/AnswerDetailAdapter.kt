package com.project.bai_app.ui.result

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.project.bai_app.databinding.ItemDetailResponseBinding
import com.project.bai_app.di.model.result.AnswerDetailDto

class AnswerDetailAdapter : RecyclerView.Adapter<AnswerDetailAdapter.ViewHolder>() {

    private val items = mutableListOf<AnswerDetailDto>()

    fun submitList(newItems: List<AnswerDetailDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDetailResponseBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position], position)
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(
        private val bind: ItemDetailResponseBinding
    ) : RecyclerView.ViewHolder(bind.root) {

        fun bind(item: AnswerDetailDto, position: Int) {
            val formLabel = if (item.questionTypeId == 1) "GAD-7" else "HADS-${item.subCategory.orEmpty()}"
            val number = item.orderNumber ?: (position + 1)
            bind.detailedQuestion.text = "[$formLabel] $number. ${item.questionText.orEmpty()}"

            val score = (item.scoreValue ?: 0).coerceIn(0, 3)
            val inactiveColor = Color.parseColor("#E5E7EB")
            val activeColor = when (score) {
                0 -> Color.parseColor("#16A34A")
                1 -> Color.parseColor("#2563EB")
                2 -> Color.parseColor("#EA580C")
                else -> Color.parseColor("#DC2626")
            }

            bind.level0.setBackgroundColor(if (score >= 0) activeColor else inactiveColor)
            bind.level1.setBackgroundColor(if (score >= 1) activeColor else inactiveColor)
            bind.level2.setBackgroundColor(if (score >= 2) activeColor else inactiveColor)
            bind.level3.setBackgroundColor(if (score >= 3) activeColor else inactiveColor)

            bind.responseLabel.text = "Skor: $score/3"
        }
    }
}
