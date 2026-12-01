package br.com.erdelivery.app.core.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EntregasFilterStore {
    private val _emAbertoFilter = MutableStateFlow<EntregaFilter>(EntregaFilter.Todos)
    val emAbertoFilter: StateFlow<EntregaFilter> = _emAbertoFilter.asStateFlow()

    private val _realizadasFilter = MutableStateFlow<EntregaFilter>(EntregaFilter.Dia(Date()))
    val realizadasFilter: StateFlow<EntregaFilter> = _realizadasFilter.asStateFlow()

    private val _pagasFilter = MutableStateFlow<EntregaFilter>(EntregaFilter.Todos)
    val pagasFilter: StateFlow<EntregaFilter> = _pagasFilter.asStateFlow()

    val emAbertoData: StateFlow<String?>
        get() = MutableStateFlow(_emAbertoFilter.value.label()).asStateFlow()

    val realizadasData: StateFlow<String?>
        get() = MutableStateFlow(_realizadasFilter.value.label()).asStateFlow()

    val pagasData: StateFlow<String?>
        get() = MutableStateFlow(_pagasFilter.value.label()).asStateFlow()

    fun setEmAbertoFilter(filter: EntregaFilter) {
        _emAbertoFilter.value = filter
    }

    fun setRealizadasFilter(filter: EntregaFilter) {
        _realizadasFilter.value = filter
    }

    fun setPagasFilter(filter: EntregaFilter) {
        _pagasFilter.value = filter
    }

    fun setEmAbertoData(date: Date?) {
        _emAbertoFilter.value = date?.let { EntregaFilter.Dia(it) } ?: EntregaFilter.Todos
    }

    fun setRealizadasData(date: Date?) {
        _realizadasFilter.value = date?.let { EntregaFilter.Dia(it) } ?: EntregaFilter.Todos
    }

    fun setPagasData(date: Date?) {
        _pagasFilter.value = date?.let { EntregaFilter.Dia(it) } ?: EntregaFilter.Todos
    }

    private fun Date.format(): String =
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(this)
}
