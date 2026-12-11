package io.github.hypercar.bluetooth

import org.junit.Assert.*
import org.junit.Test

class CarTargetPolicyTest {
    private val bmw = "AA:BB:CC:DD:EE:01"
    private val diplay = "AA:BB:CC:DD:EE:02"
    private val headset = "AA:BB:CC:DD:EE:03"

    @Test fun clearingBmwTargetAllowsDiPlayEvenWhenOldAclArrivesAgain() {
        val bonded = listOf(diplay, bmw, headset)
        val services = setOf(diplay)
        assertTrue(CarTargetPolicy.matchesSelectedBond(bmw, bmw, bonded = true))
        assertEquals(listOf(bmw, diplay), CarTargetPolicy.automaticOutgoingCandidates(bmw, bonded) { it in services })
        assertTrue(CarTargetPolicy.acceptsIncoming(null, diplay))
        assertFalse(CarTargetPolicy.acceptsIncoming(bmw, diplay))
    }

    @Test fun onlyTheSelectedCarsCompletedSystemBondCanWakeItsOutboundDial() {
        assertTrue(CarTargetPolicy.matchesSelectedBond(bmw.lowercase(), bmw, bonded = true))
        assertFalse(CarTargetPolicy.matchesSelectedBond(bmw, bmw, bonded = false))
        assertFalse(CarTargetPolicy.matchesSelectedBond(bmw, diplay, bonded = true))
        assertFalse(CarTargetPolicy.matchesSelectedBond(bmw, null, bonded = true))
        assertFalse(CarTargetPolicy.matchesSelectedBond(null, bmw, bonded = true))
        assertTrue(CarTargetPolicy.acceptsIncoming(bmw, bmw.lowercase()))
        assertFalse(CarTargetPolicy.acceptsIncoming(bmw, diplay))
    }

    @Test fun automaticWithoutAclIncludesOnlyIap2Devices() {
        assertEquals(listOf(diplay), CarTargetPolicy.automaticOutgoingCandidates(null,
            listOf(headset, diplay)) { it == diplay })
    }

    @Test fun staleAclCannotInventAnUnpairedCandidate() {
        assertEquals(listOf(diplay), CarTargetPolicy.automaticOutgoingCandidates(bmw,
            listOf(headset, diplay)) { it == diplay })
    }

    @Test fun automaticWakeRecognisesDiPlayByServiceOrPriorCarPlayConnection() {
        assertTrue(CarTargetPolicy.acceptsAcl(null, diplay, "Xiaomi phone", false, true))
        assertTrue(CarTargetPolicy.acceptsAcl(null, diplay, "Xiaomi phone", true, false))
        assertFalse(CarTargetPolicy.acceptsAcl(null, headset, "Headset", false, false))
        assertTrue(CarTargetPolicy.acceptsAcl(null, bmw, "BMW 1234", false, false))
    }

    @Test fun explicitBmwStillRejectsOtherKnownOrAdvertisedReceivers() {
        assertFalse(CarTargetPolicy.acceptsAcl(bmw, diplay, "DiPlay", true, true))
        assertTrue(CarTargetPolicy.acceptsAcl(bmw, bmw.lowercase(), "BMW", false, false))
    }

    @Test fun missingNameDoesNotHideASelectedKnownOrServiceIdentifiedCar() {
        assertTrue(CarTargetPolicy.acceptsAcl(bmw, bmw.lowercase(), null, false, false))
        assertTrue(CarTargetPolicy.acceptsAcl(null, diplay, null, true, false))
        assertTrue(CarTargetPolicy.acceptsAcl(null, diplay, null, false, true))
        assertFalse(CarTargetPolicy.acceptsAcl(bmw, diplay, null, true, true))
        assertFalse(CarTargetPolicy.acceptsAcl(null, headset, null, false, false))
    }

    @Test fun automaticModePrioritizesKnownPairedCarsAndSkipsPersonalAccessories() {
        val audi = "54:64:DE:EC:4A:D8"
        val airpods = "AA:BB:CC:DD:EE:99"
        val names = mapOf(audi to "Audi_MMI_3317", airpods to "Peng's AirPods", diplay to "DiPlay")
        val result = CarTargetPolicy.automaticOutgoingCandidates(
            aclHint = null,
            bonded = listOf(airpods, diplay, audi),
            knownCars = setOf(audi),
            isLikelyNonCar = { CarTargetPolicy.isLikelyPersonalAccessory(names[it]) },
            hasIap2 = { it == airpods || it == diplay },
        )
        assertEquals(listOf(audi, diplay), result)
        assertTrue(CarTargetPolicy.isLikelyPersonalAccessory("Peng's AirPods"))
        assertTrue(CarTargetPolicy.isLikelyPersonalAccessory("vivo TWS 4"))
        assertFalse(CarTargetPolicy.isLikelyPersonalAccessory("Audi_MMI_3317"))
    }
}
