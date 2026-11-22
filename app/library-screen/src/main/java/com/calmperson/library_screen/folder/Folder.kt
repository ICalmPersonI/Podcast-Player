package com.calmperson.library_screen.folder

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
internal sealed interface Folder : Parcelable {
    @Parcelize
    data object Feeds : Folder
    @Parcelize
    data object Episodes : Folder
}