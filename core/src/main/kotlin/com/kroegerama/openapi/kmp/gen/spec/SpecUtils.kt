package com.kroegerama.openapi.kmp.gen.spec

import com.kroegerama.openapi.kmp.gen.Constants
import com.kroegerama.openapi.kmp.gen.asBaseUrl
import com.kroegerama.openapi.kmp.gen.language.asTypeName
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.Operation
import io.swagger.v3.oas.models.media.Schema
import io.swagger.v3.oas.models.parameters.Parameter
import io.swagger.v3.oas.models.parameters.RequestBody
import io.swagger.v3.oas.models.responses.ApiResponse
import io.swagger.v3.oas.models.servers.Server
import java.util.Collections
import java.util.IdentityHashMap

fun Schema<*>.hasAdditionalProperties(): Boolean = additionalPropertiesSchema() != null

fun Schema<*>.additionalPropertiesSchema(): Schema<*>? = when (val value = additionalProperties) {
    true -> Schema<Any>()
    is Schema<*> -> when (value.booleanSchemaValue) {
        false -> null
        else -> value
    }

    else -> null
}

/** The `items` of an array, or an untyped schema when they are missing. */
internal fun Schema<*>.itemsSchema(): Schema<*> = items ?: Schema<Any>()

/**
 * The variants that form a sealed type: the non-`null` `oneOf` variants, or the non-`null` `anyOf`
 * variants when a discriminator is present. A discriminated `anyOf` selects exactly one variant,
 * so it maps to a sealed type like `oneOf`. Returns `null` when the schema does not describe a sealed type.
 */
internal fun Schema<*>.sealedVariants(spec: ClassifiedSpec): List<Schema<*>>? {
    oneOf?.filterNot { it.isNullVariant(spec) }?.takeIf { it.isNotEmpty() }?.let { return it }
    if (discriminator == null) return null
    return anyOf?.filterNot { it.isNullVariant(spec) }?.takeIf { it.isNotEmpty() }
}

/**
 * Unwraps composition wrappers that do not describe a type of their own: `oneOf`/`anyOf`
 * with a single non-`null` variant, and `allOf` with a single `$ref`. Sibling keywords that
 * shape the type (`properties`, `additionalProperties`, `enum`, other combinators) prevent
 * unwrapping. Returns the innermost wrapped schema, or this schema if it is not a wrapper.
 * Nullability of removed `null` variants is not carried over; use [isNullable] to detect it.
 */
internal tailrec fun Schema<*>.effectiveSchema(spec: ClassifiedSpec): Schema<*> {
    val wrapped = wrappedSchema(spec) ?: return this
    return wrapped.effectiveSchema(spec)
}

private fun Schema<*>.wrappedSchema(spec: ClassifiedSpec): Schema<*>? {
    if (`$ref` != null) return null
    if (!properties.isNullOrEmpty()) return null
    if (hasAdditionalProperties()) return null
    if (!enum.isNullOrEmpty()) return null
    if (listOfNotNull(oneOf, anyOf, allOf).size != 1) return null
    allOf?.let { members ->
        return members.singleOrNull()?.takeIf { it.`$ref` != null }
    }
    return singleNonNullVariant(spec)
}

/**
 * The single `oneOf`/`anyOf` variant remaining after removing variants that only allow `null`,
 * or `null` if the variants do not have that shape. Sibling keywords are ignored.
 */
internal fun Schema<*>.singleNonNullVariant(spec: ClassifiedSpec): Schema<*>? {
    val variants = oneOf ?: anyOf ?: return null
    val nonNullVariants = variants.filterNot { it.isNullVariant(spec) }
    if (nonNullVariants.size == variants.size) return null
    return nonNullVariants.singleOrNull()
}

/**
 * The schema behind all references and wrappers.
 *
 * @param spec the spec that contains the referenced schemas
 * @param allowUnresolvable whether to return a reference that can't be resolved instead of failing
 */
internal fun Schema<*>.resolveWrappers(spec: ClassifiedSpec, allowUnresolvable: Boolean = false): Schema<*> {
    val visited: MutableSet<Schema<*>> = Collections.newSetFromMap(IdentityHashMap())
    var resolved = effectiveSchema(spec)
    while (resolved.`$ref` != null && visited.add(resolved)) {
        if (allowUnresolvable && spec.findSchema(resolved.`$ref`) == null) break
        resolved = (resolved.resolveRef(spec) ?: break).effectiveSchema(spec)
    }
    return resolved
}

/**
 * Whether a value described by this schema may be `null`. An explicit `nullable` attribute wins, otherwise `null` in the type list
 * or `enum`, a nullable `oneOf`/`anyOf` variant or only nullable `allOf` members make it nullable, directly or in a referenced/wrapped schema.
 *
 * @param spec the spec that contains the referenced schemas
 * @param required whether the value is required, `false` makes it nullable unless `nullable` is set explicitly
 */
internal fun Schema<*>.isNullable(spec: ClassifiedSpec, required: Boolean?): Boolean {
    nullable?.let { return it }
    if (isIntrinsicallyNullable(spec)) return true
    if (required != null) return !required
    return false
}

private fun Schema<*>.isIntrinsicallyNullable(spec: ClassifiedSpec): Boolean {
    // a schema that is still being evaluated counts as non-nullable, which ends reference cycles
    val results: MutableMap<Schema<*>, Boolean> = IdentityHashMap()

    fun Schema<*>.inner(): Boolean {
        results[this]?.let { return it }
        results[this] = false
        val result = when {
            nullable == true || isNullType() || types?.contains("null") == true -> true
            enum.orEmpty().any { it == null } -> true
            oneOf.orEmpty().any { it.inner() } || anyOf.orEmpty().any { it.inner() } -> true
            type == null && types.isNullOrEmpty() && !allOf.isNullOrEmpty() && allOf.all { it.inner() } -> true
            else -> (resolveRef(spec) ?: effectiveSchema(spec)).inner()
        }
        results[this] = result
        return result
    }

    return inner()
}

fun Schema<*>.isNullType(): Boolean =
    `$ref` == null && (type == "null" || types?.singleOrNull() == "null")

/** Whether this `oneOf` or `anyOf` variant only allows `null`, directly or through references. */
internal fun Schema<*>.isNullVariant(spec: ClassifiedSpec): Boolean {
    val visited: MutableSet<Schema<*>> = Collections.newSetFromMap(IdentityHashMap())
    var resolved = this
    while (visited.add(resolved)) {
        if (resolved.allowsOnlyNull()) return true
        // effectiveSchema() can't be used here, because it needs this check for the variants of nested unions
        val ref = resolved.`$ref` ?: resolved.allOf?.singleOrNull()?.`$ref` ?: return false
        resolved = spec.findSchema(ref) ?: return false
    }
    return false
}

// References have to be resolved before.
internal fun Schema<*>.allowsOnlyNull(): Boolean = isNullType() || !enum.isNullOrEmpty() && enum.all { it == null }

fun Schema<*>.fullDescription() = listOfNotNull(
    description,
    example?.let { "Example: $it" },
    examples?.joinToString("\n\t", prefix = "Examples:\n\t") { it.toString() }
).joinToString("\n").ifBlank { null }

fun String.refAsTypeNames() =
    removePrefix("#/components/schemas/").split('/').map { it.asTypeName() }

internal fun Schema<*>.resolveRef(
    spec: ClassifiedSpec
): Schema<*>? {
    val ref = spec.findSchema(`$ref` ?: return null)
    require(ref != null) { "cannot resolve schema ref '$`$ref`'" }
    return ref
}

fun Parameter.resolveRef(
    spec: OpenAPI
): Parameter? {
    val name = `$ref`?.substringAfterLast('/') ?: return null
    val ref = spec.components?.parameters?.get(name)
    require(ref != null) { "cannot resolve parameter ref '$`$ref`'" }
    return ref
}

fun RequestBody.resolveRef(
    spec: OpenAPI
): RequestBody? {
    val name = `$ref`?.substringAfterLast('/') ?: return null
    val ref = spec.components?.requestBodies?.get(name)
    require(ref != null) { "cannot resolve requestBody ref '$`$ref`'" }
    return ref
}

fun ApiResponse.resolveRef(
    spec: OpenAPI
): ApiResponse? {
    val name = `$ref`?.substringAfterLast('/') ?: return null
    val ref = spec.components?.responses?.get(name)
    require(ref != null) { "cannot resolve response ref '$`$ref`'" }
    return ref
}

fun Operation.resolveTags() = tags.orEmpty().ifEmpty { listOf(Constants.FALLBACK_TAG) }

private val pathParamRegex = """[{](\S+?)[}]""".toRegex()

fun Server.asBaseUrl(): String {
    val resolvedUrl = url.orEmpty().replace(pathParamRegex) { r ->
        val key = r.groupValues[1]
        variables?.get(key)?.run {
            default ?: enum?.firstOrNull()
        } ?: r.value
    }
    return resolvedUrl.asBaseUrl()
}
