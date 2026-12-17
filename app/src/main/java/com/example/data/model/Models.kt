package com.example.data.model

data class UserProfile(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val preferredLanguage: String = "my",
    val photoUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isAdmin: Boolean = false
)

data class CropGuide(
    val id: String = "",
    val nameMy: String = "",
    val namePao: String = "",
    val category: String = "",
    val description: String = "",
    val suitableConditions: String = "",
    val soilPreparation: String = "",
    val plantingGuide: String = "",
    val waterManagement: String = "",
    val fertilizerGuidance: String = "",
    val pestAndDisease: String = "",
    val harvestGuide: String = "",
    val imageUrl: String = "",
    val published: Boolean = true
)

data class MarketPrice(
    val id: String = "",
    val cropName: String = "",
    val price: Long = 0,
    val unit: String = "ပိဿာ",
    val marketName: String = "အောင်ပန်းကုန်စည်ဒိုင်",
    val submittedBy: String = "",
    val submittedByName: String = "",
    val verified: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val previousPrice: Long = 0
)

data class FarmRecord(
    val id: String = "",
    val ownerUid: String = "",
    val farmName: String = "",
    val cropName: String = "",
    val plantingDate: String = "",
    val harvestDate: String = "",
    val township: String = "တောင်ကြီး",
    val expenses: Long = 0,
    val harvestQuantity: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class CommunityPost(
    val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val text: String = "",
    val imageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val isLikedByMe: Boolean = false
)

data class PostComment(
    val id: String = "",
    val postId: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val text: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class Announcement(
    val id: String = "",
    val title: String = "",
    val titlePao: String = "",
    val body: String = "",
    val bodyPao: String = "",
    val published: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

data class PlantHealthAnalysis(
    val plantType: String = "",
    val issueName: String = "",
    val issueNameBurmese: String = "",
    val issueNamePao: String = "",
    val confidencePercent: Int = 0,
    val descriptionBurmese: String = "",
    val descriptionPao: String = "",
    val safeTreatmentsBurmese: List<String> = emptyList(),
    val safeTreatmentsPao: List<String> = emptyList(),
    val organicPreventions: List<String> = emptyList(),
    val isSevere: Boolean = false
)

data class ChatMessage(
    val id: String = "",
    val text: String = "",
    val isUser: Boolean = false,
    val imageBase64: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class AiChatSession(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val lastMessage: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
