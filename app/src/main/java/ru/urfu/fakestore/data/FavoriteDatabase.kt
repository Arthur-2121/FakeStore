package ru.urfu.fakestore.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import ru.urfu.fakestore.domain.model.Product
import ru.urfu.fakestore.domain.model.Rating

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val image: String,
    val rate: Double,
    val count: Int
)

fun Product.toFavorite() = FavoriteEntity(
    id, title, price, description, category, image, rating.rate, rating.count
)

fun FavoriteEntity.toProduct() = Product(
    id, title, price, description, category, image, Rating(rate, count)
)

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY id")
    fun getAll(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun delete(id: Int)
}

@Database(entities = [FavoriteEntity::class], version = 1, exportSchema = false)
abstract class FavoriteDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
}
