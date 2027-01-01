package com.mohammed.rickandmorty.fueature.rick_and_morty.data.data_source.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mohammed.rickandmorty.fueature.rick_and_morty.data.data_source.local.db.entity.Character

@Dao
interface CharacterDao {

    @Query(
        "Select * from Character Where name LIKE '%'||:name||'%' " +
            "AND (:status IS NULL OR status = :status COLLATE NOCASE) " +
            "ORDER BY id LIMIT :limit OFFSET :offset"
    )
    suspend fun getCharacters(name: String, status: String?, limit: Int, offset: Int): List<Character>

    @Query("Select * from Character Where id = :id")
    suspend fun getCharacterById(id: Int) : Character?

    @Upsert
    suspend fun upsertCharacters(characters: List<Character>)

    @Upsert
    suspend fun upsertCharacter(character : Character )
}
