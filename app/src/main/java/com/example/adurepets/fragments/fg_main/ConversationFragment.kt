
package com.example.adurepets.fragments.fg_main

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.adapters.ConversationAdapter
import com.example.adurepets.fb_models.Conversation
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.launch

class ConversationFragment : Fragment() {

    private lateinit var api: ApiService
    private lateinit var conversationRecyclerView: RecyclerView
    private lateinit var emptyConversationText: TextView
    private lateinit var conversationProgress: ProgressBar
    private lateinit var conversationAdapter: ConversationAdapter
    private val conversations = mutableListOf<Conversation>()
    private val db = FirebaseFirestore.getInstance()
    private var conversationListener: ListenerRegistration? = null
    private var currentUserId = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_conversation, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        api = RetrofitInstance.getApi(requireContext())
        conversationRecyclerView = view.findViewById(R.id.conversationRecyclerView)
        emptyConversationText = view.findViewById(R.id.emptyConversationText)
        conversationProgress = view.findViewById(R.id.conversationProgress)
        conversationAdapter = ConversationAdapter(conversations) {
            openCustomerChat(it)
        }
        conversationRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        conversationRecyclerView.adapter = conversationAdapter
        loadCustomerIdentity()
    }

    private fun loadCustomerIdentity() {
        conversationProgress.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = api.testToken()

                if (response.isSuccessful) {

                    val result = response.body()

                    if (result == null || result.accountType != "USER") {
                        showError("Unable to retrieve customer information")
                        conversationProgress.visibility = View.GONE
                        return@launch
                    }

                    currentUserId = "USER_${result.userId}"

                    listenForConversations()

                } else {
                    showError("Authentication failed: ${response.code()}")
                    conversationProgress.visibility = View.GONE
                }

            } catch (e: Exception) {
                Log.e("CONVERSATION", "Failed to load customer identity", e)

                showError("Unable to connect to server")
                conversationProgress.visibility = View.GONE
            }
        }
    }

    private fun listenForConversations() {
        conversationListener?.remove()
        conversationListener = db.collection("conversations")
            .whereEqualTo("customerId", currentUserId)
            .orderBy("lastMessageAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->

                conversationProgress.visibility = View.GONE

                if (error != null) {
                    Log.e("CONVERSATION", "Failed to retrieve conversations", error)
                    showError("Unable to load conversations")
                    return@addSnapshotListener
                }

                val updatedConversations =
                    snapshot?.documents?.mapNotNull { document ->
                        document.toObject(Conversation::class.java)?.copy(conversationId = document.id)
                    } ?: emptyList()

                conversationAdapter.updateConversations(
                    updatedConversations
                )

                emptyConversationText.visibility =
                    if (updatedConversations.isEmpty()) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }

                Log.d("CONVERSATION", "Conversations loaded: ${updatedConversations.size}")
            }
    }

    private fun openCustomerChat(conversation: Conversation) {
        val chatFragment = CustomerChatFragment().apply {
            arguments = Bundle().apply {
                putString("conversationId", conversation.conversationId)
                putString("customerId", conversation.customerId)
                putString("sellerId", conversation.sellerId)
                putString("sellerName", conversation.sellerName)
                putString("petId", conversation.petId)
                putString("petName", conversation.petName)
                putString("petBreed", conversation.petBreed)
            }
        }

        parentFragmentManager.commit {
            replace(R.id.profileFragmentContainer, chatFragment)
            addToBackStack(null)
        }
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
        conversationListener?.remove()
        conversationListener = null

        super.onDestroyView()
    }
}
