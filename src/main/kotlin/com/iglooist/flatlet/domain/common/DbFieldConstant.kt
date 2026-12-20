package com.iglooist.flatlet.domain.common

/**
 * MongoDB field paths (dot notation) shared by the query helpers in `domain.helpers`.
 *
 * Paths are written against the stored entity documents, whose address is nested under
 * the `address` field. Note that [ADDRESS_LOCALITY] points at `address.famousLocality`:
 * the locality value is expected in the entity field named `famousLocality`, not
 * `locality`, so documents must use that field name to be found by locality searches.
 */
object DbFieldConstant {
    /** Stored city value, e.g. `address.city`. */
    const val ADDRESS_CITY = "address.city"

    /** Stored locality value, i.e. the `address.famousLocality` field of a document. */
    const val ADDRESS_LOCALITY = "address.famousLocality"
}
