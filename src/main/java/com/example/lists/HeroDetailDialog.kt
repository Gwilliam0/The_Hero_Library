package com.example.lists

import android.annotation.SuppressLint
import android.app.Dialog
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.bumptech.glide.Glide
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

class HeroDetailDialog(private val hero: Hero) : DialogFragment() {

    @SuppressLint("SetTextI18n", "MissingInflatedId")
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        val inflater = requireActivity().layoutInflater
        val view = inflater.inflate(R.layout.dialog_hero_detail, null)

        val image = view.findViewById<ImageView>(R.id.dialog_image)
        val name = view.findViewById<TextView>(R.id.dialog_name)
        val stats = view.findViewById<TextView>(R.id.dialog_stats)
        val bio = view.findViewById<TextView>(R.id.dialog_biography)

        name.text = hero.name

        // Powerstats string
        stats.text = "Stats: \n" +
                "Int: ${hero.powerstats.intelligence} \n" +
                "Str: ${hero.powerstats.strength} \n" +
                "Spd: ${hero.powerstats.speed} \n" +
                "Durability: ${hero.powerstats.durability} \n" +
                "Power: ${hero.powerstats.power} \n" +
                "Combat: ${hero.powerstats.combat} \n"

        // Biography string
        bio.text = "Full Name: ${hero.biography.fullName} \n\n" +
                "Place of Birth: ${hero.biography.placeOfBirth} \n\n" +
                "Alignment: ${hero.biography.alignment} \n\n" +
                "Publisher: ${hero.biography.publisher} \n\n" +
                "First Appearance: ${hero.biography.firstAppearance} \n\n"

        // Load Image
        Glide.with(this).load(hero.images.sm).into(image)

        val db = Firebase.firestore
        val favoriteBtn = view.findViewById<Button>(R.id.btn_favorite_dialog)

        favoriteBtn.setOnClickListener {
            val favoriteHero = hashMapOf(
                "id" to hero.id,
                "name" to hero.name,
                "imageUrl" to hero.images.sm
            )

            val uid = Firebase.auth.currentUser?.uid
            if (uid != null) {
                db.collection("users").document(uid).collection("favorites")
                    .document(hero.id.toString())
                    .set(favoriteHero)
                    .addOnSuccessListener {
                        Toast.makeText(
                            context,
                            "${hero.name} added to favorites!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
        }

        builder.setView(view).setPositiveButton("Close") { dialog, _ -> dialog.dismiss() }

        return builder.create()
    }
}