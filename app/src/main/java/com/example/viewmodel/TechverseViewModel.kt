package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AkAiAssistant
import com.example.data.AiChatMessage
import com.example.data.AkMediaRepository
import com.example.data.AppNotification
import com.example.data.AppSetting
import com.example.data.CatalogCourse
import com.example.data.CatalogProject
import com.example.data.EnquiryRecord
import com.example.data.SavedBookmark
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.firebase.friendlyFirestoreMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Thinking : AiStreamState
    data class Streaming(val partialText: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

class TechverseViewModel(
    private val repository: AkMediaRepository,
    val currentUserId: String,
    val userEmail: String,
    val userDisplayName: String,
    val userEmailVerified: Boolean,
    private val aiAssistant: AkAiAssistant = AkAiAssistant(),
) : ViewModel() {

    private companion object {
        const val TAG = "TechverseVM"
        const val STOP_TIMEOUT_MS = 5_000L
    }

    private fun <T> Flow<T>.toUiState(errorFallback: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Stream error: $errorFallback", root)
                emit(UiState.Error(friendlyFirestoreMessage(root, errorFallback)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading,
            )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiState("Unable to load profile.")

    val myEnquiries: StateFlow<UiState<List<EnquiryRecord>>> =
        repository.observeMyEnquiries(currentUserId).toUiState("Unable to load your enquiries.")

    val bookmarks: StateFlow<UiState<List<SavedBookmark>>> =
        repository.observeBookmarks(currentUserId).toUiState("Unable to load saved items.")

    val catalogCourses: StateFlow<UiState<List<CatalogCourse>>> =
        repository.observeCourses(currentUserId).toUiState("Unable to load course updates.")

    val catalogProjects: StateFlow<UiState<List<CatalogProject>>> =
        repository.observeCatalogProjects(currentUserId).toUiState("Unable to load projects.")

    val myNotifications: StateFlow<UiState<List<AppNotification>>> =
        repository.observeMyNotifications(currentUserId).toUiState("Unable to load notifications.")

    val appSettings: StateFlow<UiState<AppSetting?>> =
        repository.observeAppSettings(currentUserId).toUiState("Unable to load settings.")

    val aiMessages: StateFlow<UiState<List<AiChatMessage>>> =
        repository.observeAiMessages(currentUserId).toUiState("Unable to load AI conversation.")

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _adminEnquiries = MutableStateFlow<UiState<List<EnquiryRecord>>>(UiState.Loading)
    val adminEnquiries: StateFlow<UiState<List<EnquiryRecord>>> = _adminEnquiries.asStateFlow()

    private val _aiStreamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val aiStreamState: StateFlow<AiStreamState> = _aiStreamState.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _prefilledEnquiryType = MutableStateFlow("SERVICE")
    val prefilledEnquiryType: StateFlow<String> = _prefilledEnquiryType.asStateFlow()

    private val _prefilledEnquiryTitle = MutableStateFlow("Video Editing")
    val prefilledEnquiryTitle: StateFlow<String> = _prefilledEnquiryTitle.asStateFlow()

    private val _prefilledEnquiryMode = MutableStateFlow("FLEXIBLE")
    val prefilledEnquiryMode: StateFlow<String> = _prefilledEnquiryMode.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            // Ensure profile doc exists cleanly on first sign-in
            repository.upsertUserProfile(
                displayName = userDisplayName.ifBlank { userEmail.substringBefore("@").ifBlank { "Member" } },
                email = userEmail.ifBlank { "member@akmediatech.local" },
                phone = "",
                city = "",
            )
        }
        viewModelScope.launch {
            val admin = repository.checkIsAdmin(currentUserId, userEmail, userEmailVerified)
            _isAdmin.value = admin
            if (admin) {
                observeAdminEnquiries()
            }
        }
    }

    private fun observeAdminEnquiries() {
        viewModelScope.launch {
            repository.observeAllEnquiriesForAdmin(currentUserId)
                .map<List<EnquiryRecord>, UiState<List<EnquiryRecord>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(UiState.Error(friendlyFirestoreMessage(firestoreError ?: error, "Unable to load admin enquiries.")))
                }
                .collect { _adminEnquiries.value = it }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun setEnquiryPrefill(type: String, title: String, mode: String = "FLEXIBLE") {
        _prefilledEnquiryType.value = type
        _prefilledEnquiryTitle.value = title
        _prefilledEnquiryMode.value = mode
    }

    fun saveProfile(displayName: String, phone: String, city: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.upsertUserProfile(displayName, userEmail, phone, city)
            _isBusy.value = false
            _feedbackMessage.value = result.fold(
                onSuccess = { "Profile updated." },
                onFailure = { friendlyFirestoreMessage(it, "Could not update profile.") }
            )
        }
    }

    fun toggleBookmark(itemKey: String, category: String, title: String, subtitle: String) {
        val currentList = (bookmarks.value as? UiState.Success)?.data.orEmpty()
        val safeKey = itemKey.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(120)
        val isSaved = currentList.any { it.itemKey == safeKey }
        viewModelScope.launch {
            val res = repository.toggleBookmark(safeKey, category, title, subtitle, isSaved)
            _feedbackMessage.value = res.fold(
                onSuccess = { added -> if (added) "Saved to bookmarks." else "Removed from bookmarks." },
                onFailure = { friendlyFirestoreMessage(it, "Unable to update bookmark.") }
            )
        }
    }

    fun submitEnquiry(
        customerName: String,
        contactPhone: String,
        enquiryType: String,
        itemTitle: String,
        preferredMode: String,
        message: String,
        budgetNote: String,
        onSubmitted: () -> Unit = {},
    ) {
        if (message.trim().length < 5) {
            _feedbackMessage.value = "Please enter at least 5 characters in your message."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitEnquiry(
                customerName = customerName,
                customerEmail = userEmail,
                contactPhone = contactPhone,
                enquiryType = enquiryType,
                itemTitle = itemTitle,
                preferredMode = preferredMode,
                message = message,
                budgetNote = budgetNote,
            )
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _feedbackMessage.value = "Enquiry submitted! Track status under My Enquiries."
                    onSubmitted()
                },
                onFailure = {
                    _feedbackMessage.value = friendlyFirestoreMessage(it, "Failed to submit enquiry.")
                }
            )
        }
    }

    fun updateMyEnquiry(
        enquiryId: String,
        message: String,
        preferredMode: String,
        contactPhone: String,
        budgetNote: String,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateMyEnquiryMessage(enquiryId, message, preferredMode, contactPhone, budgetNote)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = {
                    onDone()
                    "Enquiry updated."
                },
                onFailure = { friendlyFirestoreMessage(it, "Failed to update enquiry.") }
            )
        }
    }

    fun deleteEnquiry(enquiryId: String) {
        viewModelScope.launch {
            val res = repository.deleteEnquiry(enquiryId)
            _feedbackMessage.value = res.fold(
                onSuccess = { "Enquiry deleted." },
                onFailure = { friendlyFirestoreMessage(it, "Unable to delete enquiry.") }
            )
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    // --- ADMIN ACTIONS (Protected on backend by firestore.rules!) ---
    fun adminUpdateEnquiry(enquiryId: String, recipientUid: String, status: String, adminNote: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminUpdateEnquiry(enquiryId, status, adminNote)
            if (res.isSuccess && recipientUid.isNotBlank()) {
                repository.adminSendNotification(
                    recipientUid = recipientUid,
                    title = "Enquiry Status: ${status.replace('_', ' ')}",
                    body = adminNote.ifBlank { "Your enquiry status was updated to ${status.replace('_', ' ')}." }
                )
            }
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "Enquiry updated & customer notified." },
                onFailure = { friendlyFirestoreMessage(it, "Admin update failed.") }
            )
        }
    }

    fun adminSaveCourse(
        courseKey: String,
        title: String,
        summary: String,
        modes: String,
        feeNote: String,
        durationNote: String,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminUpsertCourse(courseKey, title, summary, modes, feeNote, durationNote)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "Course configuration saved." },
                onFailure = { friendlyFirestoreMessage(it, "Failed to save course.") }
            )
        }
    }

    fun adminAddProject(
        title: String,
        category: String,
        description: String,
        difficulty: String,
        showcaseSection: String,
        demoFlag: Boolean,
        featuredFlag: Boolean,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminAddProject(
                title, category, description, difficulty, showcaseSection, demoFlag, featuredFlag
            )
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = {
                    onDone()
                    "Project published."
                },
                onFailure = { friendlyFirestoreMessage(it, "Failed to publish project.") }
            )
        }
    }

    fun adminDeleteProject(projectId: String) {
        viewModelScope.launch {
            val res = repository.adminDeleteProject(projectId)
            _feedbackMessage.value = res.fold(
                onSuccess = { "Project removed." },
                onFailure = { friendlyFirestoreMessage(it, "Failed to remove project.") }
            )
        }
    }

    fun adminSaveSettings(announcement: String, businessHours: String, whatsappNote: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminSaveAppSettings(announcement, businessHours, whatsappNote)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "App settings updated." },
                onFailure = { friendlyFirestoreMessage(it, "Failed to save settings.") }
            )
        }
    }

    // --- GEMINI AI ASSISTANT (Firebase AI Logic) ---
    fun sendAiPrompt(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return
        if (_aiStreamState.value is AiStreamState.Thinking || _aiStreamState.value is AiStreamState.Streaming) return

        val existingHistory = (aiMessages.value as? UiState.Success)?.data
            ?.map { it.role to it.text }
            .orEmpty()

        viewModelScope.launch {
            _aiStreamState.value = AiStreamState.Thinking
            // Save user message immediately to Firestore
            repository.saveAiMessage("USER", clean)
            try {
                val reply = aiAssistant.streamReply(
                    historyPairs = existingHistory,
                    userMessage = clean,
                    onPartial = { partial ->
                        _aiStreamState.value = AiStreamState.Streaming(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    repository.saveAiMessage("MODEL", reply)
                    _aiStreamState.value = AiStreamState.Idle
                } else {
                    _aiStreamState.value = AiStreamState.Error("Assistant returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI assistant timed out", e)
                _aiStreamState.value = AiStreamState.Error("AI request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI assistant failed", e)
                _aiStreamState.value = AiStreamState.Error(
                    e.localizedMessage ?: "AI assistant failed. Please check your connection and try again."
                )
            }
        }
    }

    fun dismissAiError() {
        _aiStreamState.value = AiStreamState.Idle
    }

    fun clearAiConversation() {
        val ids = (aiMessages.value as? UiState.Success)?.data?.map { it.id }.orEmpty()
        viewModelScope.launch {
            val res = repository.clearAiHistory(ids)
            _feedbackMessage.value = res.fold(
                onSuccess = { "Conversation cleared." },
                onFailure = { friendlyFirestoreMessage(it, "Could not clear conversation.") }
            )
        }
    }
}
