package com.orbo.features.summary.ui

import androidx.annotation.StringRes
import com.orbo.R

/** Parent-facing names for taxonomy ids (spec copy). Display labels only; the ids and policy stay in brain data. */
@StringRes
fun categoryNameRes(category: String?): Int? = when (category) {
    "adult" -> R.string.cat_adult
    "violence" -> R.string.cat_violence
    "self_harm" -> R.string.cat_self_harm
    "hate_bullying" -> R.string.cat_hate_bullying
    "stranger_contact" -> R.string.cat_stranger_contact
    "purchase" -> R.string.cat_purchase
    "substances_weapons" -> R.string.cat_substances_weapons
    "gambling" -> R.string.cat_gambling
    "scary" -> R.string.cat_scary
    "leaving_app" -> R.string.cat_leaving_app
    else -> null
}
