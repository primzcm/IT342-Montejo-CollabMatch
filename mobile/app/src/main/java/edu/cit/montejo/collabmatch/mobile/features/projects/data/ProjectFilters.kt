package edu.cit.montejo.collabmatch.mobile.features.projects.data

fun filterProjects(projects: List<Project>, query: String): List<Project> {
    if (query.isBlank()) return projects
    val normalizedQuery = query.trim().lowercase()
    return projects.filter { project ->
        project.title.lowercase().contains(normalizedQuery) ||
            project.summary.lowercase().contains(normalizedQuery) ||
            project.skills.any { it.lowercase().contains(normalizedQuery) }
    }
}
