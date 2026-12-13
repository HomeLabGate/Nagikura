// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.finance

import app.nagikura.data.local.CategoryEntity

/** Default categories, stored by string key so names follow the UI language. */
object DefaultCategories {
    val incomeKeys = listOf("cat_salary", "cat_other_income")
    val expenseKeys = listOf(
        "cat_food", "cat_transport", "cat_housing", "cat_bills", "cat_health",
        "cat_shopping", "cat_entertainment", "cat_education", "cat_other_expense",
    )

    fun seed(): List<CategoryEntity> =
        incomeKeys.mapIndexed { index, key ->
            CategoryEntity(nameKey = key, kind = "INCOME", sortOrder = index)
        } + expenseKeys.mapIndexed { index, key ->
            CategoryEntity(nameKey = key, kind = "EXPENSE", sortOrder = index)
        }

    /** Renaming a default clears its key so the typed name sticks in both languages. */
    fun renamed(category: CategoryEntity, newName: String): CategoryEntity =
        category.copy(name = newName, nameKey = null)
}
