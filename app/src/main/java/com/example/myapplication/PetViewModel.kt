package com.example.myapplication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

data class PetUiState(
    val familyPets: List<FamilyPet> = emptyList(),
    val selectedPetId: String = PetProfileStore.DEFAULT_PET_ID
)

class PetViewModel(
    private val petStore: PetProfileStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PetUiState(
            familyPets = petStore.loadPets(),
            selectedPetId = petStore.selectedId()
        )
    )
    val uiState: StateFlow<PetUiState> = _uiState.asStateFlow()

    fun registerPet(name: String, birth: String, memo: String, photoUri: String?) {
        val newPet = FamilyPet(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            birth = birth.trim(),
            memo = memo.trim(),
            photoUri = photoUri
        )

        val updatedPets = _uiState.value.familyPets + newPet
        petStore.savePets(updatedPets, newPet.id)
        _uiState.value = PetUiState(
            familyPets = updatedPets,
            selectedPetId = newPet.id
        )
    }

    fun selectPet(id: String) {
        petStore.select(id)
        _uiState.value = _uiState.value.copy(selectedPetId = id)
    }

    class Factory(
        private val petStore: PetProfileStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass == PetViewModel::class.java)
            return PetViewModel(petStore) as T
        }
    }
}