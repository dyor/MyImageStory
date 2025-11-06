package com.example.myandroidapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myandroidapp.ui.theme.MyAndroidAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyAndroidAppTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MyApp()
                }
            }
        }
    }
}

@Composable
fun MyApp() {
    val navController = rememberNavController()
    val storyViewModel: StoryViewModel = viewModel() // ViewModel instance

    NavHost(navController = navController, startDestination = "nameScreen") {
        composable("nameScreen") {
            NameScreen(navController = navController)
        }
        composable(
            "storyScreen/{name}",
            arguments = listOf(navArgument("name") { type = NavType.StringType })
        ) { backStackEntry ->
            val name = backStackEntry.arguments?.getString("name") ?: ""
            StoryScreen(name = name, storyViewModel = storyViewModel) // Pass ViewModel
        }
    }
}

@Composable
fun NameScreen(navController: NavController) {
    var name by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Enter your name") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            if (name.isNotBlank()) {
                navController.navigate("storyScreen/$name")
            }
        }) {
            Text("Tell me a Story...about Me!")
        }
    }
}

@Composable
fun StoryScreen(name: String, storyViewModel: StoryViewModel) {
    val storyPages = listOf(
        "In a realm of floating islands and shimmering skies, a young hero named $name discovered a hidden map.",
        "The map led to a forgotten village, bustling with mystical warriors and wise artisans.",
        "There, $name was tasked with forging a legendary Sunstone Blade to bring light back to the kingdom.",
        "With the blade in hand, $name faced the Shadow Beast in an epic clash of light and dark.",
        "Victorious, $name became the guardian of the realm, a symbol of hope for all."
    )
    val imageKeywords = listOf(
        "floating islands, ancient map, hero",
        "mystical village, warriors, artisans",
        "magic forge, glowing sword, sunstone",
        "epic battle, monster, light versus dark",
        "victorious hero, shining kingdom, hope"
    )

    var currentPage by remember { mutableStateOf(0) }

    LaunchedEffect(currentPage) {
        val keywords = imageKeywords[currentPage]
        val text = storyPages[currentPage]
        storyViewModel.generateImageForPage(text, keywords)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.LightGray.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            when {
                storyViewModel.isLoading -> {
                    CircularProgressIndicator()
                }
                storyViewModel.hasError -> {
                    Text("Failed to load image.", color = Color.Red)
                }
                storyViewModel.storyImage != null -> {
                    Image(
                        bitmap = storyViewModel.storyImage!!.asImageBitmap(),
                        contentDescription = "Story illustration for '${imageKeywords[currentPage]}'",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                else -> {
                    Text("Generating your story image...")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = storyPages[currentPage],
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = { currentPage-- }, enabled = currentPage > 0) {
                Text("Previous")
            }
            Text(text = "Page ${currentPage + 1}/${storyPages.size}")
            Button(onClick = { currentPage++ }, enabled = currentPage < storyPages.size - 1) {
                Text("Next")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NameScreenPreview() {
    MyAndroidAppTheme {
        NameScreen(navController = rememberNavController())
    }
}

@Preview(showBackground = true)
@Composable
fun StoryScreenPreview() {
    MyAndroidAppTheme {
        StoryScreen(name = "Hero", storyViewModel = StoryViewModel())
    }
}
