package edu.cit.montejo.collabmatch.mobile.features.projects.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectFiltersTest {
    private val projects = listOf(
        Project(
            id = 1,
            title = "Campus Task Tracker",
            summary = "A sprint planning tool for student teams.",
            skills = listOf("Kotlin", "Testing"),
            teamType = "Product squad",
            actionLabel = "Join"
        ),
        Project(
            id = 2,
            title = "Service Portal",
            summary = "Community announcements and requests.",
            skills = listOf("Backend", "Design"),
            teamType = "Cross-functional",
            actionLabel = "View"
        )
    )

    @Test
    fun blankQueryReturnsAllProjects() {
        assertEquals(projects, filterProjects(projects, " "))
    }

    @Test
    fun queryMatchesTitleSummaryAndSkills() {
        assertEquals(listOf(projects[0]), filterProjects(projects, "campus"))
        assertEquals(listOf(projects[1]), filterProjects(projects, "announcements"))
        assertEquals(listOf(projects[0]), filterProjects(projects, "kotlin"))
    }
}
