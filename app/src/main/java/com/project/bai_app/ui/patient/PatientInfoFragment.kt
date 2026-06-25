package com.project.bai_app.ui.patient

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import com.project.bai_app.R
import com.project.bai_app.databinding.FragmentPatientInfoBinding
import com.project.bai_app.di.model.session.Patient
import com.project.bai_app.di.model.session.SessionRequest
import com.project.bai_app.ui.form.AssessmentContainerFragment
import com.project.bai_app.ui.form.AssessmentViewModel
import com.project.bai_app.ui.form.AssessmentViewModelFactory
import com.project.bai_app.ui.gad7.Gad7Fragment

class PatientInfoFragment : Fragment() {

    private var _bind: FragmentPatientInfoBinding? = null
    private val bind get() = _bind!!

    private val sharedViewModel: AssessmentViewModel by viewModels {
        AssessmentViewModelFactory.getInstance(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _bind = FragmentPatientInfoBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        processInputsAndStartSession()
    }

    private fun processInputsAndStartSession() {
        val name = bind.inputFullName.text.toString().trim()
        val gender = bind.radioGender.toString().trim()
        val birthDate = bind.inputAge.text.toString().trim()
        val contact = bind.inputContact.text.toString().trim()

        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val currentAdminId = sharedPref.getInt("userId", 0)

        if (name.isEmpty() || currentAdminId == 0) {
            Toast.makeText(requireContext(), "Nama Pasien tidak boleh kosong / Session Admin Expired",
                Toast.LENGTH_SHORT).show()
            return
        }

        val patient = Patient(
            name = name,
            gender = gender,
            birthDate = birthDate,
            contact = contact
        )
        val sessionRequest = SessionRequest (
            userId = currentAdminId,
            patient = patient
        )

        sharedViewModel.patientInfo(sessionRequest)
    }

    private fun setupObservers() {
        sharedViewModel.patientInfo.observe(viewLifecycleOwner) { result ->
            result.onSuccess { sessionResponse ->
                Toast.makeText(requireContext(), "Sesi Berhasil Dibuat. Id: ${sessionResponse.sessionId}", Toast.LENGTH_SHORT).show()
                (parentFragment as? AssessmentContainerFragment)?.navigateToSubFragment(Gad7Fragment())
            }.onFailure { exception ->
                Toast.makeText(requireContext(), "Gagal membuat sesi: ${exception.localizedMessage}",
                    Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _bind = null
    }

}