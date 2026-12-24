package com.project.bai_app.ui.result

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.project.bai_app.databinding.ItemSessionCommentBinding
import com.project.bai_app.di.model.result.AssessmentCommentDto

class CommentAdapter(
    private val canEdit: Boolean,
    private val currentUserId: Int,
    private val onEditClick: (AssessmentCommentDto) -> Unit
) : RecyclerView.Adapter<CommentAdapter.ViewHolder>() {

    private val items = mutableListOf<AssessmentCommentDto>()

    fun submitList(newItems: List<AssessmentCommentDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSessionCommentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding, canEdit, currentUserId, onEditClick)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(
        private val bind: ItemSessionCommentBinding,
        private val canEdit: Boolean,
        private val currentUserId: Int,
        private val onEditClick: (AssessmentCommentDto) -> Unit
    ) : RecyclerView.ViewHolder(bind.root) {

        fun bind(item: AssessmentCommentDto) {
            val author = item.psychiatristUsername?.takeIf { it.isNotBlank() } ?: "Psikolog"
            bind.tvCommentAuthor.text = "Psikolog: $author"

            val created = item.createdAt?.replace("T", " ")?.take(16) ?: "-"
            val edited = item.updatedAt != null && item.updatedAt != item.createdAt
            bind.tvCommentDate.text = if (edited) "$created (diedit)" else created

            bind.tvCommentBody.text = item.comment.orEmpty()

            val showEdit = canEdit && item.psychiatristId == currentUserId && item.id != null
            bind.btnEditComment.visibility = if (showEdit) View.VISIBLE else View.GONE
            bind.btnEditComment.setOnClickListener {
                onEditClick(item)
            }
        }
    }
}
