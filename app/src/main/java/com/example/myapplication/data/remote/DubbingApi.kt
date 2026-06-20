package com.example.myapplication.data.remote

import com.example.myapplication.data.model.DubbingJob
import com.example.myapplication.data.model.JobListResponse
import com.example.myapplication.data.model.JobLog
import com.example.myapplication.data.model.ProgressResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface DubbingApi {
    @Multipart
    @POST("api/jobs")
    suspend fun createJob(
        @Part file: MultipartBody.Part,
        @Part("title") title: RequestBody,
        @Part("source_language") sourceLang: RequestBody,
        @Part("target_language") targetLang: RequestBody
    ): DubbingJob

    @GET("api/jobs")
    suspend fun listJobs(): JobListResponse

    @GET("api/jobs/{id}")
    suspend fun getJob(
        @Path("id") jobId: String
    ): DubbingJob

    @GET("api/jobs/{id}/progress")
    suspend fun getProgress(
        @Path("id") jobId: String
    ): ProgressResponse

    @GET("api/jobs/{id}/logs")
    suspend fun getJobLogs(
        @Path("id") jobId: String
    ): List<JobLog>
}
