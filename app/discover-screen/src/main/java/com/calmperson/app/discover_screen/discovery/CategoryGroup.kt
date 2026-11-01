package com.calmperson.app.discover_screen.discovery

enum class CategoryGroup(
    val title: String,
    val categoryIds: Set<Int>
) {
    ARTS(
        title = "Arts & Creativity",
        categoryIds = setOf(
            1, 2, 3, 4, 5, 6, 7, 8, 47
        )
    ),

    BUSINESS(
        title = "Business & Finance",
        categoryIds = setOf(
            9, 10, 11, 12, 13, 14, 15, 112
        )
    ),

    COMEDY(
        title = "Comedy & Entertainment",
        categoryIds = setOf(
            16, 17, 18, 19, 57, 104, 105, 106, 107
        )
    ),

    EDUCATION(
        title = "Education & Learning",
        categoryIds = setOf(
            20, 21, 22, 23, 24, 25
        )
    ),

    FICTION(
        title = "Fiction & Literature",
        categoryIds = setOf(
            26, 27, 28, 41, 43, 44
        )
    ),

    HEALTH(
        title = "Health & Wellness",
        categoryIds = setOf(
            29, 30, 31, 32, 33, 34, 35
        )
    ),

    FAMILY(
        title = "Family & Relationships",
        categoryIds = setOf(
            36, 37, 38, 85
        )
    ),

    ANIMALS(
        title = "Animals & Pets",
        categoryIds = setOf(
            39, 40
        )
    ),

    LEISURE(
        title = "Leisure & Hobbies",
        categoryIds = setOf(
            42, 45, 46, 48, 49, 50, 51, 52, 110, 111
        )
    ),

    MUSIC(
        title = "Music",
        categoryIds = setOf(53)
    ),

    NEWS(
        title = "News & Politics",
        categoryIds = setOf(
            54, 55, 56, 58, 59, 103
        )
    ),

    RELIGION(
        title = "Religion & Spirituality",
        categoryIds = setOf(
            60, 61, 62, 63, 64, 65, 66
        )
    ),

    SCIENCE(
        title = "Science & Nature",
        categoryIds = setOf(
            67, 68, 69, 70, 71, 72, 73, 74, 75, 108, 109
        )
    ),

    SOCIETY(
        title = "Society & Culture",
        categoryIds = setOf(
            76, 77, 78, 79, 80, 81, 82, 83, 84
        )
    ),

    SPORTS(
        title = "Sports",
        categoryIds = setOf(
            86, 87, 88, 89, 90, 91, 92, 93,
            94, 95, 96, 97, 98, 99, 100, 101
        )
    ),

    TECHNOLOGY(
        title = "Technology",
        categoryIds = setOf(102)
    ),

    OTHER(
        title = "Other",
        categoryIds = emptySet()
    )
}