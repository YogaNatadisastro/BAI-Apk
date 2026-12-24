package com.project.bai_app.ui.patient

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.project.bai_app.R
import com.project.bai_app.databinding.FragmentPatientInfoBinding
import com.project.bai_app.di.model.session.Patient
import com.project.bai_app.di.model.session.SessionRequest
import com.project.bai_app.ui.form.AssessmentContainerFragment
import com.project.bai_app.ui.form.AssessmentViewModel
import com.project.bai_app.ui.form.AssessmentViewModelFactory
import com.project.bai_app.utils.Helper
import com.project.bai_app.utils.SessionManager
import java.util.Calendar
import java.util.Locale

class PatientInfoFragment : Fragment() {

    private var _bind: FragmentPatientInfoBinding? = null
    private val bind get() = _bind!!

    private val sharedViewModel: AssessmentViewModel by viewModels({ requireParentFragment() }) {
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

        setupDatePicker()
        restoreExistingPatient()
        setupObservers()
    }

    private fun setupDatePicker() {
        bind.layoutBirthDate.setEndIconOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    val formatted = String.format(
                        Locale.US,
                        "%04d-%02d-%02d",
                        year,
                        month + 1,
                        dayOfMonth
                    )
                    bind.inputAge.setText(formatted)
                },
                cal.get(Calendar.YEAR) - 25,
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun restoreExistingPatient() {
        val patient = sharedViewModel.currentPatient
        if (patient == null) {
            if (bind.inputFullName.text.isNullOrBlank()) {
                val username = SessionManager(requireContext()).getUsername().orEmpty()
                if (username.isNotBlank()) {
                    bind.inputFullName.setText(username)
                }
            }
            return
        }
        bind.inputFullName.setText(patient.name.orEmpty())
        bind.inputAge.setText(patient.birthDate.orEmpty())
        bind.inputContact.setText(patient.contact.orEmpty())
        when (patient.gender?.lowercase(Locale.US)) {
            "male" -> bind.radioMale.isChecked = true
            "female" -> bind.radioFemale.isChecked = true
        }
    }

    fun submitPatientInfo() {
        val name = bind.inputFullName.text.toString().trim()
        val birthDate = bind.inputAge.text.toString().trim()
        val contact = bind.inputContact.text.toString().trim()
        val gender = when (bind.radioGender.checkedRadioButtonId) {
            R.id.radio_male -> "male"
            R.id.radio_female -> "female"
            else -> ""
        }

        val userId = SessionManager(requireContext()).getUserId()

        if (userId <= 0) {
            Toast.makeText(
                requireContext(),
                "Session login tidak valid, silakan login ulang",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (name.isEmpty()) {
            Toast.makeText(requireContext(), "Nama pasien tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(birthDate)) {
            Toast.makeText(
                requireContext(),
                "Format tanggal lahir harus YYYY-MM-DD (contoh: 1995-06-15)",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (gender.isEmpty()) {
            Toast.makeText(requireContext(), "Pilih jenis kelamin pasien", Toast.LENGTH_SHORT).show()
            return
        }
        if (contact.isEmpty()) {
            Toast.makeText(requireContext(), "Nomor kontak tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        val patient = Patient(
            name = name,
            gender = gender,
            birthDate = birthDate,
            contact = contact
        )
        sharedViewModel.patientInfo(
            SessionRequest(
                userId = userId,
                patient = patient
            )
        )
    }

    private fun setupObservers() {
        sharedViewModel.patientInfo.observe(viewLifecycleOwner) { result ->
            result ?: return@observe
            result.onSuccess { sessionResponse ->
                Toast.makeText(
                    requireContext(),
                    "Sesi dimulai (Session ID: ${sessionResponse.sessionId})",
                    Toast.LENGTH_SHORT
                ).show()
                sharedViewModel.consumePatientInfoEvent()
                (parentFragment as? AssessmentContainerFragment)?.goToGad7Step()
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Gagal membuat sesi: ${Helper.parseApiError(exception)}",
                    Toast.LENGTH_LONG
                ).show()
                sharedViewModel.consumePatientInfoEvent()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _bind = null
    }
}
