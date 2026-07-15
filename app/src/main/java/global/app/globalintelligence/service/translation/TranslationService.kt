package global.app.globalintelligence.service.translation


import android.text.Html
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import global.app.globalintelligence.service.firebase.AuthResult
import kotlinx.coroutines.tasks.await
import kotlin.collections.get


data class TranslationResult(
    val translatedText: String = "",
    val detectedLanguage: String? = null,
    val targetLanguage: String = ""
)

data class AvailableLanguage(val name: String = "", val code: String = "")

interface TranslationService {

    suspend fun translateText(
        postId: String,
        text: String,
        targetCode: String,
        sourceName: String,
        targetName: String,
    ) : Result<String>

    suspend fun translateTextStories(
        text: String,
        targetCode: String,
        sourceName: String,
        targetName: String,
    ) : Result<String>

    suspend fun getSupportedLanguages(): Result<List<AvailableLanguage>>

    suspend fun clearMyTranslationHistory(postId: String): AuthResult
}

class TranslationImpl(
    private val firebaseFunction: FirebaseFunctions,
    private val firebaseAuth: FirebaseAuth,
    private val fireStore: FirebaseFirestore
) : TranslationService {


    override suspend fun translateText(
        postId: String,
        text: String,
        targetCode: String,
        sourceName: String,
        targetName: String
    ): Result<String> {
        val myId = firebaseAuth.currentUser?.uid ?: return Result.failure(Exception("Auth required"))
        val postRef = fireStore.collection("posts").document(postId)

        val snapshot = postRef.get().await()
        val allTranslations = snapshot.get("userTranslations") as? Map<String, Map<String, Map<String, String>>> ?: emptyMap()
        val myMap = allTranslations[myId] ?: emptyMap()

        if (myMap.contains(targetCode)) {
            val cachedData = myMap[targetCode]
            return Result.success(cachedData?.get("text") ?: "")
        }

        return try {
            val result = firebaseFunction.getHttpsCallable("translate_content")
                .call(mapOf("text" to text, "target" to targetCode)).await()

            val translated = (result.data as Map<*, *>)["translatedText"] as String
            val cleanText = Html.fromHtml(translated, 0).toString()

            val translationData = mapOf(
                "text" to cleanText,
                "sourceName" to sourceName,
                "targetName" to targetName
            )

            postRef.update("userTranslations.$myId.$targetCode", translationData).await()

            Result.success(cleanText)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun translateTextStories(
        text: String,
        targetCode: String,
        sourceName: String,
        targetName: String
    ): Result<String> {




        return try {
            val result = firebaseFunction.getHttpsCallable("translate_content")
                .call(mapOf("text" to text, "target" to targetCode)).await()

            val translated = (result.data as Map<*, *>)["translatedText"] as String
            val cleanText = Html.fromHtml(translated, 0).toString()

            val translationData = mapOf(
                "text" to cleanText,
                "sourceName" to sourceName,
                "targetName" to targetName
            )


            Result.success(cleanText)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getSupportedLanguages(): Result<List<AvailableLanguage>> {

        val result = firebaseFunction
            .getHttpsCallable("get_supported_languages")
            .call()
            .await()

        val response = result.data as List<Map<String, String>>

        return Result.success(
            response.map { AvailableLanguage(it["name"]!!, it["code"]!!) }
        )

    }


    override suspend fun clearMyTranslationHistory(postId: String): AuthResult {
        val myId = firebaseAuth.currentUser?.uid ?: return AuthResult.Error("Not logged in")
        val postRef = fireStore.collection("posts").document(postId)

        return try {

            postRef.update(
                "userTranslations.$myId",
                com.google.firebase.firestore.FieldValue.delete()
            ).await()

            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Clear Failed")
        }
    }
}