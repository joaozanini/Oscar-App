package com.example.oscarapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.oscarapp.R
import com.example.oscarapp.model.Filme
import com.squareup.picasso.Picasso

class FilmeAdapter(
    private val filmes: List<Filme>,
    private val onItemClick: (Filme) -> Unit
) : RecyclerView.Adapter<FilmeAdapter.FilmeViewHolder>() {

    inner class FilmeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivPoster: ImageView = itemView.findViewById(R.id.ivPoster)
        private val tvNome: TextView = itemView.findViewById(R.id.tvNome)
        private val tvGenero: TextView = itemView.findViewById(R.id.tvGenero)

        fun bind(filme: Filme) {
            tvNome.text = filme.nome
            tvGenero.text = filme.genero

            if (filme.foto.isNullOrBlank()) {
                ivPoster.setImageResource(R.drawable.ic_filme_padrao)
            } else {
                Picasso.get()
                    .load(filme.foto)
                    .placeholder(R.drawable.ic_filme_padrao)
                    .error(R.drawable.ic_filme_padrao)
                    .into(ivPoster)
            }

            itemView.setOnClickListener {
                onItemClick(filme)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_filme, parent, false)
        return FilmeViewHolder(view)
    }

    override fun onBindViewHolder(holder: FilmeViewHolder, position: Int) {
        holder.bind(filmes[position])
    }

    override fun getItemCount(): Int {
        return filmes.size
    }
}