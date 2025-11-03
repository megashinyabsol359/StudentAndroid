package com.example.week04

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class StudentDetailFragment(private val student: Student? = null) : Fragment() {

    private lateinit var etName: EditText
    private lateinit var etBirthday: EditText
    private lateinit var spClass: Spinner
    private lateinit var rgGender: RadioGroup
    private lateinit var rbMale: RadioButton
    private lateinit var rbFemale: RadioButton
    private lateinit var rbOther: RadioButton
    private lateinit var btnSave: Button
    private lateinit var btnDelete: Button

    private lateinit var studentsFile: File

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_student_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etName = view.findViewById(R.id.etName)
        etBirthday = view.findViewById(R.id.etBirthday)
        spClass = view.findViewById(R.id.spClass)
        rgGender = view.findViewById(R.id.rgGender)
        rbMale = view.findViewById(R.id.rbMale)
        rbFemale = view.findViewById(R.id.rbFemale)
        rbOther = view.findViewById(R.id.rbOther)
        btnSave = view.findViewById(R.id.btnSave)
        btnDelete = view.findViewById(R.id.btnDelete)

        studentsFile = File(requireContext().filesDir, "students.json")

        val classes = resources.getStringArray(R.array.class_list)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, classes)
        spClass.adapter = adapter

        if (student != null) {
            etName.setText(student.name)
            etBirthday.setText(student.birthday)
            spClass.setSelection(classes.indexOf(student.className))
            when (student.gender) {
                "Male" -> rbMale.isChecked = true
                "Female" -> rbFemale.isChecked = true
                else -> rbOther.isChecked = true
            }
            btnDelete.visibility = View.VISIBLE
        } else {
            btnDelete.visibility = View.GONE
        }

        etBirthday.addTextChangedListener(object : TextWatcher {
            private var isEditing = false
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (isEditing) return
                isEditing = true
                val digits = s.toString().replace("/", "")
                val formatted = StringBuilder()
                for (i in digits.indices) {
                    formatted.append(digits[i])
                    if ((i == 1 || i == 3) && i != digits.lastIndex) formatted.append("/")
                }
                etBirthday.setText(formatted.toString())
                etBirthday.setSelection(etBirthday.text.length)
                isEditing = false
            }
        })

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val birthday = etBirthday.text.toString().trim()
            val className = spClass.selectedItem.toString()
            val gender = when (rgGender.checkedRadioButtonId) {
                R.id.rbMale -> "Male"
                R.id.rbFemale -> "Female"
                else -> "Other"
            }

            if (name.isEmpty() || birthday.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val allStudents = loadStudentsFromJson()

            if (student == null) {
                val newStudent = Student(name = name, birthday = birthday, className = className, gender = gender)
                allStudents.add(newStudent)
            } else {
                val index = allStudents.indexOfFirst { it.id == student.id }
                if (index != -1) {
                    allStudents[index] = Student(student.id, name, birthday, className, gender)
                }
            }

            saveStudentsToJson(allStudents)
            Toast.makeText(requireContext(), "Đã lưu học sinh", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }

        btnDelete.setOnClickListener {
            if (student == null) return@setOnClickListener
            val allStudents = loadStudentsFromJson()
            val updatedList = allStudents.filterNot { it.id == student.id }
            saveStudentsToJson(updatedList.toMutableList())
            Toast.makeText(requireContext(), "Đã xóa học sinh", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }

    private fun loadStudentsFromJson(): MutableList<Student> {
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

    private fun saveStudentsToJson(students: MutableList<Student>) {
        val jsonArray = JSONArray()
        for (s in students) {
            val obj = JSONObject()
            obj.put("id", s.id)
            obj.put("name", s.name)
            obj.put("birthday", s.birthday)
            obj.put("className", s.className)
            obj.put("gender", s.gender)
            jsonArray.put(obj)
        }
        studentsFile.writeText(jsonArray.toString())
    }
}
