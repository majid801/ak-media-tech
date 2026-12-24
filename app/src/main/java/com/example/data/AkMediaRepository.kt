package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AkMediaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, uid: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // --- ADMIN ROLE CHECK (Verified on backend by firestore.rules too!) ---
    suspend fun checkIsAdmin(uid: String, email: String?, emailVerified: Boolean): Boolean {
        if (email == CompanyData.ADMIN_BOOTSTRAP_EMAIL && emailVerified) return true
        return try {
            val doc = db.collection("admins").document(uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    // --- USER PROFILE ---
    fun observeUserProfile(uid: String): Flow<UserProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.GET, "users/$uid", uid)

    suspend fun upsertUserProfile(displayName: String, email: String, phone: String, city: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().ifBlank { "AK Guest" }.take(100)
            val cleanEmail = email.trim().ifBlank { "user@example.com" }.take(160)
            val cleanPhone = phone.trim().take(30)
            val cleanCity = city.trim().take(80)
            val docRef = db.collection("users").document(uid)
            path = docRef.path

            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (cleanPhone.isNotEmpty()) updates["phone"] = cleanPhone
                if (cleanCity.isNotEmpty()) updates["city"] = cleanCity
                docRef.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (cleanPhone.isNotEmpty()) payload["phone"] = cleanPhone
                if (cleanCity.isNotEmpty()) payload["city"] = cleanCity
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- ENQUIRIES & QUOTATIONS ---
    fun observeMyEnquiries(uid: String): Flow<List<EnquiryRecord>> =
        db.collection("enquiries")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(EnquiryRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "enquiries", uid)

    fun observeAllEnquiriesForAdmin(adminUid: String): Flow<List<EnquiryRecord>> =
        db.collection("enquiries")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(EnquiryRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "enquiries(admin)", adminUid)

    suspend fun submitEnquiry(
        customerName: String,
        customerEmail: String,
        contactPhone: String,
        enquiryType: String,
        itemTitle: String,
        preferredMode: String,
        message: String,
        budgetNote: String,
    ): Result<String> {
        var path = "enquiries"
        return try {
            val uid = requireUserId()
            val cleanMsg = message.trim()
            require(cleanMsg.length in 5..1500) { "Please enter between 5 and 1500 characters describing your requirement." }
            val cleanName = customerName.trim().ifBlank { "Customer" }.take(100)
            val cleanEmail = customerEmail.trim().take(160)
            require(cleanEmail.length >= 3) { "Valid email is required." }
            val cleanTitle = itemTitle.trim().take(140)
            require(cleanTitle.isNotEmpty()) { "Please choose a service, course, lab, or project." }

            val docRef = db.collection("enquiries").document()
            path = docRef.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "customerName" to cleanName,
                "customerEmail" to cleanEmail,
                "enquiryType" to enquiryType,
                "itemTitle" to cleanTitle,
                "preferredMode" to preferredMode,
                "message" to cleanMsg,
                "status" to "NEW",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (contactPhone.isNotBlank()) payload["contactPhone"] = contactPhone.trim().take(30)
            if (budgetNote.isNotBlank()) payload["budgetNote"] = budgetNote.trim().take(120)

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMyEnquiryMessage(
        enquiryId: String,
        message: String,
        preferredMode: String,
        contactPhone: String,
        budgetNote: String,
    ): Result<Unit> {
        val path = "enquiries/$enquiryId"
        return try {
            requireUserId()
            require(enquiryId.isNotBlank()) { "Missing enquiry ID." }
            val cleanMsg = message.trim()
            require(cleanMsg.length in 5..1500) { "Message must be between 5 and 1500 characters." }

            val updates = mutableMapOf<String, Any>(
                "message" to cleanMsg,
                "preferredMode" to preferredMode,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (contactPhone.isNotBlank()) updates["contactPhone"] = contactPhone.trim().take(30)
            if (budgetNote.isNotBlank()) updates["budgetNote"] = budgetNote.trim().take(120)

            db.collection("enquiries").document(enquiryId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteEnquiry(enquiryId: String): Result<Unit> {
        val path = "enquiries/$enquiryId"
        return try {
            requireUserId()
            require(enquiryId.isNotBlank()) { "Missing enquiry ID." }
            db.collection("enquiries").document(enquiryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateEnquiry(
        enquiryId: String,
        status: String,
        adminNote: String,
    ): Result<Unit> {
        val path = "enquiries/$enquiryId"
        return try {
            requireUserId()
            require(enquiryId.isNotBlank()) { "Missing enquiry ID." }
            val updates = mutableMapOf<String, Any>(
                "status" to status,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (adminNote.isNotBlank()) updates["adminNote"] = adminNote.trim().take(1000)
            db.collection("enquiries").document(enquiryId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- BOOKMARKS ---
    fun observeBookmarks(uid: String): Flow<List<SavedBookmark>> =
        db.collection("saved_items").document(uid).collection("bookmarks")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(SavedBookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "saved_items/$uid/bookmarks", uid)

    suspend fun toggleBookmark(
        itemKey: String,
        category: String,
        title: String,
        subtitle: String,
        currentlySaved: Boolean,
    ): Result<Boolean> {
        var path = "saved_items/bookmarks/$itemKey"
        return try {
            val uid = requireUserId()
            val safeId = itemKey.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(120)
            val docRef = db.collection("saved_items").document(uid).collection("bookmarks").document(safeId)
            path = docRef.path
            if (currentlySaved) {
                docRef.delete().await()
                Result.success(false)
            } else {
                val payload = mapOf(
                    "itemKey" to safeId,
                    "category" to category,
                    "title" to title.take(140),
                    "subtitle" to subtitle.take(240),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- CATALOG COURSES (Admin configurable) ---
    fun observeCourses(uid: String): Flow<List<CatalogCourse>> =
        db.collection("catalog_courses")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CatalogCourse::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "catalog_courses", uid)

    suspend fun adminUpsertCourse(
        courseKey: String,
        title: String,
        summary: String,
        modes: String,
        feeNote: String,
        durationNote: String,
    ): Result<Unit> {
        val safeKey = courseKey.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").take(80)
        val path = "catalog_courses/$safeKey"
        return try {
            val uid = requireUserId()
            require(safeKey.isNotEmpty()) { "Course key required." }
            val docRef = db.collection("catalog_courses").document(safeKey)
            val existing = docRef.get().await()
            val cleanTitle = title.trim().take(140)
            val cleanSummary = summary.trim().take(1200)
            val cleanModes = modes.trim().take(80)
            val cleanFee = feeNote.trim().ifBlank { "Contact us for current fee" }.take(120)
            val cleanDuration = durationNote.trim().ifBlank { "Configurable batch schedule" }.take(120)
            require(cleanTitle.length >= 2 && cleanSummary.length >= 5) { "Title and summary are required." }

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "courseKey" to safeKey,
                        "title" to cleanTitle,
                        "summary" to cleanSummary,
                        "modes" to cleanModes,
                        "feeNote" to cleanFee,
                        "durationNote" to cleanDuration,
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "courseKey" to safeKey,
                        "title" to cleanTitle,
                        "summary" to cleanSummary,
                        "modes" to cleanModes,
                        "feeNote" to cleanFee,
                        "durationNote" to cleanDuration,
                        "updatedBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- CATALOG PROJECTS & PORTFOLIO ---
    fun observeCatalogProjects(uid: String): Flow<List<CatalogProject>> =
        db.collection("catalog_projects")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CatalogProject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "catalog_projects", uid)

    suspend fun adminAddProject(
        title: String,
        category: String,
        description: String,
        difficulty: String,
        showcaseSection: String,
        demoFlag: Boolean,
        featuredFlag: Boolean,
    ): Result<Unit> {
        var path = "catalog_projects"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(140)
            val cleanDesc = description.trim().take(1500)
            require(cleanTitle.length >= 2 && cleanDesc.length >= 5) { "Title and description are required." }

            val docRef = db.collection("catalog_projects").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "title" to cleanTitle,
                    "category" to category,
                    "description" to cleanDesc,
                    "difficulty" to difficulty,
                    "showcaseSection" to showcaseSection,
                    "demoFlag" to demoFlag,
                    "featuredFlag" to featuredFlag,
                    "updatedBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteProject(projectId: String): Result<Unit> {
        val path = "catalog_projects/$projectId"
        return try {
            requireUserId()
            db.collection("catalog_projects").document(projectId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- NOTIFICATIONS ---
    fun observeMyNotifications(uid: String): Flow<List<AppNotification>> =
        db.collection("notifications")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "notifications", uid)

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val path = "notifications/$notificationId"
        return try {
            requireUserId()
            db.collection("notifications").document(notificationId)
                .update("readFlag", true).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSendNotification(recipientUid: String, title: String, body: String): Result<Unit> {
        var path = "notifications"
        return try {
            requireUserId()
            val cleanUid = recipientUid.trim()
            val cleanTitle = title.trim().take(140)
            val cleanBody = body.trim().take(600)
            require(cleanUid.isNotEmpty() && cleanTitle.isNotEmpty() && cleanBody.isNotEmpty()) {
                "Recipient UID, title, and message are required."
            }
            val docRef = db.collection("notifications").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to cleanUid,
                    "title" to cleanTitle,
                    "body" to cleanBody,
                    "readFlag" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- APP SETTINGS ---
    fun observeAppSettings(uid: String): Flow<AppSetting?> =
        db.collection("app_settings").document("global")
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(AppSetting::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.GET, "app_settings/global", uid)

    suspend fun adminSaveAppSettings(
        announcement: String,
        businessHours: String,
        whatsappNote: String,
    ): Result<Unit> {
        val path = "app_settings/global"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("app_settings").document("global")
            val payload = mapOf(
                "announcement" to announcement.trim().take(400),
                "businessHours" to businessHours.trim().take(160),
                "whatsappNote" to whatsappNote.trim().take(200),
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- AI CHAT PERSISTENCE ---
    fun observeAiMessages(uid: String): Flow<List<AiChatMessage>> = flow {
        val safeUid = uid.ifBlank { return@flow }
        emitAll(
            db.collection("ai_conversations").document(safeUid).collection("messages")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AiChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, "ai_conversations/$safeUid/messages", safeUid)
        )
    }

    suspend fun saveAiMessage(role: String, text: String): Result<Unit> {
        var path = "ai_conversations/messages"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("ai_conversations").document(uid).collection("messages").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "role" to role,
                    "text" to text.trim().take(4000),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearAiHistory(messageIds: List<String>): Result<Unit> {
        return try {
            val uid = requireUserId()
            val col = db.collection("ai_conversations").document(uid).collection("messages")
            messageIds.forEach { id ->
                if (id.isNotBlank()) col.document(id).delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "ai_conversations/messages")
            Result.failure(e)
        }
    }
}
