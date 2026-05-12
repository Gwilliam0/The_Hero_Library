import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.lists.Hero
import com.example.lists.R
import com.bumptech.glide.Glide
import com.example.lists.HeroDetailDialog

class HeroAdapter(var context: Context, var dataList: List<Hero>):
    RecyclerView.Adapter<HeroAdapter.MyHolder>() {

    class MyHolder ( var view: View): RecyclerView.ViewHolder(view) {

        lateinit var nameText: TextView
        lateinit var imageItem: ImageView

        init {
            nameText = view.findViewById(R.id.name_item)
            imageItem = view.findViewById(R.id.image_item)
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val view: View = LayoutInflater.from(context).inflate(R.layout.recycler_row,parent,false)
        return MyHolder(view)
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        val hero = dataList[position]
        holder.nameText.text = hero.name
        Glide.with(context).load(hero.images.sm).into(holder.imageItem)

        holder.itemView.setOnClickListener {
            val activity = context as AppCompatActivity
            val dialog = HeroDetailDialog(hero)
            dialog.show(activity.supportFragmentManager, "HeroDetail")
        }
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    fun updateList(newList: List<Hero>) {
        dataList = newList
        notifyDataSetChanged()
    }
}