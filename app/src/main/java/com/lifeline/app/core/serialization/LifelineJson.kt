package com.lifeline.app.core.serialization

import kotlinx.serialization.json.Json

/**
 * Shared, lenient JSON instance used for persistence (details, tags, checklists)
 * and data export/import later on.
 */
val LifelineJson: Json =
    Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }
