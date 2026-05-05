package com.example.studentcontactapps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.ImageView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studentcontactapps.database.AppDatabase
import com.example.studentcontactapps.database.dao.StudentDao
import com.example.studentcontactapps.database.entity.StudentEntity
import com.example.studentcontactapps.databinding.FragmentHomeBinding
import com.example.studentcontactapps.utils.FileHelper
import com.example.studentcontactapps.utils.PrefManager
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var studentDao: StudentDao

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set Toolbar Title as per Target Result
        (activity as? MainActivity)?.supportActionBar?.title = "Student Directory"

        val db = AppDatabase.getDatabase(requireContext())
        studentDao = db.studentDao()

        binding.rvStudents.layoutManager = LinearLayoutManager(requireContext())

        setupSwipeToDelete()
        loadStudents()

        binding.fabAddStudent.setOnClickListener {
            navigateToForm(null)
        }
    }

    private fun setupSwipeToDelete() {
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val student = (binding.rvStudents.adapter as StudentAdapter).getStudentAt(position)
                showDeleteConfirmation(student, position)
            }
        })
        itemTouchHelper.attachToRecyclerView(binding.rvStudents)
    }

    private fun loadStudents() {
        lifecycleScope.launch {
            val studentList = studentDao.getAllStudents()
            
            if (studentList.isNotEmpty()) {
                binding.emptyState.visibility = View.GONE
                binding.rvStudents.visibility = View.VISIBLE
                binding.rvStudents.adapter = StudentAdapter(studentList)
            } else {
                binding.emptyState.visibility = View.VISIBLE
                binding.rvStudents.visibility = View.GONE
            }
        }
    }

    private fun showDeleteConfirmation(student: StudentEntity, position: Int? = null) {
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Hapus Data?")
            .setMessage("Hapus \"${student.name}\"? Tindakan ini tidak dapat dibatalkan.")
            .setPositiveButton("Hapus") { _, _ ->
                deleteStudent(student)
            }
            .setNegativeButton("Batal") { _, _ ->
                position?.let { binding.rvStudents.adapter?.notifyItemChanged(it) }
            }
            .create()
        
        dialog.show()
        // Optional: Style buttons to match red color in target image
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(resources.getColor(android.R.color.holo_red_dark, null))
    }

    private fun deleteStudent(student: StudentEntity) {
        lifecycleScope.launch {
            studentDao.deleteById(student.id)
            FileHelper.deleteNote(requireContext(), student.nim)
            loadStudents()
        }
    }

    private fun navigateToForm(student: StudentEntity?) {
        val fragment = AddStudentFragment().apply {
            arguments = Bundle().apply {
                putParcelable("STUDENT_DATA", student)
            }
        }
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun navigateToDetail(student: StudentEntity) {
        val fragment = DetailFragment().apply {
            arguments = Bundle().apply {
                putParcelable("STUDENT_DATA", student)
            }
        }
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    inner class StudentAdapter(private val students: List<StudentEntity>) : 
        RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

        fun getStudentAt(position: Int) = students[position]

        inner class StudentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvInitials: TextView = view.findViewById(R.id.tvInitials)
            val tvName: TextView = view.findViewById(R.id.tvStudentName)
            val tvNim: TextView = view.findViewById(R.id.tvStudentNim)
            val tvEdit: TextView = view.findViewById(R.id.tvEdit)
            val tvDelete: TextView = view.findViewById(R.id.tvDelete)
            val ivNoteIndicator: ImageView = view.findViewById(R.id.ivNoteIndicator)

            init {
                view.setOnClickListener { navigateToDetail(students[adapterPosition]) }
                tvEdit.setOnClickListener { navigateToForm(students[adapterPosition]) }
                tvDelete.setOnClickListener { showDeleteConfirmation(students[adapterPosition], adapterPosition) }
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_student, parent, false)
            return StudentViewHolder(view)
        }

        override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
            val student = students[position]
            holder.tvName.text = student.name
            holder.tvNim.text = student.nim
            holder.tvInitials.text = student.name.split(" ").map { it.first() }.joinToString("").take(2)
            
            val hasNote = FileHelper.isNoteExists(holder.itemView.context, student.nim)
            holder.ivNoteIndicator.visibility = if (hasNote) View.VISIBLE else View.GONE
        }

        override fun getItemCount() = students.size
    }

    override fun onResume() {
        super.onResume()
        loadStudents()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
