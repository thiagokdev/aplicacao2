package com.example.aplicacao2.domain

import com.example.aplicacao2.data.local.ProjectDao
import com.example.aplicacao2.data.local.ProjectEntity
import com.example.aplicacao2.data.remote.ApiService
import com.example.aplicacao2.data.remote.GithubRepo
import kotlinx.coroutines.flow.Flow

// Repositório gerencia as fontes de dados
class ProjectRepository(
    private val projectDao: ProjectDao,
    private val apiService: ApiService
) {

    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()

    // Lógica de Sincronização
    suspend fun refreshProjects(user: String) {
        try {
            val remoteRepos = apiService.getRepos(user)
            val projectEntities = remoteRepos.map { it.toProjectEntity() }
            projectDao.insertAll(projectEntities)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

// Função de mapeamento DTO -> Entity
private fun GithubRepo.toProjectEntity(): ProjectEntity {
    return ProjectEntity(
        id = this.id,
        name = this.name,
        description = this.description ?: "Sem descrição"
    )
}