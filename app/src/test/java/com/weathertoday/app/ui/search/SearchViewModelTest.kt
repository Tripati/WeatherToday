package com.weathertoday.app.ui.search

import app.cash.turbine.test
import com.weathertoday.app.domain.model.City
import com.weathertoday.app.domain.repository.SearchRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val searchRepository: SearchRepository = mockk()
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = SearchViewModel(searchRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun successful_city_search() = runTest(testDispatcher) {
        val cities = listOf(City(1L, "London", 51.5, -0.1, "United Kingdom", "England"))
        coEvery { searchRepository.searchCities("London") } returns flowOf(Result.success(cities))

        viewModel.uiState.test {
            assertEquals(SearchUiState.Idle, awaitItem())

            viewModel.onQueryChanged("London")
            // Advance time for debounce
            testDispatcher.scheduler.advanceTimeBy(350)

            assertEquals(SearchUiState.Loading, awaitItem())
            val successState = awaitItem() as SearchUiState.Success
            assertEquals(cities, successState.cities)
        }
    }

    @Test
    fun empty_search_results() = runTest(testDispatcher) {
        coEvery { searchRepository.searchCities("UnknownCity") } returns flowOf(Result.success(emptyList()))

        viewModel.uiState.test {
            assertEquals(SearchUiState.Idle, awaitItem())

            viewModel.onQueryChanged("UnknownCity")
            testDispatcher.scheduler.advanceTimeBy(350)

            assertEquals(SearchUiState.Loading, awaitItem())
            val successState = awaitItem() as SearchUiState.Success
            assertEquals(emptyList<City>(), successState.cities)
        }
    }

    @Test
    fun network_failure() = runTest(testDispatcher) {
        coEvery { searchRepository.searchCities("London") } returns flowOf(Result.failure(IOException("Network error")))

        viewModel.uiState.test {
            assertEquals(SearchUiState.Idle, awaitItem())

            viewModel.onQueryChanged("London")
            testDispatcher.scheduler.advanceTimeBy(350)

            assertEquals(SearchUiState.Loading, awaitItem())
            val errorState = awaitItem() as SearchUiState.Error
            assertEquals("Network error", errorState.message)
        }
    }

    @Test
    fun search_query_validation() = runTest(testDispatcher) {
        viewModel.uiState.test {
            assertEquals(SearchUiState.Idle, awaitItem())

            // Blank query should not trigger repository call
            viewModel.onQueryChanged("   ")
            testDispatcher.scheduler.advanceTimeBy(350)
            // Should remain Idle or show empty state without calling repo
            expectNoEvents()
        }
    }

    @Test
    fun debounce_and_cancellation_of_previous_searches() = runTest(testDispatcher) {
        val citiesLon = listOf(City(1L, "London", 51.5, -0.1, "UK", "England"))
        val citiesPar = listOf(City(2L, "Paris", 48.8, 2.3, "France", "Île-de-France"))

        coEvery { searchRepository.searchCities("Lon") } returns flowOf(Result.success(emptyList()))
        coEvery { searchRepository.searchCities("London") } returns flowOf(Result.success(citiesLon))

        viewModel.uiState.test {
            assertEquals(SearchUiState.Idle, awaitItem())

            viewModel.onQueryChanged("Lon")
            testDispatcher.scheduler.advanceTimeBy(100) // Before debounce (300ms)

            viewModel.onQueryChanged("London")
            testDispatcher.scheduler.advanceTimeBy(350) // After debounce

            assertEquals(SearchUiState.Loading, awaitItem())
            val successState = awaitItem() as SearchUiState.Success
            assertEquals(citiesLon, successState.cities)
        }
    }
}
