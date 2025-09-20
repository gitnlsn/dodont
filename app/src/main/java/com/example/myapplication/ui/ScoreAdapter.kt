package com.example.myapplication.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.entities.ScoreEntity

class ScoreAdapter : ListAdapter<ScoreEntity, ScoreAdapter.ScoreViewHolder>(ScoreDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScoreViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_score, parent, false)
        return ScoreViewHolder(view)
    }

    override fun onBindViewHolder(holder: ScoreViewHolder, position: Int) {
        holder.bind(getItem(position), position + 1)
    }

    class ScoreViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvRank: TextView = itemView.findViewById(R.id.tvRank)
        private val tvScore: TextView = itemView.findViewById(R.id.tvScore)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)

        fun bind(score: ScoreEntity, rank: Int) {
            tvRank.text = itemView.context.getString(R.string.score_rank_format, rank)
            tvScore.text = score.score.toString()
            tvDate.text = score.getFormattedDate()

            // Highlight top 3 scores
            when (rank) {
                1 -> tvRank.setTextColor(itemView.context.getColor(R.color.gold))
                2 -> tvRank.setTextColor(itemView.context.getColor(R.color.silver))
                3 -> tvRank.setTextColor(itemView.context.getColor(R.color.bronze))
                else -> tvRank.setTextColor(itemView.context.getColor(R.color.primary))
            }
        }
    }

    class ScoreDiffCallback : DiffUtil.ItemCallback<ScoreEntity>() {
        override fun areItemsTheSame(oldItem: ScoreEntity, newItem: ScoreEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ScoreEntity, newItem: ScoreEntity): Boolean {
            return oldItem == newItem
        }
    }
}