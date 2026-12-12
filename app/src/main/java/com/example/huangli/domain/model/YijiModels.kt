package com.example.huangli.domain.model

enum class YijiVerdict {
    SUITABLE,
    AVOID,
}

data class RuleEvidence(
    val ruleId: String,
    val explanation: String,
    val source: String,
    val priority: Int,
)

data class YijiDecision(
    val displayName: String,
    val verdict: YijiVerdict,
    val evidence: RuleEvidence,
    val meaning: String = YijiTermGlossary.meaningOf(displayName),
)

data class YijiRuleMetadata(
    val ruleSetId: String,
    val providerName: String,
    val version: String,
    val sourceUrl: String,
    val lookupKey: String,
    val method: String,
    val conflictPolicy: String,
    val caveat: String,
)

data class YijiResult(
    val decisions: List<YijiDecision>,
    val metadata: YijiRuleMetadata,
) {
    val suitable: List<String>
        get() = decisions
            .filter { it.verdict == YijiVerdict.SUITABLE }
            .map(YijiDecision::displayName)
            .ifEmpty { listOf("无") }

    val avoid: List<String>
        get() = decisions
            .filter { it.verdict == YijiVerdict.AVOID }
            .map(YijiDecision::displayName)
            .ifEmpty { listOf("无") }
}
