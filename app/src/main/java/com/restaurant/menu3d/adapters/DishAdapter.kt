package com.restaurant.menu3d.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.restaurant.menu3d.R
import com.restaurant.menu3d.models.Dish

/**
 * Adapter pentru RecyclerView care afișează preparatele într-un grid layout
 * Folosește DiffUtil pentru performanță optimizată
 */
class DishAdapter(
    private val onDishClick: (Dish) -> Unit
) : ListAdapter<Dish, DishAdapter.DishViewHolder>(DishDiffCallback()) {

    /**
     * ViewHolder pentru fiecare card de preparat
     */
    inner class DishViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: MaterialCardView = itemView as MaterialCardView
        private val dishImageView: ImageView = itemView.findViewById(R.id.dishImageView)
        private val dishNameTextView: TextView = itemView.findViewById(R.id.dishNameTextView)
        private val categoryTextView: TextView = itemView.findViewById(R.id.categoryTextView)
        private val priceTextView: TextView = itemView.findViewById(R.id.priceTextView)
        private val statusChip: Chip = itemView.findViewById(R.id.statusChip)
        private val icon3D: ImageView = itemView.findViewById(R.id.icon3D)

        /**
         * Bind-uiește datele preparatului la view-uri
         */
        fun bind(dish: Dish) {
            // Setează numele preparatului
            dishNameTextView.text = dish.name

            // Setează categoria
            categoryTextView.text = dish.category

            // Setează prețul formatat
            priceTextView.text = dish.getFormattedPrice()

            // Gestionează status chip (Disponibil/Indisponibil)
            if (!dish.isAvailable) {
                statusChip.visibility = View.VISIBLE
                statusChip.text = itemView.context.getString(R.string.unavailable)
            } else {
                statusChip.visibility = View.GONE
            }

            // Încarcă imaginea thumbnail folosind Glide
            // Suportă atât drawable resources (drawable/thumbnail_pasta) cât și căi de fișiere
            val imageResource = if (dish.thumbnailPath.startsWith("drawable/")) {
                // Încarcă drawable resource din res/drawable
                val drawableName = dish.thumbnailPath.substringAfter("drawable/")
                val resourceId = itemView.context.resources.getIdentifier(
                    drawableName,
                    "drawable",
                    itemView.context.packageName
                )
                if (resourceId != 0) resourceId else R.drawable.ic_launcher_foreground
            } else {
                // Încarcă din calea specificată (assets, URL, etc.)
                dish.thumbnailPath.ifEmpty { R.drawable.ic_launcher_foreground }
            }

            Glide.with(itemView.context)
                .load(imageResource)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .centerCrop()
                .into(dishImageView)

            // Animație icon 3D (rotație subtilă pentru atenție)
            icon3D.animate()
                .rotationBy(360f)
                .setDuration(2000)
                .setStartDelay(300)
                .start()

            // Click listener pentru card
            cardView.setOnClickListener {
                onDishClick(dish)
            }

            // Efect ripple la click
            cardView.isClickable = true
            cardView.isFocusable = true

            // Animație subtilă la bind (pentru smoothness când se scrollează)
            itemView.alpha = 0f
            itemView.animate()
                .alpha(1f)
                .setDuration(300)
                .start()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DishViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dish_card, parent, false)
        return DishViewHolder(view)
    }

    override fun onBindViewHolder(holder: DishViewHolder, position: Int) {
        val dish = getItem(position)
        holder.bind(dish)
    }

    /**
     * DiffUtil Callback pentru compararea eficientă a preparatelor
     * Evită reîncărcarea întregii liste când se actualizează datele
     */
    private class DishDiffCallback : DiffUtil.ItemCallback<Dish>() {
        override fun areItemsTheSame(oldItem: Dish, newItem: Dish): Boolean {
            // Compară ID-urile pentru a identifica același item
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Dish, newItem: Dish): Boolean {
            // Compară conținutul complet pentru a detecta schimbări
            return oldItem == newItem
        }
    }

    /**
     * Returnează preparatul de la o poziție specifică
     * Util pentru operații externe
     */
    fun getDishAt(position: Int): Dish {
        return getItem(position)
    }

    /**
     * Verifică dacă lista este goală
     */
    fun isEmpty(): Boolean {
        return itemCount == 0
    }
}
