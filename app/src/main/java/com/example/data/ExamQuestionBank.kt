package com.example.data

import com.example.model.ExamQuestion
import com.example.model.ExamSection

object ExamQuestionBank {
    val allQuestions: List<ExamQuestion> by lazy {
        (EnglishQuestions.items +
            MathAndMicrobiologyQuestions.items +
            TechnologyAndEngineeringQuestions.items)
            .sortedBy { it.id }
    }

    fun questionsForSection(section: ExamSection): List<ExamQuestion> {
        return when (section) {
            ExamSection.ALL -> allQuestions
            else -> allQuestions.filter { it.section == section }
        }
    }

    fun countForSection(section: ExamSection): Int = questionsForSection(section).size

    fun selectableSections(): List<ExamSection> = ExamSection.entries
}
