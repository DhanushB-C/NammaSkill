package com.nammaskill.ui.courses

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.nammaskill.data.model.CourseBatch
import com.nammaskill.databinding.FragmentCourseDetailBinding
import com.nammaskill.ui.apply.ApplyActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CourseDetailFragment : Fragment() {

    private var _binding: FragmentCourseDetailBinding? = null
    private val binding get() = _binding!!
    private val args: CourseDetailFragmentArgs by navArgs()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCourseDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val batch = args.batch
        if (batch != null) {
            binding.tvTradeName.text = batch.tradeName
            binding.tvCenterName.text = batch.centerName
            
            binding.btnApply.isEnabled = true
            binding.btnApply.setOnClickListener {
                // Navigate to ApplyActivity
                val intent = Intent(requireContext(), ApplyActivity::class.java).apply {
                    putExtra("batch", batch)
                }
                startActivity(intent)
            }
        } else {
            binding.btnApply.isEnabled = false
            Toast.makeText(requireContext(), "Error: Course data missing", Toast.LENGTH_SHORT).show()
        }

        binding.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
