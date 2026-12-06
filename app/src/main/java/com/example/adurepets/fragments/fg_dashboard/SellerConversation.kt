package com.example.adurepets.fragments.fg_dashboard

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.adapters.ConversationAdapter
import com.example.adurepets.fb_models.Conversation
import com.example.adurepets.fragments.fg_main.CustomerChatFragment
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.launch

class SellerConversation : Fragment() {
    private lateinit var conversationRecyclerView: RecyclerView
    private lateinit var emptyConversationText: TextView
    private lateinit var conversationProgress: ProgressBar

    private lateinit var conversationAdapter: ConversationAdapter

    private val conversations = mutableListOf<Conversation>()

    private val db = FirebaseFirestore.getInstance()
    private var conversationListener: ListenerRegistration? = null

    private var currentSellerId = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_conversation_seller, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        conversationRecyclerView = view.findViewById(R.id.conversationRecyclerView)
        emptyConversationText = view.findViewById(R.id.emptyConversationText)
        conversationProgress = view.findViewById(R.id.conversationProgress)



        setupRecyclerView()
        loadSellerIdentity()
    }

    private fun setupRecyclerView() {

        conversationAdapter = ConversationAdapter(conversations) { conversation ->
            openCustomerChat(conversation)
        }

        conversationRecyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        conversationRecyclerView.adapter = conversationAdapter
    }

    private fun loadSellerIdentity() {

        conversationProgress.visibility = View.VISIBLE

        val api = RetrofitInstance.getApi(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {

            try {
                val response = api.testToken()

                if (!response.isSuccessful) {
                    Toast.makeText(
                        requireContext(),
                        "Unable to verify seller account",
                        Toast.LENGTH_SHORT
                    ).show()
                    conversationProgress.visibility = View.GONE
                    return@launch
                }

                val result = response.body()

                if (result == null || result.accountType != "SELLER") {
                    Toast.makeText(
                        requireContext(),
                        "Seller account required",
                        Toast.LENGTH_SHORT
                    ).show()
                    conversationProgress.visibility = View.GONE
                    return@launch
                }

                currentSellerId = "SELLER_${result.userId}"

                Log.d(
                    "SELLER_CONVERSATION",
                    "Current seller: $currentSellerId"
                )

                listenForConversations()

            } catch (e: Exception) {

                Log.e(
                    "SELLER_CONVERSATION",
                    "Failed to verify seller",
                    e
                )

                conversationProgress.visibility = View.GONE

                Toast.makeText(
                    requireContext(),
                    "Something went wrong",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun listenForConversations() {

        conversationListener?.remove()

        conversationListener = db.collection("conversations")
            .whereEqualTo("sellerId", currentSellerId)
            .orderBy(
                "lastMessageAt",
                Query.Direction.DESCENDING
            )
            .addSnapshotListener { snapshot, error ->

                if (error != null) {

                    Log.e(
                        "SELLER_CONVERSATION",
                        "Failed to load conversations",
                        error
                    )

                    conversationProgress.visibility = View.GONE
                    return@addSnapshotListener
                }

                val loadedConversations = snapshot?.documents?.mapNotNull {
                    it.toObject(Conversation::class.java)
                        ?.copy(conversationId = it.id)
                } ?: emptyList()

                Log.d(
                    "SELLER_CONVERSATION",
                    "Loaded conversations: ${loadedConversations.size}"
                )

                conversationAdapter.updateConversations(loadedConversations)

                conversationProgress.visibility = View.GONE

                emptyConversationText.visibility =
                    if (loadedConversations.isEmpty()) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
            }
    }

    private fun openCustomerChat(conversation: Conversation) {
        val index = conversations.indexOfFirst {
            it.conversationId == conversation.conversationId
        }
        val chatFragment = CustomerChatFragment().apply {
            arguments = Bundle().apply {
                putString("customerLabel", "Customer ${index + 1}")   // created here
                putString("conversationId", conversation.conversationId)
                putString("customerId", conversation.customerId)
                putString("sellerId", conversation.sellerId)
                putString("sellerName", conversation.sellerName)
                putString("petId", conversation.petId)
                putString("petName", conversation.petName)
                putString("petBreed", conversation.petBreed)
            }
        }
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, chatFragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        conversationListener?.remove()
        conversationListener = null
        super.onDestroyView()
    }
}
