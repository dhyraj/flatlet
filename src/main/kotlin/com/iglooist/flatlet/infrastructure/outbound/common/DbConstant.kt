package com.iglooist.flatlet.infrastructure.outbound.common

/**
 * MongoDB collection names, referenced by the `@Document` entities so the mapping
 * is defined in exactly one place. These are the physical collection names in the
 * configured database — renaming them here changes which collection is read.
 */
object DbConstant {
    /** Whole-flat listings (`FlatletEntity` documents). */
    const val FLATLET_COLLECTION_NAME = "flat_let"

    /** Shared-flat (room-in-occupied-flat) listings (`SharedFlatEntity` documents). */
    const val SHARED_FLAT_COLLECTION_NAME = "shared_flat"

    /** Tenant/seeker preference records (`TenantPreferenceEntity` documents). */
    const val TENANT_COLLECTION_NAME = "tenant_preference"
}
