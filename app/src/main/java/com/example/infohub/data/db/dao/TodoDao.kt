package com.example.infohub.data.db.dao

import androidx.room.*
import com.example.infohub.data.db.entity.TodoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {

    @Query("SELECT * FROM todos WHERE isCompleted = 0 ORDER BY priority DESC, dueDate ASC")
    fun getActiveTodos(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE isCompleted = 1 ORDER BY updatedAt DESC")
    fun getCompletedTodos(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos ORDER BY dueDate ASC")
    fun getAllTodos(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE id = :id")
    suspend fun getById(id: Long): TodoEntity?

    @Query("SELECT * FROM todos WHERE dueDate IS NOT NULL")
    fun getTodosWithDueDate(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE category = :category AND isCompleted = 0 ORDER BY priority DESC, dueDate ASC")
    fun getByCategory(category: String): Flow<List<TodoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(todo: TodoEntity): Long

    @Update
    suspend fun update(todo: TodoEntity)

    @Delete
    suspend fun delete(todo: TodoEntity)

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM todos WHERE isCompleted = 0")
    fun getActiveCount(): Flow<Int>

    @Query("SELECT * FROM todos WHERE dueDate BETWEEN :startOfDay AND :endOfDay AND isCompleted = 0")
    suspend fun getTodosForDate(startOfDay: Long, endOfDay: Long): List<TodoEntity>
}
