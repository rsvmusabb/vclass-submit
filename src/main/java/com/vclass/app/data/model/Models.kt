package com.vclass.app.data.model

import com.google.gson.annotations.SerializedName

data class SubmissionStatusResponse(
    val lastattempt: LastAttempt? = null,
    val warnings: List<Warning>? = null
)

data class LastAttempt(
    val submission: Submission? = null,
    val submissionsenabled: Boolean? = null,
    val locked: Boolean? = null,
    val graded: Boolean? = null,
    val canedit: Boolean? = null,
    val caneditowner: Boolean? = null,
    val cansubmit: Boolean? = null,
    val extensionduedate: Long? = null,
    val blindmarking: Boolean? = null,
    val gradingstatus: String? = null
)

data class Submission(
    val id: Int,
    val userid: Int,
    val attemptnumber: Int,
    val timecreated: Long,
    val timemodified: Long,
    val status: String,
    val groupid: Int? = null,
    val assignment: Int? = null,
    val latest: Int? = null,
    val plugins: List<SubmissionPlugin>? = null
)

data class SubmissionPlugin(
    val type: String,
    val name: String,
    val fileareas: List<FileArea>? = null
)

data class FileArea(
    val area: String,
    val files: List<ModuleContent>? = null
)

data class UploadedFile(
    val filename: String? = null,
    val filepath: String? = null,
    val filesize: Long? = null,
    val fileurl: String? = null,
    val timemodified: Long? = null,
    val mimetype: String? = null,
    val itemid: Int? = null
)

data class SaveSubmissionResponse(
    val status: Boolean? = null,
    val warnings: List<Warning>? = null
)

data class RevertSubmissionResponse(
    val status: Boolean? = null,
    val warnings: List<Warning>? = null
)

data class Warning(
    val item: String? = null,
    val itemid: Int? = null,
    val warningcode: String? = null,
    val message: String
)
