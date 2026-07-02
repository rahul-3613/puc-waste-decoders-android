package com.rahul.pucwastedecoders

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EwasteCategoryAdapter(
    private var categories: List<String>,
    private val onCategoryClick: (String) -> Unit
) : RecyclerView.Adapter<EwasteCategoryAdapter.ViewHolder>() {

    private var filteredList = categories

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCategory: TextView = view.findViewById(android.R.id.text1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val category = filteredList[position]
        holder.tvCategory.text = category
        holder.tvCategory.setTextColor(android.graphics.Color.parseColor("#FFFFFF"))
        holder.tvCategory.setBackgroundColor(android.graphics.Color.parseColor("#0A1628"))
        holder.tvCategory.setPadding(16, 12, 16, 12)

        holder.itemView.setOnClickListener {
            onCategoryClick(category)
        }
    }

    override fun getItemCount(): Int = filteredList.size

    fun filter(query: String) {
        filteredList = if (query.isEmpty()) {
            categories
        } else {
            categories.filter { it.contains(query, ignoreCase = true) }
        }
        notifyDataSetChanged()
    }

    fun updateCategories(newCategories: List<String>) {
        categories = newCategories
        filteredList = categories
        notifyDataSetChanged()
    }

    companion object {
        // 100+ E-Waste Categories
        fun getDefaultCategories(): List<String> {
            return listOf(
                // Batteries
                "🔋 AA Battery",
                "🔋 AAA Battery",
                "🔋 Li-ion Battery",
                "🔋 Lead-acid Battery",
                "🔋 Nickel-cadmium Battery",
                "🔋 Button Cell Battery",
                "🔋 9V Battery",
                "🔋 D Cell Battery",
                "🔋 C Cell Battery",
                "🔋 Laptop Battery",
                "🔋 Phone Battery",
                "🔋 Power Bank Battery",
                // Bulbs & Lights
                "💡 CFL Bulb",
                "💡 LED Bulb",
                "💡 Tube Light",
                "💡 Incandescent Bulb",
                "💡 Halogen Bulb",
                "💡 Street Light",
                "💡 Emergency Light",
                "💡 Flashlight",
                // Electronics
                "📱 Smartphone",
                "📱 Feature Phone",
                "💻 Laptop",
                "💻 Desktop Computer",
                "🖥️ Monitor",
                "🖨️ Printer",
                "📠 Fax Machine",
                "📋 Scanner",
                "⌨️ Keyboard",
                "🖱️ Mouse",
                "📡 Router",
                "📶 WiFi Modem",
                "🎥 Camera",
                "📷 Digital Camera",
                "🎬 Video Camera",
                "📹 CCTV Camera",
                "🎮 Gaming Console",
                "🎮 PlayStation",
                "🎮 Xbox",
                "📺 Television",
                "📺 LED TV",
                "📺 LCD TV",
                "📺 CRT TV",
                "📻 Radio",
                "📻 FM Radio",
                "🔊 Speaker",
                "🔊 Bluetooth Speaker",
                "🔊 Sound System",
                "🎧 Headphones",
                "🎧 Earphones",
                "📼 VCR",
                "📀 DVD Player",
                "📀 Blu-ray Player",
                "⌚ Smart Watch",
                "⌚ Fitness Tracker",
                // Cables & Chargers
                "🔌 USB Cable",
                "🔌 Charger",
                "🔌 Power Adapter",
                "🔌 HDMI Cable",
                "🔌 VGA Cable",
                "🔌 Ethernet Cable",
                "🔌 Headphone Jack",
                "🔌 Extension Cord",
                "🔌 Power Strip",
                "🔌 Battery Charger",
                // Kitchen Electronics
                "🍚 Rice Cooker",
                "🫕 Microwave Oven",
                "🍞 Toaster",
                "☕ Coffee Maker",
                "🧊 Refrigerator",
                "🧊 Freezer",
                "🎛️ Induction Cooktop",
                "🥘 Electric Stove",
                "🍲 Slow Cooker",
                "🥤 Blender",
                "🥤 Juicer",
                "🍳 Air Fryer",
                "🍞 Sandwich Maker",
                "🍞 Bread Maker",
                "🍦 Ice Cream Maker",
                "🌽 Electric Kettle",
                "🧃 Water Dispenser",
                "🧊 Water Purifier",
                // Medical Waste
                "💉 Syringe",
                "💊 Medicine Strip",
                "🧪 Test Kit",
                "🩸 Blood Glucose Meter",
                "🌡️ Thermometer",
                "🩺 Stethoscope",
                "💊 Pill Bottle",
                "🧴 Medicine Container",
                // Other
                "📦 Circuit Board",
                "🧲 Magnet",
                "🔧 Electronic Parts",
                "🔩 Screws & Nuts",
                "🔗 Metal Parts",
                "🧵 Copper Wire",
                "🔌 Transformer",
                "⚡ Motor",
                "🔄 Hard Drive",
                "💾 Memory Card",
                "💿 CD/DVD",
                "📀 Floppy Disk",
                "🔋 Battery Pack",
                "📟 Pager",
                "📞 Landline Phone",
                "📠 Answering Machine",
                "📡 Satellite Dish",
                "🔭 Telescope",
                "🔬 Microscope",
                "🧿 Lenses",
                "🔦 Flashlight",
                "🚗 Car Battery",
                "🛵 E-bike Battery",
                "🚲 E-scooter Parts",
                "✈️ Drone",
                "🤖 Robot Toy",
                "🧩 Electronic Toy",
                "🃏 Smart Card",
                "💳 Credit Card Reader",
                "🗂️ Electronic Organizer",
                "📟 Calculator",
                "⌨️ Electronic Keyboard",
                "🎹 Synthesizer",
                "🎸 Electric Guitar",
                "🎤 Karaoke Machine"
            )
        }
    }
}