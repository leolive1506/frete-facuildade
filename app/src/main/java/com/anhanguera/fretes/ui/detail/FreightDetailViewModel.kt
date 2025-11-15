package com.anhanguera.fretes.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.anhanguera.fretes.data.Freight
import com.anhanguera.fretes.data.FreightRepository
import com.anhanguera.fretes.data.FreightStatus
import kotlinx.coroutines.launch

class FreightDetailViewModel(private val repository: FreightRepository) : ViewModel() {
    fun freight(id: Long) = repository.getById(id).asLiveData()

    fun startTrip(freight: Freight) {
        val updated = freight.copy(status = FreightStatus.IN_TRANSIT)
        viewModelScope.launch { repository.update(updated) }
    }

    fun finalizeDelivery(freight: Freight) {
        val updated = freight.copy(status = FreightStatus.COMPLETED, completionDate = System.currentTimeMillis())
        viewModelScope.launch { repository.update(updated) }
    }

    class Factory(private val repository: FreightRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FreightDetailViewModel(repository) as T
        }
    }
}