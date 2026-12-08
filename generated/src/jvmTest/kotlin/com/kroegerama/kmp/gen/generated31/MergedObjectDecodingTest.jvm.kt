package com.kroegerama.kmp.gen.generated31

import com.kroegerama.kmp.gen.generated31.models.AnyOfBeforeAllOfMember
import com.kroegerama.kmp.gen.generated31.models.AnyOfConflictingProperty
import com.kroegerama.kmp.gen.generated31.models.AnyOfConflictingRedeclaration
import com.kroegerama.kmp.gen.generated31.models.AnyOfConflictingUnions
import com.kroegerama.kmp.gen.generated31.models.AnyOfEqualTypes
import com.kroegerama.kmp.gen.generated31.models.AnyOfEvent
import com.kroegerama.kmp.gen.generated31.models.AnyOfExtendingNarrowedBase
import com.kroegerama.kmp.gen.generated31.models.AnyOfFooEvent
import com.kroegerama.kmp.gen.generated31.models.AnyOfModelRedeclaration
import com.kroegerama.kmp.gen.generated31.models.AnyOfNarrowedRedeclaration
import com.kroegerama.kmp.gen.generated31.models.AnyOfNarrowingLaterProperties
import com.kroegerama.kmp.gen.generated31.models.AnyOfNestedConflicts
import com.kroegerama.kmp.gen.generated31.models.AnyOfNestedNullEnumEntry
import com.kroegerama.kmp.gen.generated31.models.AnyOfNextToAllOf
import com.kroegerama.kmp.gen.generated31.models.AnyOfNullOnlyInOneVariant
import com.kroegerama.kmp.gen.generated31.models.AnyOfNullableInOneVariant
import com.kroegerama.kmp.gen.generated31.models.AnyOfSharedRequired
import com.kroegerama.kmp.gen.generated31.models.AnyOfTwice
import com.kroegerama.kmp.gen.generated31.models.AnyOfUntypedRedeclaration
import com.kroegerama.kmp.gen.generated31.models.AnyOfWidenedTypes
import com.kroegerama.kmp.gen.generated31.models.AnyOfWiderRedeclaration
import com.kroegerama.kmp.gen.generated31.models.CombinedAnyOf
import com.kroegerama.kmp.gen.generated31.models.ConflictingUnionA
import com.kroegerama.kmp.gen.generated31.models.ConflictingUnionB
import com.kroegerama.kmp.gen.generated31.models.ConflictingUnionC
import com.kroegerama.kmp.gen.generated31.models.CyclicCat
import com.kroegerama.kmp.gen.generated31.models.CyclicDog
import com.kroegerama.kmp.gen.generated31.models.CyclicPet
import com.kroegerama.kmp.gen.generated31.models.ExtendedPhoto
import com.kroegerama.kmp.gen.generated31.models.FooData
import com.kroegerama.kmp.gen.generated31.models.GenericData
import com.kroegerama.kmp.gen.generated31.models.MergedNullableMember
import com.kroegerama.kmp.gen.generated31.models.MergedRequiredTest
import com.kroegerama.kmp.gen.generated31.models.NullableExtendedPhoto
import com.kroegerama.kmp.gen.generated31.models.Photo
import com.kroegerama.openapi.kmp.gen.companion.ApiJson
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * Schemas built from allOf/anyOf combinations without a discriminator are flattened into a
 * single class; these tests pin the merged property sets on the wire.
 */
class MergedObjectDecodingTest {

    private val json = ApiJson

    @Test
    fun extendedPhotoDecodesBaseAndSiblingProperties() {
        val decoded = json.decodeFromString<ExtendedPhoto>(
            """{"albumId":1,"id":2,"title":"t","url":"u","thumbnailUrl":"tu","extendedAttr":"extra"}"""
        )
        assertEquals(
            ExtendedPhoto(albumId = 1, id = 2, title = "t", url = "u", thumbnailUrl = "tu", extendedAttr = "extra"),
            decoded,
        )
    }

    @Test
    fun combinedAnyOfDecodesMergedProperties() {
        val decoded = json.decodeFromString<CombinedAnyOf>(
            """{"id":7,"combinedExtraAttr":"extra"}"""
        )
        assertEquals(CombinedAnyOf(id = 7, combinedExtraAttr = "extra"), decoded)
    }

    @Test
    fun mergedNullableMemberDecodesMergedProperties() {
        val decoded = json.decodeFromString<MergedNullableMember>(
            """{"id":7,"mergedAttr":"merged"}"""
        )
        assertEquals(MergedNullableMember(id = 7, mergedAttr = "merged"), decoded)
    }

    @Test
    fun nullableExtendedPhotoDecodesSiblingAttr() {
        val decoded = json.decodeFromString<NullableExtendedPhoto>(
            """{"id":7,"siblingAttr":"sibling"}"""
        )
        assertEquals(NullableExtendedPhoto(id = 7, siblingAttr = "sibling"), decoded)
    }

    @Test
    fun mergedRequiredTestKeepsInnerRequired() {
        val decoded = json.decodeFromString<MergedRequiredTest>(
            """{"innerRequired":"inner","outerAttr":"outer"}"""
        )
        assertEquals(MergedRequiredTest(innerRequired = "inner", outerAttr = "outer"), decoded)
    }

    @Test
    fun anyOfSharedRequiredKeepsRequiredOfEveryVariant() {
        val decoded = json.decodeFromString<AnyOfSharedRequired>("""{"id":"1","b":"2"}""")
        assertEquals(AnyOfSharedRequired(id = "1", b = "2"), decoded)
        assertFailsWith<SerializationException> { json.decodeFromString<AnyOfSharedRequired>("""{"a":"1"}""") }
    }

    @Test
    fun anyOfConflictingPropertyKeepsEitherVariantsValue() {
        assertEquals(
            AnyOfConflictingProperty(value = JsonPrimitive(true)),
            json.decodeFromString<AnyOfConflictingProperty>("""{"value":true}"""),
        )
        assertEquals(
            AnyOfConflictingProperty(value = JsonArray(listOf(JsonPrimitive("a"))), name = "n", kind = "any of"),
            json.decodeFromString<AnyOfConflictingProperty>("""{"value":["a"],"name":"n","kind":"any of"}"""),
        )
        assertEquals(
            AnyOfConflictingProperty(value = JsonPrimitive(true), multipleTypes = JsonArray(listOf(JsonPrimitive("a")))),
            json.decodeFromString<AnyOfConflictingProperty>("""{"value":true,"multipleTypes":["a"]}"""),
        )
    }

    @Test
    fun anyOfNestedConflictsKeepEitherVariantsValue() {
        assertEquals(
            AnyOfNestedConflicts(
                arrayItems = JsonArray(listOf(JsonPrimitive("a"))),
                nullableItems = JsonArray(listOf(JsonNull)),
                mapValues = JsonObject(mapOf("k" to JsonPrimitive("v"))),
                objectProperty = JsonObject(mapOf("x" to JsonPrimitive("s"))),
                objectRequired = JsonObject(emptyMap()),
                union = JsonObject(mapOf("bValue" to JsonPrimitive(1))),
            ),
            json.decodeFromString<AnyOfNestedConflicts>(
                """
                {"arrayItems":["a"],"nullableItems":[null],"mapValues":{"k":"v"},
                "objectProperty":{"x":"s"},"objectRequired":{},"union":{"bValue":1}}
                """
            ),
        )
        assertEquals(
            AnyOfNestedConflicts(
                arrayItems = JsonArray(listOf(JsonPrimitive(1))),
                nullableItems = JsonArray(listOf(JsonPrimitive("a"))),
                mapValues = JsonObject(mapOf("k" to JsonPrimitive(1))),
                objectProperty = JsonObject(mapOf("x" to JsonPrimitive(1))),
                objectRequired = JsonObject(mapOf("x" to JsonPrimitive("s"))),
            ),
            json.decodeFromString<AnyOfNestedConflicts>(
                """{"arrayItems":[1],"nullableItems":["a"],"mapValues":{"k":1},"objectProperty":{"x":1},"objectRequired":{"x":"s"}}"""
            ),
        )
    }

    @Test
    fun modelsOfConflictingUnionsKeepTheirTypeProperty() {
        val union = JsonObject(mapOf("type" to JsonPrimitive("t"), "b" to JsonPrimitive("x")))
        assertEquals(
            AnyOfConflictingUnions(union = union),
            json.decodeFromString<AnyOfConflictingUnions>("""{"union":{"type":"t","b":"x"}}"""),
        )
        assertEquals(ConflictingUnionA(type = "t"), json.decodeFromString<ConflictingUnionA>("""{"type":"t"}"""))
        assertEquals(ConflictingUnionB(type = "t", b = "x"), json.decodeFromJsonElement<ConflictingUnionB>(union))
        assertEquals(ConflictingUnionC(type = "t"), json.decodeFromString<ConflictingUnionC>("""{"type":"t"}"""))
    }

    @Test
    fun anyOfEqualTypesStayTyped() {
        assertEquals(
            AnyOfEqualTypes(
                constrainedArray = listOf("a"),
                documentedItems = listOf("b"),
                refOrInline = "id",
                flag = true,
                jsonValue = JsonObject(mapOf("k" to JsonArray(listOf(JsonPrimitive(1), JsonPrimitive("a"))))),
            ),
            json.decodeFromString<AnyOfEqualTypes>(
                """{"constrainedArray":["a"],"documentedItems":["b"],"refOrInline":"id","flag":true,"jsonValue":{"k":[1,"a"]}}"""
            ),
        )
        assertEquals(
            AnyOfEqualTypes(constrainedArray = emptyList(), flag = false, jsonValue = JsonPrimitive("a")),
            json.decodeFromString<AnyOfEqualTypes>("""{"constrainedArray":[],"flag":false,"jsonValue":"a"}"""),
        )
    }

    @Test
    fun anyOfWidenedTypesKeepEitherVariantsValue() {
        assertEquals(
            AnyOfWidenedTypes(
                stringOrEnum = "free text",
                differentEnums = "a",
                uuidOrString = "123e4567-e89b-12d3-a456-426614174000",
                integerOrInt32 = 3_000_000_000,
                numberOrInteger = 1.5,
                stringOrUntypedEnum = "free text",
                stringOrConst = "free text",
                enumOrConst = "a",
            ),
            json.decodeFromString<AnyOfWidenedTypes>(
                """
                {"stringOrEnum":"free text","differentEnums":"a","uuidOrString":"123e4567-e89b-12d3-a456-426614174000","integerOrInt32":3000000000,
                "numberOrInteger":1.5,"stringOrUntypedEnum":"free text","stringOrConst":"free text","enumOrConst":"a"}
                """
            ),
        )
        assertEquals(
            AnyOfWidenedTypes(
                stringOrEnum = "a",
                differentEnums = "b",
                uuidOrString = "free text",
                integerOrInt32 = 1,
                numberOrInteger = 2.0,
                stringOrUntypedEnum = "a",
                stringOrConst = "b",
                enumOrConst = "b",
            ),
            json.decodeFromString<AnyOfWidenedTypes>(
                """
                {"stringOrEnum":"a","differentEnums":"b","uuidOrString":"free text","integerOrInt32":1,
                "numberOrInteger":2,"stringOrUntypedEnum":"a","stringOrConst":"b","enumOrConst":"b"}
                """
            ),
        )
    }

    @Test
    fun anyOfNullableInOneVariantKeepsNullAndValue() {
        assertEquals(
            AnyOfNullableInOneVariant(string = null, array = null, map = null, model = null, inlineObject = null, enumWithNull = null),
            json.decodeFromString<AnyOfNullableInOneVariant>(
                """{"string":null,"array":null,"map":null,"model":null,"inlineObject":null,"enumWithNull":null}"""
            ),
        )
        assertEquals(
            AnyOfNullableInOneVariant(
                string = "s",
                array = listOf("a"),
                map = mapOf("k" to "v"),
                model = Photo(id = 1),
                inlineObject = AnyOfNullableInOneVariant.InlineObject(x = "x"),
                enumWithNull = AnyOfNullableInOneVariant.EnumWithNull.B,
            ),
            json.decodeFromString<AnyOfNullableInOneVariant>(
                """{"string":"s","array":["a"],"map":{"k":"v"},"model":{"id":1},"inlineObject":{"x":"x"},"enumWithNull":"b"}"""
            ),
        )
        assertEquals(listOf("A", "B"), AnyOfNullableInOneVariant.EnumWithNull.entries.map { it.name })
    }

    @Test
    fun anyOfNestedNullEnumEntryStaysTyped() {
        assertEquals(
            AnyOfNestedNullEnumEntry(nested = AnyOfNestedNullEnumEntry.Nested(value = null)),
            json.decodeFromString<AnyOfNestedNullEnumEntry>("""{"nested":{"value":null}}"""),
        )
        assertEquals(
            AnyOfNestedNullEnumEntry(nested = AnyOfNestedNullEnumEntry.Nested(value = AnyOfNestedNullEnumEntry.Nested.Value.A)),
            json.decodeFromString<AnyOfNestedNullEnumEntry>("""{"nested":{"value":"a"}}"""),
        )
    }

    @Test
    fun anyOfNullOnlyInOneVariantKeepsNullAndValue() {
        assertEquals(
            AnyOfNullOnlyInOneVariant(error = null, errorModel = Photo(id = 1)),
            json.decodeFromString<AnyOfNullOnlyInOneVariant>("""{"error":null,"errorModel":{"id":1}}"""),
        )
        assertEquals(
            AnyOfNullOnlyInOneVariant(error = "e", errorModel = null),
            json.decodeFromString<AnyOfNullOnlyInOneVariant>("""{"error":"e","errorModel":null}"""),
        )
    }

    @Test
    fun cyclicAnyOfDecodesMergedProperties() {
        assertEquals(
            CyclicPet(name = "n", meow = "m", bark = "b"),
            json.decodeFromString<CyclicPet>("""{"name":"n","meow":"m","bark":"b"}"""),
        )
        assertEquals(CyclicCat(name = "n", meow = "m"), json.decodeFromString<CyclicCat>("""{"name":"n","meow":"m"}"""))
        assertEquals(CyclicDog(name = "n", bark = "b"), json.decodeFromString<CyclicDog>("""{"name":"n","bark":"b"}"""))
        assertFailsWith<SerializationException> { json.decodeFromString<CyclicPet>("""{"meow":"m"}""") }
    }

    @Test
    fun anyOfRedeclarationKeepsInheritedType() {
        assertEquals(
            AnyOfUntypedRedeclaration(kind = "a", id = "1"),
            json.decodeFromString<AnyOfUntypedRedeclaration>("""{"kind":"a","id":"1"}"""),
        )
        assertEquals(
            AnyOfConflictingRedeclaration(kind = "b", id = "1"),
            json.decodeFromString<AnyOfConflictingRedeclaration>("""{"kind":"b","id":"1"}"""),
        )
    }

    @Test
    fun anyOfRedeclarationSharedByAllVariantsReplacesInheritedType() {
        assertEquals(
            AnyOfNarrowedRedeclaration(data = FooData(foo = "f"), a = "1"),
            json.decodeFromString<AnyOfNarrowedRedeclaration>("""{"data":{"foo":"f"},"a":"1"}"""),
        )
        assertEquals(
            AnyOfModelRedeclaration(data = FooData(foo = "f"), b = "2"),
            json.decodeFromString<AnyOfModelRedeclaration>("""{"data":{"foo":"f"},"b":"2"}"""),
        )
    }

    @Test
    fun anyOfVariantsExtendingTheBaseKeepNarrowedType() {
        assertEquals(
            AnyOfExtendingNarrowedBase(kind = AnyOfExtendingNarrowedBase.Kind.FOO, a = "1"),
            json.decodeFromString<AnyOfExtendingNarrowedBase>("""{"kind":"foo","a":"1"}"""),
        )
        assertEquals(
            AnyOfNextToAllOf(data = FooData(foo = "f"), a = "1"),
            json.decodeFromString<AnyOfNextToAllOf>("""{"data":{"foo":"f"},"a":"1"}"""),
        )
        assertEquals(
            AnyOfBeforeAllOfMember(data = FooData(foo = "f"), b = "2"),
            json.decodeFromString<AnyOfBeforeAllOfMember>("""{"data":{"foo":"f"},"b":"2"}"""),
        )
    }

    @Test
    fun propertiesRedeclaredAfterInheritedAnyOfKeepTheirType() {
        assertEquals(
            AnyOfEvent(kind = "any", data = GenericData(generic = "g"), b = "2"),
            json.decodeFromString<AnyOfEvent>("""{"kind":"any","data":{"generic":"g"},"b":"2"}"""),
        )
        assertEquals(
            AnyOfFooEvent(kind = AnyOfFooEvent.Kind.FOO, data = FooData(foo = "f"), a = "1"),
            json.decodeFromString<AnyOfFooEvent>("""{"kind":"foo","data":{"foo":"f"},"a":"1"}"""),
        )
    }

    @Test
    fun anyOfWiderRedeclarationKeepsInheritedTypes() {
        assertEquals(
            AnyOfWiderRedeclaration(
                id = "1",
                amount = 3_000_000_001,
                models = listOf(FooData(foo = "f")),
                enums = listOf(AnyOfWiderRedeclaration.EnumsItem.B),
            ),
            json.decodeFromString<AnyOfWiderRedeclaration>("""{"id":"1","amount":3000000001,"models":[{"foo":"f"}],"enums":["b"]}"""),
        )
        assertFailsWith<SerializationException> { json.decodeFromString<AnyOfWiderRedeclaration>("""{"id":null}""") }
    }

    @Test
    fun anyOfVariantsNarrowPropertiesDeclaredAfterTheAnyOf() {
        assertEquals(
            AnyOfNarrowingLaterProperties(name = "n", models = listOf(FooData(foo = "f"))),
            json.decodeFromString<AnyOfNarrowingLaterProperties>("""{"name":"n","models":[{"foo":"f"}]}"""),
        )
        assertFailsWith<SerializationException> { json.decodeFromString<AnyOfNarrowingLaterProperties>("""{"name":null}""") }
    }

    @Test
    fun lastOfTwoAnyOfsDeterminesTheType() {
        assertEquals(
            AnyOfTwice(value = "free text", a = "1", b = "2"),
            json.decodeFromString<AnyOfTwice>("""{"value":"free text","a":"1","b":"2"}"""),
        )
    }
}
