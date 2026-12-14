package com.project.bai_app.ui.gad7

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.project.bai_app.R
import com.project.bai_app.databinding.ItemGad7QuestionBinding
import com.project.bai_app.di.model.gad7.AnswersItem
import com.project.bai_app.di.model.questions.QuestionsResponseItem

/**
 * Adapter for rendering GAD-7 questions with 0-3 Likert scale radio options.
 */
class Gad7Adapter : RecyclerView.Adapter<Gad7Adapter.Gad7ViewHolder>() {

    private val items = mutableListOf<QuestionsResponseItem>()
    private val selectedScores = mutableMapOf<Int, Int>()

    fun submitList(newItems: List<QuestionsResponseItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun isAllAnswered(): Boolean =
        items.isNotEmpty() && items.all { item ->
            val id = item.id
            id != null && selectedScores.containsKey(id)
        }

    fun getAnsweredCount(): Int =
        items.count { item ->
            val id = item.id
            id != null && selectedScores.containsKey(id)
        }

    fun getAnswers(): List<AnswersItem> =
        items.mapNotNull { item ->
            val questionId = item.id ?: return@mapNotNull null
            val score = selectedScores[questionId] ?: return@mapNotNull null
            AnswersItem(questionId = questionId, scoreValue = score)
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Gad7ViewHolder {
        val binding = ItemGad7QuestionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return Gad7ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: Gad7ViewHolder, position: Int) {
        holder.bind(items[position], position)
    }

    override fun getItemCount(): Int = items.size

    inner class Gad7ViewHolder(
        private val bind: ItemGad7QuestionBinding
    ) : RecyclerView.ViewHolder(bind.root) {

        fun bind(item: QuestionsResponseItem, position: Int) {
            val number = item.orderNumber ?: (position + 1)
            bind.gad7QuestionText.text = "$number. ${item.question.orEmpty()}"

            val questionId = item.id ?: return
            bind.gad7RadioGroup.setOnCheckedChangeListener(null)

            when (selectedScores[questionId]) {
                0 -> bind.gad7RadioGroup.check(R.id.gad7_option_0)
                1 -> bind.gad7RadioGroup.check(R.id.gad7_option_1)
                2 -> bind.gad7RadioGroup.check(R.id.gad7_option_2)
                3 -> bind.gad7RadioGroup.check(R.id.gad7_option_3)
                else -> bind.gad7RadioGroup.clearCheck()
            }

            bind.gad7RadioGroup.setOnCheckedChangeListener { _, checkedId ->
                val score = when (checkedId) {
                    R.id.gad7_option_0 -> 0
                    R.id.gad7_option_1 -> 1
                    R.id.gad7_option_2 -> 2
                    R.id.gad7_option_3 -> 3
                    else -> null
                }
                if (score != null) {
                    selectedScores[questionId] = score
                }
            }
        }
    }
}
