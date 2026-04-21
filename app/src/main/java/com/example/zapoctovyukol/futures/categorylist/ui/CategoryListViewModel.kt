package com.example.zapoctovyukol.futures.categorylist.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.zapoctovyukol.futures.categorylist.data.CategoryItem
import com.example.zapoctovyukol.futures.categorylist.data.CategoryRepository
import com.example.zapoctovyukol.futures.uctenkaList.data.UctenkyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategoryListViewModel(
    private val repository: CategoryRepository,
    private val uctenkaRepository: UctenkyRepository
) : ViewModel() {

    //
    //   Vypis všech kategorií
    //
    val items: StateFlow<List<CategoryItem>> = repository.allItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    //
    // Vrací id kategorií které mají aspoň jednu účtenku
    //
    val categorySelected: StateFlow<List<Int>> = uctenkaRepository.allItemsCategoryIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )


    //
    //  Přidá kategorii do databáze
    //
    fun addItem(name: String) {
        if (name.isNotBlank()) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.addItem(CategoryItem(name = name))
            }
        }
    }

    //
    //   Funkce na odstranění kategorie z databáze
    //
    fun removeItem(item: CategoryItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteItem(item)
        }
    }

    companion object {
        fun provideFactory(
            repository: CategoryRepository,
            uctenkyRepository: UctenkyRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CategoryListViewModel(repository, uctenkyRepository) as T
            }
        }
    }
}
