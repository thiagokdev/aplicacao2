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
// IMPORTAÇÕES CORRIGIDAS DO MATERIAL 3 (FIM DOS ERROS)
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api // Importação da anotação
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
// FIM DAS IMPORTAÇÕES CORRIGIDAS DO MATERIAL 3
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.aplicacao2.ui.theme.Aplicacao2Theme

// =========================================================================
// 1. MODELAGEM DE DADOS (Requisito: data class Project)
// =========================================================================

/**
 * [X] Modelagem de Dados: data class Project
 */
data class Project(
    val id: Int,
    val name: String,
    val description: String
)

// =========================================================================
// 2. LISTA DE DADOS ESTÁTICA (Requisito: Mock Data)
// =========================================================================

/**
 * [X] Lista de Dados: Lista estática (mock) com 6 projetos.
 */
val mockProjects = listOf(
    Project(1, "Sistema de Gestão de Clientes", "Sistema web para gerenciamento de leads e vendas."),
    Project(2, "Aplicativo de Receitas Saudáveis", "App mobile com banco de dados offline de receitas."),
    Project(3, "Website Responsivo para E-commerce", "Criação de front-end usando React e Tailwind CSS."),
    Project(4, "API RESTful em Kotlin/Spring Boot", "Serviço de backend para autenticação de usuários e dados."),
    Project(5, "Jogo 2D com Unity", "Protótipo de jogo de plataforma simples."),
    Project(6, "Dashboard de Analytics em Python", "Visualização de dados usando Pandas e Matplotlib.")
)

// =========================================================================
// 3. ENUMERADOR DE ROTAS
// =========================================================================

object Destinos {
    const val PROFILE = "profile"
    const val PROJECT_LIST = "project_list"
    // [X] Requisito: Rota com Argumento
    const val PROJECT_DETAIL = "project_detail/{projectId}"
    const val PROJECT_ID_KEY = "projectId"
}

// =========================================================================
// 4. MAIN ACTIVITY E NAVEGAÇÃO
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

/**
 * [X] Requisito: Arquitetura de Navegação (NavHost e NavController)
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Destinos.PROFILE // Começa na tela de perfil
    ) {
        // Rota 1: Tela de Perfil
        composable(Destinos.PROFILE) {
            ProfileScreen(navController = navController)
        }

        // Rota 2: Tela de Lista de Projetos
        composable(Destinos.PROJECT_LIST) {
            ProjectListScreen(navController = navController)
        }

        // Rota 3: Tela de Detalhes do Projeto
        composable(
            route = Destinos.PROJECT_DETAIL,
            arguments = listOf(navArgument(Destinos.PROJECT_ID_KEY) { type = NavType.IntType })
        ) { backStackEntry ->
            // [X] Requisito: Recebimento de Argumento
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

// =========================================================================
// 5.1 ProfileScreen (Antiga CartaoDeVisitasScreen)
// =========================================================================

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
            // ATENÇÃO: R.drawable.avatar requer que você tenha um arquivo chamado 'avatar.png' em res/drawable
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

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Tecnólogo em Sistemas para Internet",
            fontSize = 16.sp,
            color = Color(0xFF0077B5)
        )

        Spacer(modifier = Modifier.height(64.dp))

        Column(horizontalAlignment = Alignment.Start) {
            ContactRow(icon = Icons.Default.Phone, text = "(84) 99999-9999")
            Spacer(modifier = Modifier.height(16.dp))
            ContactRow(icon = Icons.Default.Email, text = "thiago.lopes@uern.com")
            Spacer(modifier = Modifier.height(16.dp))
            ContactRow(icon = Icons.Default.Share, text = "/in/seu-linkedin")
        }

        Spacer(modifier = Modifier.height(64.dp))

        // [X] Requisito: Navegação Simples (Botão)
        Button(
            onClick = {
                // Navega para a lista de projetos
                navController.navigate(Destinos.PROJECT_LIST)
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0077B5)),
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text("VER MEUS PROJETOS", color = Color.White)
        }
    }
}

@Composable
fun ContactRow(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF0077B5)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            fontSize = 14.sp,
            color = Color.Gray
        )
    }
}

// =========================================================================
// 5.2 ProjectListScreen (Tela de Lista)
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class) // Anotação para permitir o TopAppBar
@Composable
fun ProjectListScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meus Projetos (${mockProjects.size})") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0077B5), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { paddingValues ->
        // [X] Requisito: Lista Dinâmica (LazyColumn)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF0F4F8)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // [X] Requisito: Navegação com Argumento
            items(mockProjects) { project ->
                ProjectCard(project = project) { selectedId ->
                    // Navega para a rota de detalhes, passando o ID
                    navController.navigate("project_detail/$selectedId")
                }
            }
        }
    }
}

/**
 * [X] Requisito: Item de Lista Customizado (ProjectCard)
 */
@Composable
fun ProjectCard(project: Project, onProjectClick: (Int) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProjectClick(project.id) }, // <--- Clique que navega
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

// =========================================================================
// 5.3 ProjectDetailScreen (Tela de Detalhes)
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class) // Anotação para permitir o TopAppBar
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
                .background(Color(0xFFF0F4F8))
                .padding(16.dp),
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
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Este ID foi passado com sucesso da tela de lista!",
                fontSize = 16.sp,
                color = Color.Gray
            )
        }
    }
}

// =========================================================================
// 6. PREVIEWS
// =========================================================================

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    Aplicacao2Theme {
        // Na preview, mostramos a tela principal.
        ProfileScreen(navController = rememberNavController())
    }
}
