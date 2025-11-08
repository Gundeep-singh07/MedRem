package com.example.medrem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Medicine Adapter
class MedicineAdapter(
    private val medicines: MutableList<Medicine>,
    private val onDeleteClick: (Medicine) -> Unit
) : RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder>() {

    class MedicineViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMedicineName: TextView = view.findViewById(R.id.tvMedicineName)
        val tvDosage: TextView = view.findViewById(R.id.tvDosage)
        val tvFrequency: TextView = view.findViewById(R.id.tvFrequency)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicineViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_medicine, parent, false)
        return MedicineViewHolder(view)
    }

    override fun onBindViewHolder(holder: MedicineViewHolder, position: Int) {
        val medicine = medicines[position]
        holder.tvMedicineName.text = medicine.name
        holder.tvDosage.text = "Dosage: ${medicine.dosage}"
        holder.tvFrequency.text = "Frequency: ${medicine.frequency}"

        holder.btnDelete.setOnClickListener {
            onDeleteClick(medicine)
        }
    }

    override fun getItemCount() = medicines.size

    fun removeMedicine(medicine: Medicine) {
        val position = medicines.indexOf(medicine)
        if(position != -1) {
            medicines.removeAt(position)
            notifyItemRemoved(position)
        }
    }
}

// Reminder Adapter
class ReminderAdapter(
    private val reminders: MutableList<Reminder>,
    private val onDeleteClick: (Reminder) -> Unit
) : RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder>() {

    class ReminderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvReminderMedicine: TextView = view.findViewById(R.id.tvReminderMedicine)
        val tvReminderTime: TextView = view.findViewById(R.id.tvReminderTime)
        val tvReminderDate: TextView = view.findViewById(R.id.tvReminderDate)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDeleteReminder)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_reminder, parent, false)
        return ReminderViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        val reminder = reminders[position]
        holder.tvReminderMedicine.text = reminder.medicineName
        holder.tvReminderTime.text = "Time: ${reminder.time}"
        holder.tvReminderDate.text = "Date: ${reminder.date}"

        holder.btnDelete.setOnClickListener {
            onDeleteClick(reminder)
        }
    }

    override fun getItemCount() = reminders.size

    fun removeReminder(reminder: Reminder) {
        val position = reminders.indexOf(reminder)
        if(position != -1) {
            reminders.removeAt(position)
            notifyItemRemoved(position)
        }
    }
}