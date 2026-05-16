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

                        val powerstatsDoc = doc.get("powerstats") as? Map<*, *>
                        val intelligence = (powerstatsDoc?.get("intelligence") as? Long)?.toInt() ?: 0
                        val strength = (powerstatsDoc?.get("strength") as? Long)?.toInt() ?: 0
                        val speed = (powerstatsDoc?.get("speed") as? Long)?.toInt() ?: 0
                        val durability = (powerstatsDoc?.get("durability") as? Long)?.toInt() ?: 0
                        val power = (powerstatsDoc?.get("power") as? Long)?.toInt() ?: 0
                        val combat = (powerstatsDoc?.get("combat") as? Long)?.toInt() ?: 0

                        val biographyDoc = doc.get("biography") as? Map<*, *>
                        val fullName = biographyDoc?.get("fullName") as? String ?: "Unknown"
                        val placeOfBirth = biographyDoc?.get("placeOfBirth") as? String ?: "Unknown"
                        val firstAppearance = biographyDoc?.get("firstAppearance") as? String ?: "Unknown"
                        val publisher = biographyDoc?.get("publisher") as? String ?: "Unknown"
                        val alignment = biographyDoc?.get("alignment") as? String ?: "Unknown"

                        val hero = Hero(
                            id = id,
                            name = name,
                            images = HeroImages(sm = img),
                            powerstats = PowerStats(intelligence, strength, speed, durability, power, combat),
                            biography = Biography(fullName, placeOfBirth, firstAppearance, publisher, alignment)
                        )
                        favList.add(hero)
                    }
                    favAdapter.notifyDataSetChanged()
                }
        }
    }
}