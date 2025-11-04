package com.example.android_news_app

import android.location.Geocoder
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.android_news_app.data.Article
import com.example.android_news_app.data.RetrofitClient
import com.example.android_news_app.ui.theme.Android_News_AppTheme
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class MapsViewModel : ViewModel() {
    private val _articlesState = MutableStateFlow<UiState<List<Article>>>(UiState.Success(emptyList()))
    val articlesState = _articlesState.asStateFlow()

    fun fetchLocalArticles(locationName: String) {
        viewModelScope.launch {
            _articlesState.value = UiState.Loading
            try {
                val response = RetrofitClient.instance.getEverythingInTitle(query = locationName)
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

class MapsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Android_News_AppTheme {
                MapsScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapsScreen(viewModel: MapsViewModel = viewModel()) {
    val bottomSheetState = rememberBottomSheetScaffoldState(
        bottomSheetState = SheetState(
            skipPartiallyExpanded = false,
            initialValue = SheetValue.PartiallyExpanded,
            density = LocalDensity.current
        )
    )
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val preferenceManager = remember { PreferenceManager(context) }
    var selectedLatLng by remember { mutableStateOf(preferenceManager.getMapLocation()) }
    var locationName by remember { mutableStateOf<String?>(null) }
    val articlesState by viewModel.articlesState.collectAsState()

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(39.8283, -98.5795), 3f)
    }

    LaunchedEffect(Unit) {
        selectedLatLng?.let { savedLatLng ->
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                val addresses = geocoder.getFromLocation(savedLatLng.latitude, savedLatLng.longitude, 1)
                if (addresses != null && addresses.isNotEmpty()) {
                    val address = addresses[0]
                    val searchName = address.adminArea ?: address.countryName ?: "news"
                    locationName = searchName
                    viewModel.fetchLocalArticles(searchName)
                }
            } catch (e: Exception) {
                locationName = "Error"
            }
        }
    }

    BottomSheetScaffold(
        scaffoldState = bottomSheetState,
        sheetPeekHeight = 128.dp,
        sheetContent = {
            LocalNewsSheetContent(
                articlesState = articlesState,
                locationName = locationName
            )
        }
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding)) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                onMapLongClick = { latLng ->
                    selectedLatLng = latLng
                    preferenceManager.saveMapLocation(latLng)
                    try {
                        val geocoder = Geocoder(context, Locale.getDefault())
                        val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
                        if (addresses != null && addresses.isNotEmpty()) {
                            val address = addresses[0]
                            val searchName = address.adminArea ?: address.countryName ?: "news"
                            locationName = searchName
                            viewModel.fetchLocalArticles(searchName)
                            scope.launch { bottomSheetState.bottomSheetState.expand() }
                        }
                    } catch (e: Exception) {
                        locationName = "Error"
                    }
                }
            ) {
                selectedLatLng?.let {
                    Marker(
                        state = MarkerState(position = it),
                        title = stringResource(R.string.news_for_location, locationName ?: "")
                    )
                }
            }
        }
    }
}

@Composable
fun LocalNewsSheetContent(articlesState: UiState<List<Article>>, locationName: String?) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = if (locationName != null) stringResource(R.string.maps_results_for, locationName) else stringResource(R.string.maps_long_press_prompt),
            style = MaterialTheme.typography.headlineSmall
        )

        when (val state = articlesState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Error -> {
                Text(text = state.message, color = MaterialTheme.colorScheme.error)
            }
            is UiState.Success -> {
                if (state.data.isEmpty() && locationName != null) {
                    Text(stringResource(R.string.no_articles_found))
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(state.data) { article ->
                            ArticleItem(article = article)
                        }
                    }
                }
            }
        }
    }
}