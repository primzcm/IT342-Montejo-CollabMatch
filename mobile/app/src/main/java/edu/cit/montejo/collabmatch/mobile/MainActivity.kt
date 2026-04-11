package edu.cit.montejo.collabmatch.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import edu.cit.montejo.collabmatch.mobile.ui.CollabMatchApp
import edu.cit.montejo.collabmatch.mobile.ui.CollabMatchViewModel
import edu.cit.montejo.collabmatch.mobile.ui.CollabMatchViewModelFactory
import edu.cit.montejo.collabmatch.mobile.ui.theme.CollabMatchTheme

class MainActivity : ComponentActivity() {
    private val viewModel: CollabMatchViewModel by viewModels {
        CollabMatchViewModelFactory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CollabMatchTheme {
                CollabMatchApp(viewModel = viewModel)
            }
        }
    }
}
