package com.anhanguera.fretes.ui.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.anhanguera.fretes.data.Freight
import com.anhanguera.fretes.data.FreightStatus
import com.anhanguera.fretes.databinding.ItemFreightBinding

class FreightAdapter(private val onClick: (Freight) -> Unit, private val onDelete: (Freight) -> Unit) :
    ListAdapter<Freight, FreightAdapter.FreightViewHolder>(Diff) {

    object Diff : DiffUtil.ItemCallback<Freight>() {
        override fun areItemsTheSame(oldItem: Freight, newItem: Freight): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Freight, newItem: Freight): Boolean = oldItem == newItem
    }

    inner class FreightViewHolder(private val binding: ItemFreightBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Freight) {
            binding.textClient.text = item.clientName
            binding.textRoute.text = item.origin + " → " + item.destination
            val statusPt = when (item.status) {
                FreightStatus.SCHEDULED -> "Agendado"
                FreightStatus.IN_TRANSIT -> "Em trânsito"
                FreightStatus.COMPLETED -> "Concluído"
                FreightStatus.CANCELLED -> "Cancelado"
                else -> item.status
            }
            binding.textStatus.text = statusPt
            binding.textValue.text = "R$ " + String.format("%.2f", item.value)
            val color = when (item.status) {
                FreightStatus.SCHEDULED -> 0xFF1976D2.toInt() // Blue
                FreightStatus.IN_TRANSIT -> 0xFFF57C00.toInt() // Orange
                FreightStatus.COMPLETED -> 0xFF2E7D32.toInt() // Green
                FreightStatus.CANCELLED -> 0xFFD32F2F.toInt() // Red
                else -> 0xFF616161.toInt()
            }
            binding.textStatus.setTextColor(color)
            binding.root.setOnClickListener { onClick(item) }
            binding.buttonDetails.setOnClickListener { onClick(item) }
            binding.buttonDelete.setOnClickListener { onDelete(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FreightViewHolder {
        val binding = ItemFreightBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FreightViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FreightViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}