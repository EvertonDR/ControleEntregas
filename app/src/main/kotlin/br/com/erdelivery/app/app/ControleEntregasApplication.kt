package br.com.erdelivery.app.app

import android.app.Application
import br.com.erdelivery.app.core.di.AppContainer
import br.com.erdelivery.app.core.di.DefaultAppContainer

class ControleEntregasApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
