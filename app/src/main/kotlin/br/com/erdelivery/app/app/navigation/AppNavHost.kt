package br.com.erdelivery.app.app.navigation

import br.com.erdelivery.app.core.ui.component.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLocation
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Motorcycle
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.com.erdelivery.app.app.ControleEntregasApplication
import br.com.erdelivery.app.core.data.EntregaFilter
import br.com.erdelivery.app.feature.cadastro.CreateBairroScreen
import br.com.erdelivery.app.feature.cadastro.CreateClienteScreen
import br.com.erdelivery.app.feature.cadastro.CreateDeliveryScreen
import br.com.erdelivery.app.feature.caixa.CaixaScreen
import br.com.erdelivery.app.feature.entregas.aberto.EmAbertoScreen
import br.com.erdelivery.app.feature.entregas.naopagas.NaoPagasScreen
import br.com.erdelivery.app.feature.entregas.pagas.PagasScreen
import br.com.erdelivery.app.feature.entregas.realizadas.RealizadasScreen
import kotlinx.coroutines.launch
import java.util.Calendar

private enum class FilterMode { DIA, SEMANA, MES, ANO }

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val context = LocalContext.current
    val filterStore = remember(context) {
        (context.applicationContext as ControleEntregasApplication).container.filterStore
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    val showFab = currentDestination?.hasRoute<AppRoute.EmAberto>() == true
    var isExpanded by remember { mutableStateOf(false) }
    var showGlobalFilterDialog by remember { mutableStateOf(false) }
    var selectedFilterMode by remember { mutableStateOf(FilterMode.DIA) }
    var showNativeDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar {
                bottomNavItems.take(2).forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, null) },
                        label = { Text(item.label) },
                        selected = currentDestination?.hasRoute(item.route::class) == true,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                NavigationBarItem(
                    icon = { Icon(Icons.Default.DateRange, null) },
                    label = { Text("Filtrar") },
                    selected = false,
                    onClick = { showGlobalFilterDialog = true }
                )

                bottomNavItems.takeLast(2).forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, null) },
                        label = { Text(item.label) },
                        selected = currentDestination?.hasRoute(item.route::class) == true,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            if (showFab) {
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (isExpanded) {
                        FloatingActionButton(onClick = {
                            navController.navigate(AppRoute.CreateDelivery)
                            isExpanded = false
                        }) {
                            Icon(Icons.Default.Motorcycle, null)
                        }
                        FloatingActionButton(onClick = {
                            navController.navigate(AppRoute.CreateCliente)
                            isExpanded = false
                        }) {
                            Icon(Icons.Default.PersonAdd, null)
                        }
                        FloatingActionButton(onClick = {
                            navController.navigate(AppRoute.CreateBairro)
                            isExpanded = false
                        }) {
                            Icon(Icons.Default.AddLocation, null)
                        }
                    }
                    FloatingActionButton(onClick = { isExpanded = !isExpanded }) {
                        Icon(if (isExpanded) Icons.Default.Close else Icons.Default.Add, null)
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.EmAberto,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<AppRoute.EmAberto> {
                EmAbertoScreen(onShowMessage = showMessage)
            }
            composable<AppRoute.Realizadas> {
                RealizadasScreen(onShowMessage = showMessage)
            }
            composable<AppRoute.NaoPagas> {
                NaoPagasScreen(onShowMessage = showMessage)
            }
            composable<AppRoute.Pagas> {
                PagasScreen(onNavigateToCaixa = { navController.navigate(AppRoute.Caixa) })
            }
            composable<AppRoute.Caixa> {
                CaixaScreen()
            }
            composable<AppRoute.CreateDelivery> {
                CreateDeliveryScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable<AppRoute.CreateBairro> {
                CreateBairroScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable<AppRoute.CreateCliente> {
                CreateClienteScreen(onNavigateBack = { navController.popBackStack() })
            }
        }
    }

    if (showGlobalFilterDialog) {
        AlertDialog(
            onDismissRequest = { showGlobalFilterDialog = false },
            title = { Text("Filtrar Entregas") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Escolha o tipo de filtro:")
                    OutlinedButton(
                        onClick = {
                            selectedFilterMode = FilterMode.DIA
                            showGlobalFilterDialog = false
                            showNativeDatePicker = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📅 Por Dia")
                    }
                    OutlinedButton(
                        onClick = {
                            selectedFilterMode = FilterMode.SEMANA
                            showGlobalFilterDialog = false
                            showNativeDatePicker = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🗓️ Por Semana")
                    }
                    OutlinedButton(
                        onClick = {
                            selectedFilterMode = FilterMode.MES
                            showGlobalFilterDialog = false
                            showNativeDatePicker = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📆 Por Mês")
                    }
                    OutlinedButton(
                        onClick = {
                            selectedFilterMode = FilterMode.ANO
                            showGlobalFilterDialog = false
                            showNativeDatePicker = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🏢 Por Ano")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = {
                    when {
                        currentDestination?.hasRoute<AppRoute.EmAberto>() == true ->
                            filterStore.setEmAbertoFilter(EntregaFilter.Todos)
                        currentDestination?.hasRoute<AppRoute.Realizadas>() == true ->
                            filterStore.setRealizadasFilter(EntregaFilter.Todos)
                        currentDestination?.hasRoute<AppRoute.Pagas>() == true ->
                            filterStore.setPagasFilter(EntregaFilter.Todos)
                    }
                    showGlobalFilterDialog = false
                }) { Text("Limpar Filtro") }
            }
        )
    }

    if (showNativeDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showNativeDatePicker = false },
            onDateSet = { year, month, day ->
                val cal = Calendar.getInstance().apply { set(year, month, day) }
                val filter: EntregaFilter = when (selectedFilterMode) {
                    FilterMode.DIA -> EntregaFilter.Dia(cal.time)
                    FilterMode.SEMANA -> EntregaFilter.Semana(cal.time)
                    FilterMode.MES -> EntregaFilter.Mes(year, month)
                    FilterMode.ANO -> EntregaFilter.Ano(year)
                }
                when {
                    currentDestination?.hasRoute<AppRoute.EmAberto>() == true ->
                        filterStore.setEmAbertoFilter(filter)
                    currentDestination?.hasRoute<AppRoute.Realizadas>() == true ->
                        filterStore.setRealizadasFilter(filter)
                    currentDestination?.hasRoute<AppRoute.Pagas>() == true ->
                        filterStore.setPagasFilter(filter)
                }
                showNativeDatePicker = false
            },
            initialDate = Calendar.getInstance()
        )
    }
}
