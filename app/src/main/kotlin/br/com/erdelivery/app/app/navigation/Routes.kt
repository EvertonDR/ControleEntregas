package br.com.erdelivery.app.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

sealed interface AppRoute {
    @Serializable data object EmAberto : AppRoute
    @Serializable data object Realizadas : AppRoute
    @Serializable data object NaoPagas : AppRoute
    @Serializable data object Pagas : AppRoute
    @Serializable data object Caixa : AppRoute
    @Serializable data object CreateDelivery : AppRoute
    @Serializable data object CreateBairro : AppRoute
    @Serializable data object CreateCliente : AppRoute
}

data class BottomNavItem(
    val route: AppRoute,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(AppRoute.EmAberto, "Em Aberto", Icons.AutoMirrored.Filled.List),
    BottomNavItem(AppRoute.Realizadas, "Realizadas", Icons.Default.CheckCircle),
    BottomNavItem(AppRoute.NaoPagas, "Não Pagas", Icons.Default.MoneyOff),
    BottomNavItem(AppRoute.Pagas, "Pagas", Icons.Default.Done)
)
