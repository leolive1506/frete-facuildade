package com.anhanguera.fretes.ui.addedit

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.anhanguera.fretes.data.Freight
import com.anhanguera.fretes.data.FreightRepository
import com.anhanguera.fretes.data.FreightStatus
import kotlinx.coroutines.launch

class AddEditFreightViewModel(private val repository: FreightRepository) : ViewModel() {
    val currentFreight = MutableLiveData<Freight?>()
    val errorMessage = MutableLiveData<String?>()
    val saved = MutableLiveData<Boolean>(false)

    fun load(id: Long?) {
        if (id == null) {
            currentFreight.value = null
        } else {
            viewModelScope.launch {
                repository.getById(id).collect { f -> currentFreight.postValue(f) }
            }
        }
    }

    fun save(id: Long?, clientName: String, origin: String, destination: String, cargoDescription: String, value: Double) {
        if (clientName.isBlank() || origin.isBlank() || destination.isBlank() || cargoDescription.isBlank() || value <= 0.0) {
            errorMessage.value = "Please fill all fields and value > 0"
            return
        }
        viewModelScope.launch {
            if (id == null) {
                val freight = Freight(
                    clientName = clientName,
                    origin = origin,
                    destination = destination,
                    cargoDescription = cargoDescription,
                    value = value,
                    status = FreightStatus.SCHEDULED,
                    completionDate = null
                )
                repository.insert(freight)
            } else {
                val existing = currentFreight.value
                if (existing != null) {
                    val updated = existing.copy(
                        clientName = clientName,
                        origin = origin,
                        destination = destination,
                        cargoDescription = cargoDescription,
                        value = value
                    )
                    repository.update(updated)
                }
            }
            saved.postValue(true)
        }
    }

    class Factory(private val repository: FreightRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AddEditFreightViewModel(repository) as T
        }
    }
}