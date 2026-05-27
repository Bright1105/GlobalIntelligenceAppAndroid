package global.app.globalintelligence.service.firebase

import android.net.Uri
import android.util.Log
import androidx.compose.animation.core.snap
import com.google.firebase.auth.EmailAuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import global.app.globalintelligence.model.UserProfile
import kotlinx.coroutines.tasks.await
import androidx.core.net.toUri
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import global.app.globalintelligence.model.Comment
import global.app.globalintelligence.model.NewCategory
import global.app.globalintelligence.model.Post
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map


sealed class AuthResult {
    object Success : AuthResult()
    data class Error(val message: String) : AuthResult()
}

interface AccountService {
    suspend fun signIn(email: String, password: String): AuthResult
    suspend fun signUp(email: String, password: String): AuthResult
    fun signOut(): AuthResult
    val currentUser: FirebaseUser?
    val userCreationTimestamp: Long?
    suspend fun signInWithGoogle(idToken: String): AuthResult

    suspend fun createUserProfile(userProfile: UserProfile, selectedImageUri: Uri?) : AuthResult
    suspend fun getUserProfile() : UserProfile

    suspend fun createPost(post: Post, selectedImageUri: Uri?) : AuthResult
    fun getPosts() : Flow<List<Post>>

    fun getUserPosts(userId: String): Flow<List<Post>>
    suspend fun getUserProfileById(userId: String): UserProfile
    fun getUserPostById(postId: String): Flow<Post?>


    suspend fun saveCategory(category: NewCategory)
    fun getCategories(): Flow<List<NewCategory>>

    suspend fun uploadProfileImage(uri: Uri): String
    suspend fun changePassword(currentPassword: String, newPassword: String): AuthResult
    suspend fun deleteAccount(): AuthResult

    suspend fun toggleLike(postId: String): AuthResult
    suspend fun addComment(postId: String, text: String, parentCommentId: String): AuthResult
    suspend fun toggleCommentLike(commentId: String): AuthResult
    fun getComments(postId: String): Flow<List<Comment>>

    fun getLikedPosts(userId: String): Flow<List<Post>>
}

class AccountServiceImpl(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val firebaseStorage: FirebaseStorage
) : AccountService {

    override val currentUser: FirebaseUser?
        get() = auth.currentUser

    override val userCreationTimestamp: Long?
        get() = auth.currentUser?.metadata?.creationTimestamp

    override suspend fun signIn(
        email: String,
        password: String
    ): AuthResult {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()

            if (result.user?.isEmailVerified == false) {
                result.user?.sendEmailVerification()?.await()
                AuthResult.Error("Please verify your email. A link has been sent.")
            } else {
                AuthResult.Success
            }
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Authentication failed")
        }
    }

    override suspend fun signInWithGoogle(idToken: String): AuthResult {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(credential).await()
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Google Sign-in Failed")
        }
    }

    override suspend fun signUp(
        email: String,
        password: String
    ): AuthResult {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user?.sendEmailVerification()?.await()
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Registration Failed")
        }
    }

    override fun signOut(): AuthResult {
        return try {
            auth.signOut()
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "log out failed")
        }
    }

    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String
    ): AuthResult {
        val user = auth.currentUser ?: return AuthResult.Error("Not logged in")
        val email = user.email ?: return AuthResult.Error("Email not fount")

        return try {
            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential).await()

            user.updatePassword(newPassword).await()
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Password changed failed")
        }
    }


    override suspend fun deleteAccount(): AuthResult {
        val user = auth.currentUser ?: return AuthResult.Error("Not logged in")
        val userId = user.uid
        return try {
            firestore.collection(USER_PROFILE).document(userId).delete().await()

            try {
                firebaseStorage.reference.child("$USER_IMAGE/$userId.jpg").delete().await()
            } catch (e: Exception) { }

            user.delete().await()
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error("Authentication required: Please log in again to delete your account.")
        }
    }

    override suspend fun createUserProfile(userProfile: UserProfile, selectedImageUri: Uri?) : AuthResult {
        val user = currentUser ?: return AuthResult.Error("User not authenticated")

        return try {
            var profile = userProfile.copy(
                id = user.uid,
                info = userProfile.info.copy(
                    dateJoined = userCreationTimestamp ?: 0L
                ),
                contact = userProfile.contact.copy(
                    email = user.email ?: ""
                )
            )
            if (selectedImageUri != null) {
                val imageUrl = uploadProfileImage(selectedImageUri)
                profile = profile.copy(
                    info = profile.info.copy(
                        profileImageUri = imageUrl
                    )
                )
            }

            firestore.collection(USER_PROFILE)
                .document(user.uid)
                .set(profile)
                .await()
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Failed to create user profile")
            throw e
        }

    }

    override suspend fun saveCategory(category: NewCategory) {
        val userProfile = getUserProfile()
        val categoryId = category.newCategory.trim()

        val categoryToSave = category.copy(
            categoryId = categoryId,
            newCategory = category.newCategory,
            author = userProfile.info.username
        )

        firestore.collection("categories")
            .document(categoryId)
            .set(categoryToSave)
            .await()
    }


    override fun getCategories(): Flow<List<NewCategory>> {
        return firestore.collection("categories")
            .snapshots()
            .map { snapshots -> snapshots.toObjects(NewCategory::class.java) }
    }

    override suspend fun createPost(
        post: Post,
        selectedImageUri: Uri?
    ): AuthResult {
        val user = currentUser ?: return AuthResult.Error("User not authenticated")

        return try {
            val userProfile = getUserProfile()

            val postRef = firestore.collection(POSTS).document()
            val postId = postRef.id

            var imageUrl: String? = null
            if (selectedImageUri != null) {
                val storageRef = firebaseStorage.reference.child("$POST_IMAGE/$postId.jpg")
                storageRef.putFile(selectedImageUri).await()
                imageUrl = storageRef.downloadUrl.await().toString()
            }

            val finalPost = post.copy(
                postId = postId,
                userId = user.uid,
                userName = userProfile.info.username,
                userFullName = userProfile.info.fullName,
                userProfilePic = userProfile.info.profileImageUri,
                imageUrl = imageUrl,
                timestamp = System.currentTimeMillis()
            )

            postRef.set(finalPost).await()
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Failed to create post")
        }
    }

    override fun getPosts(): Flow<List<Post>> {
        return firestore.collection(POSTS)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshots ->
                snapshots.toObjects(Post::class.java)
            }
    }

    override fun getUserPostById(postId: String): Flow<Post?> {
        return firestore.collection(POSTS)
            .document(postId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(Post::class.java)
            }
    }

    override suspend fun getUserProfileById(userId: String): UserProfile {
        return try {
            val snapshot = firestore.collection(USER_PROFILE)
                .document(userId)
                .get()
                .await()
            snapshot.toObject(UserProfile::class.java) ?: UserProfile()
        } catch (e: Exception) {
            UserProfile()
        }
    }

    override fun getUserPosts(userId: String): Flow<List<Post>> {
        return firestore.collection(POSTS)
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Post::class.java)
            }
            .catch { e ->
                emit(emptyList())
                println("Error fetching user posts: ${e.message}")
            }
    }

    override suspend fun getUserProfile(): UserProfile {
        val user = currentUser ?: throw Exception("User not authenticated")

        return try {
            val snapshot = firestore.collection(USER_PROFILE)
                .document(user.uid)
                .get()
                .await()

            snapshot.toObject(UserProfile::class.java) ?: UserProfile()
        } catch (e: Exception) {
            Log.e("AccountService", "Error fetching profile", e)
            UserProfile()
        }
    }

    override suspend fun uploadProfileImage(uri: Uri): String {
        val userId = auth.currentUser?.uid ?: throw Exception("User not logged in")

        return try {
            val storageRef = firebaseStorage.reference.child("$USER_IMAGE/$userId.jpg")
            storageRef.putFile(uri).await()

            val downloadUrl = storageRef.downloadUrl.await().toString()
            downloadUrl
        } catch (e: Exception) {
            throw Exception("Failed to upload image: ${e.localizedMessage}")
        }
    }

    override suspend fun toggleCommentLike(commentId: String): AuthResult {
        val userId = currentUser?.uid ?: return AuthResult.Error("Login required")
        val commentRef = firestore.collection(COMMENTS).document(commentId)

        return try {
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(commentRef)
                if (!snapshot.exists()) throw Exception("Comment not found")

                val likedBy = snapshot.get("likedBy") as? List<String> ?: emptyList()

                if (likedBy.contains(userId)) {
                    // Unlike logic
                    transaction.update(commentRef, "likedBy", likedBy - userId)
                    transaction.update(commentRef, "likesCount", (likedBy.size - 1).coerceAtLeast(0))
                } else {
                    // Like logic
                    transaction.update(commentRef, "likedBy", likedBy + userId)
                    transaction.update(commentRef, "likesCount", likedBy.size + 1)
                }
            }.await()
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Failed to update comment like")
        }
    }


    override suspend fun toggleLike(postId: String): AuthResult {
        val userId = currentUser?.uid ?: return AuthResult.Error("Login required")
        val postRef = firestore.collection(POSTS).document(postId)

        return try {
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(postRef)
                val likedBy = snapshot.get("likedBy") as? List<String> ?: emptyList()

                if (likedBy.contains(userId)) {
                    transaction.update(postRef, "likedBy", likedBy - userId)
                    transaction.update(postRef, "likesCount", (likedBy.size - 1).coerceAtLeast(0))
                } else {
                    transaction.update(postRef, "likedBy", likedBy + userId)
                    transaction.update(postRef, "likesCount", likedBy.size + 1)
                }
            }.await()
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Failed to update like")
        }
    }

    override suspend fun addComment(postId: String, text: String, parentCommentId: String): AuthResult {
        val user = currentUser ?: return AuthResult.Error("Not authenticated")
        val userProfile = getUserProfile()
        return try {
            val postRef = firestore.collection(POSTS).document(postId)
            val commentRef = firestore.collection(COMMENTS).document()

            val comment = Comment(
                commentId = commentRef.id,
                postId = postId,
                parentCommentId = parentCommentId,
                userId = user.uid,
                userName = userProfile.info.username,
                userProfilePic = userProfile.info.profileImageUri,
                text = text,
                timestamp = System.currentTimeMillis()
            )

            firestore.runTransaction { transaction ->

                val postSnapshot = transaction.get(postRef)
                if (!postSnapshot.exists()) {
                    throw Exception("Post no longer exists")
                }

                val currentCount = postSnapshot.getLong("commentsCount") ?: 0L

                transaction.set(commentRef, comment)

                transaction.update(postRef, "commentsCount", currentCount + 1)

                null
            }.await()
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Failed to add comment")
        }
    }

    override fun getComments(postId: String): Flow<List<Comment>> {
        return firestore.collection(COMMENTS)
            .whereEqualTo("postId", postId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshots -> snapshots.toObjects(Comment::class.java) }
    }

    override fun getLikedPosts(userId: String): Flow<List<Post>> {
        return firestore.collection(POSTS)
            .whereArrayContains("likedBy", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshots ->
                snapshots.toObjects(Post::class.java)
            }
            .catch { e ->
                emit(emptyList())
                Log.e("AccountService", "Error fetching liked posts", e)
            }
    }

    companion object {
        const val USER_PROFILE = "userProfile"
        const val USER_IMAGE = "user_image"
        const val POSTS = "posts"
        const val POST_IMAGE = "post_images"
        const val COMMENTS = "comments"
    }

}