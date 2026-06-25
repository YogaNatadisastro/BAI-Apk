package com.project.bai_app.ui.form

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import com.project.bai_app.R
import com.project.bai_app.databinding.FragmentAssessmentContainerBinding
import com.project.bai_app.di.model.session.Patient
import com.project.bai_app.di.model.session.SessionRequest
import com.project.bai_app.ui.gad7.Gad7Fragment
import com.project.bai_app.ui.patient.PatientInfoFragment
import java.util.Stack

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

//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        if (savedInstanceState == null) {
//            navigateToSubFragment(PatientInfoFragment(), )
//        }
//    }

//    fun navigateToSubFragment(targetFragment: Fragment, addToBackStack: Boolean = true) {
//        val transaction = childFragmentManager.beginTransaction()
//            .setCustomAnimations(
//                R.anim.slide_in_right,
//                R.anim.slide_out_left,
//                R.anim.slide_in_left,
//                R.anim.slide_out_right
//            )
//            .replace(R.id.)
//    }
//
//    override fun onDestroyView() {
//        super.onDestroyView()
//        _bind = null
//    }

}