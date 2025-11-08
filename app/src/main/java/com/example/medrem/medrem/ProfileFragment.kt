package com.example.medrem

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class ProfileFragment : Fragment() {

    private lateinit var tvUserName: TextView
    private lateinit var tvUserEmail: TextView
    private lateinit var tvTotalMedicines: TextView
    private lateinit var tvTotalReminders: TextView
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        dbHelper = DatabaseHelper(requireContext())

        tvUserName = view.findViewById(R.id.tvUserName)
        tvUserEmail = view.findViewById(R.id.tvUserEmail)
        tvTotalMedicines = view.findViewById(R.id.tvTotalMedicines)
        tvTotalReminders = view.findViewById(R.id.tvTotalReminders)

        loadUserProfile()

        return view
    }

    private fun loadUserProfile() {
        val prefs = requireActivity().getSharedPreferences("MedRemPrefs", Context.MODE_PRIVATE)
        val email = prefs.getString("userEmail", "") ?: ""

        val name = dbHelper.getUserName(email)
        tvUserName.text = name
        tvUserEmail.text = email

        // Count medicines
        val medicinesCursor = dbHelper.getAllMedicines(email)
        tvTotalMedicines.text = medicinesCursor.count.toString()
        medicinesCursor.close()

        // Count reminders
        val remindersCursor = dbHelper.getAllReminders(email)
        tvTotalReminders.text = remindersCursor.count.toString()
        remindersCursor.close()
    }
}