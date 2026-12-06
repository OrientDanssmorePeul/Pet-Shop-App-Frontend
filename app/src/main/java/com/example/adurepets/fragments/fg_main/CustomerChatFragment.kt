
package com.example.adurepets.fragments.fg_main

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.adapters.MessageAdapter
import com.example.adurepets.fb_models.Message
import com.example.adurepets.fb_repo.ChatRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch

class CustomerChatFragment : Fragment() {

    private lateinit var api: ApiService
    private lateinit var chatRepository: ChatRepository
    private lateinit var messageAdapter: MessageAdapter
    private lateinit var chatTitle: TextView
    private lateinit var chatPetName: TextView
    private lateinit var messageRecyclerView: RecyclerView
    private lateinit var messageInput: TextInputEditText
    private lateinit var sendMessageBtn: MaterialButton
    private var currentUserId = ""
    private var accountType = ""
    private var customerId = ""
    private var sellerId = ""
    private var petId = ""
    private var sellerName = ""
    private var petName = ""
    private var petBreed = ""
    private var conversationId = ""
    private var messageListener: ListenerRegistration? = null
    private val messages = mutableListOf<Message>()
    private val TAG = "CUSTOMER_CHAT"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_customer_chat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        api = RetrofitInstance.getApi(requireContext())
        chatRepository = ChatRepository()
        messageRecyclerView = view.findViewById(R.id.customerChatRecyclerView)
        messageInput = view.findViewById(R.id.messageInput)
        sendMessageBtn = view.findViewById(R.id.sendMessageBtn)
        chatTitle = view.findViewById(R.id.chatTitle)
        chatPetName = view.findViewById(R.id.chatPetName)

        customerId = readArgument("customerId")
        sellerId = readArgument("sellerId")


        petId = readArgument("petId")
        sellerName = readArgument("sellerName")
        petName = readArgument("petName")
        petBreed = readArgument("petBreed")

        conversationId = readArgument("conversationId")

        sendMessageBtn.isEnabled = false
        updateChatHeader()
        loadCurrentIdentity()
    }
    private fun readArgument(key: String): String {
        return when (val value = arguments?.get(key)) {
            is String -> value
            is Int -> if (value == -1) "" else value.toString()
            is Long -> value.toString()
            else -> ""
        }
    }

    private fun normalizeId(id: String, prefix: String): String {
        if (id.isBlank()) return ""
        return if (id.startsWith("USER_") ||
            id.startsWith("SELLER_")
        ) {
            id
        } else {
            "${prefix}_$id"
        }
    }
    private fun loadCurrentIdentity() {

        viewLifecycleOwner.lifecycleScope.launch {

            try {
                val response = api.testToken()

                if (!response.isSuccessful) {
                    showError("Authentication failed: ${response.code()}")
                    return@launch
                }

                val result = response.body()

                if (result == null) {
                    showError("Unable to retrieve account information")
                    return@launch
                }

                accountType = result.accountType

                when (accountType) {

                    "USER" -> {
                        currentUserId = "USER_${result.userId}"
                        customerId = currentUserId
                        sellerId = normalizeId(sellerId, "SELLER")
                    }

                    "SELLER" -> {
                        currentUserId = "SELLER_${result.userId}"
                        sellerId = currentUserId
                        customerId = normalizeId(customerId, "USER")
                    }

                    else -> {
                        showError("This account cannot access chat")
                        return@launch
                    }
                }

                if (customerId.isBlank()) {
                    showError("Customer information is missing")
                    return@launch
                }

                if (sellerId.isBlank()) {
                    showError("Seller information is missing")
                    return@launch
                }

                if (petId.isBlank()) {
                    showError("Pet information is missing")
                    return@launch
                }
                if (conversationId.isBlank()) {
                    conversationId = "${customerId}_${sellerId}_PET_${petId}"
                }

                Log.d(TAG, "Account type: $accountType")
                Log.d(TAG, "Current user: $currentUserId")
                Log.d(TAG, "Customer: $customerId")
                Log.d(TAG, "Seller: $sellerId")
                Log.d(TAG, "Pet: $petId")
                Log.d(TAG, "Conversation: $conversationId")

                setupMessageAdapter()
                listenForMessages()

                sendMessageBtn.isEnabled = true

                sendMessageBtn.setOnClickListener {
                    sendMessage()
                }

            } catch (e: Exception) {
                Log.e(TAG, "Failed to retrieve identity", e)
                showError("Unable to connect to server")
            }
        }
    }

    private fun setupMessageAdapter() {
        messageAdapter = MessageAdapter(messages, currentUserId)
        messageRecyclerView.adapter = messageAdapter
    }
    private fun listenForMessages() {
        messageListener?.remove()
        messageListener = chatRepository.listenMessages(conversationId) { newMessages ->
                if (!isAdded) return@listenMessages
                messages.clear()
                messages.addAll(newMessages)
                messageAdapter.notifyDataSetChanged()
                if (messages.isNotEmpty()) {
                    messageRecyclerView.post {
                        if (isAdded) {
                            messageRecyclerView.scrollToPosition(
                                messages.lastIndex
                            )
                        }
                    }
                }
                Log.d(TAG, "RecyclerView updated. Messages: ${messages.size}")
            }
    }

    private fun sendMessage() {

        val messageText = messageInput.text.toString().trim()

        if (messageText.isEmpty()) return

        if (currentUserId.isBlank() || customerId.isBlank() || sellerId.isBlank() || conversationId.isBlank()) {
            showError("Conversation information is incomplete")
            return
        }
        sendMessageBtn.isEnabled = false
        chatRepository.sendMessage(
            conversationId = conversationId,
            customerId = customerId,
            sellerId = sellerId,
            petId = petId,
            sellerName = sellerName,
            petName = petName,
            petBreed = petBreed,
            senderId = currentUserId,
            messageText = messageText
        ) { success, id, error ->
            if (!isAdded) return@sendMessage
            sendMessageBtn.isEnabled = true
            if (success) {
                messageInput.text?.clear()
                Log.d(TAG, "Message sent to conversation: $id")
            } else {
                Log.e(TAG, "Message failed: $error")
            }
        }
    }

    private fun updateChatHeader() {
        chatTitle.text = sellerName.ifBlank {
            "Seller"
        }
        val petDetails = buildString {
            append("About: ")
            append(
                petName.ifBlank {
                    "Pet"
                }
            )
            if (petBreed.isNotBlank()) {
                append(" • ")
                append(petBreed)
            }
        }
        chatPetName.text = petDetails
    }

    private fun showError(message: String) {

        if (!isAdded) return

        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onDestroyView() {

        messageListener?.remove()
        messageListener = null

        super.onDestroyView()
    }
}
