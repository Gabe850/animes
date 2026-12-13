package com.gabe850.animes.ui.home

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.gabe850.animes.R
import com.gabe850.animes.databinding.FragmentHomeBinding
import com.gabe850.animes.databinding.SectionRowBinding
import com.gabe850.animes.ui.adapters.AnimeAdapter
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private val viewModel: HomeViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentHomeBinding.bind(view)

        val trendingAdapter = setupSection(binding.sectionTrending, R.string.section_trending)
        val seasonAdapter = setupSection(binding.sectionSeason, R.string.section_season)
        val popularAdapter = setupSection(binding.sectionPopular, R.string.section_popular)

        binding.swipe.setColorSchemeResources(R.color.primary)
        binding.swipe.setProgressBackgroundColorSchemeResource(R.color.surface)
        binding.swipe.setOnRefreshListener { viewModel.load() }
        binding.retry.setOnClickListener { viewModel.load() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    binding.swipe.isRefreshing = state is HomeState.Loading
                    binding.sections.isVisible = state is HomeState.Success
                    binding.errorBox.isVisible = state is HomeState.Error

                    when (state) {
                        is HomeState.Success -> {
                            trendingAdapter.submitList(state.trending)
                            seasonAdapter.submitList(state.season)
                            popularAdapter.submitList(state.popular)
                        }
                        is HomeState.Error -> binding.errorText.text =
                            getString(R.string.error_loading, state.message)
                        HomeState.Loading -> Unit
                    }
                }
            }
        }
    }

    private fun setupSection(section: SectionRowBinding, @StringRes title: Int): AnimeAdapter {
        section.sectionTitle.setText(title)
        val adapter = AnimeAdapter { anime ->
            // Próximo passo: abrir a tela de detalhes
            Toast.makeText(requireContext(), anime.displayTitle, Toast.LENGTH_SHORT).show()
        }
        section.list.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        section.list.adapter = adapter
        return adapter
    }
}
