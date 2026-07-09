package com.assessment.meterreadings

import com.assessment.meterreadings.nem12.Nem12ParseException
import com.assessment.meterreadings.nem12.Nem12Parser
import com.assessment.meterreadings.sql.InsertStatementWriter
import java.io.File
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    if (args.size !in 2..3) {
        System.err.println("Usage: nem12-meter-readings <input-file> <output-file> [batch-size]")
        exitProcess(1)
    }

    val inputFile = File(args[0])
    val outputFile = File(args[1])
    val batchSize = args.getOrNull(2)?.toIntOrNull() ?: 1000

    if (!inputFile.exists()) {
        System.err.println("Input file not found: ${inputFile.path}")
        exitProcess(1)
    }

    try {
        inputFile.bufferedReader().useLines { lines ->
            outputFile.bufferedWriter().use { out ->
                InsertStatementWriter(batchSize).write(Nem12Parser.parse(lines), out)
            }
        }
    } catch (e: Nem12ParseException) {
        System.err.println("Failed to parse ${inputFile.path}: ${e.message}")
        exitProcess(1)
    }

    println("Wrote INSERT statements to ${outputFile.absolutePath}")
}
