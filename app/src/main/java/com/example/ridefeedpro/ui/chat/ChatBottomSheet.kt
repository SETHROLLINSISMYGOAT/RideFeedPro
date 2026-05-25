package com.example.ridefeedpro.ui.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ridefeedpro.R
import com.example.ridefeedpro.data.model.ChatMessage
import com.example.ridefeedpro.data.remote.RideFirestoreSource
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.firebase.auth.FirebaseAuth
import java.util.UUID

class ChatBottomSheet(private val rideId: String) : BottomSheetDialogFragment() {

    private val source = RideFirestoreSource()
    private val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    private val messagesList = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.layout_chat_bottom_sheet, container, false)
        val rv = view.findViewById<RecyclerView>(R.id.chatRecyclerView)
        val input = view.findViewById<EditText>(R.id.chatInput)
        val send = view.findViewById<ImageButton>(R.id.sendMsgBtn)

        adapter = ChatAdapter(messagesList, currentUid)
        rv.layoutManager = LinearLayoutManager(context)
        rv.adapter = adapter

        source.listenChatMessages(rideId) { list ->
            messagesList.clear()
            messagesList.addAll(list)
            adapter.notifyDataSetChanged()
            if (messagesList.isNotEmpty()) rv.scrollToPosition(messagesList.size - 1)
        }

        send.setOnClickListener {
            val txt = input.text.toString().trim()
            if (txt.isNotEmpty()) {
                val msg = ChatMessage(UUID.randomUUID().toString(), currentUid, txt, System.currentTimeMillis())
                source.sendChatMessage(rideId, msg)
                input.text.clear()
            }
        }
        return view
    }
}

class ChatAdapter(private val list: List<ChatMessage>, private val myUid: String) : RecyclerView.Adapter<ChatAdapter.ChatVh>() {
    class ChatVh(v: View) : RecyclerView.ViewHolder(v) {
        val body: TextView = v.findViewById(R.id.msgBody)
    }
    override fun getItemViewType(position: Int): Int = if (list[position].senderId == myUid) 1 else 0
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatVh {
        val layout = if (viewType == 1) R.layout.item_chat_me else R.layout.item_chat_other
        return ChatVh(LayoutInflater.from(parent.context).inflate(layout, parent, false))
    }
    override fun onBindViewHolder(holder: ChatVh, position: Int) {
        holder.body.text = list[position].messageText
    }
    override fun getItemCount(): Int = list.size
}