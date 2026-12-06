
package com.example.adurepets.fb_repo

import com.example.adurepets.fb_models.Message
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
class ChatRepository {

    private val db = FirebaseFirestore.getInstance()

    private fun getMessagesCollection(conversationId: String) =
        db.collection("conversations")
            .document(conversationId)
            .collection("messages")

    fun sendMessage(
        conversationId: String,
        customerId: String,
        sellerId: String,
        petId: String,
        sellerName: String,
        petName: String,
        petBreed: String,
        senderId: String,
        messageText: String,
        onComplete: (Boolean, String?, String?) -> Unit
    ) {
        val conversationRef = db.collection("conversations").document(conversationId)
        val messageRef = getMessagesCollection(conversationId).document()
        val now = Timestamp.now()
        val message = Message(
            messageId = messageRef.id,
            senderId = senderId,
            text = messageText,
            createdAt = now,
            isRead = false,
            type = "text"
        )
        db.runTransaction { transaction ->
            val conversationSnapshot = transaction.get(conversationRef)
            if (!conversationSnapshot.exists()) {
                val conversationData = hashMapOf(
                    "customerId" to customerId,
                    "sellerId" to sellerId,
                    "petId" to petId,
                    "petName" to petName,
                    "petBreed" to petBreed,
                    "sellerName" to sellerName,
                    "createdAt" to now
                )
                transaction.set(conversationRef, conversationData)
            }
            transaction.set(messageRef, message)
            transaction.set(
                conversationRef,
                mapOf(
                    "lastMessage" to messageText,
                    "lastMessageAt" to now
                ),
                SetOptions.merge()
            )
            conversationId
        }.addOnSuccessListener { id ->
            onComplete(true, id, null)

        }.addOnFailureListener { exception ->
            onComplete(false, null, exception.message)
        }
    }
    fun listenMessages(
        conversationId: String,
        onMessagesChanged: (List<Message>) -> Unit
    ): ListenerRegistration {
        return getMessagesCollection(conversationId)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                val messages = snapshot?.documents?.mapNotNull {
                    it.toObject(Message::class.java)
                } ?: emptyList()

                onMessagesChanged(messages)
            }
    }
}
