package com.project.bai_app.ui.form

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import com.project.bai_app.R
import com.project.bai_app.databinding.FragmentAssessmentContainerBinding
import com.project.bai_app.ui.gad7.Gad7Fragment
import com.project.bai_app.ui.hads.HadsFragment
import com.project.bai_app.ui.patient.PatientInfoFragment
import com.project.bai_app.ui.result.SessionResultFragment

class AssessmentContainerFragment : Fragment() {

    private var _bind: FragmentAssessmentContainerBinding? = null
    private val bind get() = _bind!!

    private val viewModel: AssessmentViewModel by viewModels {
        AssessmentViewModelFactory.getInstance(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _bind = FragmentAssessmentContainerBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        setupObservers()

        childFragmentManager.addOnBackStackChangedListener {
            if (_bind != null) {
                syncStepperWithCurrentFragment()
            }
        }

        if (savedInstanceState == null) {
            navigateToSubFragment(PatientInfoFragment(), addToBackStack = false)
            updateStepper(1)
        } else {
            syncStepperWithCurrentFragment()
        }
    }

    private fun setupListeners() {
        bind.btnNext.setOnClickListener {
            when (val current = childFragmentManager.findFragmentById(R.id.assessment_step_container)) {
                is PatientInfoFragment -> current.submitPatientInfo()
                is Gad7Fragment -> current.submitGad7()
                is HadsFragment -> current.submitHads()
                is SessionResultFragment -> restartNewSession()
            }
        }

        bind.btnPrevious.setOnClickListener {
            if (childFragmentManager.backStackEntryCount > 0) {
                childFragmentManager.popBackStack()
            }
        }
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            bind.btnNext.isEnabled = !loading
            bind.btnPrevious.isEnabled = !loading
        }
    }

    fun goToGad7Step() {
        navigateToSubFragment(Gad7Fragment(), addToBackStack = true)
        updateStepper(2)
    }

    fun goToHadsStep() {
        navigateToSubFragment(HadsFragment(), addToBackStack = true)
        updateStepper(3)
    }

    fun goToSessionResultStep() {
        navigateToSubFragment(SessionResultFragment(), addToBackStack = true)
        updateStepper(4)
    }

    private fun restartNewSession() {
        viewModel.clearCurrentSession()
        childFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        navigateToSubFragment(PatientInfoFragment(), addToBackStack = false)
        updateStepper(1)
    }

    fun navigateToSubFragment(targetFragment: Fragment, addToBackStack: Boolean = true) {
        val transaction = childFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.slide_in_right,
                R.anim.slide_out_left,
                R.anim.slide_in_left,
                R.anim.slide_out_right
            )
            .replace(R.id.assessment_step_container, targetFragment)

        if (addToBackStack) {
            transaction.addToBackStack(null)
        }
        transaction.commit()
    }

    private fun syncStepperWithCurrentFragment() {
        val step = when (childFragmentManager.findFragmentById(R.id.assessment_step_container)) {
            is Gad7Fragment -> 2
            is HadsFragment -> 3
            is SessionResultFragment -> 4
            else -> 1
        }
        updateStepper(step)
    }

    private fun updateStepper(currentStep: Int) {
        val activeBlue = Color.parseColor("#2563EB")
        val completedGreen = Color.parseColor("#16A34A")
        val inactiveGray = Color.parseColor("#6B7280")
        val inactiveLine = Color.parseColor("#E5E7EB")

        setStepAppearance(
            circle = bind.step1Circle,
            label = bind.step1Label,
            state = if (currentStep == 1) StepState.ACTIVE else StepState.COMPLETED,
            activeColor = activeBlue,
            completedColor = completedGreen,
            inactiveColor = inactiveGray
        )
        setStepAppearance(
            circle = bind.step2Circle,
            label = bind.step2Label,
            state = when {
                currentStep < 2 -> StepState.INACTIVE
                currentStep == 2 -> StepState.ACTIVE
                else -> StepState.COMPLETED
            },
            activeColor = activeBlue,
            completedColor = completedGreen,
            inactiveColor = inactiveGray
        )
        setStepAppearance(
            circle = bind.step3Circle,
            label = bind.step3Label,
            state = when {
                currentStep < 3 -> StepState.INACTIVE
                currentStep == 3 -> StepState.ACTIVE
                else -> StepState.COMPLETED
            },
            activeColor = activeBlue,
            completedColor = completedGreen,
            inactiveColor = inactiveGray
        )

        bind.connector1.setBackgroundColor(if (currentStep >= 2) activeBlue else inactiveLine)
        bind.connector2.setBackgroundColor(if (currentStep >= 3) activeBlue else inactiveLine)

        bind.btnPrevious.visibility = if (currentStep in 2..3) View.VISIBLE else View.GONE
        bind.btnNext.text = when (currentStep) {
            1 -> getString(R.string.next)
            2 -> "Submit GAD-7"
            3 -> "Submit HADS"
            else -> "Mulai Sesi Baru"
        }
    }

    private fun setStepAppearance(
        circle: TextView,
        label: TextView,
        state: StepState,
        activeColor: Int,
        completedColor: Int,
        inactiveColor: Int
    ) {
        when (state) {
            StepState.ACTIVE -> {
                circle.setBackgroundResource(R.drawable.step_circle_active)
                circle.setTextColor(Color.WHITE)
                label.setTextColor(activeColor)
            }
            StepState.COMPLETED -> {
                circle.setBackgroundResource(R.drawable.step_circle_completed)
                circle.setTextColor(Color.WHITE)
                label.setTextColor(completedColor)
            }
            StepState.INACTIVE -> {
                circle.setBackgroundResource(R.drawable.step_circlec_inactive)
                circle.setTextColor(inactiveColor)
                label.setTextColor(inactiveColor)
            }
        }
    }

    private enum class StepState { ACTIVE, COMPLETED, INACTIVE }

    override fun onDestroyView() {
        super.onDestroyView()
        _bind = null
    }
}
