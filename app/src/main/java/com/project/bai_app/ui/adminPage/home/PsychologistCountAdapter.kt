package com.project.bai_app.ui.adminPage.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.project.bai_app.databinding.ItemPatinetResultBinding
import com.project.bai_app.di.model.general.PsychologistPatientCount

/**
 * Displays psychologist/psychiatrist accounts and their patient counts from /general/psychologists/patient-counts.
 */
class PsychologistCountAdapter : RecyclerView.Adapter<PsychologistCountAdapter.ViewHolder>() {

    private val items = mutableListOf<PsychologistPatientCount>()

    fun submitList(newItems: List<PsychologistPatientCount>) {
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

        fun bind(item: PsychologistPatientCount) {
            bind.patientName.text = item.username ?: "Psychologist"
            bind.assessmentDate.text = item.email ?: "-"
            bind.severityBadge.text = item.role?.roleName ?: "psychiatrist"
            bind.scoreText.text = "${item.totalPatients ?: 0} pasien"
        }
    }
}
