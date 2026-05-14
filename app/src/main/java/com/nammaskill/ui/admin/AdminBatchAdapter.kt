package com.nammaskill.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nammaskill.data.model.CourseBatch
import com.nammaskill.databinding.ItemAdminBatchBinding

class AdminBatchAdapter(
    private val onEdit: (CourseBatch) -> Unit,
    private val onDelete: (CourseBatch) -> Unit
) : ListAdapter<CourseBatch, AdminBatchAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemAdminBatchBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(batch: CourseBatch) {
            binding.tvTradeName.text = batch.tradeName
            binding.tvCenterName.text = batch.centerName
            binding.tvDistrict.text = batch.district
            binding.tvSeats.text = "${batch.availableSeats}/${batch.totalSeats} seats"
            binding.tvStatus.text = if (batch.isActive) "Active" else "Inactive"
            binding.btnEdit.setOnClickListener { onEdit(batch) }
            binding.btnDelete.setOnClickListener { onDelete(batch) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemAdminBatchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<CourseBatch>() {
        override fun areItemsTheSame(a: CourseBatch, b: CourseBatch) = a.id == b.id
        override fun areContentsTheSame(a: CourseBatch, b: CourseBatch) = a == b
    }
}
