package com.kroegerama.openapi.kmp.gen.companion

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.reflect.KClass

/**
 * Serializer for a `oneOf` or `anyOf` without a discriminator whose variants differ by JSON shape, such as an
 * object or an array of that object. Decoding picks the variant by the shape of the JSON element;
 * encoding delegates to the serializer of the value's variant.
 */
public abstract class ShapeUnionSerializer<T : Any>(
    serialName: String,
    private val objectVariant: Variant<out T>? = null,
    private val arrayVariant: Variant<out T>? = null,
    private val primitiveVariant: Variant<out T>? = null
) : KSerializer<T> {

    /** A variant class of the union and its serializer. */
    public class Variant<V : Any>(
        internal val type: KClass<V>,
        internal val serializer: KSerializer<V>
    )

    final override val descriptor: SerialDescriptor = SerialDescriptor(serialName, JsonElement.serializer().descriptor)

    private val variants = listOfNotNull(objectVariant, arrayVariant, primitiveVariant)

    final override fun serialize(encoder: Encoder, value: T) {
        val variant = variants.firstOrNull { it.type.isInstance(value) }
            ?: throw SerializationException("${value::class} is not a variant of ${descriptor.serialName}")
        @Suppress("UNCHECKED_CAST")
        encoder.encodeSerializableValue(variant.serializer as KSerializer<T>, value)
    }

    /**
     * @throws SerializationException when no variant matches the element's shape, or when [decoder] is not a [JsonDecoder]
     */
    final override fun deserialize(decoder: Decoder): T {
        val input = decoder as? JsonDecoder
            ?: throw SerializationException("${descriptor.serialName} can only be decoded from JSON")
        val element = input.decodeJsonElement()
        val (shape, variant) = when (element) {
            is JsonObject -> "object" to objectVariant
            is JsonArray -> "array" to arrayVariant
            is JsonPrimitive -> "primitive" to primitiveVariant
        }
        variant ?: throw SerializationException("${descriptor.serialName} has no $shape variant")
        return input.json.decodeFromJsonElement(variant.serializer, element)
    }
}
