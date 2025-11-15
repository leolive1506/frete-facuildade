package com.anhanguera.fretes.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.anhanguera.fretes.FreightApp
import com.anhanguera.fretes.data.FreightStatus
import com.anhanguera.fretes.databinding.FragmentFreightDetailBinding
import android.content.res.ColorStateList
import com.google.android.material.appbar.MaterialToolbar
import androidx.navigation.fragment.NavHostFragment
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController

class FreightDetailFragment : Fragment() {
    private var _binding: FragmentFreightDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FreightDetailViewModel by viewModels {
        val app = requireActivity().application as FreightApp
        FreightDetailViewModel.Factory(app.repository)
    }

    private var freightId: Long = -1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFreightDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        freightId = requireArguments().getLong("freightId")

        viewModel.freight(freightId).observe(viewLifecycleOwner) { freight ->
            if (freight != null) {
                binding.textFreightId.text = "ID: FRETE-" + String.format("%03d", freight.id)
                binding.textClientName.text = freight.clientName
                binding.textOrigin.text = freight.origin
                binding.textDestination.text = freight.destination
                binding.textCargoDescription.text = freight.cargoDescription
                binding.textValue.text = "R$ " + String.format("%.2f", freight.value)
                val statusPt = when (freight.status) {
                    FreightStatus.SCHEDULED -> "Agendado"
                    FreightStatus.IN_TRANSIT -> "Em trânsito"
                    FreightStatus.COMPLETED -> "Concluído"
                    FreightStatus.CANCELLED -> "Cancelado"
                    else -> freight.status
                }
                binding.chipStatus.text = statusPt
                val color = when (freight.status) {
                    FreightStatus.SCHEDULED -> 0xFF1976D2.toInt()
                    FreightStatus.IN_TRANSIT -> 0xFFF57C00.toInt()
                    FreightStatus.COMPLETED -> 0xFF2E7D32.toInt()
                    FreightStatus.CANCELLED -> 0xFFD32F2F.toInt()
                    else -> 0xFF616161.toInt()
                }
                binding.chipStatus.chipBackgroundColor = ColorStateList.valueOf(color)
                binding.chipStatus.setTextColor(0xFFFFFFFF.toInt())

                binding.buttonStartTrip.visibility = if (freight.status == FreightStatus.SCHEDULED) View.VISIBLE else View.GONE
                binding.buttonFinalizeDelivery.visibility = if (freight.status == FreightStatus.IN_TRANSIT) View.VISIBLE else View.GONE

                binding.buttonStartTrip.setOnClickListener { viewModel.startTrip(freight) }
                binding.buttonFinalizeDelivery.setOnClickListener { viewModel.finalizeDelivery(freight) }
                binding.buttonEdit.setOnClickListener {
                    val args = Bundle().apply { putLong("freightId", freight.id) }
                    findNavController().navigate(com.anhanguera.fretes.R.id.addEditFreightFragment, args)
                }
            }
        }
        binding.buttonBack.setOnClickListener { findNavController().popBackStack() }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                findNavController().popBackStack()
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}