package com.aistudio.testbaza.core.domain

import android.content.Context
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

object FunQuizLoader {
    const val FUN_QUIZ_BANK_TITLE = "Suallarla Əylən (1000 Sual)"

    val ASSET_FILES = listOf(
        "fun_quiz/fun_part1_world_az.txt",
        "fun_quiz/fun_part2_science_nature.txt",
        "fun_quiz/fun_part3_logic_riddles.txt",
        "fun_quiz/fun_part4_culture_cinema_sport.txt",
        "fun_quiz/fun_part5_records_lifestyle.txt",
    )

    fun loadFromAssets(context: Context): List<QuizQuestion> {
        val result = ArrayList<QuizQuestion>(1000)
        var nextNumber = 1
        for (assetPath in ASSET_FILES) {
            context.assets.open(assetPath).use { input ->
                val parsed = parseStream(input, startingQuestionNumber = nextNumber)
                result.addAll(parsed)
                nextNumber += parsed.size
            }
        }
        return result
    }

    fun parseStream(
        input: InputStream,
        startingQuestionNumber: Int = 1,
    ): List<QuizQuestion> {
        BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
            return parseLines(reader.lineSequence(), startingQuestionNumber)
        }
    }

    fun parseLines(
        lines: Sequence<String>,
        startingQuestionNumber: Int = 1,
    ): List<QuizQuestion> {
        val questions = mutableListOf<QuizQuestion>()
        var qNumber = startingQuestionNumber
        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue
            val parts = line.split('|').map { it.trim() }
            if (parts.size != 6 || parts.any { it.isEmpty() }) continue
            val category = parts[0]
            val questionText = parts[1]
            val correctText = parts[2]
            val options = listOf(parts[2], parts[3], parts[4], parts[5])
            questions += QuizQuestion(
                rowId = 0L,
                bankId = 0L,
                questionNumber = qNumber++,
                category = category,
                isExam = false,
                questionText = questionText,
                allOptions = options,
                correctText = correctText,
                hasConfirmedKey = true,
                masteryStatus = QuestionMasteryStatus.NEW,
                wrongCount = 0,
                correctStreak = 0,
            )
        }
        return questions
    }
}
