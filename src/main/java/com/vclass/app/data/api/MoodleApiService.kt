package com.vclass.app.data.api

import com.vclass.app.data.model.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface MoodleApiService {

    @GET("webservice/rest/server.php")
    suspend fun getSubmissionStatus(
        @Query("wstoken") token: String,
        @Query("wsfunction") function: String = "mod_assign_get_submission_status",
        @Query("moodlewsrestformat") format: String = "json",
        @Query("assignid") assignId: Int,
        @Query("userid") userId: Int
    ): Response<SubmissionStatusResponse>

    @Multipart
    @POST("webservice/upload.php")
    suspend fun uploadFile(
        @Part file: MultipartBody.Part,
        @Query("token") token: String
    ): Response<List<UploadedFile>>

    @GET("webservice/rest/server.php")
    suspend fun saveSubmission(
        @Query("wstoken") token: String,
        @Query("wsfunction") function: String = "mod_assign_save_submission",
        @Query("moodlewsrestformat") format: String = "json",
        @Query("assignmentid") assignmentId: Int,
        @Query("plugindata[onlinetext_editor][text]") onlinetext: String = "",
        @Query("plugindata[onlinetext_editor][format]") editorFormat: Int = 1,
        @Query("plugindata[onlinetext_editor][itemid]") itemId: Int = 0,
        @Query("plugindata[files_filemanager]") fileManagerId: Int = 0
    ): Response<SaveSubmissionResponse>

    @GET("webservice/rest/server.php")
    suspend fun submitForGrading(
        @Query("wstoken") token: String,
        @Query("wsfunction") function: String = "mod_assign_submit_for_grading",
        @Query("moodlewsrestformat") format: String = "json",
        @Query("assignmentid") assignmentId: Int,
        @Query("acceptsubmissionstatement") acceptStatement: Int = 1
    ): Response<SaveSubmissionResponse>

    // NOTE: mod_assign_revert_submissions_to_draft may not be available on all servers
    @GET("webservice/rest/server.php")
    suspend fun revertSubmissionToDraft(
        @Query("wstoken") token: String,
        @Query("wsfunction") function: String = "mod_assign_revert_submissions_to_draft",
        @Query("moodlewsrestformat") format: String = "json",
        @Query("assignmentid") assignmentId: Int,
        @Query("userid") userId: Int
    ): Response<RevertSubmissionResponse>
}
