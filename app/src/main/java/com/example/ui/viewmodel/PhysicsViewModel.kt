package com.example.ui.viewmodel

import android.app.Application
import android.speech.tts.TextToSpeech
import java.util.Locale
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiApi
import com.example.data.local.LabObservationEntity
import com.example.data.local.PhysicsDatabase
import com.example.data.local.PhysicsRepository
import com.example.data.local.QuizRecordEntity
import com.example.data.local.UserProgressEntity
import com.example.domain.model.Chapter
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppScreen {
    DASHBOARD,
    SIMULATION,
    VIRTUAL_LAB,
    ANALYTICS_LEADERBOARD
}

data class ChatMessage(
    val message: String,
    val isGuru: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class PhysicsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PhysicsRepository
    private val prefs = application.getSharedPreferences("physics_explorer_prefs", android.content.Context.MODE_PRIVATE)
    
    // Custom background image state
    var backgroundImageUri by mutableStateOf<String?>(
        prefs.getString("background_image_uri", null)
    )
        private set

    var backgroundOpacity by mutableStateOf(
        prefs.getFloat("background_opacity", 0.15f)
    )
        private set

    var studentName by mutableStateOf<String?>(
        prefs.getString("student_name", null)
    )
        private set

    var studentEmail by mutableStateOf<String?>(
        prefs.getString("student_email", null)
    )
        private set

    var studentPhone by mutableStateOf<String?>(
        prefs.getString("student_phone", null)
    )
        private set

    var isLoggedIn by mutableStateOf(
        prefs.getBoolean("is_logged_in", false)
    )
        private set

    var isAdminLoggedIn by mutableStateOf(
        prefs.getBoolean("is_admin_logged_in", false)
    )
        private set

    var registeredUsersList by mutableStateOf<List<UserAccount>>(emptyList())
        private set

    var pendingUserAccount by mutableStateOf<UserAccount?>(null)
        private set

    var currentOtp by mutableStateOf("")
        private set

    var otpSentMessage by mutableStateOf<String?>(null)
        private set

    private fun loadRegisteredUsers(): List<UserAccount> {
        val jsonStr = prefs.getString("registered_users_json", null) ?: return emptyList()
        return try {
            val list = mutableListOf<UserAccount>()
            val array = org.json.JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    UserAccount(
                        name = obj.getString("name"),
                        email = obj.getString("email"),
                        phone = obj.getString("phone"),
                        registeredAt = obj.optLong("registeredAt", System.currentTimeMillis())
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveRegisteredUsers(users: List<UserAccount>) {
        registeredUsersList = users
        try {
            val array = org.json.JSONArray()
            for (user in users) {
                val obj = org.json.JSONObject()
                obj.put("name", user.name)
                obj.put("email", user.email)
                obj.put("phone", user.phone)
                obj.put("registeredAt", user.registeredAt)
                array.put(obj)
            }
            prefs.edit().putString("registered_users_json", array.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun initiateRegistration(name: String, email: String, phone: String) {
        val otp = (100000..999999).random().toString()
        currentOtp = otp
        pendingUserAccount = UserAccount(name.trim(), email.trim(), phone.trim())
        otpSentMessage = "OTP sent successfully to ${email.trim()}"
        speak("A verification code has been generated. Please enter the OTP to set up your account.")
    }

    fun initiateEmailLogin(email: String) {
        val matched = registeredUsersList.find { it.email.equals(email.trim(), ignoreCase = true) }
        if (matched != null) {
            val otp = (100000..999999).random().toString()
            currentOtp = otp
            pendingUserAccount = matched
            otpSentMessage = "OTP sent successfully to ${matched.email}"
            speak("Welcome back! An security code has been sent. Please verify to log in.")
        } else {
            otpSentMessage = "Email is not registered!"
            speak("Your email is not in my registration list. Please complete your registration details first.")
        }
    }

    fun verifyOtpAndLogin(otpInput: String): Boolean {
        if (otpInput.trim() == currentOtp && pendingUserAccount != null) {
            val user = pendingUserAccount!!
            // Save inside registered list if not exists
            if (!registeredUsersList.any { it.email.equals(user.email, ignoreCase = true) }) {
                val newList = registeredUsersList + user
                saveRegisteredUsers(newList)
            }
            
            // Login user
            studentName = user.name
            studentEmail = user.email
            studentPhone = user.phone
            isLoggedIn = true
            isAdminLoggedIn = false
            
            prefs.edit()
                .putString("student_name", user.name)
                .putString("student_email", user.email)
                .putString("student_phone", user.phone)
                .putBoolean("is_logged_in", true)
                .putBoolean("is_admin_logged_in", false)
                .apply()

            // Reset pending OTP state
            currentOtp = ""
            pendingUserAccount = null
            otpSentMessage = null

            speak("Welcome back to your lab, ${user.name}.")
            return true
        } else {
            speak("Incorrect verification code, please try again.")
            return false
        }
    }

    fun loginAsAdmin(email: String, pin: String): Boolean {
        val cleanEmail = email.trim()
        val cleanPin = pin.trim()
        if ((cleanEmail.equals("arnabsi2@gmail.com", ignoreCase = true) || cleanEmail.equals("admin@physics.com", ignoreCase = true)) 
            && (cleanPin == "admin123" || cleanPin == "123456")) {
            
            isAdminLoggedIn = true
            isLoggedIn = false
            studentName = "Professor Arnab"
            studentEmail = cleanEmail
            studentPhone = "Admin Workspace"
            
            prefs.edit()
                .putString("student_name", "Professor Arnab")
                .putString("student_email", cleanEmail)
                .putString("student_phone", "Admin Workspace")
                .putBoolean("is_logged_in", false)
                .putBoolean("is_admin_logged_in", true)
                .apply()
                
            speak("Admin privileges matched. Access granted.")
            return true
        } else {
            speak("Invalid administrative details. Access denied.")
            return false
        }
    }

    fun logout() {
        studentName = null
        studentEmail = null
        studentPhone = null
        isLoggedIn = false
        isAdminLoggedIn = false
        
        prefs.edit()
            .remove("student_name")
            .remove("student_email")
            .remove("student_phone")
            .putBoolean("is_logged_in", false)
            .putBoolean("is_admin_logged_in", false)
            .apply()
            
        speak("Logged out safely.")
    }

    fun cancelOtpVerification() {
        currentOtp = ""
        pendingUserAccount = null
        otpSentMessage = null
    }

    fun deleteUser(email: String) {
        val newList = registeredUsersList.filter { !it.email.equals(email, ignoreCase = true) }
        saveRegisteredUsers(newList)
    }

    fun clearAllUsers() {
        saveRegisteredUsers(emptyList())
    }

    private var tts: TextToSpeech? = null
    var isSpeaking by mutableStateOf(false)
        private set

    fun selectAndCopyBackgroundImage(uri: android.net.Uri) {
        viewModelScope.launch {
            try {
                val context = getApplication<Application>().applicationContext
                val inputStream = context.contentResolver.openInputStream(uri)
                if (inputStream != null) {
                    val file = java.io.File(context.filesDir, "custom_background.jpg")
                    val outputStream = java.io.FileOutputStream(file)
                    inputStream.use { input ->
                        outputStream.use { output ->
                            input.copyTo(output)
                        }
                    }
                    backgroundImageUri = file.absolutePath
                    prefs.edit().putString("background_image_uri", file.absolutePath).apply()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateBackgroundOpacity(value: Float) {
        backgroundOpacity = value
        prefs.edit().putFloat("background_opacity", value).apply()
    }

    fun clearBackgroundImage() {
        try {
            val context = getApplication<Application>().applicationContext
            val file = java.io.File(context.filesDir, "custom_background.jpg")
            if (file.exists()) {
                file.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        backgroundImageUri = null
        prefs.edit().remove("background_image_uri").apply()
    }

    // Screens and selections
    var currentScreen by mutableStateOf(AppScreen.DASHBOARD)
    var selectedChapter by mutableStateOf<Chapter?>(null)
    
    // UI reactive states
    val userProgress: StateFlow<UserProgressEntity?>
    val allQuizzes: StateFlow<List<QuizRecordEntity>>
    
    // Chat Tutor states
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages
    
    var isChatLoading by mutableStateOf(false)
        private set

    init {
        val db = PhysicsDatabase.getDatabase(application)
        repository = PhysicsRepository(db.userDao())
        
        userProgress = repository.userProgress.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
        
        allQuizzes = repository.allQuizzes.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        
        // Initialize daily streak, logs some initial progress if new user
        viewModelScope.launch {
            repository.awardXpAndCheckBadges(xpAmount = 0) // triggers streak check on app start
        }

        // Initialize Text-to-Speech
        try {
            tts = TextToSpeech(application) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = Locale.US
                    tts?.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            isSpeaking = true
                        }
                        override fun onDone(utteranceId: String?) {
                            isSpeaking = false
                        }
                        override fun onError(utteranceId: String?) {
                            isSpeaking = false
                        }
                    })
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun selectChapter(chapter: Chapter, defaultTab: AppScreen = AppScreen.SIMULATION) {
        selectedChapter = chapter
        currentScreen = defaultTab
        _chatMessages.value = listOf(
            ChatMessage(
                message = "Greetings Explorer! I am **Physics Guru**. Ask me anything about **${chapter.title}**! Let's visualise physics through everyday analogies.",
                isGuru = true
            )
        )
    }

    fun navigateTo(screen: AppScreen) {
        currentScreen = screen
    }

    // Gamification & XP actions
    fun awardXP(amount: Int, activityKey: String? = null) {
        viewModelScope.launch {
            repository.awardXpAndCheckBadges(
                xpAmount = amount,
                chapterId = selectedChapter?.id,
                activityKey = activityKey
            )
        }
    }

    fun markChapterCompleted(chapterId: String) {
        viewModelScope.launch {
            repository.awardXpAndCheckBadges(
                xpAmount = 100, // 100 bonus XP!
                chapterId = chapterId
            )
        }
    }

    // AI Chat operations
    fun sendMessageToTutor(question: String) {
        if (question.isBlank()) return
        
        val currentContext = selectedChapter?.let {
            "Concept: ${it.conceptSummary}\nObjectives: ${it.learningObjectives.joinToString(". ")}"
        } ?: "General physics topics CBSE Grade 11 and 12."
        
        // Add user prompt to screen
        _chatMessages.update { it + ChatMessage(message = question, isGuru = false) }
        
        isChatLoading = true
        
        viewModelScope.launch {
            val response = GeminiApi.askPhysicsGuru(question, currentContext)
            _chatMessages.update { it + ChatMessage(message = response, isGuru = true) }
            isChatLoading = false
            speak(response)
        }
    }

    fun clearChatHistory() {
        selectedChapter?.let {
            _chatMessages.value = listOf(
                ChatMessage(
                    message = "Greetings Explorer! Let's resume our conversations on **${it.title}**. What's in your mind?",
                    isGuru = true
                )
            )
        }
    }

    // Quiz records querying
    fun getBestScoreForChapter(chapterId: String): Flow<QuizRecordEntity?> {
        return repository.getBestQuizRecord(chapterId)
    }

    fun saveQuizResult(chapterId: String, score: Int, total: Int) {
        viewModelScope.launch {
            repository.recordQuizScore(chapterId, score, total)
        }
    }

    // Lab Observations operations
    fun getObservationsForExperiment(experimentId: String): Flow<List<LabObservationEntity>> {
        return repository.getLabObservations(experimentId)
    }

    fun recordObservation(
        experimentId: String,
        variableName: String,
        variableValue: Double,
        observedName: String,
        observedValue: Double,
        calculatedName: String,
        calculatedValue: Double
    ) {
        viewModelScope.launch {
            repository.recordLabObservation(
                experimentId,
                variableName,
                variableValue,
                observedName,
                observedValue,
                calculatedName,
                calculatedValue
            )
        }
    }

    fun clearObservations(experimentId: String) {
        viewModelScope.launch {
            repository.clearLabObservations(experimentId)
        }
    }

    fun speak(text: String) {
        try {
            stopSpeaking()
            val cleanText = text.replace(Regex("[*#_`~]"), "") // Strip markdown symbols
            val params = android.os.Bundle()
            params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "speak_utterance_id")
            
            isSpeaking = true
            tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, params, "speak_utterance_id")
        } catch (e: Exception) {
            e.printStackTrace()
            isSpeaking = false
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        isSpeaking = false
    }

    override fun onCleared() {
        super.onCleared()
        try {
            tts?.shutdown()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

data class UserAccount(
    val name: String,
    val email: String,
    val phone: String,
    val registeredAt: Long = System.currentTimeMillis()
)

