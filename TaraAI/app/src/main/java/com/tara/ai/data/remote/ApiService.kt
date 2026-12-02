package com.tara.ai.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @GET("api/health")
    suspend fun checkHealth(): Response<HealthResponse>

    @POST("api/scan")
    suspend fun scanWebsite(@Body request: ScanRequest): Response<ScanResponse>

    @POST("api/jobs")
    suspend fun startJob(@Body request: JobRequest): Response<JobResponse>

    @GET("api/jobs/{jobId}")
    suspend fun getJobStatus(@Path("jobId") jobId: String): Response<JobStatusResponse>

    @GET("api/jobs/{jobId}/results")
    suspend fun getJobResults(@Path("jobId") jobId: String): Response<JobResultsResponse>

    @GET("api/projects")
    suspend fun getProjects(): Response<ProjectsResponse>

    @GET("api/images")
    suspend fun getImages(): Response<ImagesResponse>

    @DELETE("api/images/{imageId}")
    suspend fun deleteImage(@Path("imageId") imageId: String): Response<GeneralResponse>

    @GET("api/status")
    suspend fun getServerStatus(): Response<ServerStatusResponse>
}

data class HealthResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("success") val success: Boolean?,
    @SerializedName("message") val message: String?
)

data class ScanRequest(
    @SerializedName("website") val website: String
)

data class ScanResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("website") val website: String?,
    @SerializedName("courses_found") val coursesFound: Int?,
    @SerializedName("courses") val courses: List<CourseDto>,
    @SerializedName("message") val message: String?
)

data class CourseDto(
    @SerializedName("id") val id: String?,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String?,
    @SerializedName("url") val url: String,
    @SerializedName("thumbnail") val thumbnail: String?,
    @SerializedName("price") val price: String?,
    @SerializedName("category") val category: String?
)

data class JobRequest(
    @SerializedName("website") val website: String,
    @SerializedName("platforms") val platforms: List<String>,
    @SerializedName("concepts") val concepts: Int
)

data class JobResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("website") val website: String,
    @SerializedName("n8n_response") val n8nResponse: Map<String, Any>?
)

data class JobStatusResponse(
    @SerializedName("job_id") val jobId: String,
    @SerializedName("course_title") val courseTitle: String,
    @SerializedName("url") val url: String,
    @SerializedName("platforms") val platforms: List<String>,
    @SerializedName("concepts") val concepts: List<String>,
    @SerializedName("status") val status: String,
    @SerializedName("progress") val progress: Float,
    @SerializedName("stages") val stages: List<StageDto>,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("error") val error: String?
)

data class StageDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("status") val status: String
)

data class JobResultsResponse(
    @SerializedName("job_id") val jobId: String,
    @SerializedName("advertisements") val advertisements: List<AdvertisementDto>
)

data class AdvertisementDto(
    @SerializedName("id") val id: String,
    @SerializedName("job_id") val jobId: String,
    @SerializedName("course_title") val courseTitle: String,
    @SerializedName("platform") val platform: String,
    @SerializedName("concept_title") val conceptTitle: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("caption") val caption: String,
    @SerializedName("hashtags") val hashtags: List<String>,
    @SerializedName("created_at") val createdAt: String
)

data class ProjectsResponse(
    @SerializedName("projects") val projects: List<JobStatusResponse>
)

data class ImagesResponse(
    @SerializedName("images") val images: List<AdvertisementDto>
)

data class GeneralResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String
)

data class ServerStatusResponse(
    @SerializedName("is_connected") val isConnected: Boolean,
    @SerializedName("address") val address: String,
    @SerializedName("version") val version: String,
    @SerializedName("message") val message: String
)
