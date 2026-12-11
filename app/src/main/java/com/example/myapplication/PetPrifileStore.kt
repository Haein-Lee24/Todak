package com.example.myapplication

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
data class FamilyPet(
    val id: String,
    val name: String,
    val birth: String,
    val memo: String,
    val photoUri: String?
)


class PetProfileStore(private val prefs: SharedPreferences) {
    companion object {
        const val DEFAULT_PET_ID = "default_pet"
    }

    fun loadPets(): List<FamilyPet> {
        val saved = prefs.getString("family_pets", null)

        if (saved == null) {
            // 이전 버전에서 한 마리만 저장했던 경우
            val name = prefs.getString("name", null) ?: return emptyList()
            val pet = FamilyPet(
                id = UUID.randomUUID().toString(),
                name = name,
                birth = prefs.getString("birth", "").orEmpty(),
                memo = prefs.getString("memo", "").orEmpty(),
                photoUri = prefs.getString("photo_uri", null)
            )
            savePets(listOf(pet), pet.id)
            return listOf(pet)
        }

        val array = JSONArray(saved)
        return List(array.length()) { index ->
            val item = array.getJSONObject(index)
            FamilyPet(
                id = item.getString("id"),
                name = item.getString("name"),
                birth = item.optString("birth"),
                memo = item.optString("memo"),
                photoUri = item.optString("photoUri").ifBlank { null }
            )
        }
    }

    fun selectedId(): String =
        prefs.getString("selected_pet_id", DEFAULT_PET_ID) ?: DEFAULT_PET_ID

    fun select(id: String) {
        prefs.edit().putString("selected_pet_id", id).apply()
    }

    fun savePets(pets: List<FamilyPet>, selectedId: String) {
        val array = JSONArray()
        for (pet in pets) {
            array.put(
                JSONObject()
                    .put("id", pet.id)
                    .put("name", pet.name)
                    .put("birth", pet.birth)
                    .put("memo", pet.memo)
                    .put("photoUri", pet.photoUri.orEmpty())
            )
        }
        prefs.edit()
            .putString("family_pets", array.toString())
            .putString("selected_pet_id", selectedId)
            .apply()
    }
}
