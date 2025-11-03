package com.example.week04

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class StudentAdapter(
    private var students: MutableList<Student>,
    private val onClick: (Student) -> Unit
) : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

    inner class StudentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAvatar: TextView = view.findViewById(R.id.tvAvatar)
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvClass: TextView = view.findViewById(R.id.tvClass)
        val tvInfo: TextView = view.findViewById(R.id.tvInfo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_student, parent, false)
        return StudentViewHolder(view)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        val student = students[position]
        holder.tvName.text = student.name
        holder.tvClass.text = "Class: ${student.className}"
        holder.tvInfo.text = "${student.birthday} - ${student.gender}"

        val parts = student.name.trim().split(" ")
        val initials = if (parts.size >= 2) {
            "${parts.first().first()}${parts.last().first()}"
        } else {
            parts.first().take(2)
        }.uppercase()
        holder.tvAvatar.text = initials

        holder.itemView.setOnClickListener { onClick(student) }
    }

    override fun getItemCount() = students.size

    fun setStudents(newList: MutableList<Student>) {
        students = newList
        notifyDataSetChanged()
    }
}
