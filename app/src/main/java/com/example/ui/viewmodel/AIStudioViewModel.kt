package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.api.GeminiApiClient
import com.example.data.api.GeminiContent
import com.example.data.api.GeminiPart
import com.example.data.api.GeminiRequest
import com.example.data.database.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AIStudioViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(database)

    // UI state flows
    val prompts: StateFlow<List<SavedPrompt>> = repository.allPrompts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val projects: StateFlow<List<ProjectItem>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clonedVoices: StateFlow<List<ClonedVoice>> = repository.allVoices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<CreditTransaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableCredits: StateFlow<Int> = repository.availableCredits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1000)

    // Current Screen
    private val _currentScreen = MutableStateFlow("dashboard")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Current User Profile Details
    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    // Gemini Chat State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage("assistant", "Hello! I am your AI Creative Assistant. I can help you improve prompts, generate scripts, write stories, or design assets. How can I help you create today?")
    ))
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // Active Generation States
    private val _isTtsGenerating = MutableStateFlow(false)
    val isTtsGenerating: StateFlow<Boolean> = _isTtsGenerating.asStateFlow()

    private val _isImageGenerating = MutableStateFlow(false)
    val isImageGenerating: StateFlow<Boolean> = _isImageGenerating.asStateFlow()

    private val _isVideoGenerating = MutableStateFlow(false)
    val isVideoGenerating: StateFlow<Boolean> = _isVideoGenerating.asStateFlow()

    private val _isAvatarGenerating = MutableStateFlow(false)
    val isAvatarGenerating: StateFlow<Boolean> = _isAvatarGenerating.asStateFlow()

    private val _isCloningVoice = MutableStateFlow(false)
    val isCloningVoice: StateFlow<Boolean> = _isCloningVoice.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repository.prepopulateIfEmpty()
            } catch (e: Exception) {
                Log.e("AIStudioViewModel", "Database pre-population failed", e)
            }
        }
    }

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    // --- Authentication ---
    fun loginUser(email: String, provider: String) {
        _userProfile.value = UserProfile(
            email = email,
            provider = provider,
            name = email.substringBefore("@").replaceFirstChar { it.uppercase() },
            isLoggedIn = true,
            plan = "Free",
            credits = 1000
        )
    }

    fun logoutUser() {
        _userProfile.value = UserProfile()
        navigateTo("auth")
    }

    fun upgradePlan(plan: String) {
        val creditsToAdd = when (plan) {
            "Pro" -> 5000
            "Premium" -> 15000
            else -> 0
        }
        _userProfile.value = _userProfile.value.copy(plan = plan)
        viewModelScope.launch {
            repository.addCredits("Upgrade to $plan Plan", creditsToAdd)
        }
    }

    // --- Gemini API / Chat ---
    fun sendChatMessage(text: String, isPromptEnhancement: Boolean = false, systemContext: String? = null) {
        if (text.trim().isEmpty()) return

        val userMessage = ChatMessage("user", text)
        _chatMessages.value = _chatMessages.value + userMessage
        _isChatLoading.value = true

        viewModelScope.launch {
            val systemInstr = systemContext ?: "You are an expert AI Creative Assistant for AI Studio Pro. Keep responses helpful, concise, and professional."
            val chatHistory = _chatMessages.value.takeLast(10) // Keep context compact
            
            val contentsList = chatHistory.map { msg ->
                GeminiContent(parts = listOf(GeminiPart(text = msg.text)))
            }

            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    throw IllegalStateException("API key is not configured. Please add a valid GEMINI_API_KEY in the Secrets panel.")
                }

                val response = withContext(Dispatchers.IO) {
                    GeminiApiClient.service.generateContent(
                        apiKey = apiKey,
                        request = GeminiRequest(
                            contents = contentsList,
                            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemInstr)))
                        )
                    )
                }

                val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    ?: "No response content received from Gemini."

                _chatMessages.value = _chatMessages.value + ChatMessage("assistant", reply)
                repository.deductCredits("AI Chat Assistance", 2)
            } catch (e: Exception) {
                val errorMsg = e.localizedMessage ?: "Network request failed. Ensure your Internet connection is stable and Gemini API Key is configured."
                _chatMessages.value = _chatMessages.value + ChatMessage("assistant", "Error: $errorMsg")
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage("assistant", "Hello! I am your AI Creative Assistant. How can I help you improve prompts, write stories, or generate scripts?")
        )
    }

    // --- Prompt Enhancer Shortcut ---
    fun enhancePrompt(promptText: String, onCompleted: (String) -> Unit) {
        if (promptText.trim().isEmpty()) return
        viewModelScope.launch {
            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                val systemInstr = "You are an AI Prompt Enhancer. Take the user's prompt and rewrite it to be extremely descriptive, professional, cinematic, and detailed. Return ONLY the enhanced prompt. Do not write any explanations or conversational chatter."
                
                val request = GeminiRequest(
                    contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = promptText)))),
                    systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemInstr)))
                )
                
                val response = withContext(Dispatchers.IO) {
                    GeminiApiClient.service.generateContent(apiKey, request)
                }
                val enhanced = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: promptText
                onCompleted(enhanced.trim())
            } catch (e: Exception) {
                onCompleted("$promptText (Enhancement failed: ${e.localizedMessage})")
            }
        }
    }

    // --- Text to Speech ---
    fun generateSpeech(text: String, voiceName: String, speed: Float, pitch: Float, language: String, emotion: String) {
        if (text.trim().isEmpty()) return
        _isTtsGenerating.value = true
        viewModelScope.launch {
            // Simulate AI Speech synthesis
            withContext(Dispatchers.Default) {
                Thread.sleep(2500)
            }
            val title = if (text.length > 20) text.take(20) + "..." else text
            val details = "Voice: $voiceName, Lang: $language, Speed: ${speed}x, Pitch: ${pitch}x, Emotion: $emotion"
            
            repository.insertProject(
                ProjectItem(
                    title = title,
                    type = "AUDIO",
                    prompt = text,
                    resultUrl = "https://audio.example.com/synth_voice_${System.currentTimeMillis()}.mp3",
                    details = details
                )
            )
            repository.deductCredits("Text-to-Speech ($voiceName)", 15)
            _isTtsGenerating.value = false
        }
    }

    // --- Voice Cloning ---
    fun cloneVoice(voiceName: String, gender: String, accent: String) {
        if (voiceName.trim().isEmpty()) return
        _isCloningVoice.value = true
        viewModelScope.launch {
            withContext(Dispatchers.Default) {
                Thread.sleep(3000)
            }
            repository.insertVoice(
                ClonedVoice(
                    name = "$voiceName (Cloned)",
                    gender = gender,
                    accent = accent
                )
            )
            repository.deductCredits("Voice Cloning: $voiceName", 100)
            _isCloningVoice.value = false
        }
    }

    fun deleteVoice(id: Int) {
        viewModelScope.launch {
            repository.deleteVoice(id)
        }
    }

    // --- Text to Image ---
    fun generateImage(prompt: String, style: String, ratio: String, negativePrompt: String) {
        if (prompt.trim().isEmpty()) return
        _isImageGenerating.value = true
        viewModelScope.launch {
            // Simulate generation latency
            withContext(Dispatchers.Default) {
                Thread.sleep(3500)
            }
            
            val details = "Style: $style, Ratio: $ratio, HD: true"
            val mockUrl = when (style.lowercase()) {
                "anime" -> "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=600"
                "3d" -> "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600"
                "cinematic" -> "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=600"
                "fantasy" -> "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=600"
                else -> "https://images.unsplash.com/photo-1620641788421-7a1c342ea42e?w=600"
            }

            repository.insertProject(
                ProjectItem(
                    title = "AI Image - $style",
                    type = "IMAGE",
                    prompt = prompt,
                    resultUrl = mockUrl,
                    details = details
                )
            )
            repository.deductCredits("Image Gen ($style)", 25)
            _isImageGenerating.value = false
        }
    }

    // --- Text to Video ---
    fun generateVideo(prompt: String, duration: Int, cameraControl: String, music: String, subtitles: Boolean) {
        if (prompt.trim().isEmpty()) return
        _isVideoGenerating.value = true
        viewModelScope.launch {
            withContext(Dispatchers.Default) {
                Thread.sleep(4000)
            }
            val details = "Duration: ${duration}s, Camera: $cameraControl, Audio: $music, Subs: $subtitles"
            repository.insertProject(
                ProjectItem(
                    title = "Cinematic Video",
                    type = "VIDEO",
                    prompt = prompt,
                    resultUrl = "https://assets.mixkit.co/videos/preview/mixkit-nebula-in-outer-space-40348-large.mp4", // Real loopable mp4 sample
                    details = details
                )
            )
            repository.deductCredits("Video Gen: ${duration}s", 15 * duration)
            _isVideoGenerating.value = false
        }
    }

    // --- Talking AI Avatar ---
    fun generateAvatarVideo(avatarStyle: String, scriptText: String, voiceName: String) {
        if (scriptText.trim().isEmpty()) return
        _isAvatarGenerating.value = true
        viewModelScope.launch {
            withContext(Dispatchers.Default) {
                Thread.sleep(4000)
            }
            val details = "Avatar: $avatarStyle, Voice: $voiceName"
            repository.insertProject(
                ProjectItem(
                    title = "Talking Avatar - $avatarStyle",
                    type = "AVATAR",
                    prompt = scriptText,
                    resultUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=600", // avatar backdrop
                    details = details
                )
            )
            repository.deductCredits("AI Avatar Video", 75)
            _isAvatarGenerating.value = false
        }
    }

    // --- Saved Prompts ---
    fun savePromptToLibrary(title: String, content: String, category: String) {
        viewModelScope.launch {
            repository.insertPrompt(
                SavedPrompt(title = title, content = content, category = category)
            )
        }
    }

    fun togglePromptFavorite(prompt: SavedPrompt) {
        viewModelScope.launch {
            repository.updatePrompt(prompt.copy(isFavorite = !prompt.isFavorite))
        }
    }

    fun deletePrompt(id: Int) {
        viewModelScope.launch {
            repository.deletePrompt(id)
        }
    }

    // --- Projects Manager ---
    fun toggleProjectFavorite(project: ProjectItem) {
        viewModelScope.launch {
            repository.updateProject(project.copy(isFavorite = !project.isFavorite))
        }
    }

    fun deleteProject(id: Int) {
        viewModelScope.launch {
            repository.deleteProject(id)
        }
    }
}

data class ChatMessage(
    val sender: String, // "user" or "assistant"
    val text: String
)

data class UserProfile(
    val email: String = "guest@aistudio.pro",
    val provider: String = "None",
    val name: String = "Creative Creator",
    val isLoggedIn: Boolean = false,
    val plan: String = "Free", // Free, Pro, Premium
    val credits: Int = 1000
)
