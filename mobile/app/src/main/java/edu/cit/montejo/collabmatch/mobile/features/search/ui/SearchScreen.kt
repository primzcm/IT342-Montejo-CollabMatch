package edu.cit.montejo.collabmatch.mobile.features.search.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import edu.cit.montejo.collabmatch.mobile.ui.CollabMatchUiState
import edu.cit.montejo.collabmatch.mobile.features.projects.ui.ProjectCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    paddingValues: PaddingValues,
    uiState: CollabMatchUiState,
    onSearchQueryChange: (String) -> Unit,
    onProjectAction: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Search Projects",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        item {
            Text(
                text = "Browse open ideas, match by skills, and explore the same clean card format from the home page.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                label = { Text("Search by title or skill") },
                singleLine = true
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Kotlin", "Design", "Backend", "Research").forEach { label ->
                    FilterChip(
                        selected = uiState.searchQuery.equals(label, ignoreCase = true),
                        onClick = { onSearchQueryChange(label) },
                        label = { Text(label) }
                    )
                }
            }
        }

        if (uiState.filteredProjects.isEmpty()) {
            item {
                Text(
                    text = "No matching projects yet. Try a broader keyword.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            items(uiState.filteredProjects, key = { it.id }) { project ->
                ProjectCard(
                    project = project,
                    onViewClick = { onProjectAction(project.title) },
                    onPrimaryClick = { onProjectAction(project.title) }
                )
            }
        }
    }
}
