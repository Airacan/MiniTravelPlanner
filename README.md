# Mini Travel Planner

This is a simple Android project I built as part of a job application.  
It’s not a full production app, but it demonstrates my ability to work with APIs, Android architecture, and common UI patterns.

---

## ✈️ Features

- **Search for destinations**  
  - Uses the Amadeus API to search cities by keyword.  
  - Returns up to 20 results.

- **Cheapest flight prices**  
  - Fetches the cheapest one-way flight price for each destination.  
  - Prices are formatted in CAD (with proper currency formatting).  
  - Prices are displayed as “From $X” using a string resource.

- **Favorites system**  
  - Each destination item has a **Favorite** button.  
  - Clicking it changes the button to green with the label **Saved!**  
  - Favorited items persist between sessions (using a local repository).  
  - A **Favourites screen** (via the nav drawer) shows all saved destinations without making extra API calls.

- **Navigation drawer integration**  
  - Navigation to **Home** (search and browse) and **Favourites**.  
  - Drawer entries translated (EN / FR).

- **Clean UI state handling**  
  - `HomeViewModel` manages all state with `StateFlow`.  
  - Loading indicator and error handling are supported.  
  - Cancels previous API calls when a new search begins.

- **Architecture**  
  - MVVM with repositories (`AmadeusCityRepository`, `AmadeusFlightsRepository`, `FavoritesRepository`).  
  - Uses `coroutines` + `StateFlow` for async and reactive updates.  
  - Local favorites stored without requiring a database (simple repo pattern).

- **Localization**  
  - English + French strings (e.g., "Mini Travel Planner", "Home", "Favourites").  

---

## ⚙️ Tech Stack

- **Kotlin** with Coroutines + Flow  
- **Jetpack ViewModel** for state management  
- **Android Navigation Component** (drawer + fragment navigation)  
- **Amadeus API** for city search and flight pricing  
- **Material Components** (FAB, NavigationView, etc.)

---

## 🚧 Notes

- This project is for demonstration purposes only.  
- No production-level persistence (Room DB) or caching is implemented.  
- API keys and secrets are not included here. 

---

## 📂 Project Structure

- `ui/home/` – Home screen + search results  
- `ui/favourites/` – Favourites fragment  
- `repository/` – API and Favorites repository   
- `MainActivity` – hosts fragments and navigation drawer  

---

