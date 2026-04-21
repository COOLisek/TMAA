package com.example.zapoctovyukol.futures.uctenkaList.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.zapoctovyukol.futures.categorylist.data.CategoryRepository
import com.example.zapoctovyukol.futures.uctenkaList.data.KanyeApiService
import com.example.zapoctovyukol.futures.uctenkaList.data.UctenkyItem
import com.example.zapoctovyukol.futures.uctenkaList.data.UctenkyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UctenkaListViewModel(
    private val repository: UctenkyRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    //
    //   Výpis účtenek
    //

    // Vybraná kategorie - Drží stavy
    val selectedCategoryId = MutableStateFlow(0)

    //  Seznam všech účtenek, kde se vybíají podle kategorie filt
    val uctenky: StateFlow<List<UctenkyItem>> = combine(
        repository.allItems,
        selectedCategoryId
    ) { list, selectedId ->
        if (selectedId == 0) {
            list
        } else {
            list.filter { it.category == selectedId }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )


    //
    //  Otevření formuláře na přidání účtenky
    //

    //  Stav jestli je účtenka zobrazená nebo ne
    val isAddSheetVisible = MutableStateFlow(false)

    //Funkce na změnu stavu zobrazení formuláře (Když se otevírá)
    fun onShowAddSheet() {
        isAddSheetVisible.value = true
    }

    //Funkce na změnu stavu zobrazení formuláře (Když se zavře)
    fun onDismissAddSheet() {
        isAddSheetVisible.value = false
    }

    // Funkce pro získání data ve správném formátu
    fun getFormattedDate(timestamp: Long): String {
        return dateFormat.format(Date(timestamp))
    }

    // Formát dat jak má vypadat datum
    private val dateFormat = SimpleDateFormat("dd. MM. yyyy", Locale.getDefault())

    //Získání
    fun isWarrantyValid(timestamp: Long): Boolean {
        val twoYearsInMillis = 2L * 365 * 24 * 60 * 60 * 1000
        return (System.currentTimeMillis() - timestamp) < twoYearsInMillis
    }


    //
    //  Otevření detailu účtenky
    //

    // Stav kde se nachází zobrazená účtenka
    val selectedUctenka = MutableStateFlow<UctenkyItem?>(null)

    // Funkce na výběr účtenky
    fun onSelectUctenka(uctenka: UctenkyItem) {
        selectedUctenka.value = uctenka
        fetchCitaci() // Načteme moudro při výběru účtenky
    }

    // Funkce na zavření detailu
    fun onDismissDetailSheet() {
        selectedUctenka.value = null
        citace.value = "" // Resetujeme moudro
    }

    //
    // Funkce na odstranění účtenky
    fun deleteItem(uctenka: UctenkyItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteUctenka(uctenka)
        }
    }

    //
    //  Výpis kategorii
    //

    // Seznam všech kategorií pro vypis fitlrů s filterm pro všechny
    val filterOptions: StateFlow<List<Int>> = categoryRepository.allItems
        .map { list ->
            listOf(0) + list.map { it.id }.filter { it != 0 }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf(0)
        )

    // vypis všech kategorií pro výběr kategorií
    val categories: StateFlow<List<Int>> = categoryRepository.allItems
        .map { list ->
            list.map { it.id }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Funkce na získání jména kategorie z id kategorie (pokud je 0 tak to vrátí vše)
    fun getCategoryName(id: Int): LiveData<String?> {
        if (id == 0) {
            return MutableLiveData("Vše")
        }
        return categoryRepository.getCategoryNameById(id).asLiveData()
    }


    //
    //  Formulář pro ukládání
    //

    // Vybraná kategorie
    val formSelectedDate = MutableStateFlow<Long?>(System.currentTimeMillis())

    // Když se změní datum ve formuláři tak se změní ve stavu a zobrazí se
    fun onDateChanged(newDate: Long?) {
        formSelectedDate.value = newDate
    }

    val name = MutableStateFlow("")

    fun onNameChange(newName: String) {
        name.value = newName
    }

    val formSelectedCategoryId = MutableStateFlow(0)

    fun onCategoryChanged(newId: Int) {
        formSelectedCategoryId.value = newId
    }

    val formImageUri = MutableStateFlow<android.net.Uri?>(null)

    fun onImageCaptured(uri: android.net.Uri?) {
        formImageUri.value = uri
    }


    // Funkce pro uložení účtenky bez parametrů (MVVM)
    fun addReceipt() {

        viewModelScope.launch(Dispatchers.IO) {
            isUploading.value = true

            val imageUrl = formImageUri.value?.let { repository.uploadImage(it, name.value) }

            val newItem = UctenkyItem(
                name = name.value,
                date = formSelectedDate.value ?: System.currentTimeMillis(),
                category = formSelectedCategoryId.value,
                img = imageUrl
                    ?: "https://www.upol.cz/fileadmin/_processed_/f/2/csm_rektorat-duda_21445c892a.jpg"
            )

            repository.insertUctenka(newItem)
            repository.saveToFirestore(newItem)

            launch(Dispatchers.Main) {
                name.value = ""
                formSelectedDate.value = System.currentTimeMillis()
                formSelectedCategoryId.value = 0
                formImageUri.value = null
                isAddSheetVisible.value = false
            }

            isUploading.value = false
        }
    }

    // Funkce jestli se účtenka nahrává
    val isUploading = MutableStateFlow(false)

    // Stavy pro API (Kanye West Quotes)
    val citace = MutableStateFlow("")

    // chci načíst citaci
    fun fetchCitaci() {
        viewModelScope.launch {
            val apiService = KanyeApiService.instance
            val result = apiService.ziskatCitaci()
            citace.value = result.quote
        }
    }


    companion object {
        fun provideFactory(
            repository: UctenkyRepository,
            categoryRepository: CategoryRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return UctenkaListViewModel(repository, categoryRepository) as T
                }
            }
    }
}
