package com.example.nourishlink

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class DonationAdapter(
    private val items: List<DonationItem>,
    private val canUpdate: Boolean,
    private val onAdvance: (DonationItem) -> Unit
) : RecyclerView.Adapter<DonationAdapter.DonationHolder>() {
    class DonationHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvDonationTitle)
        val status: TextView = view.findViewById(R.id.tvDonationStatus)
        val details: TextView = view.findViewById(R.id.tvDonationDonor)
        val advance: MaterialButton = view.findViewById(R.id.btnAdvanceStatus)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        DonationHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_donation, parent, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: DonationHolder, position: Int) {
        val item = items[position]
        holder.title.text = item.title
        holder.status.text = item.status
        holder.details.text = "From: ${item.donorName}\nTo: ${item.destinationName}\nQuantity: ${item.quantity}"
        holder.advance.visibility = if (canUpdate && item.status != "Delivered") View.VISIBLE else View.GONE
        holder.advance.text = when (item.status) {
            "Pledged" -> "Mark as scheduled"
            "Scheduled" -> "Mark as in transit"
            "In Transit" -> "Mark as delivered"
            else -> "Delivered"
        }
        holder.advance.setOnClickListener { onAdvance(item) }
    }
}
