package com.example.data.repository

import android.content.Context
import com.example.data.model.CommunityPost
import com.example.data.model.PostComment
import com.example.data.remote.FirebaseHelper
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class CommunityRepository(private val context: Context) {

    private val initialPosts = listOf(
        CommunityPost(
            id = "post_1",
            authorUid = "farmer_khun_pao",
            authorName = "ခွန်စိုးမောင် (ပင်လောင်း)",
            text = "ဒီနှစ် ပင်လောင်းဘက်မှာ လက်ဖက်ရွှေညွန့် အထွက်ကောင်းပါတယ် ခင်ဗျာ။ သဘာဝဆွေးမြေ သုံးတာ သိသိသာသာ အပင်သန်ပြီး အရွက်စိမ်းလန်းပါတယ်။ မိတ်ဆွေတောင်သူများလည်း သဘာဝမြေဆွေး များများကျွေးကြပါ။",
            imageUrl = "",
            createdAt = System.currentTimeMillis() - 7200000,
            likesCount = 24,
            commentsCount = 5,
            isLikedByMe = false
        ),
        CommunityPost(
            id = "post_2",
            authorUid = "farmer_nang_kham",
            authorName = "နန်းခမ်းအေး (အောင်ပန်း)",
            text = "အောင်ပန်း ပွဲရုံတန်းမှာ အာလူး S1 ဈေး တစ်ပိဿာ ၃၈၀၀ ကျပ်ထိ တက်လာပါပြီ။ တူးဖော်ပြီး သိုလှောင်ထားတဲ့ တောင်သူကြီးများ အဆင်ပြေကြပါစေ။ ဈေးကွက်အခြေအနေ ပုံမှန်စောင့်ကြည့်ကြပါနော်။",
            imageUrl = "",
            createdAt = System.currentTimeMillis() - 18000000,
            likesCount = 42,
            commentsCount = 8,
            isLikedByMe = true
        ),
        CommunityPost(
            id = "post_3",
            authorUid = "farmer_u_aung",
            authorName = "ဦးအောင်သန်း (ဟိုပုံး)",
            text = "စီပီပြောင်းခင်းထဲ ငမြှောင်တောင်ပိုး စကျနေလို့ တမာရည်နဲ့ ပြာရေရောဖျန်းတာ အောင်မြင်ပါတယ်ဗျာ။ အန္တရာယ်များတဲ့ ဓာတုဆေးတွေ မလိုဘဲ အချိန်မီ ကာကွယ်နိုင်ခဲ့ပါတယ်။",
            imageUrl = "",
            createdAt = System.currentTimeMillis() - 36000000,
            likesCount = 31,
            commentsCount = 3,
            isLikedByMe = false
        )
    )

    private val _posts = MutableStateFlow<List<CommunityPost>>(initialPosts)
    val posts: Flow<List<CommunityPost>> = _posts.asStateFlow()

    private val _commentsMap = MutableStateFlow<Map<String, List<PostComment>>>(
        mapOf(
            "post_1" to listOf(
                PostComment(
                    id = "c1",
                    postId = "post_1",
                    authorUid = "f_1",
                    authorName = "ခွန်ထွန်း",
                    text = "သဘာဝမြေဆွေး လုပ်နည်းလေး မျှဝေပေးပါဦး အစ်ကို။",
                    createdAt = System.currentTimeMillis() - 3600000
                ),
                PostComment(
                    id = "c2",
                    postId = "post_1",
                    authorUid = "farmer_khun_pao",
                    authorName = "ခွန်စိုးမောင်",
                    text = "နွားချေးဆွေး ၃ ဆ၊ ဖွဲပြာ ၁ ဆ၊ သစ်ရွက်ကြွေ ၁ ဆ ရောစပ်ပြီး EM ရေဖျန်းပြီး ၁ လ နှပ်ထားတာပါခင်ဗျာ။",
                    createdAt = System.currentTimeMillis() - 1800000
                )
            )
        )
    )

    init {
        fetchRemotePosts()
    }

    private fun fetchRemotePosts() {
        val db: FirebaseFirestore? = FirebaseHelper.getFirestore(context)
        if (db != null) {
            db.collection("community_posts")
                .orderBy("createdAt")
                .addSnapshotListener { snapshot: QuerySnapshot?, error: FirebaseFirestoreException? ->
                    if (error == null && snapshot != null && !snapshot.isEmpty) {
                        val remote = snapshot.documents.mapNotNull { doc: DocumentSnapshot ->
                            doc.toObject(CommunityPost::class.java)?.copy(id = doc.id)
                        }
                        if (remote.isNotEmpty()) {
                            _posts.value = remote
                        }
                    }
                }
        }
    }

    suspend fun createPost(text: String, imageUrl: String, authorUid: String, authorName: String): Result<CommunityPost> {
        val post = CommunityPost(
            id = "post_" + UUID.randomUUID().toString().take(8),
            authorUid = authorUid,
            authorName = authorName.ifBlank { "တောင်သူ" },
            text = text,
            imageUrl = imageUrl,
            createdAt = System.currentTimeMillis(),
            likesCount = 0,
            commentsCount = 0,
            isLikedByMe = false
        )

        val db: FirebaseFirestore? = FirebaseHelper.getFirestore(context)
        if (db != null) {
            try {
                db.collection("community_posts").document(post.id).set(post)
            } catch (e: Exception) {
                // keep local
            }
        }

        _posts.value = listOf(post) + _posts.value
        return Result.success(post)
    }

    fun toggleLike(postId: String) {
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) {
                val newLiked = !post.isLikedByMe
                val newCount = if (newLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
                val updated = post.copy(isLikedByMe = newLiked, likesCount = newCount)
                val db: FirebaseFirestore? = FirebaseHelper.getFirestore(context)
                db?.collection("community_posts")?.document(postId)?.update("likesCount", newCount)
                updated
            } else post
        }
    }

    fun getComments(postId: String): List<PostComment> {
        return _commentsMap.value[postId] ?: emptyList()
    }

    suspend fun addComment(postId: String, text: String, authorUid: String, authorName: String): Result<PostComment> {
        val comment = PostComment(
            id = "comm_" + UUID.randomUUID().toString().take(8),
            postId = postId,
            authorUid = authorUid,
            authorName = authorName.ifBlank { "တောင်သူ" },
            text = text,
            createdAt = System.currentTimeMillis()
        )

        val currentComments = _commentsMap.value[postId] ?: emptyList()
        _commentsMap.value = _commentsMap.value + (postId to (currentComments + comment))

        // Update comment count on post
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) {
                val newCount = post.commentsCount + 1
                val db: FirebaseFirestore? = FirebaseHelper.getFirestore(context)
                db?.collection("community_posts")?.document(postId)?.update("commentsCount", newCount)
                post.copy(commentsCount = newCount)
            } else post
        }

        return Result.success(comment)
    }

    fun deletePost(postId: String, currentUid: String, isAdmin: Boolean): Result<Unit> {
        _posts.value = _posts.value.filterNot { it.id == postId }
        val db: FirebaseFirestore? = FirebaseHelper.getFirestore(context)
        db?.collection("community_posts")?.document(postId)?.delete()
        return Result.success(Unit)
    }
}
