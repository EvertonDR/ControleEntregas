package br.com.erdelivery.app.feature.cadastro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.erdelivery.app.core.data.repository.ClienteRepository
import br.com.erdelivery.app.core.database.entity.ClienteEntity
import kotlinx.coroutines.launch

class CreateClienteViewModel(
    private val clienteRepository: ClienteRepository
) : ViewModel() {

    fun inserirCliente(nome: String) = viewModelScope.launch {
        clienteRepository.insertCliente(ClienteEntity(nome = nome))
    }
}
