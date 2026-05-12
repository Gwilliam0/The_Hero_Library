package com.example.lists

import HeroAdapter

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.example.lists.databinding.ActivityMainBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
class MainActivity : AppCompatActivity() {

    private var initialHeroList: List<Hero> = ArrayList()
    private var fullHeroList: List<Hero> = ArrayList()
    private lateinit var heroArray: ArrayList<Hero>
    private lateinit var heroAdapter: HeroAdapter
    private lateinit var binding: ActivityMainBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configureRecycler()
        setupSearchBar()

        binding.swipeRefreshLayout.setOnRefreshListener { fetchHeroes() }
        fetchHeroes()

        val auth = Firebase.auth
        auth.signInAnonymously()
            .addOnSuccessListener {
                Log.d("AUTH", "Signed in as: ${it.user?.uid}")
            }

        binding.btnFavorites.setOnClickListener {
            openFavorites()
        }
    }

    private fun configureRecycler() {
        heroArray = ArrayList()
        heroAdapter = HeroAdapter(this, heroArray)
        binding.languageRecyclerView.adapter = heroAdapter
        binding.languageRecyclerView.layoutManager = GridLayoutManager(this, 4)
    }

    // search bar setup
    private fun setupSearchBar() {
        binding.searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filterList(newText)
                return true
            }
        })
    }

    // search bar functionality
    private fun filterList(query: String?) {
        val filteredList = if (query.isNullOrBlank()) {
            initialHeroList // Show original 100 if search is empty
        } else {
            fullHeroList.filter { it.name.contains(query, ignoreCase = true) }
        }

        heroArray.clear()
        heroArray.addAll(filteredList)
        heroAdapter.notifyDataSetChanged()
    }

    private fun openFavorites() {
        val transaction = supportFragmentManager.beginTransaction()
        transaction.replace(R.id.fragment_location, FavoritesFragment())
        transaction.addToBackStack(null)
        transaction.commit()
    }

    private fun fetchHeroes() {
        val queryUrl = "https://akabab.github.io/superhero-api/api/all.json"
        val queue = Volley.newRequestQueue(this)
        val gson = Gson()

        val request = JsonArrayRequest(Request.Method.GET, queryUrl, null,
            { response ->
                // Parse the JSON array into our ArrayList using GSON
                val itemType = object : TypeToken<ArrayList<Hero>>() {}.type
                val heroes: ArrayList<Hero> = gson.fromJson(response.toString(), itemType)
                fullHeroList = heroes // Save full list of heroes

                val limitedHeroes = if (heroes.size > 100) heroes.take(100) else heroes
                initialHeroList = limitedHeroes // Save

                Log.d("API_SUCCESS", "Fetched ${heroes.size} heroes")

                // Update data and refresh list
                heroArray.clear()
                heroArray.addAll(limitedHeroes)
                heroAdapter.notifyDataSetChanged()

                binding.swipeRefreshLayout.isRefreshing = false
            },
            { error ->
                Log.e("API_ERROR", error.toString())

                binding.swipeRefreshLayout.isRefreshing = false
            })

        queue.add(request)
    }
}