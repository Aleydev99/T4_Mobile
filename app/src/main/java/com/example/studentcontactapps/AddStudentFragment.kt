package com.example.studentcontactapps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.studentcontactapps.database.AppDatabase
import com.example.studentcontactapps.database.entity.StudentEntity
import com.example.studentcontactapps.databinding.FragmentAddStudentBinding
import kotlinx.coroutines.launch

class AddStudentFragment : Fragment() {

    private var _binding: FragmentAddStudentBinding? = null
    private val binding get() = _binding!!

    private var existingStudent: StudentEntity? = null
    private val prodiList = listOf("T. Informatika", "Sistem Informasi", "Teknik Elektro", "Manajemen")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddStudentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSpinner()

        // Check if we are in Edit Mode
        existingStudent = arguments?.getParcelable("STUDENT_DATA")
        if (existingStudent != null) {
            setupEditMode()
        } else {
            binding.tvHeaderTitle.text = "Tambah Mahasiswa"
        }

        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.btnSave.setOnClickListener {
            saveData()
        }
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, prodiList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerProdi.adapter = adapter
    }

    private fun setupEditMode() {
        existingStudent?.let {
            binding.tvHeaderTitle.text = "Edit Mahasiswa"
            binding.etName.setText(it.name)
            binding.etNim.setText(it.nim)
            binding.etEmail.setText(it.email)
            binding.etSemester.setText(it.semester.toString())
            
            val prodiIndex = prodiList.indexOf(it.prodi)
            if (prodiIndex >= 0) {
                binding.spinnerProdi.setSelection(prodiIndex)
            }
        }
    }

    private fun saveData() {
        val name = binding.etName.text.toString().trim()
        val nim = binding.etNim.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val semesterStr = binding.etSemester.text.toString().trim()
        val prodi = binding.spinnerProdi.selectedItem?.toString() ?: ""

        if (name.isEmpty() || nim.isEmpty() || email.isEmpty() || semesterStr.isEmpty()) {
            Toast.makeText(requireContext(), "Semua field harus diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val semester = semesterStr.toIntOrNull() ?: 0
        if (semester <= 0) {
            Toast.makeText(requireContext(), "Semester tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        val studentDao = AppDatabase.getDatabase(requireContext()).studentDao()

        lifecycleScope.launch {
            if (existingStudent == null) {
                val newStudent = StudentEntity(
                    name = name,
                    nim = nim,
                    prodi = prodi,
                    email = email,
                    semester = semester
                )
                studentDao.insert(newStudent)
                Toast.makeText(requireContext(), "Mahasiswa berhasil ditambahkan", Toast.LENGTH_SHORT).show()
            } else {
                val updatedStudent = existingStudent!!.copy(
                    name = name,
                    nim = nim,
                    prodi = prodi,
                    email = email,
                    semester = semester
                )
                studentDao.update(updatedStudent)
                Toast.makeText(requireContext(), "Data berhasil diperbarui", Toast.LENGTH_SHORT).show()
            }
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
