package com.nlhd.feature_search

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.nlhd.feature_search.adapters.SearchDetailAdapter
import com.nlhd.feature_search.databinding.FragmentSearchDetailBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SearchDetailFragment : Fragment() {

    private var _binding: FragmentSearchDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SearchViewModel by viewModels()
    private val adapter = SearchDetailAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.rvSearchResults.adapter = adapter

        binding.ivBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.ivClear.setOnClickListener {
            binding.etSearch.text?.clear()
        }

        binding.etSearch.doAfterTextChanged { text ->
            val query = text?.toString() ?: ""
            binding.ivClear.visibility = if (query.isEmpty()) View.GONE else View.VISIBLE
            viewModel.onSearchQueryChanged(query)
        }

        binding.etSearch.requestFocus()
        binding.etSearch.postDelayed({
            val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(binding.etSearch, 0)
        }, 100)

        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val query = binding.etSearch.text.toString().trim()

                if (query.isNotEmpty()) {
                    val bundle = Bundle().apply {
                        putString("query", query)
                    }
                    findNavController().navigate(R.id.action_searchDetailFragment_to_searchResultFragment, bundle)
                }

                true
            } else {
                false
            }
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.searchResults.collectLatest { results ->
                adapter.updateItems(results)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Hide keyboard when leaving
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etSearch.windowToken, 0)
        _binding = null
    }
}
