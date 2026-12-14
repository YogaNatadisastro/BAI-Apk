package com.project.bai_app.ui.hads

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.project.bai_app.R
import com.project.bai_app.databinding.ItemHadsQuestionBinding
import com.project.bai_app.di.model.hads.AnswersItem
import com.project.bai_app.di.model.questions.QuestionsResponseItem

/**
 * Adapter for HADS questions supporting Anxiety/Depression tab filtering while preserving answers.
 */
class HadsAdapter(
    private val onAnswerChanged: () -> Unit
) : RecyclerView.Adapter<HadsAdapter.HadsViewHolder>() {

    private val allItems = mutableListOf<QuestionsResponseItem>()
    private val visibleItems = mutableListOf<QuestionsResponseItem>()
    private val selectedScores = mutableMapOf<Int, Int>()
    private var currentSubCategory = "Anxiety"

    fun submitAllQuestions(items: List<QuestionsResponseItem>) {
        allItems.clear()
        allItems.addAll(items)
        applyFilter(currentSubCategory)
    }

    fun filterBySubCategory(subCategory: String) {
        currentSubCategory = subCategory
        applyFilter(subCategory)
    }

    private fun applyFilter(subCategory: String) {
        visibleItems.clear()
        visibleItems.addAll(
            allItems
                .filter { it.subCategory.equals(subCategory, ignoreCase = true) }
                .sortedBy { it.orderNumber ?: Int.MAX_VALUE }
        )
        notifyDataSetChanged()
    }

    fun getTotalCount(): Int = allItems.size

    fun isAllAnswered(): Boolean =
        allItems.isNotEmpty() && allItems.all { item ->
            val id = item.id
            id != null && selectedScores.containsKey(id)
        }

    fun getAnsweredCount(): Int =
        allItems.count { item ->
            val id = item.id
            id != null && selectedScores.containsKey(id)
        }

    fun getSubCategoryTotalCount(subCategory: String): Int =
        allItems.count { it.subCategory.equals(subCategory, ignoreCase = true) }

    fun getSubCategoryAnsweredCount(subCategory: String): Int =
        allItems.count { item ->
            val id = item.id
            item.subCategory.equals(subCategory, ignoreCase = true) &&
                id != null &&
                selectedScores.containsKey(id)
        }

    fun getAnswers(): List<AnswersItem> =
        allItems.mapNotNull { item ->
            val questionId = item.id ?: return@mapNotNull null
            val score = selectedScores[questionId] ?: return@mapNotNull null
            AnswersItem(questionId = questionId, scoreValue = score)
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HadsViewHolder {
        val binding = ItemHadsQuestionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HadsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HadsViewHolder, position: Int) {
        holder.bind(visibleItems[position], position)
    }

    override fun getItemCount(): Int = visibleItems.size

    inner class HadsViewHolder(
        private val bind: ItemHadsQuestionBinding
    ) : RecyclerView.ViewHolder(bind.root) {

        fun bind(item: QuestionsResponseItem, position: Int) {
            val number = item.orderNumber ?: (position + 1)
            bind.hadsQuestionsText.text = "$number. ${item.question.orEmpty()}"

            bind.hadsOption0.text = "0 - Not at all / Never"
            bind.hadsOption1.text = "1 - Occasionally / From time to time"
            bind.hadsOption2.text = "2 - Often / A lot of the time"
            bind.hadsOption3.text = "3 - Most of the time / Very often"

            val questionId = item.id ?: return
            bind.hadsRadioGroup.setOnCheckedChangeListener(null)

            when (selectedScores[questionId]) {
                0 -> bind.hadsRadioGroup.check(R.id.hads_option_0)
                1 -> bind.hadsRadioGroup.check(R.id.hads_option_1)
                2 -> bind.hadsRadioGroup.check(R.id.hads_option_2)
                3 -> bind.hadsRadioGroup.check(R.id.hads_option_3)
                else -> bind.hadsRadioGroup.clearCheck()
            }

            bind.hadsRadioGroup.setOnCheckedChangeListener { _, checkedId ->
                val score = when (checkedId) {
                    R.id.hads_option_0 -> 0
                    R.id.hads_option_1 -> 1
                    R.id.hads_option_2 -> 2
                    R.id.hads_option_3 -> 3
                    else -> null
                }
                if (score != null) {
                    selectedScores[questionId] = score
                    onAnswerChanged()
                }
            }
        }
    }
}
