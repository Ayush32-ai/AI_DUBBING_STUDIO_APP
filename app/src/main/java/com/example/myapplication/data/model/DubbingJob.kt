package com.example.myapplication.data.model

import com.google.gson.annotations.SerializedName

data class DubbingJob(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("original_filename") val originalFilename: String,
    @SerializedName("status") val status: String,
    @SerializedName("source_language") val sourceLanguage: String,
    @SerializedName("target_language") val targetLanguage: String,
    @SerializedName("current_step") val currentStep: String,
    @SerializedName("progress_percentage") val progressPercentage: Float,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String? = null,
    @SerializedName("completed_at") val completedAt: String? = null,
    @SerializedName("error_message") val errorMessage: String? = null,
    @SerializedName("retry_count") val retryCount: Int = 0,
    @SerializedName("dubbed_video_url") val dubbedVideoUrl: String? = null,
    @SerializedName("duration_seconds") val durationSeconds: Float? = null,
    @SerializedName("file_size_bytes") val fileSizeBytes: Long? = null
)

data class JobListResponse(
    @SerializedName("jobs") val jobs: List<DubbingJob>,
    @SerializedName("total") val total: Int,
    @SerializedName("page") val page: Int,
    @SerializedName("size") val size: Int
)

data class ProgressResponse(
    @SerializedName("job_id") val jobId: String,
    @SerializedName("status") val status: String,
    @SerializedName("progress_percentage") val progressPercentage: Float,
    @SerializedName("current_step") val currentStep: String? = null,
    @SerializedName("error_message") val errorMessage: String? = null
)

data class JobLog(
    @SerializedName("id") val id: String,
    @SerializedName("job_id") val jobId: String,
    @SerializedName("step") val step: String,
    @SerializedName("message") val message: String,
    @SerializedName("level") val level: String,
    @SerializedName("timestamp") val timestamp: String
)
