package com.example.ai

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Gemini Request & Response Models ---
data class GeminiPart(val text: String)
data class GeminiContent(val parts: List<GeminiPart>)
data class GeminiGenerationConfig(val responseMimeType: String? = null, val temperature: Float? = null)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null,
    val generationConfig: GeminiGenerationConfig? = null
)

data class GeminiCandidate(val content: GeminiContent?)
data class GeminiResponse(val candidates: List<GeminiCandidate>?)

// --- Output Models ---
data class CategorizationResult(
    val category: String,
    val amount: Double,
    val note: String,
    val accountKeyword: String
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val apiService: GeminiApiService = retrofit.create(GeminiApiService::class.java)

    // Automatically parse a transaction string
    suspend fun autoCategorize(noteText: String, availableAccounts: List<String>): CategorizationResult? {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Placeholder/no key: return a quick local regex parsed result as a fallback!
            return fallbackParse(noteText, availableAccounts)
        }

        val accountsListStr = availableAccounts.joinToString(", ")
        val prompt = """
            Analyze this expense note and categorize it: "$noteText".
            Available accounts matching keywords: [$accountsListStr].
            
            Return ONLY a valid JSON object with the following keys. Do not include any markdown format or block code (no backticks like ```json), just raw JSON:
            {
              "category": "One of: Food and Dining, Shopping, Travelling, Rent, Education, Medical, Mobile, Others",
              "amount": Double,
              "note": "Cleaned up name or note",
              "accountKeyword": "The closest matching account name from the available accounts. If none matched, return 'Cash'"
            }
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = "You are an expert personal finance parser. You extract category, amount, note, and payment account from text. Always return valid, parsable JSON."))),
            generationConfig = GeminiGenerationConfig(responseMimeType = "application/json", temperature = 0.1f)
        )

        return try {
            val response = apiService.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!jsonText.isNullOrEmpty()) {
                val adapter = moshi.adapter(CategorizationResult::class.java)
                adapter.fromJson(jsonText)
            } else {
                fallbackParse(noteText, availableAccounts)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            fallbackParse(noteText, availableAccounts)
        }
    }

    // AI forecasting and premium financial advice
    suspend fun getFinancialForecast(
        transactionsSummary: String,
        budgetsSummary: String
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "ZenWealth AI forecasting is ready. [Demo Mode]: Based on your recent trends, your food spending has been rising by 5% monthly. We suggest setting a 'Food and Dining' budget of ₹5,000 to save an estimated ₹1,200 next month."
        }

        val prompt = """
            Here is the user's spending data for recent transactions:
            $transactionsSummary
            
            Here are their current monthly budgets:
            $budgetsSummary
            
            Perform a budget forecasting analysis. Give concrete predictions of next month's spending and specific action items to optimize their finances. Keep the reply short, premium, and friendly (under 120 words). Include direct, bulleted insights.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = "You are ZenWealth's premium AI Financial Forecaster. You analyze spending patterns and provide concise, high-value, secure, and privacy-respecting financial insights."))),
            generationConfig = GeminiGenerationConfig(temperature = 0.5f)
        )

        return try {
            val response = apiService.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "Unable to retrieve AI analysis. Please check your connection."
        } catch (e: Exception) {
            "Unable to retrieve AI analysis: ${e.localizedMessage}"
        }
    }

    // High quality local regex backup parser in case API key is missing or offline
    private fun fallbackParse(text: String, accounts: List<String>): CategorizationResult {
        val lowercaseText = text.lowercase()
        
        // Amount extraction
        val amountRegex = Regex("""(?i)(?:rs\.?|inr|₹|amount)?\s*(\d+(?:\.\d+)?)""")
        val match = amountRegex.find(text)
        val amount = match?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0

        // Category extraction
        var category = "Others"
        if (lowercaseText.contains("food") || lowercaseText.contains("lunch") || lowercaseText.contains("dinner") || lowercaseText.contains("snacks") || lowercaseText.contains("cafe") || lowercaseText.contains("starbucks")) {
            category = "Food and Dining"
        } else if (lowercaseText.contains("travel") || lowercaseText.contains("cab") || lowercaseText.contains("hotel") || lowercaseText.contains("flight") || lowercaseText.contains("uber") || lowercaseText.contains("ola")) {
            category = "Travelling"
        } else if (lowercaseText.contains("shop") || lowercaseText.contains("amazon") || lowercaseText.contains("flipkart") || lowercaseText.contains("clothing")) {
            category = "Shopping"
        } else if (lowercaseText.contains("rent") || lowercaseText.contains("electric") || lowercaseText.contains("room")) {
            category = "Rent"
        } else if (lowercaseText.contains("doctor") || lowercaseText.contains("medical") || lowercaseText.contains("medicine") || lowercaseText.contains("hospital")) {
            category = "Medical"
        } else if (lowercaseText.contains("recharge") || lowercaseText.contains("mobile") || lowercaseText.contains("phone")) {
            category = "Mobile"
        } else if (lowercaseText.contains("study") || lowercaseText.contains("book") || lowercaseText.contains("education") || lowercaseText.contains("school") || lowercaseText.contains("college")) {
            category = "Education"
        }

        // Account extraction
        var matchedAccount = "Cash"
        for (acc in accounts) {
            if (lowercaseText.contains(acc.lowercase())) {
                matchedAccount = acc
                break
            }
        }
        if (matchedAccount == "Cash" && (lowercaseText.contains("sbi") || lowercaseText.contains("state bank"))) {
            matchedAccount = accounts.find { it.contains("SBI", ignoreCase = true) } ?: "Cash"
        } else if (matchedAccount == "Cash" && lowercaseText.contains("kotak")) {
            matchedAccount = accounts.find { it.contains("Kotak", ignoreCase = true) } ?: "Cash"
        }

        // Note extraction
        var note = text.replace(amountRegex, "").trim()
        if (note.isEmpty()) {
            note = "Transaction"
        }

        return CategorizationResult(
            category = category,
            amount = amount,
            note = note,
            accountKeyword = matchedAccount
        )
    }
}
