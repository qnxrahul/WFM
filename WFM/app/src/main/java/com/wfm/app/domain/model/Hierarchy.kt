package com.wfm.app.domain.model

/**
 * UGVCL Complete Hierarchy:
 * Company → Zone → Circle → Division → Sub-division → Section → Substation → Feeder → DT → Consumer
 */
data class HierarchyNode(
    val id: String,
    val name: String,
    val level: HierarchyLevel,
    val parentId: String?,
    val code: String? = null
)

enum class HierarchyLevel {
    COMPANY,
    ZONE,
    CIRCLE,      // NEW
    DIVISION,
    SUBDIVISION,
    SECTION,     // NEW
    SUBSTATION,
    FEEDER,
    DT,
    CONSUMER
}

data class FullHierarchyPath(
    val zone: String,
    val circle: String,
    val division: String,
    val subdivision: String,
    val section: String,
    val substation: String,
    val feeder: String,
    val dt: String
)

data class HierarchyFilter(
    val zone: String? = null,
    val circle: String? = null,
    val division: String? = null,
    val subdivision: String? = null,
    val section: String? = null,
    val substation: String? = null,
    val feeder: String? = null,
    val dt: String? = null
)
