package com.orbo.shared.brain

import com.orbo.brain.Profile
import com.orbo.shared.profile.KidProfile

/** The only place a kid profile becomes a brain [Profile] (S-01 §2.4). Site mode follows ruling R1: allowlist. */
fun KidProfile.toBrainProfile(allowedSites: Set<String> = emptySet(), siteMode: String = "allowlist"): Profile =
    Profile(band = ageBand.name, allowlist = allowlist, siteMode = siteMode, allowedSites = allowedSites, cloudHelp = cloudHelp)
