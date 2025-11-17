package com.anhanguera.fretes.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.anhanguera.fretes.data.Freight
import com.anhanguera.fretes.FreightApp
import com.anhanguera.fretes.R
import com.anhanguera.fretes.databinding.FragmentFreightListBinding
import androidx.recyclerview.widget.DividerItemDecoration

class FreightListFragment : Fragment() {
    private var _binding: FragmentFreightListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FreightListViewModel by viewModels {
        val app = requireActivity().application as FreightApp
        FreightListViewModel.Factory(app.repository)
    }

    private val adapter = FreightAdapter(
        onClick = { item ->
            val action = R.id.freightDetailFragment
            val args = Bundle().apply { putLong("freightId", item.id) }
            findNavController().navigate(action, args)
        },
        onDelete = { item ->
            viewModel.delete(item.id)
        }
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFreightListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
        binding.recyclerView.addItemDecoration(DividerItemDecoration(requireContext(), LinearLayoutManager.VERTICAL))

        val displayStatuses = listOf("Todos", "Agendados", "Em trânsito", "Concluídos")
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, displayStatuses)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerStatus.adapter = spinnerAdapter

        binding.spinnerStatus.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val key = when (position) {
                    0 -> "All"
                    1 -> com.anhanguera.fretes.data.FreightStatus.SCHEDULED
                    2 -> com.anhanguera.fretes.data.FreightStatus.IN_TRANSIT
                    else -> com.anhanguera.fretes.data.FreightStatus.COMPLETED
                }
                viewModel.setFilter(key)
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })

        viewModel.freights.observe(viewLifecycleOwner) { list: List<Freight> ->
            adapter.submitList(list)
        }

        binding.buttonAdd.setOnClickListener {
            findNavController().navigate(R.id.addEditFreightFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}