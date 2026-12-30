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
            QuizCategory.ORGAN_FUNCTIONS,
            QuizCategory.NEURO_MUSCLES_TISSUES,
            QuizCategory.MICROBIOLOGY,
            QuizCategory.VIROLOGY_GENETICS,
            QuizCategory.IMMUNOLOGY
        )
        for (cat in coreCategories) {
            val count = AnatomyRepository.quizCountFor(cat, QuizMode.CLASSIC)
            println("CLASSIC $cat count = $count")
            assertTrue("Expected >= 100 classic questions for $cat, got $count", count >= 100)
        }
        val allCount = AnatomyRepository.quizCountFor(QuizCategory.ALL, QuizMode.CLASSIC)
        println("CLASSIC ALL count = $allCount")
        assertTrue("Expected >= 900 total classic questions, got $allCount", allCount >= 900)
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
        assertTrue("Expected >= 220 3D find questions (all 206 bones + organs/cells), got ${find3d.size}", find3d.size >= 220)
        for (q in find3d) {
            assertNotNull("Missing targetPartId in ${q.id}", q.targetPartId)
            assertNotNull("Unknown targetPartId '${q.targetPartId}' in ${q.id}", AnatomyRepository.findPart(q.targetPartId))
        }
    }

    @Test
    fun all206BonesCoveredInSceneFind3DAndTypeLatin() {
        val full206 = com.example.data.Full206BonesData.all206Bones
        val full206Ids = full206.map { it.id }.toSet()
        println("FULL_206_COUNT=${full206.size}")
        assertEquals("Expected exactly 206 individual human bones", 206, full206.size)
        assertEquals("Duplicate IDs in Full206BonesData", 206, full206Ids.size)

        // Verify ALL 206 individual bones exist as distinct ScenePart IDs in the 3D skeleton builders
        val sceneIds = com.example.gl.AnatomySceneBuilder.all206SkeletonSceneIds
        println("SCENE_206_COUNT=${sceneIds.size} UNIQUE=${sceneIds.toSet().size}")
        assertEquals("Expected exactly 206 ScenePart bone IDs in 3D skeleton", 206, sceneIds.size)
        assertEquals("Duplicate ScenePart bone IDs in 3D skeleton", 206, sceneIds.toSet().size)
        assertEquals("Mismatch between 3D skeleton ScenePart IDs and Full206BonesData", full206Ids, sceneIds.toSet())

        // Verify every single one of the 206 individual bone IDs resolves via AnatomyRepository.findPart()
        for (id in full206Ids) {
            val part = AnatomyRepository.findPart(id)
            assertNotNull("AnatomyRepository.findPart($id) returned null", part)
            assertEquals("Expected boneCount == 1 for individual bone $id", 1, part!!.boneCount)
        }

        // Verify ALL 206 individual bone IDs are directly targeted in FIND_IN_3D and TYPE_LATIN
        val find3dBoneQuestions = AnatomyRepository.allQuizQuestions
            .filter { it.mode == QuizMode.FIND_IN_3D && it.category == QuizCategory.BONE_NAMES }
        val find3dBoneIds = find3dBoneQuestions.mapNotNull { it.targetPartId }.toSet()

        val typeLatin = AnatomyRepository.allQuizQuestions.filter { it.mode == QuizMode.TYPE_LATIN }
        val typeLatinBoneIds = typeLatin.mapNotNull { it.targetPartId }.toSet()

        println("FIND_3D_BONE_Q=${find3dBoneQuestions.size} FIND_3D_BONES=${find3dBoneIds.size} TYPE_LATIN_TOTAL=${typeLatin.size} TYPE_LATIN_BONES=${typeLatinBoneIds.size}")
        assertTrue("Expected >= 206 FIND_IN_3D bone questions, got ${find3dBoneQuestions.size}", find3dBoneQuestions.size >= 206)
        assertTrue("Expected >= 206 TYPE_LATIN questions, got ${typeLatin.size}", typeLatin.size >= 206)

        val missing3D = full206Ids - find3dBoneIds
        val missingLat = full206Ids - typeLatinBoneIds
        assertTrue("Missing individual bones in FIND_IN_3D: $missing3D", missing3D.isEmpty())
        assertTrue("Missing individual bones in TYPE_LATIN: $missingLat", missingLat.isEmpty())
        for (q in typeLatin) {
            assertTrue("Blank canonicalLatinAnswer in ${q.id}", q.canonicalLatinAnswer.isNotBlank())
            assertTrue("Empty acceptedLatinAnswers in ${q.id}", q.acceptedLatinAnswers.isNotEmpty())
        }
    }

    @Test
    fun richTissuesCellsAndInteractionsArePresent() {
        val cells = AnatomyRepository.parts.filter { it.category == com.example.data.AnatomyCategory.CELL }
        println("TISSUES=${AnatomyRepository.tissues.size} INTERACTIONS=${AnatomyRepository.interactions.size} CELLS=${cells.size} TOTAL_PARTS=${AnatomyRepository.parts.size}")
        assertTrue("Expected >= 12 detailed tissues", AnatomyRepository.tissues.size >= 12)
        assertTrue("Expected >= 12 system interactions", AnatomyRepository.interactions.size >= 12)
        assertTrue("Expected >= 24 cell/organelle entries", cells.size >= 24)
        for (part in AnatomyRepository.parts) {
            assertTrue("Blank tissueType for ${part.id}", part.tissueType.isNotBlank())
            assertTrue("Blank tissueDetails for ${part.id}", part.tissueDetails.isNotBlank())
            assertTrue("Empty detailedInteractions for ${part.id}", part.detailedInteractions.isNotEmpty())
            assertTrue("Blank purposeSummary for ${part.id}", part.purposeSummary.isNotBlank())
        }
    }

    @Test
    fun textbookAndCellProcessesAreValid() {
        val chapters = com.example.data.CellProcessesAndTextbookData.textbookChapters
        val lessons = com.example.data.CellProcessesAndTextbookData.allLessons
        val processes = com.example.data.CellProcessesAndTextbookData.cellProcesses
        val longform = lessons.filter { it.readMinutes > 20 && it.articleSections.size >= 6 }
        val sectionCounts = lessons.map { it.articleSections.size }
        val wordCounts = lessons.map { com.example.data.ArticleDepthEnricher.countWords(it) }
        val readMinutesList = lessons.map { it.readMinutes }
        println(
            "TEXTBOOK_CHAPTERS=${chapters.size} LESSONS=${lessons.size} " +
                "LONGFORM_GT_20M=${longform.size}/${lessons.size} CELL_PROCESSES=${processes.size}"
        )
        println(
            "MIN_SEC=${sectionCounts.minOrNull()} AVG_SEC=${"%.2f".format(sectionCounts.average())} MAX_SEC=${sectionCounts.maxOrNull()} " +
                "MIN_WORDS=${wordCounts.minOrNull()} AVG_WORDS=${"%.1f".format(wordCounts.average())} MAX_WORDS=${wordCounts.maxOrNull()} " +
                "MIN_MIN=${readMinutesList.minOrNull()} MAX_MIN=${readMinutesList.maxOrNull()}"
        )
        assertEquals("Expected 22 textbook chapters", 22, chapters.size)
        assertEquals("Expected 140 textbook lessons", 140, lessons.size)
        val deficient = lessons.filter { it.readMinutes <= 20 || it.articleSections.size < 6 }
            .map { "${it.id}(sec=${it.articleSections.size},min=${it.readMinutes})" }
        assertTrue(
            "Expected ALL 140 articles to have readMinutes > 20 and >= 6 sections; deficient=$deficient",
            deficient.isEmpty()
        )
        assertTrue("Expected >= 12 cell processes", processes.size >= 12)

        for (lesson in lessons) {
            assertTrue("Lesson ${lesson.id} missing purposeBlock", lesson.purposeBlock.isNotBlank())
            assertTrue("Lesson ${lesson.id} missing mechanismSteps", lesson.mechanismSteps.isNotEmpty())
            assertTrue("Lesson ${lesson.id} missing 3D links", lesson.links3D.isNotEmpty())
            val headings = lesson.articleSections.map { it.heading.trim() }
            val duplicateHeadings = headings.groupingBy { it }.eachCount().filter { it.value > 1 }.keys
            assertTrue(
                "Lesson ${lesson.id} has duplicate section headings: $duplicateHeadings",
                duplicateHeadings.isEmpty()
            )
            for (sec in lesson.articleSections) {
                assertTrue("Lesson ${lesson.id} has blank section heading", sec.heading.isNotBlank())
                assertTrue(
                    "Lesson ${lesson.id} section '${sec.heading}' has empty/blank paragraphs",
                    sec.paragraphs.isNotEmpty() && sec.paragraphs.all { it.isNotBlank() }
                )
            }
            for (link in lesson.links3D) {
                link.partId?.let { id ->
                    assertNotNull("Unknown partId '$id' in lesson ${lesson.id}", AnatomyRepository.findPart(id))
                }
                for (hid in link.highlightPartIds) {
                    assertNotNull("Unknown highlightPartId '$hid' in lesson ${lesson.id}", AnatomyRepository.findPart(hid))
                }
            }
        }
        for (proc in processes) {
            assertTrue("Process ${proc.id} missing purposeUk", proc.purposeUk.isNotBlank())
            assertTrue("Process ${proc.id} missing steps", proc.steps.size >= 3)
            assertTrue("Process ${proc.id} missing organelles", proc.organelleIds.isNotEmpty())
            for (oid in proc.organelleIds) {
                assertNotNull("Unknown organelleId '$oid' in process ${proc.id}", AnatomyRepository.findPart(oid))
            }
        }
    }

    @Test
    fun roadmapReferencesValidLessonsAndParts() {
        val stages = com.example.data.RoadmapData.stages
        val steps = com.example.data.RoadmapData.allSteps
        println("ROADMAP_STAGES=${stages.size} ROADMAP_STEPS=${steps.size}")
        assertEquals("Expected 10 roadmap stages", 10, stages.size)
        assertEquals("Duplicate roadmap step IDs", steps.size, steps.map { it.id }.toSet().size)
        for (step in steps) {
            step.targetLessonId?.let { lid ->
                assertNotNull(
                    "Roadmap step '${step.id}' references missing lesson '$lid'",
                    com.example.data.CellProcessesAndTextbookData.findLesson(lid)
                )
            }
            step.link3D?.let { link ->
                link.partId?.let { pid ->
                    assertNotNull(
                        "Roadmap step '${step.id}' references unknown partId '$pid'",
                        AnatomyRepository.findPart(pid)
                    )
                }
                for (hid in link.highlightPartIds) {
                    assertNotNull(
                        "Roadmap step '${step.id}' references unknown highlightPartId '$hid'",
                        AnatomyRepository.findPart(hid)
                    )
                }
            }
        }
    }
}
