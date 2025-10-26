package com.example.drawgamenumbergenerator

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.text.DecimalFormat

class LotteryAdapter(private var lotteries: List<Lottery>) :
    RecyclerView.Adapter<LotteryAdapter.LotteryViewHolder>() {

    class LotteryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardBackground: ConstraintLayout = itemView.findViewById(R.id.cardBackground)
        val lotteryLogo: ImageView = itemView.findViewById(R.id.lotteryLogo)
        val jackpotTextView: TextView = itemView.findViewById(R.id.jackpotTextView)
        val nextDrawTextView: TextView = itemView.findViewById(R.id.nextDrawTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LotteryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lottery_card, parent, false)
        return LotteryViewHolder(view)
    }

    override fun onBindViewHolder(holder: LotteryViewHolder, position: Int) {    val context = holder.itemView.context
        val lottery = lotteries[position]

        holder.jackpotTextView.text = formatJackpot(lottery.jackpot)
        holder.nextDrawTextView.text = context.getString(R.string.next_draw_date, lottery.next_draw)

        // Set card colors and logos based on lottery name
        when (lottery.name.lowercase()) {
            "eurojackpot" -> {
                holder.lotteryLogo.setImageResource(R.drawable.eurojackpot_white)
                holder.cardBackground.setBackgroundColor(ContextCompat.getColor(context, R.color.eurojackpot_orange))
            }
            "viking lotto" -> {
                holder.lotteryLogo.setImageResource(R.drawable.vikinglotto_white)
                holder.cardBackground.setBackgroundColor(ContextCompat.getColor(context, R.color.vikinglotto_blue))
            }
            else -> {
                holder.lotteryLogo.setImageDrawable(null)
                holder.cardBackground.setBackgroundColor(ContextCompat.getColor(context, R.color.grey))
            }
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(context, GenerateActivity::class.java).apply {
                putExtra("SELECTED_LOTTERY_NAME", lottery.name)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = lotteries.size

    fun updateData(newLotteries: List<Lottery>) {
        this.lotteries = newLotteries
        notifyDataSetChanged()
    }

    private fun formatJackpot(jackpot: Long): String {
        return when {
            jackpot >= 1_000_000 -> {
                val millions = jackpot / 1_000_000.0
                val df = DecimalFormat("#.#")
                "${df.format(millions)} milj. €"
            }
            jackpot >= 1_000 -> "${jackpot / 1_000} tūkst. €"
            else -> "$jackpot €"
        }
    }
}