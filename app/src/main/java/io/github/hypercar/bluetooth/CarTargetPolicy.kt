package io.github.hypercar.bluetooth

import io.github.hypercar.net.CarNetworkReuse
import java.util.Locale

object CarTargetPolicy {
    internal fun normalizeAddress(value: String?): String? =
        CarNetworkReuse.mac(value?.trim())
            ?.takeUnless { it == "ff:ff:ff:ff:ff:ff" }
            ?.uppercase(Locale.ROOT)

    /** 自动模式不以 ACL 缓存限制入站；ACL 地址只用于出站候选排序。 */
    fun acceptsIncoming(explicitTarget: String?, peer: String?): Boolean =
        explicitTarget.isNullOrBlank() || explicitTarget.equals(peer, ignoreCase = true)

    internal fun matchesSelectedBond(explicitTarget: String?, peer: String?, bonded: Boolean): Boolean =
        bonded && !explicitTarget.isNullOrBlank() && explicitTarget.equals(peer, ignoreCase = true)

    /**
     * The ACL hint can prioritize a bonded peer even before its SDP cache is populated.
     * Previously paired cars also get priority, and personal audio/wearable devices are skipped
     * so they cannot occupy the automatic outbound loop.
     */
    internal fun automaticOutgoingCandidates(
        aclHint: String?,
        bonded: List<String>,
        knownCars: Set<String> = emptySet(),
        isLikelyNonCar: (String) -> Boolean = { false },
        hasIap2: (String) -> Boolean,
    ): List<String> {
        val known = knownCars.map { it.trim() }.filter { it.isNotEmpty() }
        fun isKnownCar(address: String): Boolean = known.any { it.equals(address, ignoreCase = true) }
        return bonded
            .sortedBy { address ->
                when {
                    address.equals(aclHint, true) -> 0
                    isKnownCar(address) -> 1
                    else -> 2
                }
            }
            .filter { address ->
                address.equals(aclHint, true) || isKnownCar(address) || (!isLikelyNonCar(address) && hasIap2(address))
            }
    }

    /** 个人穿戴/耳机配件（如 AirPods 也声明 iAP2 UUID，不应占满自动出站循环）。 */
    fun isLikelyPersonalAccessory(name: String?): Boolean {
        val label = name?.trim().orEmpty()
        if (label.isEmpty()) return false
        return PERSONAL_ACCESSORY_KEYWORDS.any { label.contains(it, ignoreCase = true) }
    }

    private val PERSONAL_ACCESSORY_KEYWORDS = listOf(
        "AirPods", "TWS", "Buds", "Earbuds", "FreeBuds", "Enco", "Watch", "Band", "耳机", "手表", "手环",
    )

    /** Automatic ACL wake must also work for previously used or service-identified receivers. */
    fun acceptsAcl(explicitTarget: String?, peer: String, name: String?, knownCar: Boolean, hasIap2: Boolean): Boolean {
        if (!explicitTarget.isNullOrBlank()) return explicitTarget.equals(peer, true)
        return knownCar || hasIap2 || (name != null && listOf("BMW", "MINI", "宝马").any { name.contains(it, true) })
    }
}
