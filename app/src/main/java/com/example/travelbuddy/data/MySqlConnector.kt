package com.example.travelbuddy.data

import android.util.Log
import com.example.travelbuddy.model.City
import com.example.travelbuddy.model.Contact
import com.example.travelbuddy.model.JournalEntry
import com.example.travelbuddy.model.TokenResponse
import com.example.travelbuddy.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import java.util.Properties

/**
 * Classe qui gère la connexion à la base de données MySQL dans XAMPP
 */
object MySqlConnector {
    private const val TAG = "MySqlConnector"

    // Configuration de la connexion à la base de données
    private const val HOST = "10.0.2.2" // Adresse IP de l'hôte (10.0.2.2 correspond à localhost sur l'émulateur)
    private const val PORT = "3306" // Port MySQL par défaut
    private const val DATABASE_NAME = "travel_buddy" // Nom de la base de données
    private const val USERNAME = "root" // Nom d'utilisateur MySQL par défaut dans XAMPP
    private const val PASSWORD = "" // Mot de passe MySQL par défaut dans XAMPP (souvent vide)

    private var connection: Connection? = null

    /**
     * Établit une connexion à la base de données MySQL
     */
    suspend fun connect(): Boolean = withContext(Dispatchers.IO) {
        try {
            // Chargement du pilote MySQL
            Class.forName("com.mysql.jdbc.Driver")

            // Configuration des propriétés de connexion
            val connectionProps = Properties()
            connectionProps["user"] = USERNAME
            connectionProps["password"] = PASSWORD

            // URL de connexion à la base de données
            val connectionString = "jdbc:mysql://$HOST:$PORT/$DATABASE_NAME"

            // Établissement de la connexion
            connection = DriverManager.getConnection(connectionString, connectionProps)
            Log.d(TAG, "Connexion à la base de données réussie")
            return@withContext true
        } catch (e: ClassNotFoundException) {
            Log.e(TAG, "Pilote MySQL non trouvé", e)
            return@withContext false
        } catch (e: SQLException) {
            Log.e(TAG, "Erreur de connexion à la base de données", e)
            return@withContext false
        } catch (e: Exception) {
            Log.e(TAG, "Erreur inattendue lors de la connexion à la base de données", e)
            return@withContext false
        }
    }

    /**
     * Ferme la connexion à la base de données
     */
    fun disconnect() {
        try {
            connection?.close()
            connection = null
            Log.d(TAG, "Déconnexion de la base de données réussie")
        } catch (e: SQLException) {
            Log.e(TAG, "Erreur lors de la fermeture de la connexion", e)
        }
    }

    /**
     * Insère un nouvel utilisateur dans la base de données
     */
    suspend fun registerUser(user: User): User? = withContext(Dispatchers.IO) {
        try {
            // Normaliser l'email (trim et lowercase)
            val normalizedEmail = user.email.trim().toLowerCase()
            Log.d(TAG, "Tentative d'enregistrement de l'utilisateur avec l'email: $normalizedEmail")

            // Vérifier si l'utilisateur existe déjà
            val checkQuery = "SELECT COUNT(*) FROM users WHERE email = ?"
            val checkStatement = connection?.prepareStatement(checkQuery)
            checkStatement?.setString(1, normalizedEmail)
            val checkResult = checkStatement?.executeQuery()

            if (checkResult?.next() == true && checkResult.getInt(1) > 0) {
                // L'utilisateur existe déjà
                Log.d(TAG, "L'utilisateur avec l'email $normalizedEmail existe déjà")
                checkResult.close()
                checkStatement?.close()
                return@withContext null
            }
            checkResult?.close()
            checkStatement?.close()

            // Insérer le nouvel utilisateur
            val insertQuery = """
                INSERT INTO users (username, email, password_hash, profile_image_url, verification_token, is_verified)
                VALUES (?, ?, ?, ?, ?, ?)
            """.trimIndent()
            val insertStatement = connection?.prepareStatement(insertQuery, java.sql.Statement.RETURN_GENERATED_KEYS)
            insertStatement?.setString(1, user.username)
            insertStatement?.setString(2, normalizedEmail) // Utiliser l'email normalisé
            insertStatement?.setString(3, user.password)
            insertStatement?.setString(4, user.profileImageUrl)
            insertStatement?.setString(5, user.verificationToken)
            insertStatement?.setBoolean(6, user.isVerified)

            val rowsAffected = insertStatement?.executeUpdate() ?: 0
            if (rowsAffected > 0) {
                val generatedKeys = insertStatement?.generatedKeys
                if (generatedKeys?.next() == true) {
                    val id = generatedKeys.getInt(1)
                    generatedKeys.close()
                    insertStatement?.close()
                    Log.d(TAG, "Utilisateur enregistré avec succès avec l'ID: $id")
                    return@withContext user.copy(id = id, email = normalizedEmail)
                }
                generatedKeys?.close()
            }
            insertStatement?.close()
        } catch (e: SQLException) {
            Log.e(TAG, "Erreur lors de l'enregistrement de l'utilisateur", e)
        }
        return@withContext null
    }

    /**
     * Authentifie un utilisateur
     */
    suspend fun loginUser(email: String, password: String): TokenResponse? = withContext(Dispatchers.IO) {
        try {
            val query = "SELECT * FROM users WHERE email = ? AND password_hash = ?"
            val preparedStatement = connection?.prepareStatement(query)
            preparedStatement?.setString(1, email.trim().toLowerCase()) // Normaliser l'email
            preparedStatement?.setString(2, password)
            val resultSet = preparedStatement?.executeQuery()

            if (resultSet?.next() == true) {
                val userId = resultSet.getInt("id")
                // Génération d'un token factice pour simuler l'authentification
                val token = "fake-token-$userId"
                resultSet.close()
                preparedStatement.close()
                return@withContext TokenResponse(token, userId)
            }
            resultSet?.close()
            preparedStatement?.close()
        } catch (e: SQLException) {
            Log.e(TAG, "Erreur lors de l'authentification de l'utilisateur", e)
        }
        return@withContext null
    }

    /**
     * Récupère toutes les villes de la base de données
     */
    suspend fun getAllCities(): List<City> = withContext(Dispatchers.IO) {
        val cities = mutableListOf<City>()
        try {
            val statement = connection?.createStatement()
            val resultSet = statement?.executeQuery("SELECT * FROM cities")
            while (resultSet?.next() == true) {
                val id = resultSet.getInt("id")
                val name = resultSet.getString("name")
                val country = resultSet.getString("country")
                val description = resultSet.getString("description")
                val imageUrl = resultSet.getString("image_url")
                cities.add(
                    City(
                        id = id,
                        name = name,
                        country = country,
                        description = description,
                        imageUrl = imageUrl
                    )
                )
            }
            resultSet?.close()
            statement?.close()
        } catch (e: SQLException) {
            Log.e(TAG, "Erreur lors de la récupération des villes", e)
        }
        return@withContext cities
    }

    /**
     * Récupère une ville par son identifiant
     */
    suspend fun getCityById(cityId: Int): City? = withContext(Dispatchers.IO) {
        try {
            val query = "SELECT * FROM cities WHERE id = ?"
            val preparedStatement = connection?.prepareStatement(query)
            preparedStatement?.setInt(1, cityId)
            val resultSet = preparedStatement?.executeQuery()

            if (resultSet?.next() == true) {
                val id = resultSet.getInt("id")
                val name = resultSet.getString("name")
                val country = resultSet.getString("country")
                val description = resultSet.getString("description")
                val imageUrl = resultSet.getString("image_url")
                val city = City(
                    id = id,
                    name = name,
                    country = country,
                    description = description,
                    imageUrl = imageUrl
                )
                resultSet.close()
                preparedStatement.close()
                return@withContext city
            }
            resultSet?.close()
            preparedStatement?.close()
        } catch (e: SQLException) {
            Log.e(TAG, "Erreur lors de la récupération de la ville", e)
        }
        return@withContext null
    }

    /**
     * Récupère les favoris d'un utilisateur
     */
    suspend fun getFavorites(userId: Int): List<City> = withContext(Dispatchers.IO) {
        val favorites = mutableListOf<City>()
        try {
            val query = """
                SELECT c.* FROM cities c 
                INNER JOIN favorites f ON c.id = f.city_id 
                WHERE f.user_id = ?
            """.trimIndent()
            val preparedStatement = connection?.prepareStatement(query)
            preparedStatement?.setInt(1, userId)
            val resultSet = preparedStatement?.executeQuery()

            while (resultSet?.next() == true) {
                val id = resultSet.getInt("id")
                val name = resultSet.getString("name")
                val country = resultSet.getString("country")
                val description = resultSet.getString("description")
                val imageUrl = resultSet.getString("image_url")
                favorites.add(
                    City(
                        id = id,
                        name = name,
                        country = country,
                        description = description,
                        imageUrl = imageUrl
                    )
                )
            }
            resultSet?.close()
            preparedStatement?.close()
        } catch (e: SQLException) {
            Log.e(TAG, "Erreur lors de la récupération des favoris", e)
        }
        return@withContext favorites
    }

    /**
     * Ajoute une ville aux favoris d'un utilisateur
     */
    suspend fun addFavorite(userId: Int, cityId: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            // Vérification si le favori existe déjà
            val checkQuery = """
                SELECT COUNT(*) FROM favorites 
                WHERE user_id = ? AND city_id = ?
            """.trimIndent()
            val checkStatement = connection?.prepareStatement(checkQuery)
            checkStatement?.setInt(1, userId)
            checkStatement?.setInt(2, cityId)
            val checkResult = checkStatement?.executeQuery()

            if (checkResult?.next() == true && checkResult.getInt(1) > 0) {
                // Le favori existe déjà
                checkResult.close()
                checkStatement?.close()
                return@withContext false
            }
            checkResult?.close()
            checkStatement?.close()

            // Ajout du favori
            val insertQuery = "INSERT INTO favorites (user_id, city_id) VALUES (?, ?)"
            val insertStatement = connection?.prepareStatement(insertQuery)
            insertStatement?.setInt(1, userId)
            insertStatement?.setInt(2, cityId)
            val rowsAffected = insertStatement?.executeUpdate() ?: 0
            insertStatement?.close()
            return@withContext rowsAffected > 0
        } catch (e: SQLException) {
            Log.e(TAG, "Erreur lors de l'ajout du favori", e)
            return@withContext false
        }
    }

    /**
     * Supprime une ville des favoris d'un utilisateur
     */
    suspend fun removeFavorite(userId: Int, cityId: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            val query = "DELETE FROM favorites WHERE user_id = ? AND city_id = ?"
            val preparedStatement = connection?.prepareStatement(query)
            preparedStatement?.setInt(1, userId)
            preparedStatement?.setInt(2, cityId)
            val rowsAffected = preparedStatement?.executeUpdate() ?: 0
            preparedStatement?.close()
            return@withContext rowsAffected > 0
        } catch (e: SQLException) {
            Log.e(TAG, "Erreur lors de la suppression du favori", e)
            return@withContext false
        }
    }

    /**
     * Récupère les contacts pour une ville donnée
     */
    suspend fun getContactsForCity(cityId: Int): List<Contact> = withContext(Dispatchers.IO) {
        val contacts = mutableListOf<Contact>()
        try {
            val query = "SELECT * FROM contacts WHERE city_id = ?"
            val preparedStatement = connection?.prepareStatement(query)
            preparedStatement?.setInt(1, cityId)
            val resultSet = preparedStatement?.executeQuery()

            while (resultSet?.next() == true) {
                val id = resultSet.getInt("id")
                val name = resultSet.getString("name")
                val phoneNumber = resultSet.getString("phone_number")
                val note = resultSet.getString("note")
                contacts.add(
                    Contact(
                        id = id,
                        cityId = cityId,
                        name = name,
                        phoneNumber = phoneNumber,
                        note = note
                    )
                )
            }
            resultSet?.close()
            preparedStatement?.close()
        } catch (e: SQLException) {
            Log.e(TAG, "Erreur lors de la récupération des contacts", e)
        }
        return@withContext contacts
    }

    /**
     * Ajoute un contact
     */
    suspend fun addContact(contact: Contact): Contact? = withContext(Dispatchers.IO) {
        try {
            val query = """
                INSERT INTO contacts (city_id, name, phone_number, note)
                VALUES (?, ?, ?, ?)
            """.trimIndent()
            val preparedStatement = connection?.prepareStatement(query, java.sql.Statement.RETURN_GENERATED_KEYS)
            preparedStatement?.setInt(1, contact.cityId)
            preparedStatement?.setString(2, contact.name)
            preparedStatement?.setString(3, contact.phoneNumber)
            preparedStatement?.setString(4, contact.note)
            val rowsAffected = preparedStatement?.executeUpdate() ?: 0

            if (rowsAffected > 0) {
                val generatedKeys = preparedStatement?.generatedKeys
                if (generatedKeys?.next() == true) {
                    val id = generatedKeys.getInt(1)
                    generatedKeys.close()
                    preparedStatement?.close()
                    return@withContext contact.copy(id = id)
                }
                generatedKeys?.close()
            }
            preparedStatement?.close()
        } catch (e: SQLException) {
            Log.e(TAG, "Erreur lors de l'ajout du contact", e)
        }
        return@withContext null
    }

    /**
     * Supprime un contact
     */
    suspend fun deleteContact(contactId: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            val query = "DELETE FROM contacts WHERE id = ?"
            val preparedStatement = connection?.prepareStatement(query)
            preparedStatement?.setInt(1, contactId)
            val rowsAffected = preparedStatement?.executeUpdate() ?: 0
            preparedStatement?.close()
            return@withContext rowsAffected > 0
        } catch (e: SQLException) {
            Log.e(TAG, "Erreur lors de la suppression du contact", e)
            return@withContext false
        }
    }

    /**
     * Récupère les entrées de journal pour une ville donnée
     */
    suspend fun getJournalEntriesForCity(cityId: Int): List<JournalEntry> = withContext(Dispatchers.IO) {
        val entries = mutableListOf<JournalEntry>()
        try {
            val query = """
            SELECT * FROM journal_entries
            WHERE city_id = ?
            ORDER BY created_at DESC
        """.trimIndent()
            val preparedStatement = connection?.prepareStatement(query)
            preparedStatement?.setInt(1, cityId)
            val resultSet = preparedStatement?.executeQuery()

            while (resultSet?.next() == true) {
                val id = resultSet.getInt("id")
                val userId = resultSet.getInt("user_id")
                val photoPath = resultSet.getString("photo_path")
                val caption = resultSet.getString("caption")
                val latitude = resultSet.getObject("latitude") as Double?
                val longitude = resultSet.getObject("longitude") as Double?
                val createdAt = resultSet.getLong("created_at")
                entries.add(
                    JournalEntry(
                        id = id,
                        cityId = cityId,
                        userId = userId,
                        photoPath = photoPath,
                        caption = caption,
                        latitude = latitude,
                        longitude = longitude,
                        createdAt = createdAt
                    )
                )
            }
            resultSet?.close()
            preparedStatement?.close()
        } catch (e: SQLException) {
            Log.e(TAG, "Error fetching journal entries", e)
        }
        return@withContext entries
    }
    /**
     * Ajoute une entrée de journal
     */
    suspend fun addJournalEntry(entry: JournalEntry): Long = withContext(Dispatchers.IO) {
        try {
            val query = """
            INSERT INTO journal_entries (city_id, user_id, photo_path, caption, latitude, longitude, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """.trimIndent()
            val preparedStatement = connection?.prepareStatement(query, java.sql.Statement.RETURN_GENERATED_KEYS)
            preparedStatement?.setInt(1, entry.cityId)
            preparedStatement?.setInt(2, entry.userId)
            preparedStatement?.setString(3, entry.photoPath)
            preparedStatement?.setString(4, entry.caption)
            preparedStatement?.setObject(5, entry.latitude)
            preparedStatement?.setObject(6, entry.longitude)
            preparedStatement?.setLong(7, entry.createdAt)

            val rowsAffected = preparedStatement?.executeUpdate() ?: 0
            if (rowsAffected > 0) {
                val generatedKeys = preparedStatement?.generatedKeys
                if (generatedKeys?.next() == true) {
                    return@withContext generatedKeys.getLong(1)
                }
            }
            preparedStatement?.close()
        } catch (e: SQLException) {
            Log.e(TAG, "Error adding journal entry", e)
        }
        return@withContext -1
    }
    /**
     * Supprime une entrée de journal
     */
    suspend fun deleteJournalEntry(entryId: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            val query = "DELETE FROM journal_entries WHERE id = ?"
            val preparedStatement = connection?.prepareStatement(query)
            preparedStatement?.setInt(1, entryId)
            val rowsAffected = preparedStatement?.executeUpdate() ?: 0
            preparedStatement?.close()
            return@withContext rowsAffected > 0
        } catch (e: SQLException) {
            Log.e(TAG, "Erreur lors de la suppression de l'entrée de journal", e)
            return@withContext false
        }
    }
}