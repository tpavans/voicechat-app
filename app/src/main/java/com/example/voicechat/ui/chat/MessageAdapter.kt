package com.example.voicechat.ui.chat

import android.media.MediaPlayer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import android.graphics.drawable.Drawable
import android.util.Log // Added Log import
import com.example.voicechat.R
import com.example.voicechat.domain.Message

class MessageAdapter(
    private val currentUserId: String,
    private val onPlayAudio: (String) -> Unit, // Callback for TTS
    private val onPlayVoiceNote: (String) -> Unit, // Callback for Audio File
    private val onMessageLongClick: (Message) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var messages: List<Message> = emptyList()

    fun submitList(newList: List<Message>) {
        messages = newList
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].senderId == currentUserId) VIEW_TYPE_SENT else VIEW_TYPE_RECEIVED
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_TYPE_SENT) {
            val view = inflater.inflate(R.layout.item_message_sent, parent, false)
            SentMessageViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.item_message_received, parent, false)
            ReceivedMessageViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        if (holder is SentMessageViewHolder) {
            holder.bind(message)
        } else if (holder is ReceivedMessageViewHolder) {
            holder.bind(message)
        }
    }

    override fun getItemCount(): Int = messages.size

    inner class SentMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvText: TextView = itemView.findViewById(R.id.tvMessageSent)
        private val ivImage: ImageView? = itemView.findViewById(R.id.ivImageSent)
        private val llAudio: android.widget.LinearLayout? = itemView.findViewById(R.id.llAudioSent)
        private val ivPlayAudio: ImageView? = itemView.findViewById(R.id.ivPlayAudioSent)


        fun bind(message: Message) {
            // Reset Visibility
            tvText.visibility = View.VISIBLE
            ivImage?.visibility = View.GONE
            llAudio?.visibility = View.GONE

            when (message.type) {
                "image" -> {
                    tvText.visibility = if (message.text.isNotEmpty()) View.VISIBLE else View.GONE
                    tvText.text = message.text
                    ivImage?.visibility = View.VISIBLE
                    if (ivImage != null) {
                        Glide.with(itemView.context)
                            .load(message.imageUrl) // Use imageUrl for type image
                            .override(600, 600)
                            .placeholder(android.R.drawable.ic_menu_gallery)
                            .error(android.R.drawable.stat_notify_error)

                            .into(ivImage)
                    }
                }
                "audio" -> {
                    tvText.visibility = View.GONE
                    llAudio?.visibility = View.VISIBLE
                    ivPlayAudio?.setOnClickListener {
                        onPlayVoiceNote(message.mediaUrl)
                    }
                }
                else -> { // "text" or legacy
                    tvText.text = message.text
                    // Legacy image check
                     if (message.imageUrl.isNotEmpty()) {
                        ivImage?.visibility = View.VISIBLE
                        if (ivImage != null) {
                            Glide.with(itemView.context).load(message.imageUrl).into(ivImage)
                        }
                    }
                }
            }
            
            itemView.setOnLongClickListener {
                onMessageLongClick(message)
                true
            }
        }
    }

    inner class ReceivedMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvText: TextView = itemView.findViewById(R.id.tvMessageReceived)
        private val btnPlayTTS: ImageView = itemView.findViewById(R.id.ivPlayAudio) // This is the old TTS button
        private val ivImage: ImageView? = itemView.findViewById(R.id.ivImageReceived)
        
        private val llAudio: android.widget.LinearLayout? = itemView.findViewById(R.id.llAudioReceived)
        private val ivPlayVoiceNote: ImageView? = itemView.findViewById(R.id.ivPlayAudioReceived)

        fun bind(message: Message) {
            // Reset
            tvText.visibility = View.VISIBLE
            ivImage?.visibility = View.GONE
            llAudio?.visibility = View.GONE
            btnPlayTTS.visibility = View.VISIBLE

            when (message.type) {
                "image" -> {
                    tvText.visibility = if (message.text.isNotEmpty()) View.VISIBLE else View.GONE
                    tvText.text = message.text
                    ivImage?.visibility = View.VISIBLE
                if (ivImage != null) {
                    Glide.with(itemView.context)
                        .load(message.imageUrl)
                        .override(600, 600)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.stat_notify_error)
                        .into(ivImage)
                }    }
                "audio" -> {
                    tvText.visibility = View.GONE
                    btnPlayTTS.visibility = View.GONE // Hide TTS button for voice notes
                    llAudio?.visibility = View.VISIBLE
                    ivPlayVoiceNote?.setOnClickListener {
                        onPlayVoiceNote(message.mediaUrl)
                    }
                }
                else -> { // text
                    tvText.text = message.text
                    // Legacy image check
                    if (message.imageUrl.isNotEmpty()) {
                        ivImage?.visibility = View.VISIBLE
                        if (ivImage != null) {
                            Glide.with(itemView.context).load(message.imageUrl).into(ivImage)
                        }
                    }
                }
            }
            
            btnPlayTTS.setOnClickListener {
                if (message.text.isNotEmpty()) {
                    onPlayAudio(message.text)
                }
            }

            itemView.setOnLongClickListener {
                onMessageLongClick(message)
                true
            }
        }
    }
    
    companion object {
        const val VIEW_TYPE_SENT = 1
        const val VIEW_TYPE_RECEIVED = 2
    }
}
