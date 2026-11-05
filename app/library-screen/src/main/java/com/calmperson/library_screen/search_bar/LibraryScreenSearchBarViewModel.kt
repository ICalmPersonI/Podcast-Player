package com.calmperson.library_screen.search_bar

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class LibraryScreenSearchBarViewModel @Inject constructor() : ViewModel() {

    private val _searchBarTextFiled: MutableStateFlow<String> = MutableStateFlow("")
    val searchBarTextField: StateFlow<String>
        get() = _searchBarTextFiled.asStateFlow()

    /*
    private val _searchResult: MutableStateFlow<SearchResult?> = MutableStateFlow(null)
    val searchResult: StateFlow<SearchResult?>
        get() = _searchResult.asStateFlow()

     */

    fun updateSearchBarTextField(value: String) {
        _searchBarTextFiled.value = value
    }

}