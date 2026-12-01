package br.com.erdelivery.app.core.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed interface EntregaFilter {
    data object Todos : EntregaFilter
    data class Dia(val date: Date = Date()) : EntregaFilter
    data class Semana(val date: Date = Date()) : EntregaFilter
    data class Mes(val year: Int, val month: Int) : EntregaFilter
    data class Ano(val year: Int) : EntregaFilter

    fun label(): String? {
        val sdfDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val sdfMonth = SimpleDateFormat("MMMM/yyyy", Locale.forLanguageTag("pt-BR"))
        return when (this) {
            is Todos -> null
            is Dia -> sdfDate.format(date)
            is Semana -> {
                val cal = Calendar.getInstance(Locale.getDefault()).apply {
                    time = date
                    firstDayOfWeek = Calendar.MONDAY
                    set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                }
                val start = sdfDate.format(cal.time)
                cal.add(Calendar.DAY_OF_WEEK, 6)
                val end = sdfDate.format(cal.time)
                "Semana ($start a $end)"
            }
            is Mes -> {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                }
                sdfMonth.format(cal.time).replaceFirstChar { it.uppercase() }
            }
            is Ano -> "Ano $year"
        }
    }

    fun matches(dateStr: String): Boolean {
        if (this is Todos) return true
        val sdfInput = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val deliveryDate = try {
            sdfInput.parse(dateStr) ?: return false
        } catch (_: Exception) {
            return false
        }

        val calDelivery = Calendar.getInstance(Locale.getDefault()).apply { time = deliveryDate }

        return when (this) {
            is Todos -> true
            is Dia -> {
                val calTarget = Calendar.getInstance(Locale.getDefault()).apply { time = date }
                (calDelivery.get(Calendar.YEAR) == calTarget.get(Calendar.YEAR)) &&
                (calDelivery.get(Calendar.DAY_OF_YEAR) == calTarget.get(Calendar.DAY_OF_YEAR))
            }
            is Semana -> {
                val calTarget = Calendar.getInstance(Locale.getDefault()).apply {
                    time = date
                    firstDayOfWeek = Calendar.MONDAY
                }
                calDelivery.firstDayOfWeek = Calendar.MONDAY
                (calDelivery.get(Calendar.YEAR) == calTarget.get(Calendar.YEAR)) &&
                (calDelivery.get(Calendar.WEEK_OF_YEAR) == calTarget.get(Calendar.WEEK_OF_YEAR))
            }
            is Mes -> {
                (calDelivery.get(Calendar.YEAR) == year) &&
                (calDelivery.get(Calendar.MONTH) == month)
            }
            is Ano -> {
                calDelivery.get(Calendar.YEAR) == year
            }
        }
    }
}
