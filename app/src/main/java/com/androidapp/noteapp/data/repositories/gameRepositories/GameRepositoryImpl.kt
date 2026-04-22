package com.androidapp.noteapp.data.repositories.gameRepositories

import android.util.Log
import com.androidapp.noteapp.data.models.Game
import com.androidapp.noteapp.data.room.dao.GameDao
import com.androidapp.noteapp.utils.epochMillis
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GameRepositoryImpl @Inject constructor(
    private val gameDao: GameDao,
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : GameRepository {

    private val firestoreTag = "FirestoreSync"

    private val currentUserId: String?
        get() = firebaseAuth.currentUser?.uid

    private fun getGamesCollection(userId: String) =
        firestore.collection("users").document(userId).collection("games")

    override fun getAllGames(userId: String): Flow<List<Game>> =
        gameDao.getAllGames(userId)

    override suspend fun saveGameResult(userId: String, gameId: String, score: Int) {
        withContext(IO) {
            try {
                // 1. Récupérer les stats Firestore en premier pour éviter d'écraser avec du local obsolète
                val firestoreRef = getGamesCollection(userId).document(gameId)
                val firestoreGame = try {
                    firestoreRef.get().await().toObject(Game::class.java)
                } catch (e: Exception) {
                    null
                }

                // 2. Récupérer les stats locales
                val localGame = gameDao.getGame(gameId, userId)

                // 3. Fusionner TOUTES les sources pour trouver les vrais maximums
                val currentBestScore = maxOf(
                    localGame?.bestScore ?: 0,
                    firestoreGame?.bestScore ?: 0
                )
                val currentPlayCount = maxOf(
                    localGame?.playCount ?: 0,
                    firestoreGame?.playCount ?: 0
                )
                
                val updatedBestScore = maxOf(currentBestScore, score)
                val updatedPlayCount = currentPlayCount + 1
                val now = epochMillis

                val updatedGame = Game(
                    gameId = gameId,
                    userId = userId,
                    gameName = localGame?.gameName ?: firestoreGame?.gameName ?: gameId,
                    lastScore = score,
                    bestScore = updatedBestScore,
                    playCount = updatedPlayCount,
                    lastPlayed = now
                )

                // 4. Sauvegarder dans Room (déclenche l'UI)
                gameDao.upsert(updatedGame)

                // 5. Sauvegarder dans Firestore
                if (userId != "guest") {
                    firestoreRef.set(updatedGame, SetOptions.merge()).await()
                }
                
                Log.d(firestoreTag, "Game $gameId result saved and synced. New Best: $updatedBestScore")
            } catch (e: Exception) {
                Log.e(firestoreTag, "Error in saveGameResult: ${e.message}")
                // Fallback local uniquement en cas d'erreur réseau
                val local = gameDao.getGame(gameId, userId)
                if (local != null) {
                    gameDao.upsert(local.copy(
                        lastScore = score,
                        bestScore = maxOf(local.bestScore, score),
                        playCount = local.playCount + 1,
                        lastPlayed = epochMillis
                    ))
                }
            }
        }
    }

    override suspend fun syncGamesFromFirestore() {
        val userId = currentUserId ?: return
        withContext(IO) {
            try {
                val snapshot = getGamesCollection(userId).get().await()
                if (snapshot != null && !snapshot.isEmpty) {
                    snapshot.documents.forEach { doc ->
                        val fireGame = doc.toObject(Game::class.java) ?: return@forEach
                        val localGame = gameDao.getGame(fireGame.gameId, userId)
                        
                        // Fusion intelligente pour ne jamais perdre de progression
                        val mergedGame = if (localGame != null) {
                            fireGame.copy(
                                bestScore = maxOf(fireGame.bestScore, localGame.bestScore),
                                playCount = maxOf(fireGame.playCount, localGame.playCount),
                                lastPlayed = maxOf(fireGame.lastPlayed, localGame.lastPlayed)
                            )
                        } else {
                            fireGame
                        }
                        
                        gameDao.upsert(mergedGame.copy(userId = userId))
                        
                        // Si le local était "meilleur" (cas rare de désync), on met à jour Firestore
                        if (localGame != null && (localGame.bestScore > fireGame.bestScore || localGame.playCount > fireGame.playCount)) {
                            getGamesCollection(userId).document(fireGame.gameId).set(mergedGame)
                        }
                    }
                    Log.d(firestoreTag, "Sync completed from Firestore")
                }
            } catch (e: Exception) {
                Log.e(firestoreTag, "Error in syncGamesFromFirestore: ${e.message}")
            }
        }
    }

    override suspend fun upsert(game: Game) {
        withContext(IO) {
            gameDao.upsert(game)
        }
    }

    override fun getGame(id: String, userId: String): Game? {
        return gameDao.getGame(id, userId)
    }

    override suspend fun migrateGuestGames(userId: String) {
        gameDao.migrateGuestGames(userId)
        val allGames = gameDao.getAllGamesSync(userId)
        allGames.forEach { game ->
            try {
                getGamesCollection(userId).document(game.gameId).set(game, SetOptions.merge()).await()
            } catch (e: Exception) {
                Log.e(firestoreTag, "Error migrating game ${game.gameId}")
            }
        }
    }
}
