package com.example.android_news_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.android_news_app.data.Article
import com.example.android_news_app.data.RetrofitClient
import com.example.android_news_app.ui.theme.Android_News_AppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.min

class TopHeadlinesViewModel : ViewModel() {
    private val _headlinesState = MutableStateFlow<UiState<List<Article>>>(UiState.Loading)
    val headlinesState = _headlinesState.asStateFlow()

    private val _currentPage = MutableStateFlow(1)
    val currentPage = _currentPage.asStateFlow()

    private val _maxPages = MutableStateFlow(1)
    val maxPages = _maxPages.asStateFlow()

    fun fetchHeadlines(category: String, page: Int = 1) {
        viewModelScope.launch {
            _headlinesState.value = UiState.Loading
            _currentPage.value = page
            try {
                val response = RetrofitClient.instance.getTopHeadlines(category = category.lowercase(), page = page)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    _headlinesState.value = UiState.Success(body.articles)
                    val totalResults = body.totalResults.toDouble()
                    val calculatedMaxPages = ceil(totalResults / 20.0).toInt()
                    _maxPages.value = min(5, calculatedMaxPages)
                } else {
                    _headlinesState.value = UiState.Error("Error: ${response.message()}")
                }
            } catch (e: Exception) {
                _headlinesState.value = UiState.Error("Failed to connect: ${e.message}")
            }
        }
    }
}

class TopHeadlinesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Android_News_AppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TopHeadlinesScreen()
                }
            }
        }
    }
}

@Composable
fun TopHeadlinesScreen(viewModel: TopHeadlinesViewModel = viewModel()) {
    val headlinesState by viewModel.headlinesState.collectAsState()
    val currentPage by viewModel.currentPage.collectAsState()
    val maxPages by viewModel.maxPages.collectAsState()

    val categories = listOf("Business", "Entertainment", "General", "Health", "Science", "Sports", "Technology")
    val context = LocalContext.current
    val preferenceManager = remember { PreferenceManager(context) }
    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(preferenceManager.getTopHeadlineCategory(categories[0])) }

    LaunchedEffect(selectedCategory) {
        viewModel.fetchHeadlines(selectedCategory, page = 1)
    }

    Column(modifier = Modifier.padding(16.dp)) {
        CategoryDropdown(
            categories = categories,
            selectedCategory = selectedCategory,
            onCategorySelected = {
                selectedCategory = it
                preferenceManager.saveTopHeadlineCategory(it)
            },
            expanded = expanded,
            onExpandedChange = { expanded = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        PagingControls(
            currentPage = currentPage,
            maxPages = maxPages,
            onPrevious = { viewModel.fetchHeadlines(selectedCategory, currentPage - 1) },
            onNext = { viewModel.fetchHeadlines(selectedCategory, currentPage + 1) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (val state = headlinesState) {
            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            is UiState.Error -> Text(text = state.message, color = MaterialTheme.colorScheme.error)
            is UiState.Success -> {
                if (state.data.isEmpty()) {
                    Text(stringResource(R.string.no_headlines_found))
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
fun PagingControls(
    currentPage: Int,
    maxPages: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onPrevious,
            enabled = currentPage > 1
        ) {
            Text(stringResource(R.string.previous))
        }
        if (maxPages > 0) {
            Text(stringResource(R.string.page_of, currentPage, maxPages))
        }
        Button(
            onClick = onNext,
            enabled = currentPage < maxPages
        ) {
            Text(stringResource(R.string.next))
        }
    }
}