package com.example

import com.example.data.AnatomyRepository
import com.example.data.QuizCategory
import com.example.data.QuizMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizBankUnitTest {

    @Test
    fun eachTopicHasAtLeast100UniqueClassicQuestions() {
        val coreCategories = listOf(
            QuizCategory.BONE_NAMES,
            QuizCategory.ORGAN_LOCATION,
            QuizCategory.ORGAN_FUNCTIONS
        )
        for (cat in coreCategories) {
            val count = AnatomyRepository.quizCountFor(cat, QuizMode.CLASSIC)
            println("CLASSIC $cat count = $count")
            assertTrue("Expected >= 100 classic questions for $cat, got $count", count >= 100)
        }
        val allCount = AnatomyRepository.quizCountFor(QuizCategory.ALL, QuizMode.CLASSIC)
        println("CLASSIC ALL count = $allCount")
        assertTrue("Expected >= 300 total classic questions, got $allCount", allCount >= 300)
    }

    @Test
    fun classicQuestionsHaveFourDistinctOptionsAndValidIndex() {
        val classic = AnatomyRepository.allQuizQuestions.filter { it.mode == QuizMode.CLASSIC }
        assertTrue(classic.isNotEmpty())
        for (q in classic) {
            assertEquals("Expected 4 options for ${q.id}", 4, q.options.size)
            assertEquals("Duplicate options in ${q.id}: ${q.options}", 4, q.options.map { it.trim().lowercase() }.distinct().size)
            assertTrue("Invalid correctOptionIndex in ${q.id}", q.correctOptionIndex in 0..3)
            assertTrue("Empty prompt in ${q.id}", q.prompt.isNotBlank())
        }
    }

    @Test
    fun findIn3DQuestionsReferenceRealParts() {
        val find3d = AnatomyRepository.allQuizQuestions.filter { it.mode == QuizMode.FIND_IN_3D }
        println("FIND_IN_3D total = ${find3d.size}")
        assertTrue("Expected >= 55 3D find questions, got ${find3d.size}", find3d.size >= 55)
        for (q in find3d) {
            assertNotNull("Missing targetPartId in ${q.id}", q.targetPartId)
            assertNotNull("Unknown targetPartId '${q.targetPartId}' in ${q.id}", AnatomyRepository.findPart(q.targetPartId))
        }
    }

    @Test
    fun allBonesCoveredInFind3DAndTypeLatin() {
        val boneIds = AnatomyRepository.parts
            .filter { it.category == com.example.data.AnatomyCategory.BONE }
            .map { it.id }
            .toSet()
        val find3dBoneIds = AnatomyRepository.allQuizQuestions
            .filter { it.mode == QuizMode.FIND_IN_3D && it.category == QuizCategory.BONE_NAMES }
            .mapNotNull { it.targetPartId }
            .toSet()
        val typeLatin = AnatomyRepository.allQuizQuestions.filter { it.mode == QuizMode.TYPE_LATIN }
        val typeLatinBoneIds = typeLatin.mapNotNull { it.targetPartId }.toSet()

        println("BONES=${boneIds.size} FIND_3D_BONES=${find3dBoneIds.size} TYPE_LATIN_TOTAL=${typeLatin.size} TYPE_LATIN_BONES=${typeLatinBoneIds.size}")
        val missing3D = boneIds - find3dBoneIds
        val missingLat = boneIds - typeLatinBoneIds
        assertTrue("Missing bones in FIND_IN_3D: $missing3D", missing3D.isEmpty())
        assertTrue("Missing bones in TYPE_LATIN: $missingLat", missingLat.isEmpty())
        for (q in typeLatin) {
            assertTrue("Blank canonicalLatinAnswer in ${q.id}", q.canonicalLatinAnswer.isNotBlank())
            assertTrue("Empty acceptedLatinAnswers in ${q.id}", q.acceptedLatinAnswers.isNotEmpty())
        }
    }
}
