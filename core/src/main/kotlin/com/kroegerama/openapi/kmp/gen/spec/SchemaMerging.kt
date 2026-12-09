package com.kroegerama.openapi.kmp.gen.spec

import io.swagger.v3.oas.models.media.Schema
import java.util.Collections
import java.util.IdentityHashMap

/**
 * Fails generation when this schema is a nullable wrapper with sibling keywords whose single
 * non-null variant is not an object: primitives, enums and arrays cannot be merged into
 * an object with the sibling properties. Schemas without such a variant pass unchanged.
 */
internal fun Schema<*>.requireMergeableVariant(spec: ClassifiedSpec, name: () -> String) {
    val variant = singleNonNullVariant(spec) ?: return
    when (variant.resolveWrappers(spec).getSpecType(spec)) {
        is SpecSchemaType.Primitive,
        SpecSchemaType.Enum,
        SpecSchemaType.Array -> throw IllegalStateException(
            "cannot generate '${name()}': the schema combines a nullable oneOf/anyOf wrapper with sibling keywords, " +
                    "but the remaining variant is not an object and cannot be merged into one"
        )

        else -> Unit
    }
}

/**
 * Collects the effective `required` property names, following the same structure as
 * [resolveProperties]: `$ref` targets, `allOf` members and the single non-null variant of
 * a nullable wrapper. Only one member of a general `anyOf` has to match, so a property is
 * required there only when every non-`null` member requires it.
 */
internal fun Schema<*>.resolveRequired(spec: ClassifiedSpec): Set<String> = resolveRequired(spec, emptySet())

private fun Schema<*>.resolveRequired(spec: ClassifiedSpec, alreadyVisited: Set<Schema<*>>): Set<String> {
    val collected = mutableSetOf<String>()
    val visited: MutableSet<Schema<*>> = Collections.newSetFromMap(IdentityHashMap())
    visited += alreadyVisited

    fun Schema<*>.inner() {
        if (!visited.add(this)) return
        resolveRef(spec)?.let {
            it.inner()
            return
        }
        singleNonNullVariant(spec)?.inner()
        allOf?.forEach { it.inner() }
        required?.let { collected += it }
        if (sealedVariants(spec) == null) {
            anyOf?.filterNot { it.isNullVariant(spec) }?.takeIf { it.size > 1 }
                ?.map { it.resolveRequired(spec, visited) }
                ?.reduce { shared, variant -> shared intersect variant }
                ?.let { collected += it }
        }
    }

    inner()
    return collected
}

/** The value schema of the effective `additionalProperties`. The value types of general `anyOf` variants are merged like their properties. */
internal fun Schema<*>.resolveAdditionalProperties(spec: ClassifiedSpec): Schema<*>? = resolveAdditionalProperties(spec, emptySet())

private fun Schema<*>.resolveAdditionalProperties(spec: ClassifiedSpec, alreadyVisited: Set<Schema<*>>): Schema<*>? {
    val visited: MutableSet<Schema<*>> = Collections.newSetFromMap(IdentityHashMap())
    visited += alreadyVisited

    fun Schema<*>.inner(): Schema<*>? {
        if (!visited.add(this)) return null
        resolveRef(spec)?.let { return it.inner() }
        var inherited: Schema<*>? = singleNonNullVariant(spec)?.inner()
        if (sealedVariants(spec) == null) {
            val variantValues = anyOf.orEmpty().mapNotNull { it.resolveAdditionalProperties(spec, visited) }
            if (variantValues.isNotEmpty()) inherited = mergePropertySchemas(variantValues, spec)
        }
        allOf?.forEach { inherited = it.inner() ?: inherited }
        return additionalPropertiesSchema() ?: inherited
    }

    return inner()
}

/**
 * Collects the effective properties of an object, including those of `$ref` targets, `allOf` members and `anyOf` variants.
 * The variants of a general `anyOf` replace a typed property from outside only if all of them declare the same type, and that type is narrower
 * (or equal without `null`), or unrelated to the type of a property declared before the `anyOf`.
 */
internal fun Schema<*>.resolveProperties(
    spec: ClassifiedSpec,
    ignoreProperties: Set<String>
): Map<String, Schema<*>> = resolveProperties(spec, ignoreProperties, emptySet())

private fun Schema<*>.resolveProperties(
    spec: ClassifiedSpec,
    ignoreProperties: Set<String>,
    alreadyVisited: Set<Int>
): Map<String, Schema<*>> {
    val collectedProperties: MutableMap<String, Schema<*>> = mutableMapOf()
    val visitedSchemas: MutableSet<Int> = alreadyVisited.toMutableSet()
    val pendingAnyOfs = mutableListOf<PendingAnyOf>()

    fun Schema<*>.inner(
        ignoreProperties: Set<String>
    ) {
        val hash = System.identityHashCode(this)
        if (hash in visitedSchemas) return
        visitedSchemas += hash

        val localIgnoreProperties = discriminator?.propertyName?.let { discriminator ->
            ignoreProperties + discriminator
        } ?: ignoreProperties

        resolveRef(spec)?.let {
            it.inner(localIgnoreProperties)
            return
        }
        singleNonNullVariant(spec)?.inner(localIgnoreProperties)
        // sealed variants describe alternative types, not properties of a merged object
        val anyOfVariants = if (sealedVariants(spec) == null) anyOf.orEmpty().filterNot { it.isNullVariant(spec) } else emptyList()
        anyOfVariants.singleOrNull()?.inner(localIgnoreProperties)
        allOf?.forEach { child ->
            child.inner(localIgnoreProperties)
        }
        if (anyOfVariants.size > 1) pendingAnyOfs += PendingAnyOf(anyOfVariants, localIgnoreProperties)

        properties?.filter { (propertyName, _) ->
            propertyName !in localIgnoreProperties
        }?.forEach { (propertyName, propertySchema) ->
            // a redeclaration without type information only annotates the inherited property
            if (propertyName !in collectedProperties || propertySchema.definesType()) {
                collectedProperties[propertyName] = propertySchema
                pendingAnyOfs.forEach { it.declaredAfter += propertyName }
            }
        }
    }

    inner(ignoreProperties)

    // between several anyOfs the last one wins, only types from outside are protected
    val protectedNames = collectedProperties.filterValues { it.definesType() }.keys
    pendingAnyOfs.forEach { pending ->
        val variantProperties = pending.variants.map { it.resolveProperties(spec, pending.ignoreProperties, visitedSchemas) }
        variantProperties.flatMap { it.keys }.distinct().forEach { name ->
            val schemas = variantProperties.mapNotNull { it[name] }
            val replaces = name !in protectedNames || schemas.size == pending.variants.size &&
                    replacesTyped(collectedProperties.getValue(name), schemas, isDeclaredAfter = name in pending.declaredAfter, spec)
            if (replaces) collectedProperties[name] = mergePropertySchemas(schemas, spec)
        }
    }

    return collectedProperties
}

private class PendingAnyOf(val variants: List<Schema<*>>, val ignoreProperties: Set<String>) {
    /** The names of the properties that are declared after the `anyOf` and take precedence over types that are not narrower. */
    val declaredAfter = mutableSetOf<String>()
}

private fun replacesTyped(collected: Schema<*>, schemas: List<Schema<*>>, isDeclaredAfter: Boolean, spec: ClassifiedSpec): Boolean {
    val shared = sharedSchema(schemas.withoutNullOnly(spec), spec)?.takeIf { it.definesType() } ?: return false
    if (TypeComparison(spec).isSameType(collected, shared)) {
        return collected.isNullable(spec, null) && schemas.none { it.isNullable(spec, null) }
    }
    return collected.isWiderThan(shared, spec) || !isDeclaredAfter && !shared.isWiderThan(collected, spec)
}

/** Types without an order, such as two different models, are not wider than each other. */
private fun Schema<*>.isWiderThan(
    other: Schema<*>,
    spec: ClassifiedSpec,
    compared: MutableSet<Pair<Schema<*>, Schema<*>>> = mutableSetOf()
): Boolean {
    val wide = resolveEffectiveSchema(spec)
    val narrow = other.resolveEffectiveSchema(spec)
    if (!compared.add(wide to narrow)) return false
    if (wide.isFreeForm(spec) || narrow.isFreeForm(spec)) return !narrow.isFreeForm(spec)
    val wideType = wide.getSpecType(spec)
    val narrowType = narrow.getSpecType(spec)
    if (wideType == SpecSchemaType.Enum && narrowType == SpecSchemaType.Enum) {
        val wideValues = wide.enum.filterNotNull().toSet()
        val narrowValues = narrow.enum.filterNotNull().toSet()
        return wideValues != narrowValues && wideValues.containsAll(narrowValues)
    }
    if (wideType == SpecSchemaType.Array && narrowType == SpecSchemaType.Array) {
        val narrowItems = narrow.items ?: return false
        return wide.items?.isWiderThan(narrowItems, spec, compared) ?: true
    }
    if (wideType == SpecSchemaType.Map && narrowType == SpecSchemaType.Map) {
        val narrowValues = narrow.additionalPropertiesSchema() ?: return false
        return wide.additionalPropertiesSchema()?.isWiderThan(narrowValues, spec, compared) ?: true
    }
    // widerPrimitiveType() does not cover enums and keeps binary apart from strings
    if (narrowType == SpecSchemaType.Enum || narrowType == SpecSchemaType.Primitive(SpecPrimitiveType.Binary)) {
        return wideType == SpecSchemaType.Primitive(SpecPrimitiveType.String)
    }
    if (wideType !is SpecSchemaType.Primitive || narrowType !is SpecSchemaType.Primitive || wideType == narrowType) return false
    // widerPrimitiveType() widens a float next to an integer to a double
    if (wideType.type == SpecPrimitiveType.Float) return widerPrimitiveType(listOf(narrowType.type)) == SpecPrimitiveType.Int64
    return widerPrimitiveType(listOf(wideType.type, narrowType.type)) == wideType.type
}

private fun Schema<*>.isFreeForm(spec: ClassifiedSpec): Boolean = when (getSpecType(spec)) {
    SpecSchemaType.Raw -> true
    SpecSchemaType.Map -> additionalPropertiesSchema()?.resolveEffectiveSchema(spec)?.getSpecType(spec) == SpecSchemaType.Raw
    else -> false
}

/**
 * The schema of a property that several `anyOf` variants declare, nullable when any of the [schemas] allows `null`.
 * Different types become the common wider primitive type, or non-null raw JSON when there is none.
 */
private fun mergePropertySchemas(schemas: List<Schema<*>>, spec: ClassifiedSpec): Schema<*> {
    val nonNull = schemas.withoutNullOnly(spec)
    val merged = sharedSchema(nonNull, spec)
        ?: widenedSchema(nonNull, spec)
        ?: return RawUnionSchema(nonNull).documentedLike(nonNull.last(), spec)
    val allowsNull = nonNull.size < schemas.size || nonNull.any { it.isNullable(spec, null) }
    return if (allowsNull && !merged.isNullable(spec, null)) merged.asNullable() else merged
}

private fun List<Schema<*>>.withoutNullOnly(spec: ClassifiedSpec): List<Schema<*>> = filterNot { it.isNullOnly(spec) }.ifEmpty { this }

// The last schema that declares the type, or null when the types differ.
private fun sharedSchema(schemas: List<Schema<*>>, spec: ClassifiedSpec): Schema<*>? {
    val (typeless, typed) = schemas.partition { it.typelessValues(spec).isNotEmpty() }
    val last = typed.ifEmpty { typeless }.last()
    val comparison = TypeComparison(spec)
    val sameType = typed.all { comparison.isSameType(it, last) } &&
            typeless.flatMap { it.typelessValues(spec) }.all { last.acceptsValue(it, spec) }
    return last.takeIf { sameType }
}

/** Generates raw JSON for a property that the [variants] type differently. */
internal class RawUnionSchema(val variants: List<Schema<*>>) : Schema<Any>()

private fun Schema<*>.isNullOnly(spec: ClassifiedSpec): Boolean = resolveWrappers(spec).allowsOnlyNull()

// Parsed schemas are shared, so the schema is wrapped instead of changed.
private fun Schema<*>.asNullable(): Schema<*> {
    val wrapped = this
    return Schema<Any>().apply {
        anyOf = listOf(wrapped, Schema<Any>().apply { type = "null" })
        description = wrapped.description
        example = wrapped.example
        examples = wrapped.examples
        deprecated = wrapped.deprecated
    }
}

/**
 * Compares the types generated for two schemas, ignoring documentation and constraints.
 *
 * @param spec the spec that contains the referenced schemas
 * @param path the schemas that are already being classified, which are not the same type as any other schema
 */
internal class TypeComparison(private val spec: ClassifiedSpec, private val path: ClassifiedSpec.Path = spec.emptyPath) {

    // a pair that is already being compared refers back to itself and counts as equal
    private val compared = mutableSetOf<Triple<Schema<*>, Schema<*>, Boolean>>()

    /**
     * Whether both schemas generate the same type. Only nullability below the top level is compared.
     *
     * @param first the schema to compare
     * @param second the schema to compare with
     * @param isMember whether the schemas are `oneOf`, `anyOf` or `allOf` members, whose keywords count even if they generate no class of their own
     */
    fun isSameType(first: Schema<*>, second: Schema<*>, isMember: Boolean = false): Boolean {
        val a = first.resolveWrappers(spec).let { it.sharedCollection(spec, path) ?: it }
        val b = second.resolveWrappers(spec).let { it.sharedCollection(spec, path) ?: it }
        if (a in path || b in path) return false
        if (a.hasSeveralTypes() || b.hasSeveralTypes()) return false
        val type = a.getSpecType(spec, path)
        if (type != b.getSpecType(spec, path)) return false
        val isFirstRef = first.effectiveSchema(spec).`$ref` != null
        val isSecondRef = second.effectiveSchema(spec).`$ref` != null
        // a referenced class or enum is only the same type as itself
        if (type.needsName && (isFirstRef || isSecondRef)) return isFirstRef && isSecondRef && a === b
        if (a === b || !compared.add(Triple(a, b, isMember))) return true
        return when (type) {
            SpecSchemaType.Raw, is SpecSchemaType.Primitive -> true
            SpecSchemaType.Ref -> false
            SpecSchemaType.Enum -> a.enum.filterNotNull().toSet() == b.enum.filterNotNull().toSet()
            SpecSchemaType.Array -> isSameNestedType(a.itemsSchema(), b.itemsSchema())
            SpecSchemaType.Map -> isSameNestedType(a.additionalPropertiesSchema(), b.additionalPropertiesSchema())
            SpecSchemaType.Object, SpecSchemaType.Sealed -> hasSameKeywords(a, b)
        } && (!isMember || hasSameKeywords(a, b))
    }

    fun isSameNestedType(first: Schema<*>?, second: Schema<*>?, required: Boolean? = null, isMember: Boolean = false): Boolean {
        if (first == null || second == null) return first == second
        return first.isNullable(spec, required) == second.isNullable(spec, required) && isSameType(first, second, isMember)
    }

    private fun hasSameKeywords(a: Schema<*>, b: Schema<*>): Boolean {
        val required = a.required.orEmpty().toSet()
        val properties = a.properties.orEmpty()
        val otherProperties = b.properties.orEmpty()
        return required == b.required.orEmpty().toSet() &&
                a.discriminator == b.discriminator &&
                properties.keys == otherProperties.keys &&
                properties.all { (name, property) -> isSameNestedType(property, otherProperties[name], required = name in required) } &&
                isSameNestedType(a.additionalPropertiesSchema(), b.additionalPropertiesSchema()) &&
                hasSameMembers(a.oneOf, b.oneOf) &&
                hasSameMembers(a.anyOf, b.anyOf) &&
                hasSameMembers(a.allOf, b.allOf)
    }

    private fun hasSameMembers(first: List<Schema<*>>?, second: List<Schema<*>>?): Boolean {
        val members = first.orEmpty().filterNot { it.isNullVariant(spec) }
        val otherMembers = second.orEmpty().filterNot { it.isNullVariant(spec) }
        return members.size == otherMembers.size &&
                members.zip(otherMembers).all { (member, other) -> isSameNestedType(member, other, isMember = true) }
    }
}

// The values of a `const` or `enum` that does not declare a type and would generate raw JSON on its own.
private fun Schema<*>.typelessValues(spec: ClassifiedSpec): List<Any> {
    val resolved = resolveEffectiveSchema(spec)
    if (resolved.getSpecType(spec) != SpecSchemaType.Raw) return emptyList()
    return resolved.enum.orEmpty().filterNotNull().ifEmpty { listOfNotNull(resolved.const) }
}

private fun Schema<*>.acceptsValue(value: Any, spec: ClassifiedSpec): Boolean {
    val resolved = resolveEffectiveSchema(spec)
    return when (val type = resolved.getSpecType(spec)) {
        SpecSchemaType.Raw -> true
        SpecSchemaType.Enum -> value in resolved.enum
        is SpecSchemaType.Primitive -> when (type.type) {
            SpecPrimitiveType.Int32 -> value is Int
            SpecPrimitiveType.Float, SpecPrimitiveType.Double -> value is Number
            else -> type.type == value.primitiveType()
        }

        else -> false
    }
}

/**
 * A new schema of the common wider primitive type, documented like the last of the [schemas].
 *
 * @return the schema, or `null` when the [schemas] have no common primitive type
 */
private fun widenedSchema(schemas: List<Schema<*>>, spec: ClassifiedSpec): Schema<*>? {
    val typeName = when (widerPrimitiveType(schemas.flatMap { it.primitiveTypes(spec) ?: return null })) {
        SpecPrimitiveType.String -> "string"
        SpecPrimitiveType.Int64 -> "integer"
        SpecPrimitiveType.Double -> "number"
        else -> return null
    }
    return Schema<Any>().documentedLike(schemas.last(), spec).apply { type = typeName }
}

private fun Schema<Any>.documentedLike(schema: Schema<*>, spec: ClassifiedSpec): Schema<Any> = apply {
    val documented = if (schema.fullDescription() != null) schema else schema.effectiveSchema(spec)
    description = documented.description
    example = documented.example
    examples = documented.examples
    deprecated = schema.deprecated ?: schema.effectiveSchema(spec).deprecated
}

private fun Schema<*>.primitiveTypes(spec: ClassifiedSpec): List<SpecPrimitiveType>? =
    resolveEffectiveSchema(spec).let { it.primitiveTypes(it.getSpecType(spec)) }

private fun Schema<*>.definesType(): Boolean =
    `$ref` != null ||
            type != null ||
            !types.isNullOrEmpty() ||
            !enum.isNullOrEmpty() ||
            items != null ||
            !properties.isNullOrEmpty() ||
            hasAdditionalProperties() ||
            oneOf != null ||
            anyOf != null ||
            allOf != null
