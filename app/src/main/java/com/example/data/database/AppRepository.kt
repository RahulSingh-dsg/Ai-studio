package com.example.data.database

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AppRepository(private val database: AppDatabase) {

    val allPrompts: Flow<List<SavedPrompt>> = database.savedPromptDao().getAllPrompts()
    val allProjects: Flow<List<ProjectItem>> = database.projectItemDao().getAllProjects()
    val allVoices: Flow<List<ClonedVoice>> = database.clonedVoiceDao().getAllVoices()
    val allTransactions: Flow<List<CreditTransaction>> = database.creditTransactionDao().getAllTransactions()
    
    // Total credits starting balance is 1000
    val availableCredits: Flow<Int> = database.creditTransactionDao().getCreditsSum().map { sum ->
        1000 + (sum ?: 0)
    }

    // Saved Prompts
    suspend fun insertPrompt(prompt: SavedPrompt) = database.savedPromptDao().insertPrompt(prompt)
    suspend fun updatePrompt(prompt: SavedPrompt) = database.savedPromptDao().updatePrompt(prompt)
    suspend fun deletePrompt(id: Int) = database.savedPromptDao().deletePromptById(id)

    // Projects
    suspend fun insertProject(project: ProjectItem) = database.projectItemDao().insertProject(project)
    suspend fun updateProject(project: ProjectItem) = database.projectItemDao().updateProject(project)
    suspend fun deleteProject(id: Int) = database.projectItemDao().deleteProjectById(id)

    // Cloned Voices
    suspend fun insertVoice(voice: ClonedVoice) = database.clonedVoiceDao().insertVoice(voice)
    suspend fun deleteVoice(id: Int) = database.clonedVoiceDao().deleteVoiceById(id)

    // Credit Transactions
    suspend fun insertTransaction(transaction: CreditTransaction) = database.creditTransactionDao().insertTransaction(transaction)

    suspend fun deductCredits(action: String, amount: Int) {
        insertTransaction(CreditTransaction(actionName = action, creditsChange = -amount))
    }

    suspend fun addCredits(action: String, amount: Int) {
        insertTransaction(CreditTransaction(actionName = action, creditsChange = amount))
    }

    // Pre-populate data if empty
    suspend fun prepopulateIfEmpty() {
        val prompts = allPrompts.first()
        if (prompts.isEmpty()) {
            val defaultPrompts = listOf(
                SavedPrompt(
                    title = "Cinematic Sci-Fi City",
                    content = "A high-angle view of a futuristic neon city with massive holograms, flying vehicles darting between towering skyscrapers, heavy rain creating beautiful reflections on glass and metal surfaces, 8k resolution, cinematic lighting.",
                    category = "Image"
                ),
                SavedPrompt(
                    title = "Professional Voiceover script",
                    content = "Welcome to AI Studio Pro, the ultimate command center for artificial intelligence and content creation. Explore our suite of advanced video, voice, and graphic creation tools built to streamline your workflow.",
                    category = "Speech"
                ),
                SavedPrompt(
                    title = "Water splashing slow motion",
                    content = "Close up shot of clear water splashing onto a glowing quartz crystal, macro lens, captured at 1000fps, extremely high detail, hyper-realistic, dark moody background.",
                    category = "Video"
                ),
                SavedPrompt(
                    title = "Fantasy character avatar prompt",
                    content = "An ancient high-elven mage with silver braided hair, wearing ornate deep emerald velvet robes with runic golden embroideries, holding a staff crowned with a floating light crystal, fantasy portrait.",
                    category = "Avatar"
                ),
                SavedPrompt(
                    title = "E-Commerce product banner",
                    content = "Minimalist sleek design showing a modern wireless headphones floating in mid-air over clean sand and pastel-colored stones, soft natural studio lighting, ultra-minimalist, photorealistic product photography.",
                    category = "Image"
                )
            )
            for (p in defaultPrompts) {
                insertPrompt(p)
            }
        }

        val voices = allVoices.first()
        if (voices.isEmpty()) {
            val defaultVoices = listOf(
                ClonedVoice(name = "Scarlett (Warm)", gender = "Female", accent = "US English"),
                ClonedVoice(name = "Liam (Deep)", gender = "Male", accent = "UK English"),
                ClonedVoice(name = "Aria (Friendly)", gender = "Female", accent = "Australian English"),
                ClonedVoice(name = "Marcus (Narrator)", gender = "Male", accent = "US English")
            )
            for (v in defaultVoices) {
                insertVoice(v)
            }
        }
        
        val transactions = allTransactions.first()
        if (transactions.isEmpty()) {
            insertTransaction(CreditTransaction(actionName = "Welcome Bonus", creditsChange = 0)) // initial 1000 base
        }
    }
}
