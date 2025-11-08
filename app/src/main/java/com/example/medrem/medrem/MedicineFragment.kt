package com.example.medrem

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class MedicineFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var adapter: MedicineAdapter
    private lateinit var dbHelper: DatabaseHelper
    private val medicineList = mutableListOf<Medicine>()
    private lateinit var userEmail: String

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_medicine, container, false)

        dbHelper = DatabaseHelper(requireContext())

        val prefs = requireActivity().getSharedPreferences("MedRemPrefs", android.content.Context.MODE_PRIVATE)
        userEmail = prefs.getString("userEmail", "") ?: ""

        recyclerView = view.findViewById(R.id.recyclerViewMedicines)
        fabAdd = view.findViewById(R.id.fabAddMedicine)

        adapter = MedicineAdapter(medicineList) { medicine ->
            deleteMedicine(medicine)
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        loadMedicines()

        fabAdd.setOnClickListener {
            showAddMedicineDialog()
        }

        return view
    }

    private fun loadMedicines() {
        medicineList.clear()
        val cursor = dbHelper.getAllMedicines(userEmail)

        if(cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(0)
                val name = cursor.getString(1)
                val dosage = cursor.getString(2)
                val frequency = cursor.getString(3)

                medicineList.add(Medicine(id, name, dosage, frequency))
            } while(cursor.moveToNext())
        }
        cursor.close()
        adapter.notifyDataSetChanged()
    }

    private fun showAddMedicineDialog() {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.dialog_add_medicine)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        val etName = dialog.findViewById<TextInputEditText>(R.id.etMedicineName)
        val etDosage = dialog.findViewById<TextInputEditText>(R.id.etDosage)
        val etFrequency = dialog.findViewById<TextInputEditText>(R.id.etFrequency)
        val btnAdd = dialog.findViewById<Button>(R.id.btnAddMedicine)
        val btnCancel = dialog.findViewById<Button>(R.id.btnCancel)

        btnAdd.setOnClickListener {
            val name = etName.text.toString().trim()
            val dosage = etDosage.text.toString().trim()
            val frequency = etFrequency.text.toString().trim()

            if(name.isEmpty() || dosage.isEmpty() || frequency.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                if(dbHelper.addMedicine(name, dosage, frequency, userEmail)) {
                    Toast.makeText(requireContext(), "Medicine added successfully", Toast.LENGTH_SHORT).show()
                    loadMedicines()
                    dialog.dismiss()
                } else {
                    Toast.makeText(requireContext(), "Failed to add medicine", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun deleteMedicine(medicine: Medicine) {
        if(dbHelper.deleteMedicine(medicine.id)) {
            adapter.removeMedicine(medicine)
            Toast.makeText(requireContext(), "Medicine deleted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "Failed to delete medicine", Toast.LENGTH_SHORT).show()
        }
    }
}