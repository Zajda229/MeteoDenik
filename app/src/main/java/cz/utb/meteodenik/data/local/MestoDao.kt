package cz.utb.meteodenik.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MestoDao {
    @Transaction
    @Query("SELECT * FROM mesta ORDER BY id")
    fun sledujMestaSMerenimi(): Flow<List<MestoSMerenimi>>

    @Query("SELECT * FROM mesta ORDER BY id")
    suspend fun nactiMesta(): List<MestoEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM mesta WHERE klic_nazvu = :klic)")
    suspend fun existujeNazev(klic: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun vlozMesto(mesto: MestoEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun vlozZaznam(zaznam: ZaznamEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM mesta WHERE id = :id)")
    suspend fun existujeId(id: Int): Boolean

    @Transaction
    suspend fun ulozZaznam(zaznam: ZaznamEntity) {
        if (existujeId(zaznam.mestoId)) vlozZaznam(zaznam)
    }

    @Query("DELETE FROM mesta WHERE id = :id")
    suspend fun smazMesto(id: Int)
}
