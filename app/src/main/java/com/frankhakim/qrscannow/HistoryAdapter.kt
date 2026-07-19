package com.frankhakim.qrscannow

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter(
    private var scans: MutableList<ScanEntity>,
    private val onItemClick: (ScanEntity) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    private val dateFormat = SimpleDateFormat("MMM d, yyyy  h:mm a", Locale.getDefault())

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtScan: TextView = view.findViewById(R.id.txtScan)
        val txtDate: TextView = view.findViewById(R.id.txtDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_scan, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = scans[position]
        holder.txtScan.text = item.text
        holder.txtDate.text = dateFormat.format(Date(item.timestamp))
        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount() = scans.size

    fun getItem(position: Int): ScanEntity = scans[position]

    fun removeItem(position: Int) {
        scans.removeAt(position)
        notifyItemRemoved(position)
    }

    fun update(newScans: MutableList<ScanEntity>) {
        scans = newScans
        notifyDataSetChanged()
    }
}
