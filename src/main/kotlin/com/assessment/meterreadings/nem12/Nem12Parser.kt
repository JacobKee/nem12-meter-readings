package com.assessment.meterreadings.nem12

import com.assessment.meterreadings.model.MeterReading
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val NEM12_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd")

class Nem12ParseException(message: String) : RuntimeException(message)

object Nem12Parser {

    fun parse(lines: Sequence<String>): Sequence<MeterReading> = sequence {
        var currentRegister: Nem12Register? = null

        for ((index, rawLine) in lines.withIndex()) {
            val lineNumber = index + 1
            val line = rawLine.trim()
            if (line.isEmpty()) continue

            val fields = line.split(",")
            when (fields[0]) {
                "100", "400", "500", "900" -> Unit
                "200" -> currentRegister = parseRegister(fields, lineNumber)
                "300" -> {
                    val register = currentRegister
                        ?: throw Nem12ParseException("300 record at line $lineNumber found before any 200 record")
                    yieldAll(parseIntervalData(fields, register, lineNumber))
                }
                else -> throw Nem12ParseException("Unrecognised NEM12 record type '${fields[0]}' at line $lineNumber")
            }
        }
    }

    private fun parseRegister(fields: List<String>, lineNumber: Int): Nem12Register {
        if (fields.size < 9) {
            throw Nem12ParseException("Malformed 200 record at line $lineNumber: expected at least 9 fields, found ${fields.size}")
        }
        val nmi = fields[1]
        val intervalLength = fields[8].toIntOrNull()
            ?: throw Nem12ParseException("Malformed 200 record at line $lineNumber: interval length '${fields[8]}' is not a number")
        return Nem12Register(nmi = nmi, intervalLengthMinutes = intervalLength)
    }

    private fun parseIntervalData(
        fields: List<String>,
        register: Nem12Register,
        lineNumber: Int,
    ): List<MeterReading> {
        val intervalsPerDay = register.intervalsPerDay
        val expectedFieldCount = 2 + intervalsPerDay + 5
        if (fields.size != expectedFieldCount) {
            throw Nem12ParseException(
                "Malformed 300 record at line $lineNumber for NMI ${register.nmi}: expected " +
                    "$expectedFieldCount fields ($intervalsPerDay intervals at " +
                    "${register.intervalLengthMinutes}-minute resolution) but found ${fields.size}"
            )
        }

        val date = try {
            LocalDate.parse(fields[1], NEM12_DATE_FORMAT)
        } catch (e: Exception) {
            throw Nem12ParseException("Malformed 300 record at line $lineNumber: invalid date '${fields[1]}'")
        }
        val startOfDay = date.atStartOfDay()

        return (0 until intervalsPerDay).map { interval ->
            val rawValue = fields[2 + interval]
            val consumption = rawValue.toBigDecimalOrNull()
                ?: throw Nem12ParseException("Malformed 300 record at line $lineNumber: interval value '$rawValue' is not a number")
            val timestamp = startOfDay.plusMinutes(register.intervalLengthMinutes.toLong() * (interval + 1))
            MeterReading(nmi = register.nmi, timestamp = timestamp, consumption = consumption)
        }
    }
}

private data class Nem12Register(val nmi: String, val intervalLengthMinutes: Int) {
    val intervalsPerDay: Int = 24 * 60 / intervalLengthMinutes
}
