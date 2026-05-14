package com.nammaskill.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.nammaskill.R
import com.nammaskill.databinding.FragmentHomeBinding
import com.nammaskill.viewmodel.CourseViewModel
import com.nammaskill.viewmodel.StoriesViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val courseViewModel: CourseViewModel by viewModels()
    private val storiesViewModel: StoriesViewModel by viewModels()

    private lateinit var featuredBatchAdapter: BatchCardAdapter
    private lateinit var storiesAdapter: StoryThumbnailAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerViews()
        observeData()
        setupClickListeners()
    }

    private fun setupRecyclerViews() {
        featuredBatchAdapter = BatchCardAdapter { batch ->
            if (findNavController().currentDestination?.id == R.id.homeFragment) {
                val args = Bundle().apply { putParcelable("batch", batch) }
                findNavController().navigate(R.id.action_home_to_courseDetail, args)
            }
        }
        binding.rvFeaturedBatches.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = featuredBatchAdapter
        }

        storiesAdapter = StoryThumbnailAdapter { story ->
            if (findNavController().currentDestination?.id == R.id.homeFragment) {
                val args = Bundle().apply { putString("storyId", story.id) }
                findNavController().navigate(R.id.action_home_to_storyDetail, args)
            }
        }
        binding.rvSuccessStories.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = storiesAdapter
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            courseViewModel.batches.collectLatest { batches ->
                featuredBatchAdapter.submitList(batches.take(10))
                binding.tvBatchCount.text = "${batches.size} batches available"
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            storiesViewModel.stories.collectLatest { stories ->
                storiesAdapter.submitList(stories)
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnExploreAll.setOnClickListener {
            if (findNavController().currentDestination?.id == R.id.homeFragment) {
                findNavController().navigate(R.id.action_home_to_courses)
            }
        }
        binding.btnFindNearMe.setOnClickListener {
            if (findNavController().currentDestination?.id == R.id.homeFragment) {
                findNavController().navigate(R.id.action_home_to_map)
            }
        }
        binding.cardAiRecommend.setOnClickListener {
            if (findNavController().currentDestination?.id == R.id.homeFragment) {
                findNavController().navigate(R.id.action_home_to_recommendations)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
