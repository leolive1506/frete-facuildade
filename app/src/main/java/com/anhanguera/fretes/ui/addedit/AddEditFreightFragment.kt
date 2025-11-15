package com.anhanguera.fretes.ui.addedit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.anhanguera.fretes.FreightApp
import com.anhanguera.fretes.databinding.FragmentAddEditFreightBinding
import androidx.core.widget.addTextChangedListener
import com.google.android.material.textfield.TextInputLayout
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController

class AddEditFreightFragment : Fragment() {
    private var _binding: FragmentAddEditFreightBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddEditFreightViewModel by viewModels {
        val app = requireActivity().application as FreightApp
        AddEditFreightViewModel.Factory(app.repository)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddEditFreightBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val idArgValue = arguments?.getLong("freightId", -1L) ?: -1L
        val idArg: Long? = if (idArgValue <= 0L) null else idArgValue
        viewModel.load(idArg)

        viewModel.currentFreight.observe(viewLifecycleOwner) { f ->
            if (f != null) {
                binding.editClientName.setText(f.clientName)
                binding.editOrigin.setText(f.origin)
                binding.editDestination.setText(f.destination)
                binding.editCargoDescription.setText(f.cargoDescription)
                binding.editValue.setText(f.value.toString())
            }
        }

        fun setError(layout: TextInputLayout, error: String?) { layout.error = error; layout.isErrorEnabled = error != null }
        fun validate(): Boolean {
            val client = binding.editClientName.text?.toString()?.trim()?.isNotEmpty() == true
            val origin = binding.editOrigin.text?.toString()?.trim()?.isNotEmpty() == true
            val dest = binding.editDestination.text?.toString()?.trim()?.isNotEmpty() == true
            val cargo = binding.editCargoDescription.text?.toString()?.trim()?.isNotEmpty() == true
            val valueOk = binding.editValue.text?.toString()?.toDoubleOrNull()?.let { it > 0.0 } == true
            setError(binding.inputClientLayout, if (client) null else "Informe o nome do cliente")
            setError(binding.inputOriginLayout, if (origin) null else "Informe a origem")
            setError(binding.inputDestinationLayout, if (dest) null else "Informe o destino")
            setError(binding.inputCargoLayout, if (cargo) null else "Informe a descrição da carga")
            setError(binding.inputValueLayout, if (valueOk) null else "Informe um valor maior que zero")
            return client && origin && dest && cargo && valueOk
        }
        binding.editClientName.addTextChangedListener { validate() }
        binding.editOrigin.addTextChangedListener { validate() }
        binding.editDestination.addTextChangedListener { validate() }
        binding.editCargoDescription.addTextChangedListener { validate() }
        binding.editValue.addTextChangedListener { validate() }

        binding.buttonSave.setOnClickListener {
            val clientName = binding.editClientName.text.toString().trim()
            val origin = binding.editOrigin.text.toString().trim()
            val destination = binding.editDestination.text.toString().trim()
            val cargoDescription = binding.editCargoDescription.text.toString().trim()
            val valueText = binding.editValue.text.toString().trim()
            val value = valueText.toDoubleOrNull() ?: -1.0
            if (validate()) {
                viewModel.save(idArg, clientName, origin, destination, cargoDescription, value)
            } else {
                Toast.makeText(requireContext(), "Verifique os campos obrigatórios", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { msg ->
            if (msg != null) Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        }
        viewModel.saved.observe(viewLifecycleOwner) { done ->
            if (done) findNavController().popBackStack()
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                findNavController().popBackStack()
            }
        })

        binding.buttonBack.setOnClickListener { findNavController().popBackStack() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}