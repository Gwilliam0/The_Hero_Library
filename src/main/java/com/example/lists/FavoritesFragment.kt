package com.example.lists

import HeroAdapter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class FavoritesFragment : Fragment() {
    private lateinit var favAdapter: HeroAdapter
    private val favList = ArrayList<Hero>()
    private lateinit var recyclerView: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val rootView = inflater.inflate(R.layout.fragment_layout, container, false)

        recyclerView = rootView.findViewById(R.id.recyclerViewFavorites)

        setupRecyclerView()
        fetchFavoritesFromFirestore()

        return rootView
    }

    private fun setupRecyclerView() {
        favAdapter = HeroAdapter(requireContext(), favList)

        recyclerView.layoutManager = GridLayoutManager(context, 2)
        recyclerView.adapter = favAdapter
    }

    private fun fetchFavoritesFromFirestore() {
        val db = Firebase.firestore
        val uid = com.google.firebase.Firebase.auth.currentUser?.uid
        if(uid!=null) {
            db.collection("users").document(uid).collection("favorites")
                .addSnapshotListener { value, error ->
                    if (error != null) return@addSnapshotListener

                    favList.clear()
                    for (doc in value!!) {
                        val name = doc.getString("name") ?: ""
                        val id = doc.getLong("id")?.toInt() ?: 0
                        val img = doc.getString("imageUrl") ?: ""

                        // Reconstructing Hero object with dummy data for non-stored fields
                        val hero = Hero(
                            id = id,
                            name = name,
                            images = HeroImages(sm = img),
                            powerstats = PowerStats(0, 0, 0, 0, 0, 0),
                            biography = Biography("", "", "", "", alignment = "")
                        )
                        favList.add(hero)
                    }
                    favAdapter.notifyDataSetChanged()
                }
        }
    }
}