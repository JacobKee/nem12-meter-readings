package com.assessment.meterreadings.sql

import com.assessment.meterreadings.model.MeterReading
import java.io.Writer
import java.time.format.DateTimeFormatter

private val TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

class InsertStatementWriter(
    private val batchSize: Int = 1000,
) {

    fun write(readings: Sequence<MeterReading>, out: Writer) {
        readings.chunked(batchSize).forEach { batch -> writeBatch(batch, out) }
    }

    private fun writeBatch(batch: List<MeterReading>, out: Writer) {
        if (batch.isEmpty()) return
        out.write("INSERT INTO meter_readings (nmi, timestamp, consumption) VALUES\n")
        batch.forEachIndexed { index, reading ->
            out.write("  ('${reading.nmi}', '${reading.timestamp.format(TIMESTAMP_FORMAT)}', ${reading.consumption})")
            out.write(if (index == batch.lastIndex) "\n" else ",\n")
        }
        out.write("ON CONFLICT (nmi, timestamp) DO NOTHING;\n")
    }
}
