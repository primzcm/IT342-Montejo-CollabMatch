package edu.cit.montejo.collabmatch.mobile.data.model

data class Project(
    val id: Int,
    val title: String,
    val summary: String,
    val skills: List<String>,
    val teamType: String,
    val actionLabel: String
)

