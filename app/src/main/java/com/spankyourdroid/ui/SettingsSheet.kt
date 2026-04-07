package com.spankyourdroid.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.activityViewModels
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.spankyourdroid.R
import com.spankyourdroid.databinding.FragmentSettingsBinding
import com.spankyourdroid.personality.PersonalityMode

/**
 * Settings bottom sheet — slides up from bottom with a handle bar.
 *
 * Controls:
 * - Sensitivity slider (0.0–1.0) → SensorEngine threshold
 * - Vibration strength slider (0.0–1.0) → HapticsEngine amplitude
 * - Personality mode spinner → PersonalityEngine mode switch
 * - Sound toggle → AudioEngine enable/disable
 * - Haptics toggle → HapticsEngine enable/disable
 *
 * Uses the shared activity ViewModel to push settings changes.
 */
class SettingsSheet : BottomSheetDialogFragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupPersonalitySpinner()
        setupSliders()
        setupToggles()
    }

    private fun setupPersonalitySpinner() {
        val modes = viewModel.getPersonalityModes()
        val displayNames = modes.map { it.displayLabel() }

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            displayNames
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        binding.personalitySpinner.adapter = adapter

        // Set current selection
        val currentIndex = modes.indexOf(viewModel.uiState.value.currentPersonality)
        if (currentIndex >= 0) {
            binding.personalitySpinner.setSelection(currentIndex)
        }

        // Listen for changes
        binding.personalitySpinner.setOnItemSelectedListener(
            object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: android.widget.AdapterView<*>?, v: View?, position: Int, id: Long) {
                    viewModel.setPersonality(modes[position])
                }
                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            }
        )
    }

    private fun setupSliders() {
        val state = viewModel.uiState.value

        binding.sensitivitySlider.value = state.sensitivity
        binding.sensitivitySlider.addOnChangeListener { _, value, _ ->
            viewModel.setSensitivity(value)
        }

        binding.vibrationSlider.value = state.vibrationStrength
        binding.vibrationSlider.addOnChangeListener { _, value, _ ->
            viewModel.setVibrationStrength(value)
        }
    }

    private fun setupToggles() {
        val state = viewModel.uiState.value

        binding.soundToggle.isChecked = state.soundEnabled
        binding.soundToggle.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setSoundEnabled(isChecked)
        }

        binding.hapticsToggle.isChecked = state.hapticsEnabled
        binding.hapticsToggle.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setHapticsEnabled(isChecked)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "SettingsSheet"
    }
}
