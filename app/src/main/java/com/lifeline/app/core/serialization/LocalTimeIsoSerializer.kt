package com.lifeline.app.core.serialization

import java.time.LocalTime
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.nullable
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/**
 * Serializes [LocalTime] as an ISO-8601 string (e.g. "07:30:00") for JSON columns.
 */
object LocalTimeIsoSerializer : KSerializer<LocalTime> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("java.time.LocalTime", PrimitiveKind.STRING)

    override fun serialize(
        encoder: Encoder,
        value: LocalTime
    ) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): LocalTime = LocalTime.parse(decoder.decodeString())
}

/**
 * Nullable variant used for optional times inside persisted activity details.
 */
@OptIn(ExperimentalSerializationApi::class)
object NullableLocalTimeIsoSerializer : KSerializer<LocalTime?> {
    private val delegate: KSerializer<LocalTime> = LocalTimeIsoSerializer

    override val descriptor: SerialDescriptor = delegate.descriptor.nullable

    override fun serialize(
        encoder: Encoder,
        value: LocalTime?
    ) {
        if (value == null) {
            encoder.encodeNull()
        } else {
            encoder.encodeSerializableValue(delegate, value)
        }
    }

    override fun deserialize(decoder: Decoder): LocalTime? =
        if (decoder.decodeNotNullMark()) {
            decoder.decodeSerializableValue(delegate)
        } else {
            decoder.decodeNull()
            null
        }
}
