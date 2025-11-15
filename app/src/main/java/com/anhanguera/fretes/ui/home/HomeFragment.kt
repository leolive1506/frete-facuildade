package com.anhanguera.fretes.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.anhanguera.fretes.FreightApp
import com.anhanguera.fretes.R
import com.anhanguera.fretes.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        val app = requireActivity().application as FreightApp
        HomeViewModel.Factory(app.repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.todayEarnings.observe(viewLifecycleOwner) { total ->
            binding.textTodayEarnings.text = "R$ " + String.format("%.2f", total ?: 0.0)
        }

        binding.buttonAddFreight.setOnClickListener {
            findNavController().navigate(R.id.addEditFreightFragment)
        }

        viewModel.countScheduled.observe(viewLifecycleOwner) { c ->
            binding.textCountScheduled.text = (c ?: 0).toString()
        }
        viewModel.countTransit.observe(viewLifecycleOwner) { c ->
            binding.textCountTransit.text = (c ?: 0).toString()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}