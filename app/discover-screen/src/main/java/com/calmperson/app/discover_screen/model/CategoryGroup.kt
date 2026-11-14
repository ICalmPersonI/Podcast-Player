package com.calmperson.app.discover_screen.model

import com.calmperson.typography.R

internal enum class CategoryGroup(
    val titleResId: Int,
    val categoryIds: Set<Int>
) {
    ARTS(
        titleResId = R.string.category_group_arts,
        categoryIds = setOf(1, 2, 3, 4, 5, 6, 7, 8, 47)
    ),

    BUSINESS(
        titleResId = R.string.category_group_business,
        categoryIds = setOf(9, 10, 11, 12, 13, 14, 15, 112)
    ),

    COMEDY(
        titleResId = R.string.category_group_comedy,
        categoryIds = setOf(16, 17, 18, 19, 57, 104, 105, 106, 107)
    ),

    EDUCATION(
        titleResId = R.string.category_group_education,
        categoryIds = setOf(20, 21, 22, 23, 24, 25)
    ),

    FICTION(
        titleResId = R.string.category_group_fiction,
        categoryIds = setOf(26, 27, 28, 41, 43, 44)
    ),

    HEALTH(
        titleResId = R.string.category_group_health,
        categoryIds = setOf(29, 30, 31, 32, 33, 34, 35)
    ),

    FAMILY(
        titleResId = R.string.category_group_family,
        categoryIds = setOf(36, 37, 38, 85)
    ),

    ANIMALS(
        titleResId = R.string.category_group_animals,
        categoryIds = setOf(39, 40)
    ),

    LEISURE(
        titleResId = R.string.category_group_leisure,
        categoryIds = setOf(42, 45, 46, 48, 49, 50, 51, 52, 110, 111)
    ),

    MUSIC(
        titleResId = R.string.category_group_music,
        categoryIds = setOf(53)
    ),

    NEWS(
        titleResId = R.string.category_group_news,
        categoryIds = setOf(54, 55, 56, 58, 59, 103)
    ),

    RELIGION(
        titleResId = R.string.category_group_religion,
        categoryIds = setOf(60, 61, 62, 63, 64, 65, 66)
    ),

    SCIENCE(
        titleResId = R.string.category_group_science,
        categoryIds = setOf(67, 68, 69, 70, 71, 72, 73, 74, 75, 108, 109)
    ),

    SOCIETY(
        titleResId = R.string.category_group_society,
        categoryIds = setOf(76, 77, 78, 79, 80, 81, 82, 83, 84)
    ),

    SPORTS(
        titleResId = R.string.category_group_sports,
        categoryIds = setOf(
            86, 87, 88, 89, 90, 91, 92, 93,
            94, 95, 96, 97, 98, 99, 100, 101
        )
    ),

    TECHNOLOGY(
        titleResId = R.string.category_group_technology,
        categoryIds = setOf(102)
    ),

    OTHER(
        titleResId = R.string.category_group_other,
        categoryIds = emptySet()
    )
}
