// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura

import android.content.Context
import app.nagikura.language.LanguageRepository

class AppContainer(context: Context) {
    val languageRepository: LanguageRepository = LanguageRepository(context)
}
