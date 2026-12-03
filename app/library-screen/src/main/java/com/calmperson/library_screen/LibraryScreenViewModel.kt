package com.calmperson.library_screen

import androidx.lifecycle.ViewModel
import com.calmperson.library_screen.folder.Folder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class LibraryScreenViewModel @Inject constructor() : ViewModel() {
    private val _folder = MutableStateFlow<Folder>(Folder.Feeds)

    internal val folder: StateFlow<Folder>
        get() = _folder.asStateFlow()

    internal fun setFolder(folder: Folder) {
        _folder.value = folder
    }

}