package com.tara.ai.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tara.ai.data.local.SettingsDataStore
import com.tara.ai.data.model.*
import com.tara.ai.data.remote.RetrofitClient
import com.tara.ai.data.repository.MockTaraRepository
import com.tara.ai.data.repository.RealTaraRepository
import com.tara.ai.data.repository.TaraRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TaraViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsDataStore = SettingsDataStore(application)

    // Repository: Using RealTaraRepository connected to FastAPI backend
    private var repository: TaraRepository = RealTaraRepository(RetrofitClient.apiService)

    // UI States
    var userSettings by mutableStateOf(UserSettings())
        private set

    var serverStatus by mutableStateOf(BackendStatus(false, "http://192.168.29.17:8000", "1.0.0", "Not tested"))
        private set

    // Home state
    var projects by mutableStateOf<List<GenerationJob>>(emptyList())
        private set
    var galleryImages by mutableStateOf<List<Advertisement>>(emptyList())
        private set
    var isLoadingHome by mutableStateOf(false)
        private set

    // Create Campaign state
    var campaignUrl by mutableStateOf("https://vidyothiniedutech.com/student")
        private set
    var isScanningWebsite by mutableStateOf(false)
        private set
    var scanError by mutableStateOf<String?>(null)
        private set
    var discoveredCourses by mutableStateOf<List<Course>>(emptyList())
        private set
    var selectedPlatforms by mutableStateOf(setOf("Instagram Feed", "LinkedIn"))
        private set
    var selectedConcepts by mutableStateOf(setOf("Problem-focused", "Benefits-focused"))
        private set
    var isGenerating by mutableStateOf(false)
        private set
    var generationError by mutableStateOf<String?>(null)
        private set

    // Active Progress Job state
    var activeJob by mutableStateOf<GenerationJob?>(null)
        private set

    // Projects Screen state
    var projectSearchQuery by mutableStateOf("")
        private set
    var projectFilterStatus by mutableStateOf("All")
        private set

    // Gallery Screen state
    var galleryPlatformFilter by mutableStateOf("All")
        private set
    var selectedAdvertisement by mutableStateOf<Advertisement?>(null)
        private set

    init {
        loadSettings()
        refreshData()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            settingsDataStore.userSettingsFlow.collectLatest { settings ->
                userSettings = settings
                // Update repository if real server address is configured
                if (settings.serverAddress.isNotBlank()) {
                    RetrofitClient.updateBaseUrl(settings.serverAddress)
                    // repository = RealTaraRepository(RetrofitClient.apiService) // Uncomment to use real backend
                }
            }
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            isLoadingHome = true
            repository.getProjects().collectLatest { res ->
                if (res is Resource.Success) {
                    projects = res.data
                }
            }
            repository.getGalleryImages().collectLatest { res ->
                if (res is Resource.Success) {
                    galleryImages = res.data
                }
            }
            isLoadingHome = false
        }
    }

    fun updateCampaignUrl(url: String) {
        campaignUrl = url
    }

    fun scanWebsite() {
        viewModelScope.launch {
            isScanningWebsite = true
            scanError = null
            repository.scanWebsite(campaignUrl).collectLatest { res ->
                when (res) {
                    is Resource.Loading -> {
                        isScanningWebsite = true
                    }
                    is Resource.Success -> {
                        isScanningWebsite = false
                        discoveredCourses = res.data
                    }
                    is Resource.Error -> {
                        isScanningWebsite = false
                        scanError = res.message
                    }
                }
            }
        }
    }

    fun togglePlatform(platform: String) {
        selectedPlatforms = if (selectedPlatforms.contains(platform)) {
            selectedPlatforms - platform
        } else {
            selectedPlatforms + platform
        }
    }

    fun toggleCourseSelection(courseId: String) {
        discoveredCourses = discoveredCourses.map { course ->
            if (course.id == courseId) course.copy(selected = !course.selected) else course
        }
    }

    fun toggleConcept(concept: String) {
        selectedConcepts = if (selectedConcepts.contains(concept)) {
            selectedConcepts - concept
        } else {
            selectedConcepts + concept
        }
    }

    fun startGeneration(onJobStarted: (String) -> Unit) {
        viewModelScope.launch {
            isGenerating = true
            generationError = null
            val courseIds = discoveredCourses.filter { it.selected }.map { it.id }.ifEmpty { listOf("c1") }
            repository.startGenerationJob(
                url = campaignUrl,
                courseIds = courseIds,
                platforms = selectedPlatforms.toList(),
                concepts = selectedConcepts.toList()
            ).collectLatest { res ->
                when (res) {
                    is Resource.Loading -> {
                        isGenerating = true
                    }
                    is Resource.Success -> {
                        isGenerating = false
                        activeJob = res.data
                        onJobStarted(res.data.id)
                        refreshData()
                    }
                    is Resource.Error -> {
                        isGenerating = false
                        generationError = res.message
                    }
                }
            }
        }
    }

    fun loadJobStatus(jobId: String) {
        viewModelScope.launch {
            repository.getJobStatus(jobId).collectLatest { res ->
                if (res is Resource.Success) {
                    activeJob = res.data
                }
            }
        }
    }

    fun updateProjectSearch(query: String) {
        projectSearchQuery = query
    }

    fun updateProjectFilter(status: String) {
        projectFilterStatus = status
    }

    fun updateGalleryFilter(platform: String) {
        galleryPlatformFilter = platform
    }

    fun selectAdvertisement(ad: Advertisement?) {
        selectedAdvertisement = ad
    }

    fun deleteAdvertisement(imageId: String) {
        viewModelScope.launch {
            repository.deleteImage(imageId).collectLatest { res ->
                if (res is Resource.Success) {
                    galleryImages = galleryImages.filter { it.id != imageId }
                    if (selectedAdvertisement?.id == imageId) {
                        selectedAdvertisement = null
                    }
                }
            }
        }
    }

    fun testServerConnection(address: String) {
        viewModelScope.launch {
            RetrofitClient.updateBaseUrl(address)
            repository.testServerConnection(address).collectLatest { res ->
                if (res is Resource.Success) {
                    serverStatus = res.data
                }
            }
        }
    }

    fun updateServerAddress(address: String) {
        viewModelScope.launch {
            RetrofitClient.updateBaseUrl(address)
            settingsDataStore.updateServerAddress(address)
        }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsDataStore.updateThemeMode(mode)
        }
    }

    fun updateNotifications(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.updateNotifications(enabled)
        }
    }
}
