package com.tara.ai.data.repository

import com.tara.ai.data.model.*
import com.tara.ai.data.remote.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.text.SimpleDateFormat
import java.util.*

interface TaraRepository {
    suspend fun scanWebsite(url: String): Flow<Resource<List<Course>>>
    suspend fun startGenerationJob(url: String, courseIds: List<String>, platforms: List<String>, concepts: List<String>): Flow<Resource<GenerationJob>>
    suspend fun getJobStatus(jobId: String): Flow<Resource<GenerationJob>>
    suspend fun getJobResults(jobId: String): Flow<Resource<List<Advertisement>>>
    suspend fun getProjects(): Flow<Resource<List<GenerationJob>>>
    suspend fun getGalleryImages(): Flow<Resource<List<Advertisement>>>
    suspend fun deleteImage(imageId: String): Flow<Resource<Boolean>>
    suspend fun testServerConnection(address: String): Flow<Resource<BackendStatus>>
}

class MockTaraRepository : TaraRepository {

    private val mockCourses = listOf(
        Course(
            id = "c1",
            title = "Advanced AI & Machine Learning Masterclass",
            description = "Comprehensive deep dive into LLMs, PyTorch, and production AI architecture.",
            url = "https://example.com/ai-masterclass",
            thumbnail = "https://images.unsplash.com/photo-1677442136019-21780efad99a?w=400",
            price = "$499",
            category = "Artificial Intelligence"
        ),
        Course(
            id = "c2",
            title = "Full-Stack Jetpack Compose & Kotlin Bootcamp",
            description = "Build stunning, responsive native Android apps with modern Compose and MVVM.",
            url = "https://example.com/compose-bootcamp",
            thumbnail = "https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=400",
            price = "$349",
            category = "Mobile Development"
        ),
        Course(
            id = "c3",
            title = "Data Science & Python for Financial Trading",
            description = "Master quantitative analysis, pandas, scikit-learn, and algorithmic trading strategies.",
            url = "https://example.com/data-science-trading",
            thumbnail = "https://images.unsplash.com/photo-1551288049-bebda4e38f71?w=400",
            price = "$399",
            category = "Data Science"
        ),
        Course(
            id = "c4",
            title = "Cloud DevOps & Kubernetes Enterprise Architecture",
            description = "Master Docker, Kubernetes, Terraform, and CI/CD pipelines at scale.",
            url = "https://example.com/devops-kubernetes",
            thumbnail = "https://images.unsplash.com/photo-1618401471353-b98aedd04e11?w=400",
            price = "$449",
            category = "Cloud & DevOps"
        )
    )

    private val mockJobs = mutableListOf(
        GenerationJob(
            id = "job-101",
            courseTitle = "Advanced AI & Machine Learning Masterclass",
            url = "https://example.com/ai-masterclass",
            platforms = listOf("Instagram Feed", "LinkedIn"),
            concepts = listOf("Problem-focused", "Benefits-focused"),
            status = JobStatus.COMPLETED,
            progress = 1.0f,
            stages = listOf(
                GenerationStage(1, "Scanning website", "Crawling DOM and extracting metadata", StageStatus.COMPLETED),
                GenerationStage(2, "Extracting course information", "Parsing curriculum, pricing, and highlights", StageStatus.COMPLETED),
                GenerationStage(3, "Writing advertising copy", "Generating high-converting ad copy with LLM", StageStatus.COMPLETED),
                GenerationStage(4, "Generating AI artwork", "Rendering visual assets with ComfyUI", StageStatus.COMPLETED),
                GenerationStage(5, "Designing complete posters", "Compositing typography and branding", StageStatus.COMPLETED),
                GenerationStage(6, "Saving finished creatives", "Exporting multi-format marketing assets", StageStatus.COMPLETED),
                GenerationStage(7, "Completed", "Campaign ready for deployment", StageStatus.COMPLETED)
            ),
            createdAt = "2025-05-10 14:30"
        ),
        GenerationJob(
            id = "job-102",
            courseTitle = "Full-Stack Jetpack Compose & Kotlin Bootcamp",
            url = "https://example.com/compose-bootcamp",
            platforms = listOf("Instagram Story", "WhatsApp Status"),
            concepts = listOf("Skills-focused", "Enrollment-focused"),
            status = JobStatus.COMPLETED,
            progress = 1.0f,
            stages = listOf(
                GenerationStage(1, "Scanning website", "Crawling DOM and extracting metadata", StageStatus.COMPLETED),
                GenerationStage(2, "Extracting course information", "Parsing curriculum, pricing, and highlights", StageStatus.COMPLETED),
                GenerationStage(3, "Writing advertising copy", "Generating high-converting ad copy with LLM", StageStatus.COMPLETED),
                GenerationStage(4, "Generating AI artwork", "Rendering visual assets with ComfyUI", StageStatus.COMPLETED),
                GenerationStage(5, "Designing complete posters", "Compositing typography and branding", StageStatus.COMPLETED),
                GenerationStage(6, "Saving finished creatives", "Exporting multi-format marketing assets", StageStatus.COMPLETED),
                GenerationStage(7, "Completed", "Campaign ready for deployment", StageStatus.COMPLETED)
            ),
            createdAt = "2025-05-09 11:15"
        )
    )

    private val mockAdvertisements = mutableListOf(
        Advertisement(
            id = "ad-1",
            jobId = "job-101",
            courseTitle = "Advanced AI & Machine Learning Masterclass",
            platform = "Instagram Feed",
            conceptTitle = "Problem-focused",
            imageUrl = "https://images.unsplash.com/photo-1620712943543-bcc4688e7485?w=600",
            caption = "Struggling to keep up with fast-moving AI technology? Master LLMs and PyTorch in our comprehensive masterclass. Enroll today and lead the AI revolution!",
            hashtags = listOf("#ArtificialIntelligence", "#MachineLearning", "#Python", "#TechCareers", "#AI"),
            createdAt = "2025-05-10 14:32"
        ),
        Advertisement(
            id = "ad-2",
            jobId = "job-101",
            courseTitle = "Advanced AI & Machine Learning Masterclass",
            platform = "LinkedIn",
            conceptTitle = "Benefits-focused",
            imageUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=600",
            caption = "Elevate your engineering career with cutting-edge AI skills. Build production-grade neural networks and master transformer architectures. Limited seats available!",
            hashtags = listOf("#AIdevelopment", "#DeepLearning", "#EngineeringLeadership", "#UpSkilling"),
            createdAt = "2025-05-10 14:32"
        ),
        Advertisement(
            id = "ad-3",
            jobId = "job-102",
            courseTitle = "Full-Stack Jetpack Compose & Kotlin Bootcamp",
            platform = "Instagram Story",
            conceptTitle = "Skills-focused",
            imageUrl = "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=600",
            caption = "Build stunning native Android apps with Jetpack Compose. Zero XML headaches, 100% modern Kotlin UI. Tap below to start learning!",
            hashtags = listOf("#AndroidDev", "#JetpackCompose", "#Kotlin", "#MobileDevelopment"),
            createdAt = "2025-05-09 11:18"
        )
    )

    override suspend fun scanWebsite(url: String): Flow<Resource<List<Course>>> = flow {
        emit(Resource.Loading)
        delay(1500) // Simulate network/scraping delay
        if (url.isBlank()) {
            emit(Resource.Error("Please enter a valid website URL"))
        } else {
            emit(Resource.Success(mockCourses))
        }
    }

    override suspend fun startGenerationJob(
        url: String,
        courseIds: List<String>,
        platforms: List<String>,
        concepts: List<String>
    ): Flow<Resource<GenerationJob>> = flow {
        emit(Resource.Loading)
        delay(1000)
        val courseTitle = mockCourses.find { it.id == courseIds.firstOrNull() }?.title ?: "AI Marketing Campaign"
        val jobId = "job-${System.currentTimeMillis()}"
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val dateStr = dateFormat.format(Date())

        val newJob = GenerationJob(
            id = jobId,
            courseTitle = courseTitle,
            url = url,
            platforms = platforms,
            concepts = concepts,
            status = JobStatus.RUNNING,
            progress = 0.1f,
            stages = listOf(
                GenerationStage(1, "Scanning website", "Crawling DOM and extracting metadata", StageStatus.RUNNING),
                GenerationStage(2, "Extracting course information", "Parsing curriculum, pricing, and highlights", StageStatus.PENDING),
                GenerationStage(3, "Writing advertising copy", "Generating high-converting ad copy with LLM", StageStatus.PENDING),
                GenerationStage(4, "Generating AI artwork", "Rendering visual assets with ComfyUI", StageStatus.PENDING),
                GenerationStage(5, "Designing complete posters", "Compositing typography and branding", StageStatus.PENDING),
                GenerationStage(6, "Saving finished creatives", "Exporting multi-format marketing assets", StageStatus.PENDING),
                GenerationStage(7, "Completed", "Campaign ready for deployment", StageStatus.PENDING)
            ),
            createdAt = dateStr
        )
        mockJobs.add(0, newJob)
        emit(Resource.Success(newJob))
    }

    override suspend fun getJobStatus(jobId: String): Flow<Resource<GenerationJob>> = flow {
        emit(Resource.Loading)
        delay(800)
        val job = mockJobs.find { it.id == jobId }
        if (job != null) {
            // Simulate progression if running
            if (job.status == JobStatus.RUNNING) {
                // If we want to simulate completion over time in mock
                val updatedJob = job.copy(
                    status = JobStatus.COMPLETED,
                    progress = 1.0f,
                    stages = job.stages.map { it.copy(status = StageStatus.COMPLETED) }
                )
                val index = mockJobs.indexOfFirst { it.id == jobId }
                if (index != -1) mockJobs[index] = updatedJob

                // Add mock advertisements if not present
                if (mockAdvertisements.none { it.jobId == jobId }) {
                    updatedJob.platforms.forEachIndexed { idx, platform ->
                        mockAdvertisements.add(
                            Advertisement(
                                id = "ad-${System.currentTimeMillis()}-$idx",
                                jobId = jobId,
                                courseTitle = updatedJob.courseTitle,
                                platform = platform,
                                conceptTitle = updatedJob.concepts.firstOrNull() ?: "Performance",
                                imageUrl = "https://images.unsplash.com/photo-1551288049-bebda4e38f71?w=600",
                                caption = "Discover ${updatedJob.courseTitle}. Level up your professional career today with Tara AI automated campaigns!",
                                hashtags = listOf("#Marketing", "#AI", "#Growth", "#Education"),
                                createdAt = updatedJob.createdAt
                            )
                        )
                    }
                }
                emit(Resource.Success(updatedJob))
            } else {
                emit(Resource.Success(job))
            }
        } else {
            emit(Resource.Error("Job not found"))
        }
    }

    override suspend fun getJobResults(jobId: String): Flow<Resource<List<Advertisement>>> = flow {
        emit(Resource.Loading)
        delay(600)
        val results = mockAdvertisements.filter { it.jobId == jobId }
        // If empty, return sample ones for testing
        if (results.isEmpty()) {
            emit(Resource.Success(mockAdvertisements))
        } else {
            emit(Resource.Success(results))
        }
    }

    override suspend fun getProjects(): Flow<Resource<List<GenerationJob>>> = flow {
        emit(Resource.Loading)
        delay(500)
        emit(Resource.Success(mockJobs))
    }

    override suspend fun getGalleryImages(): Flow<Resource<List<Advertisement>>> = flow {
        emit(Resource.Loading)
        delay(500)
        emit(Resource.Success(mockAdvertisements))
    }

    override suspend fun deleteImage(imageId: String): Flow<Resource<Boolean>> = flow {
        emit(Resource.Loading)
        delay(400)
        mockAdvertisements.removeIf { it.id == imageId }
        emit(Resource.Success(true))
    }

    override suspend fun testServerConnection(address: String): Flow<Resource<BackendStatus>> = flow {
        emit(Resource.Loading)
        delay(1200)
        if (address.isBlank() || address.contains("invalid")) {
            emit(Resource.Success(BackendStatus(false, address, "1.0.0", "Connection failed: Invalid server address")))
        } else {
            emit(Resource.Success(BackendStatus(true, address, "1.2.4-fastapi", "Successfully connected to Tara AI FastAPI backend")))
        }
    }
}

class RealTaraRepository(private val apiService: ApiService) : TaraRepository {
    override suspend fun scanWebsite(url: String): Flow<Resource<List<Course>>> = flow {
        emit(Resource.Loading)
        try {
            val cleanUrl = cleanPlainUrl(url)
            val response = apiService.scanWebsite(ScanRequest(website = cleanUrl))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success) {
                    val filteredDtoCourses = body.courses.filter { dto ->
                        !dto.title.trim().equals("Test Course", ignoreCase = true)
                    }
                    val courses = filteredDtoCourses.mapIndexed { index, it ->
                        Course(
                            id = it.id ?: "c-$index",
                            title = it.title,
                            description = it.description ?: "Discovered course from $cleanUrl",
                            url = it.url,
                            thumbnail = it.thumbnail ?: "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=400",
                            price = it.price ?: "Enquire",
                            category = it.category ?: "Education",
                            selected = true
                        )
                    }
                    emit(Resource.Success(courses))
                } else {
                    emit(Resource.Error(body.message ?: "Failed to discover courses"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: response.message()
                emit(Resource.Error("Server error (${response.code()}): $errorMsg"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Network error: ${e.localizedMessage ?: "Could not connect to backend server"}"))
        }
    }

    private fun cleanPlainUrl(input: String): String {
        val trimmed = input.trim()
        if (trimmed.startsWith("[") && trimmed.contains("](")) {
            val closeBracket = trimmed.indexOf("](", 1)
            val closeParen = trimmed.lastIndexOf(")")
            if (closeBracket != -1 && closeParen != -1 && closeParen > closeBracket) {
                return trimmed.substring(closeBracket + 2, closeParen).trim()
            }
        }
        return trimmed
    }

    override suspend fun startGenerationJob(
        url: String,
        courseIds: List<String>,
        platforms: List<String>,
        concepts: List<String>
    ): Flow<Resource<GenerationJob>> = flow {
        emit(Resource.Loading)
        try {
            val response = apiService.startJob(
                JobRequest(
                    website = url,
                    platforms = platforms,
                    concepts = concepts.size
                )
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val resBody = response.body()!!
                val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                val dateStr = dateFormat.format(Date())
                val jobId = "job-${System.currentTimeMillis()}"
                val courseTitle = "Campaign for ${resBody.website}"

                val newJob = GenerationJob(
                    id = jobId,
                    courseTitle = courseTitle,
                    url = resBody.website,
                    platforms = platforms,
                    concepts = concepts,
                    status = JobStatus.RUNNING,
                    progress = 0.2f,
                    stages = listOf(
                        GenerationStage(1, "Triggering n8n Workflow", resBody.message, StageStatus.COMPLETED),
                        GenerationStage(2, "Extracting course information", "Waiting for backend processing", StageStatus.RUNNING),
                        GenerationStage(3, "Writing advertising copy", "Pending", StageStatus.PENDING),
                        GenerationStage(4, "Generating AI artwork", "Pending", StageStatus.PENDING),
                        GenerationStage(5, "Designing complete posters", "Pending", StageStatus.PENDING),
                        GenerationStage(6, "Saving finished creatives", "Pending", StageStatus.PENDING),
                        GenerationStage(7, "Completed", "Pending", StageStatus.PENDING)
                    ),
                    createdAt = dateStr
                )
                emit(Resource.Success(newJob))
            } else {
                val errorMsg = response.message()
                emit(Resource.Error("Failed to trigger job: $errorMsg"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Network error: ${e.localizedMessage}", e))
        }
    }

    override suspend fun getJobStatus(jobId: String): Flow<Resource<GenerationJob>> = flow {
        emit(Resource.Loading)
        try {
            val response = apiService.getJobStatus(jobId)
            if (response.isSuccessful && response.body() != null) {
                emit(Resource.Success(mapJobDto(response.body()!!)))
            } else {
                emit(Resource.Error("Failed to get job status"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Network error: ${e.localizedMessage}", e))
        }
    }

    override suspend fun getJobResults(jobId: String): Flow<Resource<List<Advertisement>>> = flow {
        emit(Resource.Loading)
        try {
            val response = apiService.getJobResults(jobId)
            if (response.isSuccessful && response.body() != null) {
                val ads = response.body()!!.advertisements.map { mapAdDto(it) }
                emit(Resource.Success(ads))
            } else {
                emit(Resource.Error("Failed to retrieve job results"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Network error: ${e.localizedMessage}", e))
        }
    }

    override suspend fun getProjects(): Flow<Resource<List<GenerationJob>>> = flow {
        emit(Resource.Loading)
        try {
            val response = apiService.getProjects()
            if (response.isSuccessful && response.body() != null) {
                val jobs = response.body()!!.projects.map { mapJobDto(it) }
                emit(Resource.Success(jobs))
            } else {
                // Fallback to empty or mock if backend project endpoint is not yet populated
                emit(Resource.Success(emptyList()))
            }
        } catch (e: Exception) {
            emit(Resource.Success(emptyList()))
        }
    }

    override suspend fun getGalleryImages(): Flow<Resource<List<Advertisement>>> = flow {
        emit(Resource.Loading)
        try {
            val response = apiService.getImages()
            if (response.isSuccessful && response.body() != null) {
                val ads = response.body()!!.images.map { mapAdDto(it) }
                emit(Resource.Success(ads))
            } else {
                emit(Resource.Success(emptyList()))
            }
        } catch (e: Exception) {
            emit(Resource.Success(emptyList()))
        }
    }

    override suspend fun deleteImage(imageId: String): Flow<Resource<Boolean>> = flow {
        emit(Resource.Loading)
        try {
            val response = apiService.deleteImage(imageId)
            if (response.isSuccessful && response.body()?.success == true) {
                emit(Resource.Success(true))
            } else {
                emit(Resource.Error("Failed to delete image"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Network error: ${e.localizedMessage}", e))
        }
    }

    override suspend fun testServerConnection(address: String): Flow<Resource<BackendStatus>> = flow {
        emit(Resource.Loading)
        try {
            val response = apiService.checkHealth()
            if (response.isSuccessful) {
                val body = response.body()
                val statusStr = body?.status?.lowercase() ?: ""
                val isHealthy = response.code() == 200 || body?.success == true || statusStr == "healthy" || statusStr == "ok" || statusStr == "running"
                emit(Resource.Success(BackendStatus(isHealthy, address, "1.0.0-fastapi", body?.message ?: "FastAPI backend is healthy")))
            } else {
                emit(Resource.Success(BackendStatus(false, address, "0.0.0", "Health check failed: HTTP ${response.code()}")))
            }
        } catch (e: Exception) {
            emit(Resource.Success(BackendStatus(false, address, "0.0.0", "Could not connect: ${e.localizedMessage}")))
        }
    }

    private fun mapJobDto(dto: JobStatusResponse): GenerationJob {
        val status = when (dto.status.uppercase()) {
            "COMPLETED" -> JobStatus.COMPLETED
            "FAILED" -> JobStatus.FAILED
            else -> JobStatus.RUNNING
        }
        val stages = dto.stages.map { sDto ->
            val sStatus = when (sDto.status.uppercase()) {
                "COMPLETED" -> StageStatus.COMPLETED
                "RUNNING" -> StageStatus.RUNNING
                "FAILED" -> StageStatus.FAILED
                else -> StageStatus.PENDING
            }
            GenerationStage(sDto.id, sDto.title, sDto.description, sStatus)
        }
        return GenerationJob(
            id = dto.jobId,
            courseTitle = dto.courseTitle,
            url = dto.url,
            platforms = dto.platforms,
            concepts = dto.concepts,
            status = status,
            progress = dto.progress,
            stages = stages,
            createdAt = dto.createdAt,
            error = dto.error
        )
    }

    private fun mapAdDto(dto: AdvertisementDto): Advertisement {
        return Advertisement(
            id = dto.id,
            jobId = dto.jobId,
            courseTitle = dto.courseTitle,
            platform = dto.platform,
            conceptTitle = dto.conceptTitle,
            imageUrl = dto.imageUrl,
            caption = dto.caption,
            hashtags = dto.hashtags,
            createdAt = dto.createdAt
        )
    }
}
