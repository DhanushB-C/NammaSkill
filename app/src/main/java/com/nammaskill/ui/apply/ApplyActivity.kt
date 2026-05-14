package com.nammaskill.ui.apply

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.nammaskill.data.model.Candidate
import com.nammaskill.data.model.CourseBatch
import com.nammaskill.data.model.CourseApplication
import com.nammaskill.data.model.InterestPing
import com.nammaskill.databinding.ActivityApplyBinding
import com.nammaskill.ui.BaseActivity
import com.nammaskill.ui.MainActivity
import com.nammaskill.viewmodel.ApplicationViewModel
import com.nammaskill.data.repository.UserRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ApplyActivity : BaseActivity() {

    private lateinit var binding: ActivityApplyBinding
    private val viewModel: ApplicationViewModel by viewModels()

    @Inject lateinit var auth: FirebaseAuth
    @Inject lateinit var userRepository: UserRepository

    private lateinit var batch: CourseBatch
    private var candidate: Candidate? = null
    private var generatedSummary: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityApplyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Robust Parcelable retrieval
        val b = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("batch", CourseBatch::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("batch")
        }

        if (b == null) {
            Toast.makeText(this, "Error: Batch information missing", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        batch = b

        setupUI()
        observeSummaryState()
        observeApplicationState()
        fetchCandidateProfile()
    }

    private fun fetchCandidateProfile() {
        val uid = auth.currentUser?.uid ?: "test_uid"
        lifecycleScope.launch {
            try {
                candidate = userRepository.getCandidate(uid)
                // Profile loaded, enable interaction
                updateInteractionState()
            } catch (e: Exception) {
                // Fallback for demo
                updateInteractionState()
            }
        }
    }

    private fun updateInteractionState() {
        binding.btnGenerateSummary.isEnabled = true
        binding.btnApplyNow.isEnabled = true
    }

    private fun setupUI() {
        binding.tvTradeName.text = batch.tradeName
        binding.tvCenterName.text = batch.centerName
        binding.tvDistrict.text = batch.district
        binding.tvDuration.text = "${batch.durationMonths} months"
        binding.tvSeatsLeft.text = "${batch.availableSeats} seats available"

        binding.btnGenerateSummary.setOnClickListener {
            val c = candidate ?: Candidate(name = "Demo User", phone = auth.currentUser?.phoneNumber ?: "9876543210")
            viewModel.generateSummary(c, batch)
        }

        binding.btnApplyNow.setOnClickListener {
            submitApplication()
        }

        binding.btnInterestPing.setOnClickListener {
            sendInterestPing()
        }

        binding.ivBack.setOnClickListener { finish() }
    }

    private fun observeSummaryState() {
        lifecycleScope.launch {
            viewModel.summaryState.collectLatest { state ->
                when (state) {
                    is ApplicationViewModel.SummaryState.Idle -> {
                        binding.summaryCard.visibility = View.GONE
                    }
                    is ApplicationViewModel.SummaryState.Loading -> {
                        binding.summaryProgress.visibility = View.VISIBLE
                        binding.tvSummaryLabel.text = "Generating AI Summary..."
                    }
                    is ApplicationViewModel.SummaryState.Success -> {
                        binding.summaryProgress.visibility = View.GONE
                        binding.summaryCard.visibility = View.VISIBLE
                        binding.tvSummary.text = state.summary
                        generatedSummary = state.summary
                    }
                    is ApplicationViewModel.SummaryState.Error -> {
                        binding.summaryProgress.visibility = View.GONE
                        binding.tvSummaryLabel.text = "AI summary skipped. You can still apply."
                    }
                }
            }
        }
    }

    private fun observeApplicationState() {
        lifecycleScope.launch {
            viewModel.applicationState.collectLatest { state ->
                when (state) {
                    is ApplicationViewModel.ApplyState.Loading -> {
                        binding.applyProgress.visibility = View.VISIBLE
                        binding.btnApplyNow.isEnabled = false
                    }
                    is ApplicationViewModel.ApplyState.Success -> {
                        binding.applyProgress.visibility = View.GONE
                        showSuccess(state.applicationId)
                    }
                    is ApplicationViewModel.ApplyState.Error -> {
                        binding.applyProgress.visibility = View.GONE
                        binding.btnApplyNow.isEnabled = true
                        Toast.makeText(this@ApplyActivity, "Error: ${state.message}", Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun submitApplication() {
        val uid = auth.currentUser?.uid ?: "test_uid"
        val application = CourseApplication(
            candidateId = uid,
            batchId = batch.id,
            centerId = batch.centerId,
            tradeName = batch.tradeName,
            centerName = batch.centerName,
            candidateSummary = generatedSummary
        )
        viewModel.submitApplication(application)
    }

    private fun sendInterestPing() {
        val uid = auth.currentUser?.uid ?: "test_uid"
        val ping = InterestPing(
            candidateId = uid,
            candidateName = candidate?.name ?: "Demo User",
            candidatePhone = candidate?.phone ?: auth.currentUser?.phoneNumber ?: "9876543210",
            batchId = batch.id,
            centerId = batch.centerId,
            message = "Interested in ${batch.tradeName}. Please callback."
        )
        viewModel.sendInterestPing(ping)
        binding.btnInterestPing.text = "Callback Requested ✓"
        binding.btnInterestPing.isEnabled = false
    }

    private fun showSuccess(applicationId: String) {
        binding.successGroup.visibility = View.VISIBLE
        binding.mainContent.visibility = View.GONE
        binding.tvApplicationId.text = "Application ID: $applicationId"
    }
}
