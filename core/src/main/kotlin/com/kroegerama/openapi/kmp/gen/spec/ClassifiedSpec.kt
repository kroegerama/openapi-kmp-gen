package com.kroegerama.openapi.kmp.gen.spec

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.media.Schema
import java.util.BitSet
import java.util.IdentityHashMap

/** Looks up and classifies the schemas of a spec. The results are cached, so a new instance is needed after the spec has changed. */
internal class ClassifiedSpec(val openAPI: OpenAPI) {

    val types = PathCache<SpecSchemaType>()
    val sharedCollections = PathCache<Schema<*>?>()
    val jsonShapes = PathCache<Set<SpecSchema.ShapeUnion.Shape>?>()

    val emptyPath = Path(BitSet())

    private val unionIndexes = IdentityHashMap<Schema<*>, Int>()

    /** The unions that the running computation has looked up in its path. */
    private var checkedUnions = BitSet()

    fun findSchema(ref: String): Schema<*>? = openAPI.components?.schemas?.get(ref.substringAfterLast('/'))

    /** The `oneOf`, `anyOf` and `allOf` schemas that are already being classified. */
    inner class Path(private val unions: BitSet) {

        operator fun plus(union: Schema<*>): Path = Path(unions.copy().apply { set(indexOf(union)) })

        operator fun contains(schema: Schema<*>): Boolean {
            if (schema.oneOf == null && schema.anyOf == null && schema.allOf == null) return false
            val index = indexOf(schema)
            checkedUnions.set(index)
            return unions[index]
        }

        fun intersect(other: BitSet): BitSet = unions.copy().apply { and(other) }

        private fun indexOf(union: Schema<*>): Int = unionIndexes.getOrPut(union) { unionIndexes.size }
    }

    /** Results by schema. A result is only valid for paths that contain the same of the unions that were looked up to compute it. */
    inner class PathCache<T> {

        private val results = IdentityHashMap<Schema<*>, MutableMap<BitSet, MutableMap<BitSet, T>>>()

        fun getOrCompute(schema: Schema<*>, path: Path, compute: () -> T): T {
            val schemaResults = results.getOrPut(schema, ::mutableMapOf)
            schemaResults.forEach { (checked, resultsByUnions) ->
                val unions = path.intersect(checked)
                if (unions in resultsByUnions) {
                    checkedUnions.or(checked)
                    return resultsByUnions.getValue(unions)
                }
            }
            val outerCheckedUnions = checkedUnions
            val checked = BitSet()
            checkedUnions = checked
            try {
                val result = compute()
                schemaResults.getOrPut(checked, ::mutableMapOf)[path.intersect(checked)] = result
                return result
            } finally {
                outerCheckedUnions.or(checked)
                checkedUnions = outerCheckedUnions
            }
        }
    }
}

private fun BitSet.copy(): BitSet = clone() as BitSet
