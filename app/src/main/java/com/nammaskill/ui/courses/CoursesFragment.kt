package com.nammaskill.ui.courses

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.nammaskill.R
import com.nammaskill.data.model.CourseFilter
import com.nammaskill.data.model.DurationType
import com.nammaskill.databinding.FragmentCoursesBinding
import com.nammaskill.databinding.BottomSheetFilterBinding
import com.nammaskill.ui.home.BatchCardAdapter
import com.nammaskill.viewmodel.CourseViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CoursesFragment : Fragment() {

    private var _binding: FragmentCoursesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CourseViewModel by viewModels()
    private lateinit var adapter: BatchCardAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCoursesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = BatchCardAdapter { batch ->
            // CORRECTED: Fixed navigation action ID for CoursesFragment
            if (findNavController().currentDestination?.id == R.id.coursesFragment) {
                val args = Bundle().apply { putParcelable("batch", batch) }
                findNavController().navigate(R.id.action_courses_to_courseDetail, args)
            }
        }

        binding.rvCourses.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@CoursesFragment.adapter
        }

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.clearFilter()
            binding.swipeRefresh.isRefreshing = false
        }

        binding.btnFilter.setOnClickListener { showFilterSheet() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.batches.collectLatest { batches ->
                adapter.submitList(batches)
                binding.tvResultCount.text = getString(R.string.result_count, batches.size)
                binding.emptyState.visibility = if (batches.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun showFilterSheet() {
        val dialog = BottomSheetDialog(requireContext(), R.style.BottomSheetTheme)
        val sheetBinding = BottomSheetFilterBinding.inflate(layoutInflater)

        val districts = resources.getStringArray(R.array.districts_karnataka)
        sheetBinding.spinnerDistrict.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_item, districts
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        sheetBinding.btnApplyFilter.setOnClickListener {
            val selectedDistrict = sheetBinding.spinnerDistrict.selectedItem as? String
            val durationType = when {
                sheetBinding.rbShortTerm.isChecked -> DurationType.SHORT_TERM
                sheetBinding.rbLongTerm.isChecked  -> DurationType.LONG_TERM
                else -> null
            }
            viewModel.updateFilter(CourseFilter(
                district = if (selectedDistrict == "All Districts") null else selectedDistrict,
                durationType = durationType,
                showOnlyAvailable = sheetBinding.switchAvailableOnly.isChecked
            ))
            dialog.dismiss()
        }

        sheetBinding.btnResetFilter.setOnClickListener {
            viewModel.clearFilter()
            dialog.dismiss()
        }

        dialog.setContentView(sheetBinding.root)
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
