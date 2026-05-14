package com.nammaskill.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nammaskill.data.model.CourseBatch
import com.nammaskill.data.model.SuccessStory
import com.nammaskill.data.model.SkillCenter
import com.nammaskill.databinding.ItemBatchCardBinding
import com.nammaskill.databinding.ItemStoryThumbnailBinding
import com.nammaskill.databinding.ItemCenterCardBinding
import com.bumptech.glide.Glide
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ─── Batch Card Adapter ────────────────────────────────────────────────────
class BatchCardAdapter(
    private val onItemClick: (CourseBatch) -> Unit
) : ListAdapter<CourseBatch, BatchCardAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemBatchCardBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(batch: CourseBatch) {
            binding.tvTradeName.text = batch.tradeName
            binding.tvCenterName.text = batch.centerName
            binding.tvDistrict.text = batch.district
            binding.tvSeats.text = "${batch.availableSeats} seats left"
            binding.tvDuration.text = "${batch.durationMonths} months"
            binding.tvDurationType.text = batch.durationType.name.replace("_", " ")
            binding.tvStartDate.text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                .format(Date(batch.startDate))
            binding.chipSeats.text = if (batch.availableSeats > 0) "Open" else "Full"
            binding.root.setOnClickListener { onItemClick(batch) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemBatchCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<CourseBatch>() {
        override fun areItemsTheSame(a: CourseBatch, b: CourseBatch) = a.id == b.id
        override fun areContentsTheSame(a: CourseBatch, b: CourseBatch) = a == b
    }
}

// ─── Story Thumbnail Adapter ───────────────────────────────────────────────
class StoryThumbnailAdapter(
    private val onItemClick: (SuccessStory) -> Unit
) : ListAdapter<SuccessStory, StoryThumbnailAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemStoryThumbnailBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(story: SuccessStory) {
            binding.tvName.text = story.candidateName
            binding.tvTrade.text = story.tradeName
            binding.tvQuote.text = "\"${story.shortQuote}\""
            if (story.photoUrl.isNotBlank()) {
                Glide.with(binding.root.context)
                    .load(story.photoUrl)
                    .circleCrop()
                    .into(binding.ivPhoto)
            }
            binding.root.setOnClickListener { onItemClick(story) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemStoryThumbnailBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<SuccessStory>() {
        override fun areItemsTheSame(a: SuccessStory, b: SuccessStory) = a.id == b.id
        override fun areContentsTheSame(a: SuccessStory, b: SuccessStory) = a == b
    }
}

// ─── Center Adapter (For List view without Google Maps API) ────────────────
class CenterAdapter(
    private val onItemClick: (SkillCenter) -> Unit
) : ListAdapter<SkillCenter, CenterAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemCenterCardBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(center: SkillCenter) {
            binding.tvCenterName.text = center.name
            binding.tvAddress.text = center.address
            binding.tvDistrict.text = center.district
            binding.tvContact.text = center.contactPhone
            binding.root.setOnClickListener { onItemClick(center) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemCenterCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<SkillCenter>() {
        override fun areItemsTheSame(a: SkillCenter, b: SkillCenter) = a.id == b.id
        override fun areContentsTheSame(a: SkillCenter, b: SkillCenter) = a == b
    }
}
