package com.example.medrem

import android.Manifest
import android.app.AlarmManager
import android.app.Dialog
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*

class ReminderFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var adapter: ReminderAdapter
    private lateinit var dbHelper: DatabaseHelper
    private val reminderList = mutableListOf<Reminder>()
    private lateinit var userEmail: String

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(requireContext(), "Notification permission required for reminders", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_reminder, container, false)

        dbHelper = DatabaseHelper(requireContext())

        val prefs = requireActivity().getSharedPreferences("MedRemPrefs", Context.MODE_PRIVATE)
        userEmail = prefs.getString("userEmail", "") ?: ""

        recyclerView = view.findViewById(R.id.recyclerViewReminders)
        fabAdd = view.findViewById(R.id.fabAddReminder)

        adapter = ReminderAdapter(reminderList) { reminder ->
            deleteReminder(reminder)
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        loadReminders()
        checkNotificationPermission()

        fabAdd.setOnClickListener {
            showAddReminderDialog()
        }

        return view
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun loadReminders() {
        reminderList.clear()
        val cursor = dbHelper.getAllReminders(userEmail)

        if(cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(0)
                val medicineName = cursor.getString(1)
                val time = cursor.getString(2)
                val date = cursor.getString(3)

                reminderList.add(Reminder(id, medicineName, time, date))
            } while(cursor.moveToNext())
        }
        cursor.close()
        adapter.notifyDataSetChanged()
    }

    private fun showAddReminderDialog() {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.dialog_add_reminder)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        val etMedicineName = dialog.findViewById<TextInputEditText>(R.id.etReminderMedicineName)
        val etTime = dialog.findViewById<TextInputEditText>(R.id.etReminderTime)
        val etDate = dialog.findViewById<TextInputEditText>(R.id.etReminderDate)
        val btnAdd = dialog.findViewById<Button>(R.id.btnAddReminder)
        val btnCancel = dialog.findViewById<Button>(R.id.btnCancelReminder)

        var selectedTime = ""
        var selectedDate = ""

        etTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            TimePickerDialog(requireContext(), { _, hourOfDay, minuteOfDay ->
                selectedTime = String.format("%02d:%02d", hourOfDay, minuteOfDay)
                etTime.setText(selectedTime)
            }, hour, minute, true).show()
        }

        etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            android.app.DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
                selectedDate = String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear)
                etDate.setText(selectedDate)
            }, year, month, day).show()
        }

        btnAdd.setOnClickListener {
            val medicineName = etMedicineName.text.toString().trim()

            if(medicineName.isEmpty() || selectedTime.isEmpty() || selectedDate.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                if(dbHelper.addReminder(medicineName, selectedTime, selectedDate, userEmail)) {
                    scheduleAlarm(medicineName, selectedTime, selectedDate)
                    Toast.makeText(requireContext(), "Reminder added successfully", Toast.LENGTH_SHORT).show()
                    loadReminders()
                    dialog.dismiss()
                } else {
                    Toast.makeText(requireContext(), "Failed to add reminder", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun scheduleAlarm(medicineName: String, time: String, date: String) {
        try {
            val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(requireContext(), AlarmReceiver::class.java).apply {
                putExtra("medicine_name", medicineName)
                putExtra("time", time)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                requireContext(),
                System.currentTimeMillis().toInt(),
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            // Parse date and time
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val dateTime = dateFormat.parse("$date $time")

            if(dateTime != null && dateTime.time > System.currentTimeMillis()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            dateTime.time,
                            pendingIntent
                        )
                    } else {
                        Toast.makeText(requireContext(), "Please enable exact alarm permission", Toast.LENGTH_LONG).show()
                    }
                } else {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        dateTime.time,
                        pendingIntent
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Failed to schedule alarm", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteReminder(reminder: Reminder) {
        if(dbHelper.deleteReminder(reminder.id)) {
            adapter.removeReminder(reminder)
            Toast.makeText(requireContext(), "Reminder deleted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "Failed to delete reminder", Toast.LENGTH_SHORT).show()
        }
    }
}