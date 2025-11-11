package com.example.week04

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import java.io.File

class StudentListFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAdd: ImageButton
    private lateinit var autoCompleteTextView: AutoCompleteTextView
    private lateinit var adapter: StudentAdapter
    private lateinit var studentsFile: File
    private var allStudents = mutableListOf<Student>()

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
        autoCompleteTextView = view.findViewById(R.id.autoCompleteTextView)
        studentsFile = File(requireContext().filesDir, "students.json")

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

        val nameList = allStudents.map { it.name }
        val searchAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_single_choice,
            nameList
        )
        autoCompleteTextView.setAdapter(searchAdapter)


        autoCompleteTextView.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterStudents(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()
        loadStudentList()
    }

    private fun loadStudentList() {
        allStudents = readStudentsFromJson()
        adapter.setStudents(allStudents)
    }

    private fun filterStudents(query: String) {
        val filtered = if (query.isEmpty()) allStudents
        else allStudents.filter { it.name.contains(query, ignoreCase = true) }
        adapter.setStudents(filtered.toMutableList())
    }

    private fun readStudentsFromJson(): MutableList<Student> {
        val list = mutableListOf<Student>()
        if (!studentsFile.exists()) return list

        val jsonString = studentsFile.readText()
        if (jsonString.isEmpty()) return list

        val jsonArray = JSONArray(jsonString)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            list.add(
                Student(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    birthday = obj.getString("birthday"),
                    className = obj.getString("className"),
                    gender = obj.getString("gender")
                )
            )
        }
        return list
    }
}
