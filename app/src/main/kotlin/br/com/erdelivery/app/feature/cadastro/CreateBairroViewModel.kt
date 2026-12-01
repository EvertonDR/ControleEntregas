package br.com.erdelivery.app.feature.cadastro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.erdelivery.app.core.data.repository.BairroRepository
import br.com.erdelivery.app.core.database.entity.BairroEntity
import kotlinx.coroutines.launch

class CreateBairroViewModel(
    private val bairroRepository: BairroRepository
) : ViewModel() {

    fun inserirBairro(nome: String, valorEntrega: Double, cidade: String) = viewModelScope.launch {
        bairroRepository.insertBairro(
            BairroEntity(nome = nome, valorEntrega = valorEntrega, cidade = cidade)
        )
    }
}
