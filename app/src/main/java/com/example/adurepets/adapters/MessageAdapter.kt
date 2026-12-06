
package com.example.adurepets.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.R
import com.example.adurepets.fb_models.Message

class MessageAdapter(private val messages: MutableList<Message>,
                     private val currentUserId: String): RecyclerView.Adapter<MessageAdapter.MessageViewHolder>() {
    companion object {
        private const val SENT = 1
        private const val RECEIVED = 2
    }

    class MessageViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val messageText: TextView = itemView.findViewById(R.id.messageText)
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].senderId == currentUserId) {
            SENT
        } else {
            RECEIVED
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val layout = if (viewType == SENT) {
            R.layout.item_fragment_chat_message_sent
        } else {
            R.layout.item_fragment_chat_message
        }
        val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return MessageViewHolder(view)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.messageText.text = messages[position].text
    }

    override fun getItemCount(): Int = messages.size

    fun addMessage(message: Message) {
        messages.add(message)
        notifyItemInserted(messages.lastIndex)
    }
}
