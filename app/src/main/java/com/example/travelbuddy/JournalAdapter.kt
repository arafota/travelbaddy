package com.example.travelbuddy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class JournalAdapter(
    private var entries: List<JournalEntry>,
    private val onEntryClick: ((JournalEntry) -> Unit)? = null,
    private val onEntryLongClick: ((JournalEntry) -> Unit)? = null
) : RecyclerView.Adapter<JournalAdapter.JournalViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JournalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_journal_entry, parent, false)
        return JournalViewHolder(view)
    }

    override fun onBindViewHolder(holder: JournalViewHolder, position: Int) {
        val entry = entries[position]
        
        Glide.with(holder.itemView.context)
            .load(entry.imagePath)
            .centerCrop()
            .into(holder.imageView)

        holder.captionView.text = entry.caption
        holder.dateView.text = entry.date
        
        // Configurer les clics
        holder.itemView.setOnClickListener {
            onEntryClick?.invoke(entry)
        }
        
        holder.itemView.setOnLongClickListener {
            onEntryLongClick?.invoke(entry)
            true
        }
    }

    override fun getItemCount() = entries.size

    fun updateEntries(newEntries: List<JournalEntry>) {
        entries = newEntries
        notifyDataSetChanged()
    }

    class JournalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.journal_image)
        val captionView: TextView = itemView.findViewById(R.id.journal_caption)
        val dateView: TextView = itemView.findViewById(R.id.journal_date)
    }
} 