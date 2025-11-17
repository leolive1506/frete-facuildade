package com.anhanguera.fretes.ui.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.anhanguera.fretes.data.Freight
import com.anhanguera.fretes.data.FreightRepository
import com.anhanguera.fretes.data.FreightStatus

class FreightListViewModel(private val repository: FreightRepository) : ViewModel() {
    private val _statusFilter = MutableLiveData<String>("All")
    val statusFilter: LiveData<String> = _statusFilter

    val freights: LiveData<List<Freight>> = _statusFilter.switchMap { status ->
        if (status == "All") repository.getAll().asLiveData()
        else repository.getByStatus(status).asLiveData()
    }

    fun setFilter(status: String) {
        _statusFilter.value = status
    }

    val statuses = listOf("All", FreightStatus.SCHEDULED, FreightStatus.IN_TRANSIT, FreightStatus.COMPLETED)

    fun delete(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    class Factory(private val repository: FreightRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FreightListViewModel(repository) as T
        }
    }
}