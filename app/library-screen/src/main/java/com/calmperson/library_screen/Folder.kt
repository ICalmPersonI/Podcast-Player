package com.calmperson.library_screen

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
sealed interface Folder : Parcelable {
    @Parcelize
    data object Feeds : Folder
    @Parcelize
    data object Episodes : Folder
}