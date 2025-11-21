package com.example.travelbuddy

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.travelbuddy.data.LocalDataSource
import com.example.travelbuddy.model.City
import com.squareup.picasso.Picasso

class CityAdapter(
    private val cities: List<City>,
    private val onItemClick: (City) -> Unit,
    private val onFavoriteClick: ((City, Boolean) -> Unit)? = null
) : RecyclerView.Adapter<CityAdapter.CityViewHolder>() {

    private var userFavorites: MutableSet<Int> = mutableSetOf()
    private var userId: Int = 0

    fun setUserInfo(userId: Int, favorites: List<City>) {
        this.userId = userId
        userFavorites.clear()
        userFavorites.addAll(favorites.map { it.id })
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_city, parent, false)
        return CityViewHolder(view)
    }

    override fun onBindViewHolder(holder: CityViewHolder, position: Int) {
        val city = cities[position]
        val isFavorite = userFavorites.contains(city.id)
        holder.bind(city, isFavorite)
        
        holder.itemView.setOnClickListener { onItemClick(city) }
        
        holder.favoriteButton.setOnClickListener {
            if (userId == 0) {
                Toast.makeText(holder.itemView.context, R.string.error_login_required, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newFavoriteState = !isFavorite
            val success = if (newFavoriteState) {
                LocalDataSource.addFavorite(userId, city.id)
            } else {
                LocalDataSource.removeFavorite(userId, city.id)
            }

            if (success) {
                if (newFavoriteState) {
                    userFavorites.add(city.id)
                } else {
                    userFavorites.remove(city.id)
                }
                holder.updateFavoriteIcon(newFavoriteState)
                onFavoriteClick?.invoke(city, newFavoriteState)
            }
        }
    }

    override fun getItemCount() = cities.size

    class CityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cityImage: ImageView = itemView.findViewById(R.id.cityImage)
        private val cityName: TextView = itemView.findViewById(R.id.cityName)
        private val cityCountry: TextView = itemView.findViewById(R.id.cityCountry)
        val favoriteButton: ImageButton = itemView.findViewById(R.id.favoriteButton)

        fun bind(city: City, isFavorite: Boolean) {
            cityName.text = city.name
            cityCountry.text = city.country
            updateFavoriteIcon(isFavorite)

            if (!city.imageUrl.isNullOrEmpty()) {
                Picasso.get()
                    .load(city.imageUrl)
                    .placeholder(R.drawable.placeholder_city)
                    .error(R.drawable.error_city)
                    .into(cityImage)
            } else {
                cityImage.setImageResource(R.drawable.placeholder_city)
            }
        }

        fun updateFavoriteIcon(isFavorite: Boolean) {
            favoriteButton.setImageResource(
                if (isFavorite) R.drawable.ic_favorite
                else R.drawable.ic_favorite_border
            )
        }
    }
} 