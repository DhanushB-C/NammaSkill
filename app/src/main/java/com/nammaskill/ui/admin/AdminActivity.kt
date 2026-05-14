package com.nammaskill.ui.admin

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.nammaskill.data.model.CourseBatch
import com.nammaskill.databinding.ActivityAdminBinding
import com.nammaskill.databinding.DialogPostBatchBinding
import com.nammaskill.viewmodel.AdminViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding
    private val viewModel: AdminViewModel by viewModels()
    private lateinit var adapter: AdminBatchAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeState()

        binding.fabPostBatch.setOnClickListener { showPostBatchDialog() }
        binding.ivBack.setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = AdminBatchAdapter(
            onEdit   = { showEditBatchDialog(it) },
            onDelete = { viewModel.deleteBatch(it.id) }
        )
        binding.rvAdminBatches.apply {
            layoutManager = LinearLayoutManager(this@AdminActivity)
            adapter = this@AdminActivity.adapter
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            viewModel.batches.collectLatest { batches ->
                adapter.submitList(batches)
                binding.tvBatchCount.text = "${batches.size} total batches"
            }
        }
        lifecycleScope.launch {
            viewModel.operationState.collectLatest { state ->
                when (state) {
                    is AdminViewModel.OperationState.Loading -> {
                        binding.progress.visibility = View.VISIBLE
                    }
                    is AdminViewModel.OperationState.Success -> {
                        binding.progress.visibility = View.GONE
                    }
                    is AdminViewModel.OperationState.Error -> {
                        binding.progress.visibility = View.GONE
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun showPostBatchDialog(existingBatch: CourseBatch? = null) {
        val dialogBinding = DialogPostBatchBinding.inflate(layoutInflater)

        existingBatch?.let { batch ->
            dialogBinding.etTradeName.setText(batch.tradeName)
            dialogBinding.etCenterName.setText(batch.centerName)
            dialogBinding.etDistrict.setText(batch.district)
            dialogBinding.etDurationMonths.setText(batch.durationMonths.toString())
            dialogBinding.etTotalSeats.setText(batch.totalSeats.toString())
            dialogBinding.etEligibility.setText(batch.eligibility)
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(if (existingBatch == null) "Post New Batch" else "Edit Batch")
            .setView(dialogBinding.root)
            .setPositiveButton("Submit") { _, _ ->
                val batch = CourseBatch(
                    id = existingBatch?.id ?: "",
                    tradeName    = dialogBinding.etTradeName.text.toString(),
                    centerName   = dialogBinding.etCenterName.text.toString(),
                    district     = dialogBinding.etDistrict.text.toString(),
                    durationMonths = dialogBinding.etDurationMonths.text.toString().toIntOrNull() ?: 3,
                    totalSeats   = dialogBinding.etTotalSeats.text.toString().toIntOrNull() ?: 30,
                    availableSeats = dialogBinding.etTotalSeats.text.toString().toIntOrNull() ?: 30,
                    eligibility  = dialogBinding.etEligibility.text.toString(),
                    isActive     = true
                )
                if (existingBatch == null) viewModel.postBatch(batch)
                else viewModel.updateBatch(batch)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditBatchDialog(batch: CourseBatch) = showPostBatchDialog(batch)
}
