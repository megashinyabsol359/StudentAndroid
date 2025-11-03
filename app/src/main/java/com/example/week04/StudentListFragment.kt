package com.example.week04

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File

class StudentListFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAdd: ImageButton
    private lateinit var adapter: StudentAdapter
    private lateinit var studentsFile: File

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_student_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        btnAdd = view.findViewById(R.id.btnAdd)
        studentsFile = File(requireContext().filesDir, "students.txt")

        adapter = StudentAdapter(mutableListOf()) { student ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, StudentDetailFragment(student))
                .addToBackStack(null)
                .commit()
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        btnAdd.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, StudentDetailFragment())
                .addToBackStack(null)
                .commit()
        }

        loadStudentList()
    }

    override fun onResume() {
        super.onResume()
        loadStudentList()
    }

    private fun loadStudentList() {
        val list = mutableListOf<Student>()
        if (studentsFile.exists()) {
            studentsFile.forEachLine { line ->
                val parts = line.split("|")
                if (parts.size == 5) {
                    list.add(Student(parts[0], parts[1], parts[2], parts[3], parts[4]))
                }
            }
        }
        adapter.setStudents(list)
    }
}
