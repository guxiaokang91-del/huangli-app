package com.example.huangli.domain.model

data class HourPillar(
    val hourLabel: String,
    val timeRange: String,
    val pillar: String,
    val heavenlyStem: String,
    val earthlyBranch: String,
)

data class AuspiciousSpiritMatch(
    val name: String,
    val meaning: String,
    val evidence: String,
    val ruleId: String,
)

data class HourAuspiciousSpirits(
    val hourLabel: String,
    val timeRange: String,
    val pillar: String,
    val spirits: List<AuspiciousSpiritMatch>,
)

data class HourShenshaMetadata(
    val ruleSetId: String,
    val version: String,
    val basis: String,
    val caveat: String,
    val supportedSpiritNames: List<String> = emptyList(),
)

data class HourShenshaResult(
    val matchedHours: List<HourAuspiciousSpirits>,
    val metadata: HourShenshaMetadata,
)
