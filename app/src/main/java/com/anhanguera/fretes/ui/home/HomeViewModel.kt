package com.anhanguera.fretes.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import com.anhanguera.fretes.data.FreightRepository
import com.anhanguera.fretes.data.FreightStatus
import java.util.Calendar

class HomeViewModel(private val repository: FreightRepository) : ViewModel() {
    private fun todayBounds(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_MONTH, 1)
        val end = cal.timeInMillis - 1
        return start to end
    }

    val todayEarnings = repository
        .getTodayEarnings(todayBounds().first, todayBounds().second)
        .asLiveData()

    val countScheduled = repository.getCountByStatus(FreightStatus.SCHEDULED).asLiveData()
    val countTransit = repository.getCountByStatus(FreightStatus.IN_TRANSIT).asLiveData()

    class Factory(private val repository: FreightRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}