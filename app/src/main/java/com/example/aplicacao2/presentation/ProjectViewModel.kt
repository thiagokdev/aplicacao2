package com.example.aplicacao2.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aplicacao2.domain.ProjectRepository
import com.example.aplicacao2.data.local.ProjectEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Estado da UI
data class ProjectUiState(
    val projects: List<ProjectEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class ProjectViewModel(
    private val repository: ProjectRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProjectUiState())
    val uiState: StateFlow<ProjectUiState> = _uiState.asStateFlow()

    init {
        listenToProjectUpdates()
        fetchDataFromApi()
    }

    private fun listenToProjectUpdates() {
        viewModelScope.launch {
            repository.allProjects.collect { projectsFromDb ->
                _uiState.update { currentState ->
                    currentState.copy(projects = projectsFromDb)
                }
            }
        }
    }

    private fun fetchDataFromApi() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                // TROQUE PELA SUA TAG REAL DO GITHUB
                repository.refreshProjects("thiagokdev")
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    // Factory para injeção de dependência
    class Factory(private val repository: ProjectRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ProjectViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ProjectViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}