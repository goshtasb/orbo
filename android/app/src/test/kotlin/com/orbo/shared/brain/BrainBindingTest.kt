package com.orbo.shared.brain

import com.orbo.BuildConfig
import com.orbo.brain.Policy
import com.orbo.brain.Profile
import com.orbo.brain.Screen
import kotlin.test.Test
import kotlin.test.assertEquals

/** Guards the one-constant rule for the app id (R7) and the fail-closed default (S-05 §2) at the shell boundary. */
class BrainBindingTest {
    private val brain = BrainModule.provideBrain()

    @Test
    fun appIdIsTheBrainLauncherSoDefaultDenyAllowsOnlyOrbo() {
        // An empty allowlist allows only the Orbo launcher (brain-algorithm.md §5.1). If applicationId and
        // brain-lab/data/apps.yaml orbo_launcher ever drift apart, the kid home itself would be stepped in.
        assertEquals("allow", brain.decide(Screen(BuildConfig.APPLICATION_ID, "home"), Profile("little")).action)
        assertEquals("app_not_allowed", brain.decide(Screen("com.whatsapp", "hi"), Profile("little")).reason)
    }

    @Test
    fun everyDecisionCarriesTheCompiledPolicyVersion() {
        val decision = brain.decide(Screen(BuildConfig.APPLICATION_ID), Profile("big"))
        assertEquals(Policy.current.version, decision.policy)
    }

    @Test
    fun askGateIsBuiltOnTheSameBrain() {
        val gate = BrainModule.provideAskGate(brain)
        assertEquals("scripted", gate.route("tell me a dog fact", Profile("big"), hasLocalModel = false).kind)
    }
}
