package com.kroegerama.openapi.kmp.gen.spec

import com.kroegerama.openapi.kmp.gen.Constants
import io.swagger.v3.oas.models.media.Schema
import java.util.Collections
import java.util.IdentityHashMap

internal fun Schema<*>.getSpecType(spec: ClassifiedSpec): SpecSchemaType =
    if (isRecursiveCollection(spec)) SpecSchemaType.Raw else getSpecType(spec, spec.emptyPath)

/** The type of this schema. Union variants that refer back to a schema in [path] are left out, because it is already being classified. */
internal fun Schema<*>.getSpecType(spec: ClassifiedSpec, path: ClassifiedSpec.Path): SpecSchemaType {
    if (`$ref` != null) return SpecSchemaType.Ref
    if (hasSeveralTypes() && listOfNotNull(oneOf, anyOf, allOf).isEmpty()) {
        val isNumber = types.all { it == "integer" || it == "number" || it == "null" }
        return if (isNumber) SpecSchemaType.Primitive(SpecPrimitiveType.Double) else SpecSchemaType.Raw
    }
    val resolvedType = resolveType()

    if (resolvedType == "array") return SpecSchemaType.Array
    if (resolvedType == "string" && !enum.isNullOrEmpty()) return SpecSchemaType.Enum

    if (resolvedType in primitiveTypes) {
        val primitiveType = when (resolvedType) {
            "integer" -> when (format) {
                "int32" -> SpecPrimitiveType.Int32
                "int64" -> SpecPrimitiveType.Int64
                "float" -> SpecPrimitiveType.Float // technically not allowed, included to improve compatibility
                "double" -> SpecPrimitiveType.Double // technically not allowed, included to improve compatibility
                "epoch-seconds" -> SpecPrimitiveType.EpochSeconds
                "epoch-millis" -> SpecPrimitiveType.EpochMilliseconds
                else -> SpecPrimitiveType.Int64
            }

            "number" -> when (format) {
                "float" -> SpecPrimitiveType.Float
                "double" -> SpecPrimitiveType.Double
                "int32" -> SpecPrimitiveType.Int32 // technically not allowed, included to improve compatibility
                "int64" -> SpecPrimitiveType.Int64 // technically not allowed, included to improve compatibility
                else -> SpecPrimitiveType.Double
            }

            "string" -> when (format) {
                "binary" -> SpecPrimitiveType.Binary
                "date" -> SpecPrimitiveType.Date
                "time" -> SpecPrimitiveType.Time
                "date-time" -> SpecPrimitiveType.DateTime
                "base64" -> SpecPrimitiveType.Base64
                "byte" -> SpecPrimitiveType.Base64
                "uuid" -> SpecPrimitiveType.UUID
                "duration" -> SpecPrimitiveType.Duration
                else -> if (contentMediaType != null && contentEncoding == null) SpecPrimitiveType.Binary else SpecPrimitiveType.String
            }

            "boolean" -> SpecPrimitiveType.Boolean

            else -> throw IllegalStateException("type $resolvedType in $primitiveTypes, but case is missing")
        }
        return SpecSchemaType.Primitive(
            type = primitiveType
        )
    }

    return when {
        // nullable wrapper with sibling keywords: variant and siblings merge into one object
        singleNonNullVariant(spec) != null -> SpecSchemaType.Object
        sealedVariants(spec) != null -> spec.types.getOrCompute(this, path) { sealedType(spec, path) }
        anyOf.orEmpty().any { !it.isNullVariant(spec) } -> spec.types.getOrCompute(this, path) { anyOfType(spec, path) }
        !allOf.isNullOrEmpty() -> spec.types.getOrCompute(this, path) { allOfPrimitiveType(spec, path) ?: SpecSchemaType.Object }
        !properties.isNullOrEmpty() -> SpecSchemaType.Object
        hasAdditionalProperties() -> SpecSchemaType.Map
        else -> SpecSchemaType.Raw
    }
}

/** Whether this schema generates a class or enum, directly or for the inline elements of an array or map. */
internal fun Schema<*>.needsName(spec: ClassifiedSpec): Boolean {
    val effective = mergedEffectiveSchema(spec)
    val type = effective.getSpecType(spec)
    return effective.elementSchema(type)?.needsName(spec) ?: type.needsName
}

/**
 * The type name that [SpecConverter] gives the inline elements of an array or map.
 *
 * @param spec the spec that contains the referenced schemas
 * @param typeName the type name of the array or map
 * @param name the name of this schema below [typeName], or `null` for the array or map itself
 * @return the name of the innermost elements, or [typeName] when this schema is not an array or map
 */
internal fun Schema<*>.elementTypeName(spec: ClassifiedSpec, typeName: String, name: String? = null): String {
    val effective = mergedEffectiveSchema(spec)
    val element = effective.elementSchema(effective.getSpecType(spec)) ?: return typeName + name.orEmpty()
    return element.elementTypeName(spec, typeName, elementName(name))
}

/** The name of the elements of an array or map named [collectionName], or of a component array or map when it is `null`. */
internal fun elementName(collectionName: String? = null): String = if (collectionName == null) "Items" else collectionName + "Item"

private fun Schema<*>.elementSchema(specType: SpecSchemaType): Schema<*>? = when (specType) {
    SpecSchemaType.Array -> itemsSchema()
    SpecSchemaType.Map -> additionalPropertiesSchema()
    else -> null
}

/** Whether this `anyOf` is merged into an array or map that contains itself through other arrays and maps, which no Kotlin type can express. */
private fun Schema<*>.isRecursiveCollection(spec: ClassifiedSpec): Boolean {
    var collection = sharedCollection(spec, spec.emptyPath) ?: return false
    val visited: MutableSet<Schema<*>> = Collections.newSetFromMap(IdentityHashMap())
    while (true) {
        val element = collection.elementSchema(collection.getSpecType(spec, spec.emptyPath)) ?: return false
        val resolved = element.resolveWrappers(spec, allowUnresolvable = true)
        if (resolved === this) return true
        if (!visited.add(resolved)) return false
        collection = resolved.sharedCollection(spec, spec.emptyPath) ?: resolved
    }
}

/**
 * The type of an `anyOf` without a discriminator: the shared or wider type of primitive variants (string enums count as strings), the shared type
 * of array or map variants, an object when properties or a map are declared and no variant is an array or primitive, or a union told apart by
 * JSON shape when each variant has its own shape. Everything else is raw JSON.
 */
private fun Schema<*>.anyOfType(spec: ClassifiedSpec, path: ClassifiedSpec.Path): SpecSchemaType {
    val variants = resolveVariants(anyOf, spec, path)
    val types = variants.map { it.getSpecType(spec, path + this) }
    primitiveUnionType(variants, types)?.let { return it }
    if (!properties.isNullOrEmpty() || !allOf.isNullOrEmpty()) return SpecSchemaType.Object
    if (sharedCollection(spec, path) != null) return types.first()
    val isObject = SpecSchemaType.Array !in types &&
            types.none { it.isPrimitiveOrEnum() } &&
            variants.none { it.hasSeveralTypes() } &&
            (hasAdditionalProperties() || variants.zip(types).any { (variant, type) -> variant.declaresProperties(type, spec, path + this) })
    if (isObject) return SpecSchemaType.Object
    // a value can only match one variant when the shapes differ, so the anyOf acts as a oneOf; a file can't be a JSON value
    val isShapeUnion = variants.none { it.isFile(spec) } && shapeVariants(spec, path) != null
    return if (isShapeUnion) SpecSchemaType.Sealed else SpecSchemaType.Raw
}

/** Whether this resolved variant is a binary string or an array of them, which multipart requests send as files. */
private fun Schema<*>.isFile(spec: ClassifiedSpec): Boolean {
    if (isBinary()) return true
    if (resolveType() != "array") return false
    return itemsSchema().resolveWrappers(spec, allowUnresolvable = true).isBinary()
}

// Only the declared type and format, so that a check doesn't classify schemas that are being classified.
private fun Schema<*>.isBinary(): Boolean =
    resolveType() == "string" && (format == "binary" || contentMediaType != null && contentEncoding == null)

/**
 * The shared or wider type of primitive union variants, or raw JSON when there is none.
 *
 * @param variants the resolved variants
 * @param types the types of the [variants]
 * @return the type, or `null` when a variant is neither a primitive nor an enum
 */
private fun primitiveUnionType(variants: List<Schema<*>>, types: List<SpecSchemaType>): SpecSchemaType? {
    if (types.isEmpty() || !types.all { it.isPrimitiveOrEnum() }) return null
    if (variants.any { it.hasSeveralTypes() }) return SpecSchemaType.Raw
    types.distinct().singleOrNull()?.takeIf { it is SpecSchemaType.Primitive }?.let { return it }
    val primitiveTypes = variants.zip(types).flatMap { (variant, type) -> variant.primitiveTypes(type) ?: return SpecSchemaType.Raw }
    return widerPrimitiveType(primitiveTypes)?.let { SpecSchemaType.Primitive(it) } ?: SpecSchemaType.Raw
}

/**
 * The most specific type of an `allOf` whose members are all primitives or enums, such as a pattern and a length limit on one string, or `null`
 * when a member declares anything else. Members of different type families, two formats, two enums or a format and an enum make it raw JSON.
 */
private fun Schema<*>.allOfPrimitiveType(spec: ClassifiedSpec, path: ClassifiedSpec.Path): SpecSchemaType? {
    if (!properties.isNullOrEmpty() || hasAdditionalProperties()) return null
    val members = resolveVariants(allOf, spec, path)
    if (members.isEmpty()) return null
    val innerPath = path + this
    val types = members.map { member -> member.getSpecType(spec, innerPath).takeIf { it.isPrimitiveOrEnum() } ?: return null }
    // a member enum becomes its string type, because the allOf can't refer to the class of the enum
    val enums = members.zip(types).filter { (_, type) -> type == SpecSchemaType.Enum }.map { (member, _) -> member.enum.filterNotNull().toSet() }
    if (enums.distinct().size > 1) return SpecSchemaType.Raw
    val primitives = types.map { (it as? SpecSchemaType.Primitive)?.type ?: SpecPrimitiveType.String }
    val narrowest = primitives.firstOrNull { candidate -> primitives.all { it.covers(candidate) } } ?: return SpecSchemaType.Raw
    if (enums.isNotEmpty() && narrowest != SpecPrimitiveType.String) return SpecSchemaType.Raw
    return SpecSchemaType.Primitive(narrowest)
}

/** Whether every value of [narrow] is also a value of this type: a string covers its formats, a number covers integers. */
private fun SpecPrimitiveType.covers(narrow: SpecPrimitiveType): Boolean = this == narrow || when (this) {
    SpecPrimitiveType.String -> narrow in stringFormats
    SpecPrimitiveType.Double -> narrow == SpecPrimitiveType.Float || narrow in integerTypes
    SpecPrimitiveType.Float, SpecPrimitiveType.Int64 -> narrow in integerTypes
    else -> false
}

private val stringFormats = setOf(
    SpecPrimitiveType.Date,
    SpecPrimitiveType.Time,
    SpecPrimitiveType.DateTime,
    SpecPrimitiveType.Duration,
    SpecPrimitiveType.Base64,
    SpecPrimitiveType.UUID,
    SpecPrimitiveType.Binary
)

private val integerTypes = setOf(
    SpecPrimitiveType.Int32,
    SpecPrimitiveType.Int64,
    SpecPrimitiveType.EpochSeconds,
    SpecPrimitiveType.EpochMilliseconds
)

private fun SpecSchemaType.isPrimitiveOrEnum(): Boolean = this is SpecSchemaType.Primitive || this == SpecSchemaType.Enum

/**
 * Merges an `anyOf` whose non-`null` variants all generate the same array or map type into a plain schema of that type.
 *
 * @param spec the spec that contains the referenced schemas
 * @param path the schemas that are already being classified
 * @return the merged schema, or `null` when the variants differ, refer back to this schema or have siblings that shape the type
 */
internal fun Schema<*>.sharedCollection(spec: ClassifiedSpec, path: ClassifiedSpec.Path): Schema<*>? {
    if (`$ref` != null || anyOf.isNullOrEmpty() || sealedVariants(spec) != null || this in path) return null
    if (!properties.isNullOrEmpty() || !allOf.isNullOrEmpty() || hasAdditionalProperties() || items != null) return null
    if (resolveType() in primitiveTypes) return null
    return spec.sharedCollections.getOrCompute(this, path) { mergeCollections(spec, path) }
}

private fun Schema<*>.mergeCollections(spec: ClassifiedSpec, path: ClassifiedSpec.Path): Schema<*>? {
    val variants = resolveVariants(anyOf, spec, path)
    if (variants.any { it.hasSeveralTypes() }) return null
    val innerPath = path + this
    val type = variants.map { it.getSpecType(spec, innerPath) }.distinct().singleOrNull()
    if (type != SpecSchemaType.Array && type != SpecSchemaType.Map) return null
    val elements = variants.map { variant ->
        val collection = variant.sharedCollection(spec, innerPath) ?: variant
        if (type == SpecSchemaType.Array) collection.itemsSchema() else collection.additionalPropertiesSchema() ?: return null
    }
    val element = elements.last()
    val comparison = TypeComparison(spec, innerPath)
    if (!elements.all { comparison.isSameNestedType(it, element) }) return null
    return Schema<Any>().apply {
        if (type == SpecSchemaType.Array) {
            this.type = "array"
            items = element
        } else {
            this.type = "object"
            additionalProperties = element
        }
    }
}

// A variant with only `required` constrains the merged object; an empty schema `{}` allows any value.
// A union told apart by JSON shape is a value class wrapper without properties.
private fun Schema<*>.declaresProperties(specType: SpecSchemaType, spec: ClassifiedSpec, path: ClassifiedSpec.Path): Boolean = when (specType) {
    SpecSchemaType.Object, SpecSchemaType.Ref -> true
    SpecSchemaType.Sealed -> shapeVariants(spec, path) == null
    SpecSchemaType.Raw -> type == null && types.isNullOrEmpty() && !required.isNullOrEmpty()
    else -> false
}

/** Resolves the non-`null` [variants] of this schema, without those that refer back to it or to a schema in [path]. */
private fun Schema<*>.resolveVariants(variants: List<Schema<*>>?, spec: ClassifiedSpec, path: ClassifiedSpec.Path): List<Schema<*>> =
    variants.orEmpty().filterNot { it.isNullVariant(spec) }
        .map { it.resolveWrappers(spec, allowUnresolvable = true) }
        .filterNot { it === this || it in path }

/**
 * The type of a schema with [sealedVariants]. Without a discriminator, a sealed type needs variants with distinct JSON shapes, or only classes
 * with distinct names. Other variants become the shared or wider primitive type or raw JSON.
 */
private fun Schema<*>.sealedType(spec: ClassifiedSpec, path: ClassifiedSpec.Path): SpecSchemaType {
    if (discriminator != null) return SpecSchemaType.Sealed
    val variants = resolveVariants(oneOf, spec, path)
    val types = variants.map { it.getSpecType(spec, path + this) }
    // a reference that can't be resolved fails later, when the sealed type is converted
    // a union told apart by JSON shape is a value class wrapper, which can't take a discriminator
    val haveClasses = variants.zip(types).all { (variant, type) ->
        type == SpecSchemaType.Object || type == SpecSchemaType.Ref ||
                type == SpecSchemaType.Sealed && variant.shapeVariants(spec, path + this) == null
    }
    if (haveClasses && hasNamedVariants(spec) || shapeVariants(spec, path) != null) return SpecSchemaType.Sealed
    return primitiveUnionType(variants, types) ?: SpecSchemaType.Raw
}

private fun Schema<*>.hasNamedVariants(spec: ClassifiedSpec): Boolean {
    val names = unionVariants(spec).map { it.defaultSerialName(spec) ?: return false }
    return names.distinct().size == names.size
}

/**
 * The serial name of a `oneOf` variant without a discriminator: the constant in the default discriminator property, or the name of the
 * referenced schema. An inline variant without a constant has no name.
 */
internal fun Schema<*>.defaultSerialName(spec: ClassifiedSpec): String? =
    constantValue(spec, Constants.DEFAULT_DISCRIMINATOR) ?: effectiveSchema(spec).`$ref`?.substringAfterLast('/')

/**
 * The only string that a property of this schema or its `allOf` members allows.
 *
 * @param spec the spec that contains the referenced schemas
 * @param propertyName the name of the property
 * @param visited the schemas that have already been searched
 * @return the value of the `const` or single-value `enum`, or `null` when the property is missing or allows other values
 */
internal fun Schema<*>.constantValue(
    spec: ClassifiedSpec,
    propertyName: String,
    visited: MutableSet<Schema<*>> = Collections.newSetFromMap(IdentityHashMap())
): String? {
    val resolved = resolveWrappers(spec, allowUnresolvable = true)
    if (!visited.add(resolved)) return null
    val property = resolved.properties?.get(propertyName)?.resolveWrappers(spec, allowUnresolvable = true)
    val value = property?.let { it.const ?: it.enum.orEmpty().filterNotNull().singleOrNull() }
    return value as? String ?: resolved.allOf.orEmpty().firstNotNullOfOrNull { it.constantValue(spec, propertyName, visited) }
}

private fun Schema<*>.unionVariants(spec: ClassifiedSpec): List<Schema<*>> =
    sealedVariants(spec) ?: anyOf.orEmpty().filterNot { it.isNullVariant(spec) }

/**
 * The variants of a `oneOf` or `anyOf` without a discriminator that are told apart by JSON shape, each with the shapes it covers.
 *
 * @param spec the spec that contains the referenced schemas
 * @param path the schemas that are already being classified
 * @return the variants, or `null` with a discriminator, for a schema that is neither a `oneOf` nor an `anyOf` with two or more non-`null` variants,
 * when a shape is unknown or covered by two variants, or when all variants are objects
 */
internal fun Schema<*>.shapeVariants(
    spec: ClassifiedSpec,
    path: ClassifiedSpec.Path = spec.emptyPath
): List<Pair<Set<SpecSchema.ShapeUnion.Shape>, Schema<*>>>? {
    if (discriminator != null) return null
    val unionVariants = sealedVariants(spec) ?: anyOf?.filterNot { it.isNullVariant(spec) }?.takeIf { it.size > 1 }
    val variants = unionVariants?.map { variant ->
        (variant.jsonShapes(spec, path + this) ?: return null) to variant
    } ?: return null
    val shapes = variants.flatMap { it.first }
    if (shapes.distinct().size != shapes.size) return null
    if (shapes.all { it == SpecSchema.ShapeUnion.Shape.Object }) return null
    return variants
}

/**
 * The JSON shapes a value of this schema can take, which are those of all non-`null` variants for a union.
 *
 * @param spec the spec that contains the referenced schemas
 * @param path the schemas that are already being classified
 * @return the shapes, or `null` when a shape is unknown or when the schema refers back to a schema in [path]
 */
private fun Schema<*>.jsonShapes(spec: ClassifiedSpec, path: ClassifiedSpec.Path): Set<SpecSchema.ShapeUnion.Shape>? {
    val resolved = resolveWrappers(spec, allowUnresolvable = true)
    if (resolved in path) return null
    return when (resolved.getSpecType(spec, path)) {
        SpecSchemaType.Array -> setOf(SpecSchema.ShapeUnion.Shape.Array)
        is SpecSchemaType.Primitive, SpecSchemaType.Enum -> setOf(SpecSchema.ShapeUnion.Shape.Primitive)
        // an unresolvable reference counts as an object
        SpecSchemaType.Object, SpecSchemaType.Map, SpecSchemaType.Ref -> setOf(SpecSchema.ShapeUnion.Shape.Object)
        SpecSchemaType.Sealed, SpecSchemaType.Raw -> {
            val variants = resolved.unionVariants(spec)
            if (variants.isEmpty()) return resolved.declaredShapes()
            spec.jsonShapes.getOrCompute(resolved, path) {
                variants.flatMapTo(mutableSetOf()) { it.jsonShapes(spec, path + resolved) ?: return@getOrCompute null }
            }
        }
    }
}

// resolveType() also returns "object" for a schema without a type, which allows any value
private fun Schema<*>.declaredShapes(): Set<SpecSchema.ShapeUnion.Shape>? {
    val declaredTypes = types.orEmpty().filterNot { it == "null" }.ifEmpty { listOfNotNull(type) }
    val shapes = declaredTypes.map {
        when (it) {
            "object" -> SpecSchema.ShapeUnion.Shape.Object
            "array" -> SpecSchema.ShapeUnion.Shape.Array
            in primitiveTypes -> SpecSchema.ShapeUnion.Shape.Primitive
            else -> return null
        }
    }
    return shapes.toSet().ifEmpty { null }
}

/** The [effectiveSchema], with an `anyOf` of variants that share one array or map type merged into a plain schema of that type. */
internal fun Schema<*>.mergedEffectiveSchema(spec: ClassifiedSpec): Schema<*> {
    val effective = effectiveSchema(spec)
    if (effective.isRecursiveCollection(spec)) return effective
    return effective.sharedCollection(spec, spec.emptyPath) ?: effective
}

/** The schema behind all references and wrappers, with an `anyOf` of variants that share one array or map type merged into that type. */
internal fun Schema<*>.resolveEffectiveSchema(spec: ClassifiedSpec): Schema<*> = resolveWrappers(spec).mergedEffectiveSchema(spec)

internal fun Any.primitiveType(): SpecPrimitiveType? = when (this) {
    is String -> SpecPrimitiveType.String
    is Boolean -> SpecPrimitiveType.Boolean
    is Number -> if (toString().toLongOrNull() != null) SpecPrimitiveType.Int64 else SpecPrimitiveType.Double
    else -> null
}

// References have to be resolved before. The parser types an `enum` without a type by its first value, so the other values can have a different type.
internal fun Schema<*>.primitiveTypes(specType: SpecSchemaType): List<SpecPrimitiveType>? {
    if (hasSeveralTypes()) return null
    val values = enum.orEmpty().filterNotNull()
    val typedValues = when (specType) {
        SpecSchemaType.Enum -> if (values.firstOrNull() is String) values else return listOf(SpecPrimitiveType.String)
        is SpecSchemaType.Primitive ->
            if (specType.type == SpecPrimitiveType.Double && format == null && values.isNotEmpty()) values else return listOf(specType.type)

        SpecSchemaType.Raw -> values.ifEmpty { listOf(const ?: return null) }
        else -> return null
    }
    return typedValues.map { it.primitiveType() ?: return null }
}

internal fun widerPrimitiveType(types: List<SpecPrimitiveType>): SpecPrimitiveType? {
    val widened = types.map {
        when (it) {
            SpecPrimitiveType.Int32,
            SpecPrimitiveType.Int64,
            SpecPrimitiveType.EpochSeconds,
            SpecPrimitiveType.EpochMilliseconds -> SpecPrimitiveType.Int64

            SpecPrimitiveType.Float,
            SpecPrimitiveType.Double -> SpecPrimitiveType.Double

            SpecPrimitiveType.String,
            SpecPrimitiveType.Date,
            SpecPrimitiveType.Time,
            SpecPrimitiveType.DateTime,
            SpecPrimitiveType.Duration,
            SpecPrimitiveType.Base64,
            SpecPrimitiveType.UUID -> SpecPrimitiveType.String

            SpecPrimitiveType.Boolean,
            SpecPrimitiveType.Binary -> it
        }
    }.toSet()
    return if (widened == setOf(SpecPrimitiveType.Int64, SpecPrimitiveType.Double)) SpecPrimitiveType.Double else widened.singleOrNull()
}

// getSpecType() only considers one of several types next to oneOf, anyOf or allOf.
internal fun Schema<*>.hasSeveralTypes(): Boolean = types.orEmpty().count { it != "null" } > 1

private fun Schema<*>.resolveType(): String {
    if (type != null) return type
    types?.forEach {
        if (it in allTypes) {
            return it
        }
    }
    // contentEncoding only applies to strings, so it implies the type of a typeless schema
    if (contentEncoding != null) return "string"
    return "object"
}

private val primitiveTypes = setOf(
    "string",
    "integer",
    "number",
    "boolean"
)

private val allTypes = setOf("object", "array") + primitiveTypes
