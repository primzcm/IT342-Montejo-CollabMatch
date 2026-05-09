package edu.cit.montejo.collabmatch.mobile.features.projects.data

object SampleProjects {
    val featured = listOf(
        Project(
            id = 1,
            title = "Campus Task Tracker",
            summary = "A lightweight mobile tool for student teams managing deadlines and sprint check-ins.",
            skills = listOf("Kotlin", "UI/UX", "Firebase"),
            teamType = "3-person build",
            actionLabel = "Join"
        ),
        Project(
            id = 2,
            title = "Barangay Service Portal",
            summary = "A civic app concept focused on announcements, requests, and community updates.",
            skills = listOf("Frontend", "Backend", "Testing"),
            teamType = "Cross-functional",
            actionLabel = "Join"
        ),
        Project(
            id = 3,
            title = "Study Circle Matcher",
            summary = "A matching experience that groups learners by pace, goals, and preferred schedule.",
            skills = listOf("Research", "Design", "Android"),
            teamType = "Product squad",
            actionLabel = "Join"
        ),
        Project(
            id = 4,
            title = "Freelance Portfolio Hub",
            summary = "A showcase and collaboration board for student creatives building real-world case studies.",
            skills = listOf("Branding", "Content", "Web"),
            teamType = "Creative team",
            actionLabel = "View"
        ),
        Project(
            id = 5,
            title = "Volunteer Mapping Board",
            summary = "Coordinate volunteer tasks, schedules, and resources across local initiatives.",
            skills = listOf("Maps", "Operations", "API"),
            teamType = "Community ops",
            actionLabel = "View"
        )
    )
}

