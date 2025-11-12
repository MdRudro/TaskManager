package com.example.appsqlite.views

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.room.Room
import com.example.appsqlite.databinding.ActivityAddTaskBinding
import com.example.appsqlite.db.Task
import com.example.appsqlite.db.TaskDao
import com.example.appsqlite.db.TaskDatabase
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddTaskBinding
    private lateinit var dao: TaskDao
    private var taskId = 0
    private var isEditMode = false
    private var selectedDate = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val db = Room.databaseBuilder(
            applicationContext,
            TaskDatabase::class.java,
            "Task_DB"
        ).allowMainThreadQueries().build()

        dao = db.getTaskDao()

        checkIfEditMode()

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnSelectDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnSaveTask.setOnClickListener {
            saveTask()
        }
    }

    private fun checkIfEditMode() {
        taskId = intent.getIntExtra("TASK_ID", 0)
        if (taskId != 0) {
            isEditMode = true
            binding.tvTitle.text = "Edit Task"
            binding.btnSaveTask.text = "Update Task"

            val title = intent.getStringExtra("TASK_TITLE")
            val desc = intent.getStringExtra("TASK_DESC")
            val date = intent.getStringExtra("TASK_DATE")
            val status = intent.getBooleanExtra("TASK_STATUS", false)

            binding.etTaskTitle.setText(title)
            binding.etTaskDesc.setText(desc)
            binding.tvSelectedDate.text = date
            selectedDate = date.toString()
            binding.statusCard.visibility = View.VISIBLE
            binding.checkboxCompleted.isChecked = status
        } else {
            binding.tvTitle.text = "New Task"
            binding.btnSaveTask.text = "Save Task"
            binding.statusCard.visibility = View.GONE
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { view, selectedYear, selectedMonth, selectedDay ->
                // Format date nicely
                calendar.set(selectedYear, selectedMonth, selectedDay)
                val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                selectedDate = dateFormat.format(calendar.time)
                binding.tvSelectedDate.text = selectedDate
            },
            year,
            month,
            day
        )

        datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
        datePickerDialog.show()
    }

    private fun saveTask() {
        val title = binding.etTaskTitle.text.toString().trim()
        val desc = binding.etTaskDesc.text.toString().trim()

        // Validation
        if (title.isEmpty()) {
            binding.etTaskTitle.error = "Please enter task title"
            binding.etTaskTitle.requestFocus()
            return
        }

        if (selectedDate.isEmpty() || selectedDate == "Select a date") {
            Toast.makeText(this, "Please select a due date", Toast.LENGTH_SHORT).show()
            return
        }

        val isCompleted = if (isEditMode) binding.checkboxCompleted.isChecked else false

        if (isEditMode) {
            val task = Task(taskId, title, desc, selectedDate, isCompleted)
            dao.updateTask(task)
            Toast.makeText(this, "Task updated successfully", Toast.LENGTH_SHORT).show()
        } else {
            val task = Task(0, title, desc, selectedDate, false)
            dao.addTask(task)
            Toast.makeText(this, "Task created successfully", Toast.LENGTH_SHORT).show()
        }

        finish()
    }
}