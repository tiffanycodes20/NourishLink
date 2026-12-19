package com.example.nourishlink

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import androidx.recyclerview.widget.RecyclerView

class FoodBankAdapter(
    private val items: List<FoodBankItem>,
    private val onCall: (FoodBankItem) -> Unit,
    private val onDirections: (FoodBankItem) -> Unit,
    private val onDonate: (FoodBankItem) -> Unit
) : RecyclerView.Adapter<FoodBankAdapter.BankHolder>() {
    class BankHolder(view: View) : RecyclerView.ViewHolder(view) {
        val type: TextView = view.findViewById(R.id.tvBankType)
        val country: TextView = view.findViewById(R.id.tvLocationBadge)
        val name: TextView = view.findViewById(R.id.tvBankName)
        val address: TextView = view.findViewById(R.id.tvBankAddress)
        val urgent: TextView = view.findViewById(R.id.tvUrgentBadge)
        val verified: TextView = view.findViewById(R.id.tvVerified)
        val call: MaterialButton = view.findViewById(R.id.btnCall)
        val directions: MaterialButton = view.findViewById(R.id.btnDirections)
        val donate: MaterialButton = view.findViewById(R.id.btnDonate)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        BankHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_food_bank, parent, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: BankHolder, position: Int) {
        val bank = items[position]
        holder.type.text = bank.type
        holder.country.text = bank.country
        holder.name.text = bank.name
        holder.address.text = bank.address
        holder.urgent.text = if (bank.urgentNeeds.isEmpty()) "No urgent needs listed" else "Needs: ${bank.urgentNeeds.joinToString(", ")}"
        holder.verified.text = if (bank.verified) "Verified listing" else "Community listing · verification pending"
        holder.call.setOnClickListener { onCall(bank) }
        holder.directions.setOnClickListener { onDirections(bank) }
        holder.donate.setOnClickListener { onDonate(bank) }
    }
}
