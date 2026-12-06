package com.example.adurepets.adapters
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.R
import com.example.adurepets.fb_models.Conversation
import java.text.SimpleDateFormat
import java.util.Locale

class ConversationAdapter(
    private val conversations: MutableList<Conversation>,
    private val showCustomer: Boolean = false,
    private val onConversationClick: (Conversation) -> Unit
) : RecyclerView.Adapter<ConversationAdapter.ConversationViewHolder>() {
    class ConversationViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val avatar: TextView = itemView.findViewById(R.id.conversationAvatar)
        val sellerName: TextView = itemView.findViewById(R.id.conversationSellerName)
        val petName: TextView = itemView.findViewById(R.id.conversationPetName)
        val lastMessage: TextView = itemView.findViewById(R.id.conversationLastMessage)
        val time: TextView = itemView.findViewById(R.id.conversationTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConversationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_fragment_conversation, parent, false)
        return ConversationViewHolder(view)
    }

    override fun onBindViewHolder(holder: ConversationViewHolder, position: Int) {
        val conversation = conversations[position]
        val displayName = if (showCustomer) {
            "Customer ${position + 1}"
        } else {
            conversation.sellerName.ifBlank {
                "Seller ${conversation.sellerId.removePrefix("SELLER_")}"
            }
        }
        holder.sellerName.text = displayName
        holder.avatar.text = if (showCustomer) "C" else (displayName.firstOrNull()?.uppercase() ?: "?")

        holder.petName.text = buildString {
            append("About: ")
            append(conversation.petName.ifBlank { "Pet #${conversation.petId}" })
            if (conversation.petBreed.isNotBlank()) {
                append(" • ").append(conversation.petBreed)
            }
        }

        holder.lastMessage.text = conversation.lastMessage.ifBlank { "No messages yet" }

        holder.time.text = conversation.lastMessageAt?.let {
            SimpleDateFormat("hh:mm a", Locale.getDefault()).format(it.toDate())
        } ?: ""

        holder.itemView.setOnClickListener { onConversationClick(conversation) }
    }

    override fun getItemCount(): Int = conversations.size

    fun updateConversations(newConversations: List<Conversation>) {
        conversations.clear()
        conversations.addAll(newConversations)
        notifyDataSetChanged()
    }
}