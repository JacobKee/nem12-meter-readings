package com.assessment.meterreadings.model

import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * One row of the `meter_readings` table: a single interval's consumption for a given NMI.
 *
 * `timestamp` is the *end* of the interval (NEM12 convention - see Nem12Parser),
 * matching the (nmi, timestamp) unique constraint on the table.
 */
data class MeterReading(
    val nmi: String,
    val timestamp: LocalDateTime,
    val consumption: BigDecimal,
)
