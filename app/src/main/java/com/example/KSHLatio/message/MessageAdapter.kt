@file:Suppress("PackageName")

package com.example.KSHLatio.message

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.bumptech.glide.Glide
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ItemMessageBinding
import com.google.android.material.snackbar.Snackbar

// [P10] Custom ArrayAdapter: menampilkan avatar (Glide), pengirim, dan isi pesan
class MessageAdapter(
    context: Context,
    private val messages: List<MessageModel>
) : ArrayAdapter<MessageModel>(context, 0, messages) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding = ItemMessageBinding.inflate(LayoutInflater.from(context), parent, false)
        val view = binding.root
        val message = messages[position]

        Glide.with(context)
            .load(message.avatarUrl)
            .placeholder(R.drawable.bg_circle_mint)
            .circleCrop()
            .into(binding.avatarImg)

        binding.textSender.text = message.senderName
        binding.textMessage.text = message.messageText
        binding.textWaktu.text = message.waktu

        view.setOnClickListener {
            Snackbar.make(parent, "Pesan dari ${message.senderName}: ${message.messageText}", Snackbar.LENGTH_SHORT).show()
        }
        return view
    }
}
