package br.com.erdelivery.app.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.erdelivery.app.app.navigation.AppNavHost
import br.com.erdelivery.app.core.ui.theme.ControleEntregasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ControleEntregasTheme {
                AppNavHost()
            }
        }
    }
}
