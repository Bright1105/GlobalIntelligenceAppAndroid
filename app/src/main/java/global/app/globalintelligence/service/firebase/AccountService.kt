package global.app.globalintelligence.service.firebase

import android.net.Uri
import android.util.Log
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import global.app.globalintelligence.model.UserProfile
import kotlinx.coroutines.tasks.await
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.AggregateSource
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import global.app.globalintelligence.model.Comment
import global.app.globalintelligence.model.FollowerItem
import global.app.globalintelligence.model.NewCategory
import global.app.globalintelligence.model.Post
import global.app.globalintelligence.model.Reel
import global.app.globalintelligence.notification.AppNotification
import global.app.globalintelligence.notification.NotificationType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.util.UUID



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
    fun getUserProfileFlow() : Flow<UserProfile>
    suspend fun getUserProfile(): UserProfile

    suspend fun createPost(post: Post, selectedImageUri: Uri?) : AuthResult
    suspend fun getPostsPaginated(pageSize: Long, lastDocument: DocumentSnapshot?): Result<List<Pair<Post, DocumentSnapshot>>>

    suspend fun getUserPostsPaginated(userId: String, pageSize: Long, lastDocument: DocumentSnapshot?): Result<List<Pair<Post, DocumentSnapshot>>>
    suspend fun getUserProfileById(userId: String): UserProfile
    fun getUserPostById(postId: String): Flow<Post?>

    suspend fun getUserReelsPaginated(userId: String, pageSize: Long, lastDocument: DocumentSnapshot?): Result<List<Pair<Reel, DocumentSnapshot>>>


    suspend fun saveCategory(category: NewCategory)
    suspend fun getCategories(pageSize: Long, lastDocument: DocumentSnapshot?): Result<List<Pair<NewCategory, DocumentSnapshot>>>

    suspend fun uploadProfileImage(uri: Uri): String
    suspend fun changePassword(currentPassword: String, newPassword: String): AuthResult
    suspend fun deleteAccount(): AuthResult

    suspend fun toggleLike(postId: String): AuthResult
    suspend fun addComment(postId: String, text: String, parentCommentId: String): AuthResult
    suspend fun toggleCommentLike(commentId: String): AuthResult
    suspend fun getCommentPaginated(postId: String, pageSize: Long, lastDocument: DocumentSnapshot?): Result<List<Pair<Comment, DocumentSnapshot>>>

    suspend fun getLikedPosts(userId: String, pageSize: Long, lastDocument: DocumentSnapshot?): Result<List<Pair<Post, DocumentSnapshot>>>


    suspend fun toggleFollow(targetUserId: String): AuthResult
    suspend fun checkMutualFollow(targetUserId: String): Boolean


    suspend fun getFollowers(userId: String, pageSize: Long, lastDocument: DocumentSnapshot?): Result<List<Pair<FollowerItem, DocumentSnapshot?>>>
    suspend fun getFollowing(userId: String, pageSize: Long, lastDocument: DocumentSnapshot?): Result<List<Pair<FollowerItem, DocumentSnapshot?>>>



    suspend fun searchFollowers(userId: String, isFollowerTab: Boolean, query: String, pageSize: Long, lastDocument: DocumentSnapshot?): Result<List<Pair<FollowerItem, DocumentSnapshot>>>

    suspend fun getReelsPaginated(pageSize: Long, lastDocument: DocumentSnapshot?): Result<List<Pair<Reel, DocumentSnapshot>>>

    suspend fun uploadReel(videoUri: Uri, thumbnail: Uri, caption: String): AuthResult

    suspend fun toggleReelLike(reelId: String): AuthResult
    suspend fun addCommentReel(reelId: String, text: String, parentCommentId: String): AuthResult
    suspend fun getCommentReelPaginated(reelId: String, pageSize: Long, lastDocument: DocumentSnapshot?): Result<List<Pair<Comment, DocumentSnapshot>>>

    suspend fun getReelById(reelId: String): Reel?

    suspend fun getUserReelsCount(userId: String): Int
    suspend fun getUserPostsCount(userId: String): Int

    suspend fun updateFromToken(token: String)

    suspend fun sendNotification(notification: AppNotification)

    suspend fun getNotificationsPaginated( pageSize: Long, lastDocument: DocumentSnapshot? ): Result<List<Pair<AppNotification, DocumentSnapshot>>>

    fun getUnreadNotificationCount(): Flow<Int>

}

class AccountServiceImpl(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val firebaseStorage: FirebaseStorage,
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

    override suspend fun getPostsPaginated(
        pageSize: Long,
        lastDocument: DocumentSnapshot?
    ): Result<List<Pair<Post, DocumentSnapshot>>> {
        return try {
            var query = firestore.collection(POSTS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(pageSize)

            if (lastDocument != null) {
                query = query.startAfter(lastDocument)
            }

            val snapshot = query.get().await()
            val results = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Post::class.java)?.let { it to doc }
            }
            Result.success(results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun triggerNotification(
        toUserId: String,
        text: String,
        type: String,
        contentId: String = ""
    ) {
        val myId = currentUser?.uid ?: return
        if (myId == toUserId) return

        val myProfile = getUserProfile()

        val ref = firestore.collection(NOTIFICATION).document()
        val notification = AppNotification(
            id = ref.id,
            fromUserId = myId,
            fromUserName = myProfile.info.username,
            fromUserProfilePic = myProfile.info.profileImageUri,
            toUserId = toUserId,
            contentId = contentId,
            text = text,
            type = NotificationType.valueOf(type),
            timestamp = System.currentTimeMillis()
        )
        ref.set(notification)
    }

    override suspend fun toggleFollow(targetUserId: String): AuthResult {
        val myId = currentUser?.uid ?: return AuthResult.Error("Not authenticated")
        if (myId == targetUserId) return AuthResult.Error("Cannot follow yourself")

        val myRef = firestore.collection(USER_PROFILE).document(myId)
        val targetRef = firestore.collection(USER_PROFILE).document(targetUserId)


        val myFollowingRef = myRef.collection(FOLLOWING).document(targetUserId)
        val targetFollowerRef = targetRef.collection(FOLLOWERS).document(myId)

        var shouldNotify = false
        var myProfileSnapshot: UserProfile? = null

        return try {
            firestore.runTransaction { transaction ->
                val myProfile = transaction.get(myRef).toObject(UserProfile::class.java) ?: UserProfile()
                val targetProfile = transaction.get(targetRef).toObject(UserProfile::class.java) ?: UserProfile()
                myProfileSnapshot = myProfile

                val isFollowing = myProfile.followingIds.contains(targetUserId)

                if (isFollowing) {

                    transaction.update(myRef, "followingIds", myProfile.followingIds - targetUserId)
                    transaction.update(myRef, "stats.followingCount", (myProfile.stats.followingCount - 1).coerceAtLeast(0))

                    transaction.update(targetRef, "followerIds", targetProfile.followerIds - myId)
                    transaction.update(targetRef, "stats.followersCount", (targetProfile.stats.followersCount - 1).coerceAtLeast(0))

                    transaction.delete(myFollowingRef)
                    transaction.delete(targetFollowerRef)

                    if (targetProfile.followingIds.contains(myId)) {
                        val otherUserFollowingRef = targetRef.collection(FOLLOWING).document(myId)
                        transaction.update(otherUserFollowingRef, "mutual", false)
                    }
                } else {
                    shouldNotify = true

                    transaction.update(myRef, "followingIds", myProfile.followingIds + targetUserId)
                    transaction.update(myRef, "stats.followingCount", (myProfile.stats.followingCount + 1))

                    transaction.update(targetRef, "followerIds", targetProfile.followerIds + myId)
                    transaction.update(targetRef, "stats.followersCount", (targetProfile.stats.followersCount + 1))



                    val theyFollowMe = targetProfile.followingIds.contains(myId)

                    val followingData = FollowerItem(
                        userId = targetUserId,
                        username = targetProfile.info.username,
                        fullName = targetProfile.info.fullName,
                        profileImageUri = targetProfile.info.profileImageUri,
                        mutual = theyFollowMe,
                        bio = targetProfile.info.bio,
                        following = true
                    )

                    val followerData = FollowerItem(
                        userId = myId,
                        username = myProfile.info.username,
                        fullName = myProfile.info.fullName,
                        profileImageUri = myProfile.info.profileImageUri,
                        mutual = theyFollowMe,
                        bio = myProfile.info.bio,
                        following = theyFollowMe
                    )

                    transaction.set(myFollowingRef, followingData)
                    transaction.set(targetFollowerRef, followerData)


                    if (theyFollowMe) {
                        val otherUserFollowingMeRef = targetRef.collection(FOLLOWING).document(myId)
                        transaction.update(otherUserFollowingMeRef, "mutual", true)
                    }
                }

            }.await()


            if (shouldNotify && myProfileSnapshot != null) {
                sendNotification(
                    AppNotification(
                        type = NotificationType.FOLLOW,
                        fromUserId = myId,
                        fromUserName = myProfileSnapshot.info.username,
                        fromUserProfilePic = myProfileSnapshot.info.profileImageUri,
                        toUserId = targetUserId,
                        text = "started following you"
                    )
                )
            }
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Action failed")
        }
    }


    override suspend fun checkMutualFollow(targetUserId: String): Boolean {
        val myId = currentUser?.uid ?: return false
        return try {
            val myProfile = getUserProfile()
            val targetProfile = getUserProfileById(targetUserId)

            myProfile.followingIds.contains(targetUserId) &&
                    targetProfile.followingIds.contains(myId)
        } catch (e: Exception) { false }
    }

    override suspend fun searchFollowers(
        userId: String,
        isFollowerTab: Boolean,
        query: String,
        pageSize: Long,
        lastDocument: DocumentSnapshot?
    ): Result<List<Pair<FollowerItem, DocumentSnapshot>>> {
        return try {
            val collection = if (isFollowerTab) FOLLOWERS else FOLLOWING

            var firestoreQuery = firestore.collection(USER_PROFILE)
                .document(userId)
                .collection(collection)
                .orderBy("username")
                .startAt(query)
                .endAt(query + "\uf8ff")
                .limit(pageSize)

            if (lastDocument != null) firestoreQuery = firestoreQuery.startAfter(lastDocument)

            val snapshot = firestoreQuery.get().await()
            val results = snapshot.documents.mapNotNull { doc ->
                doc.toObject(FollowerItem::class.java)?.let { it to doc }
            }
            Result.success(results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getFollowers(userId: String, pageSize: Long, lastDocument: DocumentSnapshot?): Result<List<Pair<FollowerItem, DocumentSnapshot?>>> {
        return try {
            if (userId.isBlank()) return Result.failure(Exception("User ID cannot be empty"))
            var query = firestore.collection(USER_PROFILE)
                .document(userId)
                .collection(FOLLOWERS)
                .orderBy("username", Query.Direction.ASCENDING)
                .limit(pageSize)

            if (lastDocument != null) {
                query = query.startAfter(lastDocument)
            }

            val snapshot = query.get().await()

            val results = snapshot.documents.mapNotNull { doc ->
                doc.toObject(FollowerItem::class.java)?.let { it to doc }
            }

            Result.success(results)
        } catch (e: Exception) {
            Log.e("AccountService", "Error fetching followers", e)
            Result.failure(e)
        }
    }

    override suspend fun getFollowing(userId: String, pageSize: Long, lastDocument: DocumentSnapshot?): Result<List<Pair<FollowerItem, DocumentSnapshot?>>> {
        return try {
            if (userId.isBlank()) return Result.failure(Exception("User ID cannot be empty"))
            var query = firestore.collection(USER_PROFILE)
                .document(userId)
                .collection(FOLLOWING)
                .orderBy("username", Query.Direction.ASCENDING)
                .limit(pageSize)

            if (lastDocument != null) {
                query = query.startAfter(lastDocument)
            }

            val snapshot = query.get().await()

            val results = snapshot.documents.mapNotNull { doc ->
                doc.toObject(FollowerItem::class.java)?.let { it to doc }
            }

            Result.success(results)
        } catch (e: Exception) {
            Log.e("AccountService", "Error fetching followers", e)
            Result.failure(e)
        }
    }

    override suspend fun getCategories(
        pageSize: Long,
        lastDocument: DocumentSnapshot?
    ): Result<List<Pair<NewCategory, DocumentSnapshot>>> {
        return try {
            var query = firestore.collection(NEWCATEGORY)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(pageSize)

            if (lastDocument != null) {
                query = query.startAfter(lastDocument)
            }

            val snapshot = query.get().await()
            val results = snapshot.documents.mapNotNull { doc ->
                doc.toObject(NewCategory::class.java)?.let { it to doc }
            }
            Result.success(results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    override suspend fun getCommentPaginated(
        postId: String,
        pageSize: Long,
        lastDocument: DocumentSnapshot?
    ): Result<List<Pair<Comment, DocumentSnapshot>>> {
       return try {
           var query = firestore.collection(COMMENTS).whereEqualTo("postId", postId)
               .orderBy("timestamp", Query.Direction.DESCENDING)
               .limit(pageSize)

           if (lastDocument != null) {
               query = query.startAfter(lastDocument)
           }

           val snapshot = query.get().await()
           val results = snapshot.documents.mapNotNull { doc ->
               doc.toObject(Comment::class.java)?.let { it to doc }
           }
           Result.success(results)
       } catch (e: Exception) {
           Result.failure(e)
       }
    }

    override suspend fun getUserPostsPaginated(
        userId: String,
        pageSize: Long,
        lastDocument: DocumentSnapshot?
    ): Result<List<Pair<Post, DocumentSnapshot>>> {
        return try {
            var query = firestore.collection(POSTS).whereEqualTo("userId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(pageSize)

            if (lastDocument != null) {
                query = query.startAfter(lastDocument)
            }

            val snapshot = query.get().await()
            val results = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Post::class.java)?.let { it to doc }
            }
            Result.success(results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserReelsPaginated(
        userId: String,
        pageSize: Long,
        lastDocument: DocumentSnapshot?
    ): Result<List<Pair<Reel, DocumentSnapshot>>> {
        return try {
            var query = firestore.collection(REELS).whereEqualTo("userId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(pageSize)

            if (lastDocument != null) {
                query = query.startAfter(lastDocument)
            }

            val snapshot = query.get().await()
            val results = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Reel::class.java)?.let { it to doc }
            }
            Result.success(results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getLikedPosts(
        userId: String,
        pageSize: Long,
        lastDocument: DocumentSnapshot?
    ): Result<List<Pair<Post, DocumentSnapshot>>> {
        return try {
            var query = firestore.collection(POSTS)
                .whereArrayContains("likedBy", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(pageSize)


            if (lastDocument != null) {
                query = query.startAfter(lastDocument)
            }

            val snapshot = query.get().await()
            val results = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Post::class.java)?.let { it to doc }
            }
            Result.success(results)
        } catch (e: Exception) {
            Result.failure(e)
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


    override fun getUserProfileFlow(): Flow<UserProfile> {
        val user = currentUser?.uid ?: return emptyFlow()
        return firestore.collection(USER_PROFILE).document(user)
            .snapshots()
            .map { it.toObject(UserProfile::class.java) ?: UserProfile() }

    }

    override suspend fun getUserProfile(): UserProfile {
        val user = currentUser?.uid ?: return UserProfile()
        return try {
            val snapshot = firestore.collection(USER_PROFILE).document(user).get().await()
            snapshot.toObject(UserProfile::class.java) ?: UserProfile()
        } catch (e: Exception) {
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
        var shouldNotify = false
        var postOwnerId = ""

        return try {
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(commentRef)
                postOwnerId = snapshot.getString("userId") ?: ""
                if (!snapshot.exists()) throw Exception("Comment not found")

                val likedBy = snapshot.get("likedBy") as? List<String> ?: emptyList()

                if (likedBy.contains(userId)) {
                    // Unlike logic
                    transaction.update(commentRef, "likedBy", likedBy - userId)
                    transaction.update(commentRef, "likesCount", (likedBy.size - 1).coerceAtLeast(0))
                } else {
                    // Like logic
                    shouldNotify = true
                    transaction.update(commentRef, "likedBy", likedBy + userId)
                    transaction.update(commentRef, "likesCount", likedBy.size + 1)
                }
            }.await()

            if (shouldNotify) {
                val myProfile = getUserProfile()
                sendNotification(AppNotification(
                    type = NotificationType.LIKE_POST,
                    fromUserId = userId,
                    fromUserName = myProfile.info.username,
                    fromUserProfilePic = myProfile.info.profileImageUri,
                    toUserId = postOwnerId,
                    contentId = commentId,
                    text = "liked your post"
                ))
            }
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Failed to update comment like")
        }
    }


    override suspend fun toggleLike(postId: String): AuthResult {
        val userId = currentUser?.uid ?: return AuthResult.Error("Login required")
        val postRef = firestore.collection(POSTS).document(postId)

        var shouldNotify = false
        var postOwnerId = ""

        return try {
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(postRef)
                postOwnerId = snapshot.getString("userId") ?: ""
                val likedBy = snapshot.get("likedBy") as? List<String> ?: emptyList()

                if (likedBy.contains(userId)) {
                    transaction.update(postRef, "likedBy", likedBy - userId)
                    transaction.update(postRef, "likesCount", (likedBy.size - 1).coerceAtLeast(0))
                } else {
                    shouldNotify = true
                    transaction.update(postRef, "likedBy", likedBy + userId)
                    transaction.update(postRef, "likesCount", likedBy.size + 1)
                }
            }.await()

            if (shouldNotify) {
                val myProfile = getUserProfile()
                sendNotification(AppNotification(
                    type = NotificationType.LIKE_POST,
                    fromUserId = userId,
                    fromUserName = myProfile.info.username,
                    fromUserProfilePic = myProfile.info.profileImageUri,
                    toUserId = postOwnerId,
                    contentId = postId,
                    text = "liked your post"
                ))
            }
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Failed to update like")
        }
    }

    override suspend fun addComment(postId: String, text: String, parentCommentId: String): AuthResult {
        val user = currentUser ?: return AuthResult.Error("Not authenticated")
        val userProfile = getUserProfile()
        var postOwnerId = ""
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
                postOwnerId = postSnapshot.getString("userId") ?: ""
                if (!postSnapshot.exists()) {
                    throw Exception("Post no longer exists")
                }

                val currentCount = postSnapshot.getLong("commentsCount") ?: 0L

                transaction.set(commentRef, comment)

                transaction.update(postRef, "commentsCount", currentCount + 1)

                null
            }.await()
            val myProfile = getUserProfile()
            sendNotification(AppNotification(
                type = NotificationType.COMMENT_POST,
                fromUserId = user.uid,
                fromUserName = myProfile.info.username,
                fromUserProfilePic = myProfile.info.profileImageUri,
                toUserId = postOwnerId,
                contentId = postId,
                text = "commented: $text"
            ))
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Failed to add comment")
        }
    }


    override suspend fun getReelsPaginated(
        pageSize: Long,
        lastDocument: DocumentSnapshot?
    ): Result<List<Pair<Reel, DocumentSnapshot>>> {
        return try {
            var query = firestore.collection(REELS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(pageSize)

            if (lastDocument != null) query = query.startAfter(lastDocument)

            val snapshot = query.get().await()
            val results = snapshot.documents.mapNotNull { it.toObject(Reel::class.java)?.let { reel -> reel to it } }
            Result.success(results)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun uploadReel(
        videoUri: Uri,
        thumbnail: Uri,
        caption: String
    ): AuthResult {
        val user = currentUser ?: return AuthResult.Error("Login required")
        val reelId = UUID.randomUUID().toString()

        return try {
            val videoRef = firebaseStorage.reference.child("reels_videos/$reelId.mp4")
            videoRef.putFile(videoUri).await()
            val videoUriString = videoRef.downloadUrl.await().toString()

            val thumbRef = firebaseStorage.reference.child("reels_thumbs/$reelId.jpg")
            thumbRef.putFile(thumbnail).await()
            val thumbUriString = thumbRef.downloadUrl.await().toString()

            val profile = getUserProfile()

            firestore.runTransaction { transaction ->

                val userRef = firestore.collection(USER_PROFILE).document(user.uid)
                val reelRef = firestore.collection(REELS).document(reelId)

                val userSnapshot = transaction.get(userRef)
                val currentReelCount = userSnapshot.getLong("stats.reelsCount") ?: 0L

                val reel = Reel(
                    reelId = reelId,
                    userId = user.uid,
                    userName = profile.info.username,
                    userProfilePic = profile.info.profileImageUri,
                    videoUrl = videoUriString,
                    thumbnailUrl = thumbUriString,
                    caption = caption,
                    timestamp = System.currentTimeMillis()
                )

                transaction.set(reelRef, reel)
                transaction.update(userRef, "stats.reelsCount", currentReelCount + 1)

            }.await()

            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "upload failed")
        }
    }

    override suspend fun toggleReelLike(reelId: String): AuthResult {
        val userId = currentUser?.uid ?: return AuthResult.Error("Login required")
        val reelRef = firestore.collection(REELS).document(reelId)
        var shouldNotify = false
        var reelOwnerId = ""

        return try {
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(reelRef)
                reelOwnerId = snapshot.getString("userId") ?: ""
                val likedBy = snapshot.get("likedBy") as? List<String> ?: emptyList()

                if (likedBy.contains(userId)) {
                    transaction.update(reelRef, "likedBy", likedBy - userId)
                    transaction.update(reelRef, "likesCount", (likedBy.size - 1).coerceAtLeast(0))
                } else {
                    shouldNotify = true
                    transaction.update(reelRef, "likedBy", likedBy + userId)
                    transaction.update(reelRef, "likesCount", likedBy.size + 1)
                }
            }.await()
            if (shouldNotify) {
                val myProfile = getUserProfile()
                sendNotification(AppNotification(
                    type = NotificationType.LIKE_REEL,
                    fromUserId = userId,
                    fromUserName = myProfile.info.username,
                    fromUserProfilePic = myProfile.info.profileImageUri,
                    toUserId = reelOwnerId,
                    contentId = reelId,
                    text = "liked your reel"
                ))
            }
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Failed to update like")
        }
    }

    override suspend fun addCommentReel(
        reelId: String,
        text: String,
        parentCommentId: String
    ): AuthResult {
        val user = currentUser ?: return AuthResult.Error("Not authenticated")
        val userProfile = getUserProfile()
        var reelOwnerId = ""
        return try {
            val reelRef = firestore.collection(REELS).document(reelId)
            val commentRef = firestore.collection(COMMENTS).document()

            val comment = Comment(
                commentId = commentRef.id,
                postId = reelId,
                parentCommentId = parentCommentId,
                userId = user.uid,
                userName = userProfile.info.username,
                userProfilePic = userProfile.info.profileImageUri,
                text = text,
                timestamp = System.currentTimeMillis()
            )

            firestore.runTransaction { transaction ->

                val reelSnapshot = transaction.get(reelRef)
                reelOwnerId = reelSnapshot.getString("userId") ?: ""
                if (!reelSnapshot.exists()) {
                    throw Exception("Reel no longer exists")
                }

                val currentCount = reelSnapshot.getLong("commentCount") ?: 0L

                transaction.set(commentRef, comment)

                transaction.update(reelRef, "commentCount", currentCount + 1)

                null
            }.await()

            val myProfile = getUserProfile()
            sendNotification(AppNotification(
                type = NotificationType.COMMENT_REEL,
                fromUserId = user.uid,
                fromUserName = myProfile.info.username,
                fromUserProfilePic = myProfile.info.profileImageUri,
                toUserId = reelOwnerId,
                contentId = reelId,
                text = "commented on your reel: $text"
            ))
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Failed to add comment")
        }
    }

    override suspend fun getCommentReelPaginated(
        reelId: String,
        pageSize: Long,
        lastDocument: DocumentSnapshot?
    ): Result<List<Pair<Comment, DocumentSnapshot>>> {
        return try {
            var query = firestore.collection(COMMENTS).whereEqualTo("postId", reelId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(pageSize)

            if (lastDocument != null) {
                query = query.startAfter(lastDocument)
            }

            val snapshot = query.get().await()
            val results = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Comment::class.java)?.let { it to doc }
            }
            Result.success(results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getReelById(reelId: String): Reel? {
        return try {
            val snapshot = firestore.collection(REELS).document(reelId).get().await()
            snapshot.toObject(Reel::class.java)
        } catch (e: Exception) { null }
    }

    override suspend fun getUserReelsCount(userId: String): Int {
        return try {
            val snapshot = firestore.collection(REELS)
                .whereEqualTo("userId", userId)
                .count()
                .get(AggregateSource.SERVER)
                .await()
            snapshot.count.toInt()
        } catch (e: Exception) { 0 }
    }

    override suspend fun getUserPostsCount(userId: String): Int {
        return try {
            val snapshot = firestore.collection(POSTS)
                .whereEqualTo("userId", userId)
                .count()
                .get(AggregateSource.SERVER)
                .await()
            snapshot.count.toInt()
        } catch (e: Exception) { 0 }
    }

    override suspend fun updateFromToken(token: String) {
        val userId = currentUser?.uid ?: return
        firestore.collection(USER_PROFILE).document(userId)
            .set(
                mapOf(FCM_TOKEN to token),
                SetOptions.merge()
            ).await()
    }

    override suspend fun sendNotification(notification: AppNotification) {
        if (notification.fromUserId == notification.toUserId) return

        val ref = firestore.collection(NOTIFICATION).document()
        firestore.collection(NOTIFICATION)
            .document(ref.id)
            .set(notification.copy(id = ref.id))
    }

    override suspend fun getNotificationsPaginated( pageSize: Long, lastDocument: DocumentSnapshot? ): Result<List<Pair<AppNotification, DocumentSnapshot>>> {
        val userId = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))

        return try {
            var query = firestore.collection(NOTIFICATION)
                .whereEqualTo("toUserId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(pageSize)

            if (lastDocument != null) query = query.startAfter(lastDocument)

            val snapshot = query.get().await()
            val results = snapshot.documents.mapNotNull { it.toObject(AppNotification::class.java)?.let { n -> n to it } }
            Result.success(results)
        } catch (e: Exception) { Result.failure(e) }
    }


    override fun getUnreadNotificationCount(): Flow<Int> {
        val userId = currentUser?.uid ?: return flowOf(0)
        return callbackFlow {
            val listener = firestore.collection(NOTIFICATION).whereEqualTo("toUserId", userId)
                .whereEqualTo("isRead", false)
                .addSnapshotListener { snapshots, exception ->
                    if (exception != null) return@addSnapshotListener
                    trySend(snapshots?.size() ?: 0)
                }

            awaitClose { listener.remove() }
        }

    }


    companion object {
        const val USER_PROFILE = "userProfile"
        const val USER_IMAGE = "user_image"
        const val POSTS = "posts"
        const val POST_IMAGE = "post_images"
        const val COMMENTS = "comments"
        const val NEWCATEGORY = "categories"
        const val FOLLOWING = "following"
        const val FOLLOWERS = "followers"
        const val REELS = "reels"
        const val NOTIFICATION = "notifications"
        const val FCM_TOKEN = "fcmToken"
    }

}