package com.example.android_news_app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.android_news_app.data.Article
import com.example.android_news_app.data.RetrofitClient
import com.example.android_news_app.ui.theme.Android_News_AppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ResultsViewModel : ViewModel() {
    private val _articlesState = MutableStateFlow<UiState<List<Article>>>(UiState.Loading)
    val articlesState = _articlesState.asStateFlow()

    fun fetchArticles(searchTerm: String, sourceId: String?) {
        viewModelScope.launch {
            _articlesState.value = UiState.Loading
            try {
                val response = RetrofitClient.instance.getEverything(query = searchTerm, sources = sourceId)
                if (response.isSuccessful && response.body() != null) {
                    _articlesState.value = UiState.Success(response.body()!!.articles)
                } else {
                    _articlesState.value = UiState.Error("Error: ${response.message()}")
                }
            } catch (e: Exception) {
                _articlesState.value = UiState.Error("Failed to connect: ${e.message}")
            }
        }
    }
}

class ResultsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val searchTerm = intent.getStringExtra("SEARCH_TERM") ?: ""
        val sourceId = intent.getStringExtra("SOURCE_ID")
        val sourceName = intent.getStringExtra("SOURCE_NAME")

        setContent {
            Android_News_AppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ResultsScreen(
                        searchTerm = searchTerm,
                        sourceId = sourceId,
                        sourceName = sourceName
                    )
                }
            }
        }
    }
}

@Composable
fun ResultsScreen(
    searchTerm: String,
    sourceId: String?,
    sourceName: String?,
    viewModel: ResultsViewModel = viewModel()
) {
    val articlesState by viewModel.articlesState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchArticles(searchTerm, sourceId)
    }

    val title = if (sourceName != null) {
        "$sourceName results for '$searchTerm'"
    } else {
        "Results for '$searchTerm'"
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 16.dp))

        when (val state = articlesState) {
            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            is UiState.Error -> Text(text = state.message, color = MaterialTheme.colorScheme.error)
            is UiState.Success -> {
                if (state.data.isEmpty()) {
                    Text("No articles found.")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(state.data) { article ->
                            ArticleItem(article = article)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ArticleItem(article: Article) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                article.url?.let { url ->
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                }
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            AsyncImage(
                model = article.imageUrl,
                contentDescription = "Article thumbnail",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentScale = ContentScale.Crop,
                error = null // Or a placeholder drawable
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = article.source?.name ?: "Unknown Source",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = article.title ?: "No Title",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = article.description ?: "No description available.",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ResultsScreenPreview() {
    Android_News_AppTheme {
        // This is a simplified preview and won't show live data
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Results for 'Android'")
        }
    }
}