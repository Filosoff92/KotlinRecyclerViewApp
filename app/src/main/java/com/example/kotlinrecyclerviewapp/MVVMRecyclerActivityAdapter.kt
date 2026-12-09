package com.example.kotlinrecyclerviewapp

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.kotlinrecyclerviewapp.databinding.ActivityRecyclerItemEarthBinding
import com.example.kotlinrecyclerviewapp.databinding.ActivityRecyclerItemHeaderBinding
import com.example.kotlinrecyclerviewapp.databinding.ActivityRecyclerItemMarsBinding

class MVVMRecyclerActivityAdapter(
    private val viewModel: MainViewModel,
    private val data: MutableList<Pair<RecyclerData, Boolean>>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>(), ItemTouchHelperAdapter {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_EARTH = 1
        private const val TYPE_MARS = 2
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)

        return when (viewType) {
            TYPE_EARTH -> EarthViewHolder(
                ActivityRecyclerItemEarthBinding.inflate(inflater, parent, false)
            )

            TYPE_MARS -> MarsViewHolder(
                ActivityRecyclerItemMarsBinding.inflate(inflater, parent, false)
            )

            else -> HeaderViewHolder(
                ActivityRecyclerItemHeaderBinding.inflate(inflater, parent, false)
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (getItemViewType(position)) {
            TYPE_EARTH -> (holder as EarthViewHolder).bind(data[position])
            TYPE_MARS -> (holder as MarsViewHolder).bind(data[position])
            else -> (holder as HeaderViewHolder).bind(data[position])
        }
    }

    override fun getItemCount(): Int = data.size

    override fun getItemViewType(position: Int): Int {
        return when {
            position == 0 -> TYPE_HEADER
            data[position].first.someDescription.isNullOrBlank() -> TYPE_MARS
            else -> TYPE_EARTH
        }
    }

    fun updateData(newData: List<Pair<RecyclerData, Boolean>>) {
        data.clear()
        data.addAll(newData)
        notifyDataSetChanged()
    }

    override fun onItemMove(fromPosition: Int, toPosition: Int) {
        viewModel.onItemMoved(fromPosition, toPosition)
    }

    override fun onItemDismiss(position: Int) {
        viewModel.onItemDismissed(position)
    }

    inner class EarthViewHolder(
        private val binding: ActivityRecyclerItemEarthBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Pair<RecyclerData, Boolean>) {
            binding.descriptionTextView.text =
                item.first.someDescription ?: "Планета Солнечной системы"

            binding.earthFavorite.setImageResource(
                if (item.first.isFavorite) {
                    android.R.drawable.btn_star_big_on
                } else {
                    android.R.drawable.btn_star_big_off
                }
            )

            binding.earthFavorite.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    viewModel.toggleFavorite(position)
                }
            }

            binding.wikiImageView.setOnClickListener {
                viewModel.onItemClick(item.first)
            }
        }
    }

    inner class MarsViewHolder(
        private val binding: ActivityRecyclerItemMarsBinding
    ) : RecyclerView.ViewHolder(binding.root), ItemTouchHelperViewHolder {

        fun bind(item: Pair<RecyclerData, Boolean>) {
            binding.marsDescriptionTextView.visibility =
                if (item.second) View.VISIBLE else View.GONE

            binding.marsFavorite.setImageResource(
                if (item.first.isFavorite) {
                    android.R.drawable.btn_star_big_on
                } else {
                    android.R.drawable.btn_star_big_off
                }
            )

            binding.marsFavorite.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    viewModel.toggleFavorite(position)
                }
            }

            binding.marsImageView.setOnClickListener {
                viewModel.onItemClick(item.first)
            }

            binding.marsTextView.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    viewModel.toggleItemText(position)
                }
            }

            binding.moveItemUp.setOnClickListener {
                val position = bindingAdapterPosition
                if (position > 1) {
                    viewModel.onItemMoved(position, position - 1)
                }
            }

            binding.moveItemDown.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION &&
                    position < data.size - 1
                ) {
                    viewModel.onItemMoved(position, position + 1)
                }
            }
        }

        override fun onItemSelected() {
            binding.root.setCardBackgroundColor(Color.LTGRAY)
        }

        override fun onItemClear() {
            binding.root.setCardBackgroundColor(Color.WHITE)
        }
    }

    inner class HeaderViewHolder(
        private val binding: ActivityRecyclerItemHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Pair<RecyclerData, Boolean>) {
            binding.header.setOnClickListener {
                viewModel.onItemClick(item.first)
            }
        }
    }
}
