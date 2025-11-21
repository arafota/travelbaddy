package com.example.travelbuddy.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.travelbuddy.model.City
import com.example.travelbuddy.model.Contact
import com.example.travelbuddy.model.JournalEntry
import com.example.travelbuddy.model.User

class DbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "travel_buddy.db"
        private const val DATABASE_VERSION = 2

        // Table Cities
        private const val TABLE_CITIES = "cities"
        private const val COLUMN_CITY_ID = "id"
        private const val COLUMN_CITY_NAME = "name"
        private const val COLUMN_CITY_COUNTRY = "country"
        private const val COLUMN_CITY_DESCRIPTION = "description"
        private const val COLUMN_CITY_IMAGE_URL = "image_url"

        // Table Users
        private const val TABLE_USERS = "users"
        private const val COLUMN_USER_ID = "id"
        private const val COLUMN_USER_USERNAME = "username"
        private const val COLUMN_USER_EMAIL = "email"
        private const val COLUMN_USER_PASSWORD = "password_hash"
        private const val COLUMN_USER_PROFILE_IMAGE = "profile_image_url"
        private const val COLUMN_USER_VERIFICATION_TOKEN = "verification_token"
        private const val COLUMN_USER_VERIFIED = "is_verified"
        private const val COLUMN_USER_CREATED_AT = "created_at"

        // Table Favorites
        private const val TABLE_FAVORITES = "favorites"
        private const val COLUMN_FAVORITE_ID = "id"
        private const val COLUMN_FAVORITE_CITY_ID = "city_id"
        private const val COLUMN_FAVORITE_USER_ID = "user_id"
        private const val COLUMN_FAVORITE_ADDED_AT = "added_at"
        
        // Table Contacts
        private const val TABLE_CONTACTS = "contacts"
        private const val COLUMN_CONTACT_ID = "id"
        private const val COLUMN_CONTACT_NAME = "name"
        private const val COLUMN_CONTACT_PHONE = "phone_number"
        private const val COLUMN_CONTACT_NOTE = "note"
        private const val COLUMN_CONTACT_CITY_ID = "city_id"
        
        // Table Journal Entries
        private const val TABLE_JOURNAL_ENTRIES = "journal_entries"
        private const val COLUMN_JOURNAL_ID = "id"
        private const val COLUMN_JOURNAL_CITY_ID = "city_id"
        private const val COLUMN_JOURNAL_USER_ID = "user_id"
        private const val COLUMN_JOURNAL_PHOTO_PATH = "photo_path"
        private const val COLUMN_JOURNAL_CAPTION = "caption"
        private const val COLUMN_JOURNAL_LATITUDE = "latitude"
        private const val COLUMN_JOURNAL_LONGITUDE = "longitude"
        private const val COLUMN_JOURNAL_CREATED_AT = "created_at"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Création de la table cities
        val createCitiesTable = """
            CREATE TABLE $TABLE_CITIES (
                $COLUMN_CITY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_CITY_NAME TEXT,
                $COLUMN_CITY_COUNTRY TEXT,
                $COLUMN_CITY_DESCRIPTION TEXT,
                $COLUMN_CITY_IMAGE_URL TEXT
            )
        """.trimIndent()

        // Création de la table users
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USER_USERNAME TEXT UNIQUE NOT NULL,
                $COLUMN_USER_EMAIL TEXT UNIQUE NOT NULL,
                $COLUMN_USER_PASSWORD TEXT NOT NULL,
                $COLUMN_USER_PROFILE_IMAGE TEXT,
                $COLUMN_USER_VERIFICATION_TOKEN TEXT UNIQUE,
                $COLUMN_USER_VERIFIED INTEGER DEFAULT 0,
                $COLUMN_USER_CREATED_AT TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()

        // Création de la table favorites
        val createFavoritesTable = """
            CREATE TABLE $TABLE_FAVORITES (
                $COLUMN_FAVORITE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_FAVORITE_CITY_ID INTEGER NOT NULL,
                $COLUMN_FAVORITE_USER_ID INTEGER NOT NULL,
                $COLUMN_FAVORITE_ADDED_AT TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY ($COLUMN_FAVORITE_CITY_ID) REFERENCES $TABLE_CITIES($COLUMN_CITY_ID),
                FOREIGN KEY ($COLUMN_FAVORITE_USER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID)
            )
        """.trimIndent()
        
        // Création de la table contacts
        val createContactsTable = """
            CREATE TABLE $TABLE_CONTACTS (
                $COLUMN_CONTACT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_CONTACT_NAME TEXT NOT NULL,
                $COLUMN_CONTACT_PHONE TEXT NOT NULL,
                $COLUMN_CONTACT_NOTE TEXT,
                $COLUMN_CONTACT_CITY_ID INTEGER NOT NULL,
                FOREIGN KEY ($COLUMN_CONTACT_CITY_ID) REFERENCES $TABLE_CITIES($COLUMN_CITY_ID)
            )
        """.trimIndent()
        
        // Création de la table journal_entries
        val createJournalEntriesTable = """
            CREATE TABLE $TABLE_JOURNAL_ENTRIES (
                $COLUMN_JOURNAL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_JOURNAL_CITY_ID INTEGER NOT NULL,
                $COLUMN_JOURNAL_USER_ID INTEGER NOT NULL,
                $COLUMN_JOURNAL_PHOTO_PATH TEXT NOT NULL,
                $COLUMN_JOURNAL_CAPTION TEXT,
                $COLUMN_JOURNAL_LATITUDE REAL,
                $COLUMN_JOURNAL_LONGITUDE REAL,
                $COLUMN_JOURNAL_CREATED_AT INTEGER,
                FOREIGN KEY ($COLUMN_JOURNAL_CITY_ID) REFERENCES $TABLE_CITIES($COLUMN_CITY_ID),
                FOREIGN KEY ($COLUMN_JOURNAL_USER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID)
            )
        """.trimIndent()

        db.execSQL(createCitiesTable)
        db.execSQL(createUsersTable)
        db.execSQL(createFavoritesTable)
        db.execSQL(createContactsTable)
        db.execSQL(createJournalEntriesTable)

        // Insertion des données initiales
        insertInitialCities(db)
        insertTestUser(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // Création des nouvelles tables pour la version 2
            // Création de la table contacts
            val createContactsTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_CONTACTS (
                    $COLUMN_CONTACT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_CONTACT_NAME TEXT NOT NULL,
                    $COLUMN_CONTACT_PHONE TEXT NOT NULL,
                    $COLUMN_CONTACT_NOTE TEXT,
                    $COLUMN_CONTACT_CITY_ID INTEGER NOT NULL,
                    FOREIGN KEY ($COLUMN_CONTACT_CITY_ID) REFERENCES $TABLE_CITIES($COLUMN_CITY_ID)
                )
            """.trimIndent()
            
            // Création de la table journal_entries
            val createJournalEntriesTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_JOURNAL_ENTRIES (
                    $COLUMN_JOURNAL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_JOURNAL_CITY_ID INTEGER NOT NULL,
                    $COLUMN_JOURNAL_USER_ID INTEGER NOT NULL,
                    $COLUMN_JOURNAL_PHOTO_PATH TEXT NOT NULL,
                    $COLUMN_JOURNAL_CAPTION TEXT,
                    $COLUMN_JOURNAL_LATITUDE REAL,
                    $COLUMN_JOURNAL_LONGITUDE REAL,
                    $COLUMN_JOURNAL_CREATED_AT INTEGER,
                    FOREIGN KEY ($COLUMN_JOURNAL_CITY_ID) REFERENCES $TABLE_CITIES($COLUMN_CITY_ID),
                    FOREIGN KEY ($COLUMN_JOURNAL_USER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID)
                )
            """.trimIndent()
            
            db.execSQL(createContactsTable)
            db.execSQL(createJournalEntriesTable)
        }
    }
    
    private fun insertInitialCities(db: SQLiteDatabase) {
        val cities = listOf(
            City(
                id = 1,
                name = "Paris",
                country = "France",
                description = "La ville de l'amour avec la Tour Eiffel et beaucoup de sites historiques.",
                imageUrl = "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?ixlib=rb-4.0.3&q=85"
            ),
            City(
                id = 2,
                name = "Londres",
                country = "Royaume-Uni",
                description = "Capitale du Royaume-Uni connue pour Big Ben et Buckingham Palace.",
                imageUrl = "https://images.unsplash.com/photo-1513635269975-59663e0ac1ad?ixlib=rb-4.0.3&q=85"
            ),
            City(
                id = 3,
                name = "New York",
                country = "États-Unis",
                description = "La ville qui ne dort jamais avec l'Empire State Building et Central Park.",
                imageUrl = "https://images.unsplash.com/photo-1496442226666-8d4d0e62e6e9?ixlib=rb-4.0.3&q=85"
            ),
            City(
                id = 4,
                name = "Tokyo",
                country = "Japon",
                description = "Mélange fascinant de tradition et de technologie moderne.",
                imageUrl = "https://images.unsplash.com/photo-1540959733332-eab4deabeeaf?ixlib=rb-4.0.3&q=85"
            ),
            City(
                id = 5,
                name = "Rome",
                country = "Italie",
                description = "Ville historique avec le Colisée et le Vatican.",
                imageUrl = "https://images.unsplash.com/photo-1515542622106-78bda8ba0e5b?ixlib=rb-4.0.3&q=85"
            )
        )
        
        cities.forEach { city ->
            val values = ContentValues().apply {
                put(COLUMN_CITY_ID, city.id)
                put(COLUMN_CITY_NAME, city.name)
                put(COLUMN_CITY_COUNTRY, city.country)
                put(COLUMN_CITY_DESCRIPTION, city.description)
                put(COLUMN_CITY_IMAGE_URL, city.imageUrl)
            }
            
            db.insert(TABLE_CITIES, null, values)
        }
    }
    
    private fun insertTestUser(db: SQLiteDatabase) {
        val values = ContentValues().apply {
            put(COLUMN_USER_ID, 1)
            put(COLUMN_USER_USERNAME, "testuser")
            put(COLUMN_USER_EMAIL, "test@example.com")
            put(COLUMN_USER_PASSWORD, "password") // En production, il faudrait hasher le mot de passe
            put(COLUMN_USER_VERIFIED, 1)
        }
        
        db.insert(TABLE_USERS, null, values)
    }
    
    // Méthodes pour les opérations sur les villes
    
    fun getAllCities(): List<City> {
        val cities = mutableListOf<City>()
        val db = readableDatabase
        
        val query = "SELECT * FROM $TABLE_CITIES"
        val cursor = db.rawQuery(query, null)
        
        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CITY_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CITY_NAME))
            val country = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CITY_COUNTRY))
            val description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CITY_DESCRIPTION))
            val imageUrl = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CITY_IMAGE_URL))
            
            cities.add(City(id, name, country, description, imageUrl))
        }
        
        cursor.close()
        return cities
    }
    
    fun getCityById(cityId: Int): City? {
        val db = readableDatabase
        
        val query = "SELECT * FROM $TABLE_CITIES WHERE $COLUMN_CITY_ID = ?"
        val cursor = db.rawQuery(query, arrayOf(cityId.toString()))
        
        var city: City? = null
        
        if (cursor.moveToFirst()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CITY_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CITY_NAME))
            val country = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CITY_COUNTRY))
            val description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CITY_DESCRIPTION))
            val imageUrl = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CITY_IMAGE_URL))
            
            city = City(id, name, country, description, imageUrl)
        }
        
        cursor.close()
        return city
    }
    
    // Méthodes pour les opérations sur les utilisateurs
    
    fun registerUser(user: User): User? {
        val db = writableDatabase
        
        // Vérifier si l'utilisateur existe déjà
        val checkQuery = "SELECT * FROM $TABLE_USERS WHERE $COLUMN_USER_EMAIL = ?"
        val cursor = db.rawQuery(checkQuery, arrayOf(user.email))
        
        if (cursor.count > 0) {
            cursor.close()
            return null
        }
        
        cursor.close()
        
        val values = ContentValues().apply {
            put(COLUMN_USER_USERNAME, user.username)
            put(COLUMN_USER_EMAIL, user.email)
            put(COLUMN_USER_PASSWORD, user.password) // En production, il faudrait hasher le mot de passe
            put(COLUMN_USER_PROFILE_IMAGE, user.profileImageUrl)
            put(COLUMN_USER_VERIFICATION_TOKEN, user.verificationToken)
            put(COLUMN_USER_VERIFIED, if (user.isVerified) 1 else 0)
        }
        
        val id = db.insert(TABLE_USERS, null, values)
        
        return if (id != -1L) {
            user.copy(id = id.toInt())
        } else {
            null
        }
    }
    
    fun loginUser(email: String, password: String): User? {
        val db = readableDatabase
        
        val query = "SELECT * FROM $TABLE_USERS WHERE $COLUMN_USER_EMAIL = ? AND $COLUMN_USER_PASSWORD = ?"
        val cursor = db.rawQuery(query, arrayOf(email, password))
        
        var user: User? = null
        
        if (cursor.moveToFirst()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID))
            val username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_USERNAME))
            val profileImage = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PROFILE_IMAGE))
            val verified = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_VERIFIED)) == 1
            
            user = User(
                id = id,
                username = username,
                email = email,
                password = password,
                profileImageUrl = profileImage,
                isVerified = verified
            )
        }
        
        cursor.close()
        return user
    }
    
    // Méthodes pour les favoris
    
    fun getFavorites(userId: Int): List<City> {
        val favorites = mutableListOf<City>()
        val db = readableDatabase
        
        val query = """
            SELECT c.* FROM $TABLE_CITIES c 
            INNER JOIN $TABLE_FAVORITES f ON c.$COLUMN_CITY_ID = f.$COLUMN_FAVORITE_CITY_ID 
            WHERE f.$COLUMN_FAVORITE_USER_ID = ?
        """
        
        val cursor = db.rawQuery(query, arrayOf(userId.toString()))
        
        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CITY_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CITY_NAME))
            val country = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CITY_COUNTRY))
            val description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CITY_DESCRIPTION))
            val imageUrl = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CITY_IMAGE_URL))
            
            favorites.add(City(id, name, country, description, imageUrl))
        }
        
        cursor.close()
        return favorites
    }
    
    fun addFavorite(userId: Int, cityId: Int): Boolean {
        val db = writableDatabase
        
        // Vérifier si le favori existe déjà
        val checkQuery = """
            SELECT * FROM $TABLE_FAVORITES 
            WHERE $COLUMN_FAVORITE_USER_ID = ? AND $COLUMN_FAVORITE_CITY_ID = ?
        """
        
        val cursor = db.rawQuery(checkQuery, arrayOf(userId.toString(), cityId.toString()))
        
        if (cursor.count > 0) {
            cursor.close()
            return false
        }
        
        cursor.close()
        
        val values = ContentValues().apply {
            put(COLUMN_FAVORITE_USER_ID, userId)
            put(COLUMN_FAVORITE_CITY_ID, cityId)
        }
        
        val id = db.insert(TABLE_FAVORITES, null, values)
        return id != -1L
    }
    
    fun removeFavorite(userId: Int, cityId: Int): Boolean {
        val db = writableDatabase
        
        val result = db.delete(
            TABLE_FAVORITES,
            "$COLUMN_FAVORITE_USER_ID = ? AND $COLUMN_FAVORITE_CITY_ID = ?",
            arrayOf(userId.toString(), cityId.toString())
        )
        
        return result > 0
    }
    
    // Nouvelles méthodes pour les contacts
    
    fun addContact(contact: Contact): Long {
        val db = writableDatabase
        
        val values = ContentValues().apply {
            put(COLUMN_CONTACT_NAME, contact.name)
            put(COLUMN_CONTACT_PHONE, contact.phoneNumber)
            put(COLUMN_CONTACT_NOTE, contact.note)
            put(COLUMN_CONTACT_CITY_ID, contact.cityId)
        }
        
        return db.insert(TABLE_CONTACTS, null, values)
    }
    
    fun getContactsForCity(cityId: Int): List<Contact> {
        val contacts = mutableListOf<Contact>()
        val db = readableDatabase
        
        val query = "SELECT * FROM $TABLE_CONTACTS WHERE $COLUMN_CONTACT_CITY_ID = ?"
        val cursor = db.rawQuery(query, arrayOf(cityId.toString()))
        
        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CONTACT_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTACT_NAME))
            val phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTACT_PHONE))
            val note = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTACT_NOTE))
            
            contacts.add(Contact(id, cityId, name, phone, note))
        }
        
        cursor.close()
        return contacts
    }
    
    fun deleteContact(contactId: Int): Boolean {
        val db = writableDatabase
        val result = db.delete(TABLE_CONTACTS, "$COLUMN_CONTACT_ID = ?", arrayOf(contactId.toString()))
        return result > 0
    }
    
    // Nouvelles méthodes pour le journal
    
    fun addJournalEntry(entry: JournalEntry): Long {
        val db = writableDatabase
        
        val values = ContentValues().apply {
            put(COLUMN_JOURNAL_CITY_ID, entry.cityId)
            put(COLUMN_JOURNAL_USER_ID, entry.userId)
            put(COLUMN_JOURNAL_PHOTO_PATH, entry.photoPath)
            put(COLUMN_JOURNAL_CAPTION, entry.caption)
            put(COLUMN_JOURNAL_LATITUDE, entry.latitude)
            put(COLUMN_JOURNAL_LONGITUDE, entry.longitude)
            put(COLUMN_JOURNAL_CREATED_AT, entry.createdAt)
        }
        
        return db.insert(TABLE_JOURNAL_ENTRIES, null, values)
    }
    
    fun getJournalEntriesForCity(cityId: Int): List<JournalEntry> {
        val entries = mutableListOf<JournalEntry>()
        val db = readableDatabase
        
        val query = "SELECT * FROM $TABLE_JOURNAL_ENTRIES WHERE $COLUMN_JOURNAL_CITY_ID = ? ORDER BY $COLUMN_JOURNAL_CREATED_AT DESC"
        val cursor = db.rawQuery(query, arrayOf(cityId.toString()))
        
        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_JOURNAL_ID))
            val userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_JOURNAL_USER_ID))
            val photoPath = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_JOURNAL_PHOTO_PATH))
            val caption = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_JOURNAL_CAPTION))
            val latitude = if (cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_JOURNAL_LATITUDE))) null 
                           else cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_JOURNAL_LATITUDE))
            val longitude = if (cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_JOURNAL_LONGITUDE))) null 
                            else cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_JOURNAL_LONGITUDE))
            val createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_JOURNAL_CREATED_AT))
            
            entries.add(JournalEntry(id, cityId, userId, photoPath, caption, latitude, longitude, createdAt))
        }
        
        cursor.close()
        return entries
    }
    
    fun deleteJournalEntry(entryId: Int): Boolean {
        val db = writableDatabase
        val result = db.delete(TABLE_JOURNAL_ENTRIES, "$COLUMN_JOURNAL_ID = ?", arrayOf(entryId.toString()))
        return result > 0
    }
} 