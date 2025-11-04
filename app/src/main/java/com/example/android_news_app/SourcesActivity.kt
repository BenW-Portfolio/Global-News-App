package com.example.android_news_app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.android_news_app.data.RetrofitClient
import com.example.android_news_app.data.Source
import com.example.android_news_app.ui.theme.Android_News_AppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SourcesViewModel : ViewModel() {
    private val _sourcesState = MutableStateFlow<UiState<List<Source>>>(UiState.Loading)
    val sourcesState = _sourcesState.asStateFlow()

    fun fetchSources(category: String) {
        viewModelScope.launch {
            _sourcesState.value = UiState.Loading
            try {
                val response = RetrofitClient.instance.getSources(category = category.lowercase())
                if (response.isSuccessful && response.body() != null) {
                    _sourcesState.value = UiState.Success(response.body()!!.sources)
                } else {
                    _sourcesState.value = UiState.Error("Error: ${response.message()}")
                }
            } catch (e: Exception) {
                _sourcesState.value = UiState.Error("Failed to connect: ${e.message}")
            }
        }
    }
}

class SourcesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val searchTerm = intent.getStringExtra("SEARCH_TERM") ?: "No search term"

        setContent {
            Android_News_AppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SourcesScreen(searchTerm = searchTerm)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourcesScreen(
    searchTerm: String,
    viewModel: SourcesViewModel = viewModel()
) {
    val sourcesState by viewModel.sourcesState.collectAsState()
    val categories = listOf("Business", "Entertainment", "General", "Health", "Science", "Sports", "Technology")
    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(categories[0]) }
    val context = LocalContext.current

    LaunchedEffect(selectedCategory) {
        viewModel.fetchSources(selectedCategory)
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Search for: '$searchTerm'",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        CategoryDropdown(
            categories = categories,
            selectedCategory = selectedCategory,
            onCategorySelected = {
                selectedCategory = it
            },
            expanded = expanded,
            onExpandedChange = { expanded = it }
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val intent = Intent(context, ResultsActivity::class.java).apply {
                    putExtra("SEARCH_TERM", searchTerm)
                }
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Skip Source Selection")
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (val state = sourcesState) {
            is UiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            is UiState.Error -> {
                Text(text = state.message, color = MaterialTheme.colorScheme.error)
            }
            is UiState.Success -> {
                LazyColumn {
                    items(state.data) { source ->
                        SourceItem(source = source, searchTerm = searchTerm)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit
) {
    Column {
        OutlinedTextField(
            value = selectedCategory,
            onValueChange = { },
            readOnly = true,
            label = { Text("Category") },
            trailingIcon = {
                IconButton(onClick = { onExpandedChange(!expanded) }) {
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = "Dropdown")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            categories.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category) },
                    onClick = {
                        onCategorySelected(category)
                        onExpandedChange(false)
                    }
                )
            }
        }
    }
}


@Composable
fun SourceItem(source: Source, searchTerm: String) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable {
                val intent = Intent(context, ResultsActivity::class.java).apply {
                    putExtra("SEARCH_TERM", searchTerm)
                    putExtra("SOURCE_ID", source.id)
                    putExtra("SOURCE_NAME", source.name)
                }
                context.startActivity(intent)
            },
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = source.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            Text(text = source.description ?: "No description available.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SourcesScreenPreview() {
    Android_News_AppTheme {
        SourcesScreen(searchTerm = "Android")
    }
}