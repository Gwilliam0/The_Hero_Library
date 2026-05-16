## Architecure Design:

                        +-----------------------------+
                        |       MainActivity          |
                        |  (Main List, SearchView,    |
                        |   Favorites Navigation)     |
                        +--------------+--------------+
                                       |
               +-----------------------+-----------------------+
               |                                               |
               v                                               v
    +------------------------+                      +------------------------+
    |   HeroDetailDialog     |                      |   FavoritesFragment    |
    | (Interactive Pop-up,   |                      | (User-Specific Grid,   |
    |  View Bio & Stats,     |                      |  Real-time Firebase    |
    |  Add to Favorites)     |                      |  Snapshot Listener)    |
    +------------+-----------+                      +------------+-----------+
    |                                               |
    +-----------------------+-----------------------+
    |
    v
    +---------------------------+
    |        HeroAdapter        |
    |  (Dynamic RecyclerView    |
    |   Middleman / ViewHolder) |
    +-------------+-------------+
    |
    v
    +---------------------------+
    |        Data Source        |
    +-------------+-------------+
    |
    +-----------------------+-----------------------+
    |                                               |
    v                                               v
    +------------------------+                      +------------------------+
    |   Superhero REST API   |                      |  Firebase Cloud Suite  |
    |  (Volley Network Layer,|                      | (Auth: Email / Google  |
    |   GSON JSON Parser)    |                      |  DB: Remote Firestore) |
    +------------------------+                      +------------------------+
