package com.example.studentcontactapps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studentcontactapps.database.AppDatabase
import com.example.studentcontactapps.database.dao.StudentDao
import com.example.studentcontactapps.database.entity.StudentEntity
import com.example.studentcontactapps.databinding.FragmentSearchBinding
import com.example.studentcontactapps.utils.FileHelper
import kotlinx.coroutines.launch

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private lateinit var studentDao: StudentDao

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        studentDao = AppDatabase.getDatabase(requireContext()).studentDao()
        
        binding.rvSearchStudents.layoutManager = LinearLayoutManager(requireContext())
        
        // Menampilkan seluruh data mahasiswa saat halaman pertama kali dibuka
        performSearch("")

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                performSearch(query ?: "")
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                performSearch(newText ?: "")
                return true
            }
        })
    }

    private fun performSearch(keyword: String) {
        lifecycleScope.launch {
            val results = if (keyword.isEmpty()) {
                studentDao.getAllStudents()
            } else {
                studentDao.searchStudents("%$keyword%")
            }
            
            binding.rvSearchStudents.adapter = SearchAdapter(results) { student ->
                navigateToDetail(student)
            }
        }
    }

    private fun navigateToDetail(student: StudentEntity) {
        val detailFragment = DetailFragment().apply {
            arguments = Bundle().apply {
                putParcelable("STUDENT_DATA", student)
                putString("NIM", student.nim)
            }
        }
        
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, detailFragment)
            .addToBackStack(null)
            .commit()
    }

    inner class SearchAdapter(
        private val students: List<StudentEntity>,
        private val onClick: (StudentEntity) -> Unit
    ) : RecyclerView.Adapter<SearchAdapter.SearchViewHolder>() {

        inner class SearchViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvInitials: TextView = view.findViewById(R.id.tvInitials)
            val tvName: TextView = view.findViewById(R.id.tvStudentName)
            val tvNimMajor: TextView = view.findViewById(R.id.tvStudentNim)
            val ivNoteIndicator: ImageView = view.findViewById(R.id.ivNoteIndicator)
            val tvDelete: TextView = view.findViewById(R.id.tvDelete)

            init {
                view.setOnClickListener { onClick(students[adapterPosition]) }
                // Menyembunyikan tombol hapus untuk menjaga kerapian tampilan pada hasil pencarian
                tvDelete.visibility = View.GONE
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_student, parent, false)
            return SearchViewHolder(view)
        }

        override fun onBindViewHolder(holder: SearchViewHolder, position: Int) {
            val student = students[position]
            holder.tvName.text = student.name
            holder.tvNimMajor.text = "${student.nim} - ${student.prodi}"
            holder.tvInitials.text = student.name.split(" ").map { it.first() }.joinToString("").take(2)
            
            val hasNote = FileHelper.isNoteExists(holder.itemView.context, student.nim)
            holder.ivNoteIndicator.visibility = if (hasNote) View.VISIBLE else View.GONE
        }

        override fun getItemCount() = students.size
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
