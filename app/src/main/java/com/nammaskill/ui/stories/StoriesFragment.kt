package com.nammaskill.ui.stories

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
import com.nammaskill.databinding.FragmentStoriesBinding
import com.nammaskill.ui.home.StoryThumbnailAdapter
import com.nammaskill.viewmodel.StoriesViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StoriesFragment : Fragment() {

    private var _binding: FragmentStoriesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: StoriesViewModel by viewModels()
    private lateinit var adapter: StoryThumbnailAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStoriesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = StoryThumbnailAdapter { story ->
            // Safety check for current destination to prevent "stopping" crash
            if (findNavController().currentDestination?.id == R.id.storiesFragment) {
                val args = Bundle().apply { putString("storyId", story.id) }
                findNavController().navigate(R.id.action_stories_to_detail, args)
            }
        }

        binding.rvStories.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@StoriesFragment.adapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.stories.collectLatest { stories ->
                adapter.submitList(stories)
                binding.tvCount.text = "${stories.size} stories"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
