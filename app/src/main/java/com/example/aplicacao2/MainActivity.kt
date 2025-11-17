package com.example.aplicacao2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.aplicacao2.ui.theme.Aplicacao2Theme
import com.example.aplicacao2.data.local.AppDatabase
import com.example.aplicacao2.data.local.ProjectEntity
import com.example.aplicacao2.data.remote.RetrofitClient
import com.example.aplicacao2.domain.ProjectRepository
import com.example.aplicacao2.presentation.ProjectViewModel


// =========================================================================
// 1. MODELAGEM DE DADOS (Mantida da Fase 2 para o ProjectCard)
// =========================================================================

data class Project(
    val id: Int,
    val name: String,
    val description: String
)

// =========================================================================
// 3. ENUMERADOR DE ROTAS (Mantido da Fase 2)
// =========================================================================

object Destinos {
    const val PROFILE = "profile"
    const val PROJECT_LIST = "project_list"
    const val PROJECT_DETAIL = "project_detail/{projectId}"
    const val PROJECT_ID_KEY = "projectId"
}

// =========================================================================
// 4. MAIN ACTIVITY E NAVEGAÇÃO (Mantidos da Fase 2)
// =========================================================================

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Aplicacao2Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation() // Chama o sistema de navegação
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Destinos.PROFILE // Começa na tela de perfil
    ) {
        composable(Destinos.PROFILE) {
            ProfileScreen(navController = navController)
        }

        // Rota 2: Tela de Lista de Projetos (AGORA DINÂMICA)
        composable(Destinos.PROJECT_LIST) {
            ProjectListScreen(navController = navController) // Chama a nova função dinâmica
        }

        composable(
            route = Destinos.PROJECT_DETAIL,
            arguments = listOf(navArgument(Destinos.PROJECT_ID_KEY) { type = NavType.IntType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getInt(Destinos.PROJECT_ID_KEY)
            ProjectDetailScreen(
                navController = navController,
                projectId = projectId ?: 0 // Recebe o ID do projeto
            )
        }
    }
}

// =========================================================================
// 5. TELAS COM NOVAS FUNCIONALIDADES
// =========================================================================

// 5.1 ProfileScreen (Mantida da Fase 2)
@Composable
fun ProfileScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F4F8))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Conteúdo do Cartão de Visitas (mantido da Fase 1)
        Image(
            painter = painterResource(id = R.drawable.avatar),
            contentDescription = "Imagem de Perfil",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Thiago Lopes da Silva",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(64.dp))

        Button(
            onClick = {
                navController.navigate(Destinos.PROJECT_LIST)
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0077B5)),
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text("VER MEUS PROJETOS", color = Color.White)
        }
    }
}

// 5.2 ProjectListScreen (SUBSTITUÍDA PELA VERSÃO DINÂMICA - FASE 3)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectListScreen(navController: NavController) {

    // --- 1. CONSTRUINDO AS DEPENDÊNCIAS (Injeção Manual) ---
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context.applicationContext)
    val apiService = RetrofitClient.instance
    val repository = ProjectRepository(db.projectDao(), apiService)
    val viewModelFactory = ProjectViewModel.Factory(repository)

    // --- 2. CRIANDO O VIEWMODEL ---
    val viewModel: ProjectViewModel = viewModel(factory = viewModelFactory)

    // --- 3. OBSERVANDO O ESTADO (UI REATIVA) ---
    val uiState by viewModel.uiState.collectAsState()

    // --- 4. A TELA (UI) ---
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meus Projetos (Dinâmico)") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0077B5), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF0F4F8)),
            contentAlignment = Alignment.Center
        ) {

            // Requisito: Mostrar Indicador de Carregamento
            if (uiState.isLoading) {
                CircularProgressIndicator()
            }
            // Requisito: Mostrar a Lista (se não estiver carregando)
            else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    // Usamos os 'projects' vindos do 'uiState' (do Room/API)
                    items(uiState.projects) { projectEntity ->

                        // Convertemos a 'ProjectEntity' (do Room) de volta
                        // para a 'Project' (data class da Fase 2)
                        // para que o seu 'ProjectCard' funcione sem
                        // precisar ser alterado.
                        val project = Project(
                            id = projectEntity.id.toInt(),
                            name = projectEntity.name,
                            description = projectEntity.description ?: "Sem descrição"
                        )

                        // Reutilizando seu 'ProjectCard' da Fase 2
                        ProjectCard(project = project) { selectedId ->
                            // Navega para a rota de detalhes, passando o ID
                            navController.navigate("project_detail/$selectedId")
                        }
                    }
                }
            }

            // (Opcional) Mostrar mensagem de erro se a API falhar
            uiState.error?.let { error ->
                Text(
                    text = "Falha ao carregar: $error",
                    color = Color.Red,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}


/**
 * [X] Requisito: Item de Lista Customizado (ProjectCard) - MANTIDO DA FASE 2
 */
@Composable
fun ProjectCard(project: Project, onProjectClick: (Int) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProjectClick(project.id) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "ID #${project.id}: ${project.name}",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0077B5)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = project.description,
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}

// 5.3 ProjectDetailScreen (Mantida da Fase 2)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(navController: NavController, projectId: Int) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalhes do Projeto") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0077B5), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF0F4F8)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // [X] Requisito: Recebimento de Argumento (Exibir o ID)
            Text(
                text = "Você está na tela de detalhes do Projeto:",
                fontSize = 20.sp,
                color = Color.DarkGray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "ID Recebido: $projectId",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0077B5)
            )
        }
    }
}

// 6. PREVIEWS (Mantido da Fase 2)
@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    Aplicacao2Theme {
        ProfileScreen(navController = rememberNavController())
    }
}