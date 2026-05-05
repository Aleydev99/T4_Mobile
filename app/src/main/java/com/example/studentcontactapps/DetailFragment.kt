package com.example.studentcontactapps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.studentcontactapps.database.entity.StudentEntity
import com.example.studentcontactapps.databinding.FragmentDetailBinding
import com.example.studentcontactapps.utils.FileHelper

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private var student: StudentEntity? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Get Student data from arguments
        student = arguments?.getParcelable("STUDENT_DATA")

        setupUI()
        setupListeners()
        loadExistingNote()
    }

    private fun setupUI() {
        student?.let {
            binding.tvDetailName.text = it.name
            binding.tvDetailNimMajor.text = "${it.nim} - ${it.prodi}"
            binding.tvDetailInitials.text = it.name.split(" ").map { part -> part.first() }.joinToString("").take(2)
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.btnSaveNotes.setOnClickListener {
            saveNote()
        }

        binding.btnLoadNotes.setOnClickListener {
            loadExistingNote()
        }
    }

    private fun loadExistingNote() {
        val nim = student?.nim ?: return
        val note = FileHelper.loadNote(requireContext(), nim)
        if (note != null) {
            binding.etNotes.setText(note)
            updateStatus()
        } else {
            binding.tvStatus.text = "Status: Belum ada catatan"
        }
    }

    private fun saveNote() {
        val nim = student?.nim ?: return
        val content = binding.etNotes.text.toString()
        
        if (content.isEmpty()) {
            Toast.makeText(requireContext(), "Catatan tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        val success = FileHelper.saveNote(requireContext(), nim, content)
        if (success) {
            updateStatus()
            Toast.makeText(requireContext(), "Catatan tersimpan", Toast.LENGTH_SHORT).show()
        } else {
            binding.tvStatus.text = "Status: Gagal menyimpan"
        }
    }

    private fun updateStatus() {
        val nim = student?.nim ?: return
        if (FileHelper.isNoteExists(requireContext(), nim)) {
            val size = FileHelper.getFileSize(requireContext(), nim)
            binding.tvStatus.text = "✓ Tersimpan ($size bytes)"
            binding.tvStatus.setTextColor(resources.getColor(android.R.color.holo_green_dark, null))
        } else {
            binding.tvStatus.text = "Status: Belum ada catatan"
            binding.tvStatus.setTextColor(resources.getColor(android.R.color.darker_gray, null))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
