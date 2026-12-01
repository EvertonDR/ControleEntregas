package br.com.erdelivery.app.core.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.erdelivery.app.app.ControleEntregasApplication
import br.com.erdelivery.app.feature.cadastro.CreateBairroViewModel
import br.com.erdelivery.app.feature.cadastro.CreateClienteViewModel
import br.com.erdelivery.app.feature.cadastro.CreateDeliveryViewModel
import br.com.erdelivery.app.feature.caixa.CaixaViewModel
import br.com.erdelivery.app.feature.entregas.aberto.EmAbertoViewModel
import br.com.erdelivery.app.feature.entregas.naopagas.NaoPagasViewModel
import br.com.erdelivery.app.feature.entregas.pagas.PagasViewModel
import br.com.erdelivery.app.feature.entregas.realizadas.RealizadasViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val c = entregasApplication().container
            EmAbertoViewModel(
                entregaRepository = c.entregaRepository,
                clienteRepository = c.clienteRepository,
                bairroRepository = c.bairroRepository,
                backupRepository = c.backupRepository,
                filterStore = c.filterStore,
                jsonExporter = c.jsonExporter,
                pdfExporter = c.pdfExporter
            )
        }
        initializer {
            val c = entregasApplication().container
            RealizadasViewModel(
                entregaRepository = c.entregaRepository,
                clienteRepository = c.clienteRepository,
                bairroRepository = c.bairroRepository,
                filterStore = c.filterStore,
                pdfExporter = c.pdfExporter
            )
        }
        initializer {
            val c = entregasApplication().container
            NaoPagasViewModel(
                entregaRepository = c.entregaRepository,
                clienteRepository = c.clienteRepository,
                bairroRepository = c.bairroRepository,
                pdfExporter = c.pdfExporter
            )
        }
        initializer {
            val c = entregasApplication().container
            PagasViewModel(
                entregaRepository = c.entregaRepository,
                clienteRepository = c.clienteRepository,
                bairroRepository = c.bairroRepository,
                custoRepository = c.custoRepository,
                filterStore = c.filterStore
            )
        }
        initializer {
            val c = entregasApplication().container
            CaixaViewModel(
                entregaRepository = c.entregaRepository,
                custoRepository = c.custoRepository
            )
        }
        initializer {
            val c = entregasApplication().container
            CreateDeliveryViewModel(
                entregaRepository = c.entregaRepository,
                clienteRepository = c.clienteRepository,
                bairroRepository = c.bairroRepository
            )
        }
        initializer {
            CreateClienteViewModel(entregasApplication().container.clienteRepository)
        }
        initializer {
            CreateBairroViewModel(entregasApplication().container.bairroRepository)
        }
    }
}

fun CreationExtras.entregasApplication(): ControleEntregasApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ControleEntregasApplication
