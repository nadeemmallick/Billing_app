package com.billing.app

import android.content.Context

/**
 * Manual dependency container for the app.
 * Hilt is intentionally not used per tech-stack.md.
 * Database, DAOs, repositories, PDF, share, and backup helpers will be wired here.
 */
class AppContainer(
    @Suppress("unused") private val appContext: Context
)

