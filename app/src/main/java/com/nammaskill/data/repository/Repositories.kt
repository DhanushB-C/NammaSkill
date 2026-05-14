package com.nammaskill.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.nammaskill.data.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CourseRepository @Inject constructor(
    private val database: FirebaseDatabase,
    private val auth: FirebaseAuth
) {
    fun getBatchesFlow(filter: CourseFilter? = null): Flow<List<CourseBatch>> = flow {
        // Mock data aligned exactly with districts_karnataka array items
        val mockBatches = listOf(
            CourseBatch(id = "1", tradeName = "Electrician", centerName = "GTTC Bengaluru Urban", district = "Bengaluru Urban", availableSeats = 12, durationMonths = 6),
            CourseBatch(id = "2", tradeName = "Solar Technician", centerName = "KGTTI Mysuru", district = "Mysuru", availableSeats = 5, durationMonths = 3),
            CourseBatch(id = "3", tradeName = "Data Entry Operator", centerName = "Govt ITI Dharwad", district = "Dharwad", availableSeats = 20, durationMonths = 4),
            CourseBatch(id = "4", tradeName = "Welder", centerName = "Skill Hub Belagavi", district = "Belagavi", availableSeats = 8, durationMonths = 6),
            CourseBatch(id = "5", tradeName = "Fitter", centerName = "GTTC Bengaluru Rural", district = "Bengaluru Rural", availableSeats = 10, durationMonths = 6)
        )
        
        // Filter mock data locally for the demo
        val filteredMock = if (filter == null) mockBatches else mockBatches.filter { matchesFilter(it, filter) }
        emit(filteredMock)
        
        try {
            val snapshot = database.getReference("batches").orderByChild("isActive").equalTo(true).get().await()
            val realBatches = snapshot.children.mapNotNull { it.getValue(CourseBatch::class.java) }
            if (realBatches.isNotEmpty()) {
                emit(realBatches.filter { filter == null || matchesFilter(it, filter) })
            }
        } catch (e: Exception) {}
    }

    private fun matchesFilter(batch: CourseBatch, filter: CourseFilter): Boolean {
        // Flexible case-insensitive matching
        if (filter.district != null && !batch.district.contains(filter.district, ignoreCase = true)) return false
        if (filter.durationType != null && batch.durationType != filter.durationType) return false
        if (filter.showOnlyAvailable && batch.availableSeats <= 0) return false
        return true
    }

    fun getCentersFlow(): Flow<List<SkillCenter>> = flow {
        emit(listOf(
            SkillCenter(id = "c1", name = "GTTC Bengaluru Urban", address = "Rajajinagar", district = "Bengaluru Urban", contactPhone = "9876543210"),
            SkillCenter(id = "c2", name = "KGTTI Mysuru", address = "Hebbal", district = "Mysuru", contactPhone = "9876543211")
        ))
    }

    suspend fun postBatch(batch: CourseBatch) = Result.success("Success")
    suspend fun updateBatch(batch: CourseBatch) = Result.success(Unit)
    suspend fun deleteBatch(batchId: String) = Result.success(Unit)
}

@Singleton
class StoriesRepository @Inject constructor(private val database: FirebaseDatabase) {
    fun getStoriesFlow(): Flow<List<SuccessStory>> = flow {
        emit(listOf(
            SuccessStory(id = "s1", candidateName = "Rahul Kumar", tradeName = "Electrician", shortQuote = "Got a job at a top firm!"),
            SuccessStory(id = "s2", candidateName = "Ananya S", tradeName = "Data Entry Operator", shortQuote = "Now supporting my family.")
        ))
    }
}

@Singleton
class ApplicationRepository @Inject constructor(private val database: FirebaseDatabase, private val auth: FirebaseAuth) {
    suspend fun submitApplication(application: CourseApplication) = Result.success("app_123")
    suspend fun sendInterestPing(ping: InterestPing) = Result.success("ping_123")
}

@Singleton
class UserRepository @Inject constructor(private val database: FirebaseDatabase, private val auth: FirebaseAuth) {
    suspend fun saveCandidate(candidate: Candidate) = Result.success(Unit)
    suspend fun getCandidate(uid: String): Candidate? {
        return Candidate(uid = uid, name = "Demo User", phone = "9876543210", district = "Bengaluru Urban", education = "10th Pass")
    }
}
