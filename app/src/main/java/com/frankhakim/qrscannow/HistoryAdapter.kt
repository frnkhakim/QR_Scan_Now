package com.frankhakim.qrscannow

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HistoryAdapter(
    private var scans: MutableList<ScanEntity>
) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtScan: TextView = view.findViewById(R.id.txtScan)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_scan, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.txtScan.text = scans[position].text
    }

    override fun getItemCount() = scans.size

    fun getItem(position: Int): ScanEntity {
        return scans[position]
    }

    fun removeItem(position: Int) {
        scans.removeAt(position)
        notifyItemRemoved(position)
    }

    fun update(newScans: MutableList<ScanEntity>) {
        scans = newScans
        notifyDataSetChanged()
    }
}
