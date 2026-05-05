package com.example.studentcontactapps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studentcontactapps.databinding.FragmentNoteListBinding
import java.io.File

data class NoteFile(val name: String, val size: Long)

class NoteListFragment : Fragment() {

    private var _binding: FragmentNoteListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNoteListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val noteFiles = getNoteFiles()
        
        binding.rvNoteFiles.layoutManager = LinearLayoutManager(requireContext())
        binding.rvNoteFiles.adapter = NoteAdapter(noteFiles)
    }

    private fun getNoteFiles(): List<NoteFile> {
        val files = requireContext().fileList()
        return files.filter { it.startsWith("note_") }
            .map { fileName ->
                val file = File(requireContext().filesDir, fileName)
                NoteFile(fileName, file.length())
            }
    }

    inner class NoteAdapter(private val notes: List<NoteFile>) :
        RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

        inner class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvFileName: TextView = view.findViewById(R.id.tvFileName)
            val tvFileSize: TextView = view.findViewById(R.id.tvFileSize)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_note_file, parent, false)
            return NoteViewHolder(view)
        }

        override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
            val note = notes[position]
            holder.tvFileName.text = note.name
            holder.tvFileSize.text = "Size: ${note.size} bytes"
        }

        override fun getItemCount() = notes.size
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
