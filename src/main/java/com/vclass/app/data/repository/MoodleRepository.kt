package com.vclass.app.data.repository

import com.vclass.app.data.api.RetrofitClient
import com.vclass.app.data.model.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class MoodleRepository {

    private val api = RetrofitClient.apiService

    // TODO: Replace with your Moodle web service token
    private val token = "YOUR_MOODLE_TOKEN_HERE"

    // TODO: Replace with your Moodle user ID
    private val userId = YOUR_USER_ID_HERE

    suspend fun getSubmissionStatus(assignId: Int): Result<SubmissionStatusResponse> {
        return try {
            val response = api.getSubmissionStatus(
                token = token, assignId = assignId, userId = userId
            )
            if (response.isSuccessful) {
                Result.success(response.body() ?: SubmissionStatusResponse())
            } else {
                Result.failure(Exception("Failed: HTTP ${response.code()}"))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun uploadFile(file: File): Result<UploadedFile> {
        return try {
            val requestFile = file.asRequestBody("application/octet-stream".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
            val response = api.uploadFile(body, token)
            if (response.isSuccessful) {
                val files = response.body()
                if (!files.isNullOrEmpty()) Result.success(files[0])
                else Result.failure(Exception("Upload returned empty"))
            } else {
                Result.failure(Exception("Upload failed: HTTP ${response.code()}"))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun submitAssignment(
        assignmentId: Int, fileManagerId: Int
    ): Result<SaveSubmissionResponse> {
        return try {
            val response = api.saveSubmission(
                token = token, assignmentId = assignmentId, fileManagerId = fileManagerId
            )
            if (response.isSuccessful) {
                val warnings = response.body()?.warnings
                if (!warnings.isNullOrEmpty())
                    Result.failure(Exception("Warning: ${warnings.joinToString { it.message }}"))
                else Result.success(response.body() ?: SaveSubmissionResponse())
            } else {
                Result.failure(Exception("Submit failed: HTTP ${response.code()}"))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun submitForGrading(assignmentId: Int): Result<SaveSubmissionResponse> {
        return try {
            val response = api.submitForGrading(token = token, assignmentId = assignmentId)
            if (response.isSuccessful) {
                val warnings = response.body()?.warnings
                if (!warnings.isNullOrEmpty())
                    Result.failure(Exception("Warning: ${warnings.joinToString { it.message }}"))
                else Result.success(response.body() ?: SaveSubmissionResponse())
            } else {
                Result.failure(Exception("Grading failed: HTTP ${response.code()}"))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun revertSubmissionToDraft(assignmentId: Int): Result<RevertSubmissionResponse> {
        return try {
            val response = api.revertSubmissionToDraft(
                token = token, assignmentId = assignmentId, userId = userId
            )
            if (response.isSuccessful) {
                val warnings = response.body()?.warnings
                if (!warnings.isNullOrEmpty())
                    Result.failure(Exception("Warning: ${warnings.joinToString { it.message }}"))
                else Result.success(response.body() ?: RevertSubmissionResponse())
            } else {
                Result.failure(Exception("Revert failed: HTTP ${response.code()}"))
            }
        } catch (e: Exception) { Result.failure(e) }
    }
}
