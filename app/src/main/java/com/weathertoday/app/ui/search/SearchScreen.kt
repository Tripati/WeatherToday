package com.weathertoday.app.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.weathertoday.app.domain.model.City

@Composable
fun SearchScreen(
    uiState: SearchUiState,
    onQueryChanged: (String) -> Unit,
    onCitySelected: (City) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                onQueryChanged(it)
            },
            label = { Text("Search City...") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when (uiState) {
                is SearchUiState.Idle -> {
                    Text("Type a city name to search")
                }
                is SearchUiState.Loading -> {
                    CircularProgressIndicator()
                }
                is SearchUiState.Error -> {
                    Text("Error: ${uiState.message}", color = MaterialTheme.colorScheme.error)
                }
                is SearchUiState.Success -> {
                    if (uiState.cities.isEmpty()) {
                        Text("No cities found")
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(uiState.cities) { city ->
                                CityItem(city = city, onClick = { onCitySelected(city) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CityItem(city: City, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = city.name, style = MaterialTheme.typography.titleMedium)
            val subtitle = listOfNotNull(city.adminRegion, city.country).joinToString(", ")
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
