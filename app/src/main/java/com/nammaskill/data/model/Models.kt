package com.nammaskill.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// ─── Course Batch ────────────────────────────────────────────────────────────
@Parcelize
data class CourseBatch(
    val id: String = "",
    val tradeId: String = "",
    val tradeName: String = "",
    val centerId: String = "",
    val centerName: String = "",
    val district: String = "",
    val state: String = "",
    val startDate: Long = 0L,
    val endDate: Long = 0L,
    val durationMonths: Int = 0,  // 1-3 = Short-Term, 4-12 = Long-Term
    val totalSeats: Int = 0,
    val availableSeats: Int = 0,
    val eligibility: String = "",
    val minAge: Int = 18,
    val maxAge: Int = 35,
    val minEducation: String = "",
    val stipendPerMonth: Int = 0,
    val certificationType: String = "",  // NCVT, SCVT, etc.
    val language: String = "en",
    val isActive: Boolean = true,
    val postedAt: Long = System.currentTimeMillis()
) : Parcelable {
    val durationType: DurationType
        get() = if (durationMonths <= 3) DurationType.SHORT_TERM else DurationType.LONG_TERM
}

enum class DurationType { SHORT_TERM, LONG_TERM }

// ─── Skill Center ────────────────────────────────────────────────────────────
@Parcelize
data class SkillCenter(
    val id: String = "",
    val name: String = "",
    val address: String = "",
    val district: String = "",
    val state: String = "",
    val pincode: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val contactPhone: String = "",
    val contactEmail: String = "",
    val adminUid: String = "",
    val isVerified: Boolean = false,
    val photoUrl: String = ""
) : Parcelable

// ─── Trade / Sector ──────────────────────────────────────────────────────────
@Parcelize
data class Trade(
    val id: String = "",
    val name: String = "",
    val sector: String = "",
    val iconUrl: String = "",
    val descriptionEn: String = "",
    val descriptionHi: String = "",
    val descriptionKn: String = "",
    val descriptionTa: String = "",
    val descriptionTe: String = ""
) : Parcelable

// ─── Candidate / User ────────────────────────────────────────────────────────
data class Candidate(
    val uid: String = "",
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val dob: Long = 0L,
    val gender: String = "",
    val district: String = "",
    val state: String = "",
    val education: String = "",
    val preferredTrades: List<String> = emptyList(),
    val preferredDistrict: String = "",
    val aadhaarLast4: String = "",
    val profilePhotoUrl: String = "",
    val languagePref: String = "en",
    val notificationsEnabled: Boolean = true,
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// ─── Application ─────────────────────────────────────────────────────────────
@Parcelize
data class CourseApplication(
    val id: String = "",
    val candidateId: String = "",
    val batchId: String = "",
    val centerId: String = "",
    val tradeName: String = "",
    val centerName: String = "",
    val status: ApplicationStatus = ApplicationStatus.PENDING,
    val candidateSummary: String = "",    // GenAI-generated
    val appliedAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Parcelable

enum class ApplicationStatus { PENDING, SHORTLISTED, SELECTED, REJECTED }

// ─── Interest Ping / Callback ─────────────────────────────────────────────
data class InterestPing(
    val id: String = "",
    val candidateId: String = "",
    val candidateName: String = "",
    val candidatePhone: String = "",
    val batchId: String = "",
    val centerId: String = "",
    val message: String = "",
    val status: PingStatus = PingStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis()
)

enum class PingStatus { PENDING, RESPONDED, CLOSED }

// ─── Success Story ───────────────────────────────────────────────────────────
data class SuccessStory(
    val id: String = "",
    val candidateName: String = "",
    val tradeName: String = "",
    val centerName: String = "",
    val district: String = "",
    val shortQuote: String = "",
    val fullStory: String = "",
    val photoUrl: String = "",
    val videoUrl: String = "",
    val isSimulated: Boolean = false,
    val currentEmployer: String = "",
    val salaryRange: String = "",
    val publishedAt: Long = System.currentTimeMillis()
)

// ─── Notification ────────────────────────────────────────────────────────────
data class BatchNotification(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val batchId: String = "",
    val tradeId: String = "",
    val district: String = "",
    val sentAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

// ─── Recommendation ──────────────────────────────────────────────────────────
data class CourseRecommendation(
    val batchId: String = "",
    val score: Float = 0f,
    val reason: String = "",
    val batch: CourseBatch? = null
)

// ─── Filter State ─────────────────────────────────────────────────────────────
data class CourseFilter(
    val tradeId: String? = null,
    val district: String? = null,
    val durationType: DurationType? = null,
    val minAge: Int? = null,
    val maxAge: Int? = null,
    val minEducation: String? = null,
    val showOnlyAvailable: Boolean = true
)
