package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val city: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class EnquiryRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val contactPhone: String = "",
    val enquiryType: String = "SERVICE",
    val itemTitle: String = "",
    val preferredMode: String = "FLEXIBLE",
    val message: String = "",
    val budgetNote: String = "",
    val status: String = "NEW",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SavedBookmark(
    @DocumentId val id: String = "",
    val itemKey: String = "",
    val category: String = "SERVICE",
    val title: String = "",
    val subtitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CatalogCourse(
    @DocumentId val id: String = "",
    val courseKey: String = "",
    val title: String = "",
    val summary: String = "",
    val modes: String = "Online & Offline",
    val feeNote: String = "Contact us for current fee",
    val durationNote: String = "Configurable batch schedule",
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CatalogProject(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "AI_ROBOTICS",
    val description: String = "",
    val difficulty: String = "CUSTOM",
    val showcaseSection: String = "PORTFOLIO",
    val demoFlag: Boolean = true,
    val featuredFlag: Boolean = false,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppSetting(
    @DocumentId val id: String = "",
    val announcement: String = "",
    val businessHours: String = "",
    val whatsappNote: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AiChatMessage(
    @DocumentId val id: String = "",
    val role: String = "USER",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)
