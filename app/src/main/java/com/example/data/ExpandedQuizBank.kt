package com.example.data

import kotlin.random.Random

/**
 * Large, scientifically accurate Ukrainian quiz bank guaranteeing at least 100+ unique
 * CLASSIC questions in every core QuizCategory (BONE_NAMES, ORGAN_LOCATION, ORGAN_FUNCTIONS)
 * plus expanded interactive FIND_IN_3D challenges mapped strictly to real 3D ScenePart IDs.
 */
object ExpandedQuizBank {

    fun buildAllQuestions(parts: List<AnatomyPart>): List<QuizQuestion> {
        val result = ArrayList<QuizQuestion>(520)

        // 1. Hand-crafted core & specialized questions (always clean, idiomatic Ukrainian)
        result.addAll(curatedBoneQuestions())
        result.addAll(curatedLocationQuestions())
        result.addAll(curatedFunctionQuestions())
        result.addAll(curated3DFindQuestions())

        // 2. Programmatically derived unique questions from verified AnatomyPart catalog
        result.addAll(derivedBoneNameQuestions(parts))
        result.addAll(derivedLocationQuestions(parts))
        result.addAll(derivedFunctionQuestions(parts))

        // 3. Dedicated Latin-typing questions for ALL bones & small individual sub-bones
        result.addAll(derivedTypeLatinBoneQuestions(parts))

        // Ensure deterministic order & unique prompts inside every (mode, category)
        val seen = HashSet<String>(result.size)
        return result.filter { q ->
            val key = "${q.mode.name}|${q.category.name}|${q.prompt.trim().lowercase()}"
            seen.add(key)
        }
    }

    // ==================== HELPER: DETERMINISTIC 4-OPTION BUILDER ====================

    private fun buildFourOptions(
        correct: String,
        distractorPool: List<String>,
        seed: Int
    ): Pair<List<String>, Int> {
        val cleanCorrect = correct.trim()
        val uniqueDistractors = distractorPool
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals(cleanCorrect, ignoreCase = true) }
            .distinct()
        val rng = Random(seed)
        val picked = uniqueDistractors.shuffled(rng).take(3)
        val all = (picked + cleanCorrect).shuffled(rng)
        val correctIdx = all.indexOfFirst { it == cleanCorrect }.coerceAtLeast(0)
        return all to correctIdx
    }

    private fun shortUkName(nameUk: String): String =
        nameUk.substringBefore(" (").trim()

    // ==================== CURATED: BONE NAMES (counts, skull, tiny bones, carpals, tarsals) ====================

    private fun curatedBoneQuestions(): List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "qb_c1", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка кістка є найдовшою та найміцнішою в тілі людини?",
            targetPartId = "femur", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Велика гомілкова кістка", "Стегнова кістка", "Плечова кістка", "Ключиця"),
            correctOptionIndex = 1,
            explanation = "Стегнова кістка (Femur) становить близько чверті зросту людини та витримує навантаження понад 1,5 тонни.",
            hintUk = "Знаходиться між тазом і коліном"
        ),
        QuizQuestion(
            id = "qb_c2", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Скільки кісток налічує скелет дорослої людини в нормі?",
            targetPartId = "pelvis", showTargetHighlightedIn3D = false, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("186 кісток", "206 кісток", "226 кісток", "256 кісток"),
            correctOptionIndex = 1,
            explanation = "У новонародженого понад 270 кісткових зачатків, але з віком частина зростається, утворюючи 206 кісток."
        ),
        QuizQuestion(
            id = "qb_c3", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка єдина кістка черепа людини є рухомою?",
            targetPartId = "mandible", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Верхня щелепа", "Нижня щелепа", "Лобна кістка", "Вилична кістка"),
            correctOptionIndex = 1,
            explanation = "Нижня щелепа (Mandibula) з'єднується скронево-нижньощелепним суглобом для жування та мовлення."
        ),
        QuizQuestion(
            id = "qb_c4", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка найменша кістка в усьому організмі людини?",
            targetPartId = "ear_ossicles", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Молоточок", "Стремінце", "Коваделко", "Слізна кістка"),
            correctOptionIndex = 1,
            explanation = "Стремінце (Stapes) у середньому вусі має довжину всього близько 3 мм."
        ),
        QuizQuestion(
            id = "qb_c5", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Як латиною називається молоточок середнього вуха?",
            targetPartId = "ear_ossicles", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Malleus", "Incus", "Stapes", "Vomer"),
            correctOptionIndex = 0,
            explanation = "Malleus (молоточок) приймає коливання від барабанної перетинки й передає їх коваделку."
        ),
        QuizQuestion(
            id = "qb_c6", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Як латиною називається коваделко середнього вуха?",
            targetPartId = "ear_ossicles", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Stapes", "Incus", "Malleus", "Patella"),
            correctOptionIndex = 1,
            explanation = "Incus (коваделко) розташоване між молоточком і стремінцем у барабанній порожнині."
        ),
        QuizQuestion(
            id = "qb_c7", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка латинська назва відповідає стремінцю?",
            targetPartId = "ear_ossicles", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Malleus", "Vomer", "Stapes", "Talus"),
            correctOptionIndex = 2,
            explanation = "Stapes (стремінце) передає звукову хвилю до овального вікна внутрішнього вуха."
        ),
        QuizQuestion(
            id = "qb_c8", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Скільки пар справжніх ребер безпосередньо кріпляться до грудини?",
            targetPartId = "ribs_true", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("5 пар", "7 пар", "10 пар", "12 пар"),
            correctOptionIndex = 1,
            explanation = "Перші 7 пар (Costae I–VII) мають власні хрящі, що безпосередньо з'єднуються з грудиною."
        ),
        QuizQuestion(
            id = "qb_c9", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Які пари ребер називають несправжніми?",
            targetPartId = "ribs_false", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("I–III пари", "IV–VI пари", "VIII–X пари", "XI–XII пари"),
            correctOptionIndex = 2,
            explanation = "VIII–X пари ребер прикріплюються не прямо до грудини, а до хряща VII ребра, утворюючи реберну дугу."
        ),
        QuizQuestion(
            id = "qb_c10", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Які ребра називають коливними (вільними)?",
            targetPartId = "ribs_floating", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("I–II пари", "VII–VIII пари", "IX–X пари", "XI–XII пари"),
            correctOptionIndex = 3,
            explanation = "XI та XII пари закінчуються вільно у м'язах черевної стінки."
        ),
        QuizQuestion(
            id = "qb_c11", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Скільки хребців у шийному відділі хребта людини?",
            targetPartId = "cervical_spine", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("5", "7", "10", "12"),
            correctOptionIndex = 1,
            explanation = "Шийний відділ складається із 7 хребців (C1–C7), включаючи атлант і осьовий хребець."
        ),
        QuizQuestion(
            id = "qb_c12", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Скільки хребців утворюють грудний відділ хребта?",
            targetPartId = "thoracic_spine", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("7", "9", "12", "14"),
            correctOptionIndex = 2,
            explanation = "12 грудних хребців (T1–T12) з'єднуються з 12 парами ребер."
        ),
        QuizQuestion(
            id = "qb_c13", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Скільки хребців має поперековий відділ?",
            targetPartId = "lumbar_spine", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("3", "5", "7", "9"),
            correctOptionIndex = 1,
            explanation = "5 поперекових хребців (L1–L5) є наймасивнішими, бо несуть найбільшу вагу тулуба."
        ),
        QuizQuestion(
            id = "qb_c14", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка назва першого шийного хребця (C1), що тримає череп?",
            targetPartId = "atlas_c1", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Атлант (Atlas)", "Аксис (Axis)", "Криж (Sacrum)", "Куприк (Coccyx)"),
            correctOptionIndex = 0,
            explanation = "Атлант не має тіла хребця — це кісткове кільце, що дозволяє кивати головою «так»."
        ),
        QuizQuestion(
            id = "qb_c15", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яку унікальну анатомічну структуру має осьовий хребець C2 (Axis)?",
            targetPartId = "axis_c2", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Зуб (Dens axis)", "Реберну дугу", "Лобковий гребінь", "Акромеон"),
            correctOptionIndex = 0,
            explanation = "Зуб осьового хребця слугує віссю, навколо якої обертається атлант разом із черепом (жест «ні»)."
        ),
        QuizQuestion(
            id = "qb_c16", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Скільки окремих кісточок утворюють зап'ясток однієї кисті?",
            targetPartId = "carpals", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("5", "6", "7", "8"),
            correctOptionIndex = 3,
            explanation = "У кожній кисті 8 кісток зап'ястка у 2 рядах (човноподібна, півмісяцева, тригранна, горохоподібна та ін.)."
        ),
        QuizQuestion(
            id = "qb_c17", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Скільки кісток утворюють передплесно однієї стопи?",
            targetPartId = "tarsals", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("5", "6", "7", "8"),
            correctOptionIndex = 2,
            explanation = "Передплесно однієї стопи має 7 кісток (усього 14 на обидві ноги), включаючи таранну й п'яткову."
        ),
        QuizQuestion(
            id = "qb_c18", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Скільки фаланг у великому пальці кисті (Pollex)?",
            targetPartId = "hand_phalanges", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("1", "2", "3", "4"),
            correctOptionIndex = 1,
            explanation = "Великий палець має лише 2 фаланги (проксимальну й дистальну), а решта 4 пальців — по 3."
        ),
        QuizQuestion(
            id = "qb_c19", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка назва найбільшої кістки стопи, що утворює п'яту?",
            targetPartId = "tarsals", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Talus", "Calcaneus", "Os cuboideum", "Os naviculare"),
            correctOptionIndex = 1,
            explanation = "П'яткова кістка (Calcaneus) сприймає основний удар під час ходьби й бігу."
        ),
        QuizQuestion(
            id = "qb_c20", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Як латиною називається таранна кістка гомілковостопного суглоба?",
            targetPartId = "tarsals", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Calcaneus", "Talus", "Patella", "Os pisiforme"),
            correctOptionIndex = 1,
            explanation = "Talus передає всю вагу тіла з великогомілкової кістки на склепіння стопи."
        ),
        QuizQuestion(
            id = "qb_c21", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка з кісток зап'ястка латиною називається Os scaphoideum?",
            targetPartId = "carpals", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Півмісяцева", "Човноподібна", "Горохоподібна", "Гачкувата"),
            correctOptionIndex = 1,
            explanation = "Човноподібна кістка (Os scaphoideum) найчастіше ламається при падінні на витягнуту руку."
        ),
        QuizQuestion(
            id = "qb_c22", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яку форму має Os lunatum у зап'ястку?",
            targetPartId = "carpals", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Півмісяця", "Куба", "Спіралі", "Трикутника"),
            correctOptionIndex = 0,
            explanation = "Назва «lunatum» буквально означає «півмісяцева кістка»."
        ),
        QuizQuestion(
            id = "qb_c23", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Як називається маленька кістка зап'ястка, що за формою нагадує горошину?",
            targetPartId = "carpals", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Os pisiforme", "Os capitatum", "Os hamatum", "Os trapezium"),
            correctOptionIndex = 0,
            explanation = "Горохоподібна кістка (Os pisiforme) є сесамоподібною кісткою в сухожиллі ліктьового згинача зап'ястка."
        ),
        QuizQuestion(
            id = "qb_c24", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка з кісток зап'ястка є найбільшою?",
            targetPartId = "carpals", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Os pisiforme", "Os capitatum", "Os lunatum", "Os triquetrum"),
            correctOptionIndex = 1,
            explanation = "Головчаста кістка (Os capitatum) займає центр дистального ряду зап'ястка."
        ),
        QuizQuestion(
            id = "qb_c25", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка назва маленької кістки, що утворює задню частину носової перегородки?",
            targetPartId = "lacrimal_palatine_vomer", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Леміш (Vomer)", "Слізна кістка", "Піднебінна кістка", "Під'язикова кістка"),
            correctOptionIndex = 0,
            explanation = "Леміш (Vomer) — тонка непарна пластинка, яка ділить порожнину носа на праву й ліву половини."
        ),
        QuizQuestion(
            id = "qb_c26", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Як латиною називається верхня частина грудини?",
            targetPartId = "sternum", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Manubrium sterni", "Corpus sterni", "Processus xiphoideus", "Crista iliaca"),
            correctOptionIndex = 0,
            explanation = "Ручка грудини (Manubrium sterni) з'єднується з ключицями та першими парами ребер."
        ),
        QuizQuestion(
            id = "qb_c27", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Як називається нижній загострений відросток грудини?",
            targetPartId = "sternum", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Мечоподібний відросток", "Шилоподібний відросток", "Соскоподібний відросток", "Остистий відросток"),
            correctOptionIndex = 0,
            explanation = "Processus xiphoideus у молодому віці складається з хряща й поступово окостеніє."
        ),
        QuizQuestion(
            id = "qb_c28", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка єдина кістка тіла НЕ з'єднується безпосередньо з жодною іншою кісткою?",
            targetPartId = "hyoid_bone", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Під'язикова кістка", "Колінна чашечка", "Ключиця", "Грудина"),
            correctOptionIndex = 0,
            explanation = "Під'язикова кістка (Os hyoideum) підвішена на зв'язках і м'язах шиї та підтримує язик і гортань."
        ),
        QuizQuestion(
            id = "qb_c29", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка найбільша сесамоподібна кістка в організмі людини?",
            targetPartId = "patella", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Колінна чашечка", "Горохоподібна кістка", "П'яткова кістка", "Лобкова кістка"),
            correctOptionIndex = 0,
            explanation = "Колінна чашечка (Patella) лежить у товщі сухожилля квадрицепса й підсилює розгинання коліна."
        ),
        QuizQuestion(
            id = "qb_c30", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка кістка плечового пояса має S-подібну форму і першою починає окостеніти?",
            targetPartId = "clavicle", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Ключиця", "Лопатка", "Плечова кістка", "Грудина"),
            correctOptionIndex = 0,
            explanation = "Ключиця (Clavicula) утримує плечовий суглоб на безпечній відстані від грудної клітки."
        ),
        QuizQuestion(
            id = "qb_c31", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка парна кістка передпліччя лежить із боку великого пальця?",
            targetPartId = "radius", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Променева кістка", "Ліктьова кістка", "Плечова кістка", "Малогомілкова кістка"),
            correctOptionIndex = 0,
            explanation = "Променева кістка (Radius) обертається навколо ліктьової для пронації та супінації долоні."
        ),
        QuizQuestion(
            id = "qb_c32", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка кістка передпліччя розташована з боку мізинця?",
            targetPartId = "ulna", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Променева кістка", "Ліктьова кістка", "Плечова кістка", "Ключиця"),
            correctOptionIndex = 1,
            explanation = "Ліктьова кістка (Ulna) утворює ліктьовий відросток (Olecranon), який ми відчуваємо ззаду ліктя."
        ),
        QuizQuestion(
            id = "qb_c33", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Який кістковий виступ на лопатці утворює «дах» плечового суглоба?",
            targetPartId = "scapula", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Акромеон (Acromion)", "Вертлужна западина", "Підборідний виступ", "Сідничний горб"),
            correctOptionIndex = 0,
            explanation = "Акромеон з'єднується з ключицею й утворює найвищу кісткову точку плеча."
        ),
        QuizQuestion(
            id = "qb_c34", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Зі скількох зрослих хребців складається крижова кістка (Sacrum)?",
            targetPartId = "sacrum", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("3", "5", "7", "9"),
            correctOptionIndex = 1,
            explanation = "Криж формується шляхом зрощення 5 крижових хребців (S1–S5) у єдиний міцний трикутник."
        ),
        QuizQuestion(
            id = "qb_c35", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка латинська назва куприкової кістки?",
            targetPartId = "coccyx", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Os coccygis", "Os sacrum", "Os pubis", "Os ischii"),
            correctOptionIndex = 0,
            explanation = "Куприк (Os coccygis) складається з 3–5 рудиментарних зрослих хребців."
        ),
        QuizQuestion(
            id = "qb_c36", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Які три кістки зростаються у дорослу тазову кістку (Os coxae)?",
            targetPartId = "pelvis", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf(
                "Клубова, сіднична, лобкова",
                "Стегнова, крижова, куприк",
                "Грудна, лобна, тім'яна",
                "П'яткова, таранна, кубоподібна"
            ),
            correctOptionIndex = 0,
            explanation = "Os ilium, Os ischii та Os pubis зустрічаються у кульшовій (вертлужній) западині."
        ),
        QuizQuestion(
            id = "qb_c37", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Як називається шов між лобною і тім'яними кістками черепа?",
            targetPartId = "frontal_bone", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Вінцевий шов", "Стріловий шов", "Лямбдоподібний шов", "Лускатий шов"),
            correctOptionIndex = 0,
            explanation = "Вінцевий шов (Sutura coronalis) проходить поперечно над лобом."
        ),
        QuizQuestion(
            id = "qb_c38", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Який шов з'єднує праву та ліву тім'яні кістки посередині склепіння черепа?",
            targetPartId = "parietal_bone", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Стріловий шов", "Вінцевий шов", "Лямбдоподібний шов", "Скроневий шов"),
            correctOptionIndex = 0,
            explanation = "Стріловий шов (Sutura sagittalis) тягнеться спереду назад уздовж маківки."
        ),
        QuizQuestion(
            id = "qb_c39", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка кістка черепа формою нагадує метелика або кажана з крилами?",
            targetPartId = "sphenoid_bone", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Клиноподібна кістка", "Решітчаста кістка", "Скронева кістка", "Тім'яна кістка"),
            correctOptionIndex = 0,
            explanation = "Клиноподібна кістка (Os sphenoidale) формує центр основи черепа та «турецьке сідло» для гіпофіза."
        ),
        QuizQuestion(
            id = "qb_c40", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Як латиною називається слізна кістка очниці?",
            targetPartId = "lacrimal_palatine_vomer", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Os lacrimale", "Os nasale", "Os palatinum", "Os zygomaticum"),
            correctOptionIndex = 0,
            explanation = "Os lacrimale — найменша кістка лицевого черепа, що містить ямку для слізного мішка."
        ),
        QuizQuestion(
            id = "qb_c41", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Скільки всього фаланг пальців на ОБОХ кистях рук?",
            targetPartId = "hand_phalanges", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("20", "24", "28", "30"),
            correctOptionIndex = 2,
            explanation = "На кожній кисті 14 фаланг (4×3 + 1×2), отже на обох руках разом — 28 фаланг."
        ),
        QuizQuestion(
            id = "qb_c42", category = QuizCategory.BONE_NAMES, mode = QuizMode.CLASSIC,
            prompt = "Яка латинська назва великогомілкової кістки, що несе основну вагу тіла?",
            targetPartId = "tibia", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Fibula", "Tibia", "Femur", "Ulna"),
            correctOptionIndex = 1,
            explanation = "Tibia лежить медіально (зсередини) на гомілці й формує внутрішню кісточку."
        )
    )

    // ==================== CURATED: ORGAN LOCATION (cavities, sides, neighbors, levels) ====================

    private fun curatedLocationQuestions(): List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "ql_c1", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Де розташоване серце відносно кісток грудної клітки?",
            targetPartId = "heart", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("У малому тазі", "У середостінні за грудиною, трохи ліворуч", "Під правим підребер'ям", "За поперековим хребтом"),
            correctOptionIndex = 1,
            explanation = "Серце лежить між легенями за грудиною, а його верхівка спрямована до лівого п'ятого міжребер'я."
        ),
        QuizQuestion(
            id = "ql_c2", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "У якому підребер'ї лежить більша частина печінки?",
            targetPartId = "liver", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("У правому підребер'ї під діафрагмою", "У лівому підребер'ї", "У порожнині малого таза", "У грудній клітці над серцем"),
            correctOptionIndex = 0,
            explanation = "Печінка (Hepar) займає праву верхню частину черевної порожнини одразу під діафрагмою."
        ),
        QuizQuestion(
            id = "ql_c3", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Із якого боку тіла розташована основна частина шлунка?",
            targetPartId = "stomach", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Праворуч під ребрами", "Ліворуч у верхній частині живота", "У центрі шиї", "За куприком"),
            correctOptionIndex = 1,
            explanation = "Шлунок (Gaster) зміщений ліворуч під діафрагмою й межує справа з печінкою."
        ),
        QuizQuestion(
            id = "ql_c4", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Чому права нирка розташована трохи нижче за ліву?",
            targetPartId = "kidneys", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Через великий розмір печінки справа", "Через тиск серця", "Через вигин трахеї", "Через форму шлунка"),
            correctOptionIndex = 0,
            explanation = "Права частка печінки займає значний простір справа під діафрагмою й опускає праву нирку на 1–2 см."
        ),
        QuizQuestion(
            id = "ql_c5", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Поруч із яким відділом хребта заочеревинно розташовані нирки?",
            targetPartId = "kidneys", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Шийним (C1–C7)", "Нижньогрудним та поперековим (T12–L3)", "Крижовим (S1–S5)", "Куприковим"),
            correctOptionIndex = 1,
            explanation = "Обидві нирки захищені ззаду поперековими м'язами та нижніми ребрами."
        ),
        QuizQuestion(
            id = "ql_c6", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Чому ліва легеня має 2 частки, а права — 3?",
            targetPartId = "lungs", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Щоб звільнити місце для серця", "Через тиск печінки", "Через вигин ключиці", "Бо вона вище розташована"),
            correctOptionIndex = 0,
            explanation = "Серцева вирізка лівої легені створює простір для серця всередині грудної клітки."
        ),
        QuizQuestion(
            id = "ql_c7", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Яка кісткова структура захищає порожній сечовий міхур спереду?",
            targetPartId = "bladder", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Лобкове зчленування (симфіз)", "Грудина", "Реберна дуга", "Крижова кістка"),
            correctOptionIndex = 0,
            explanation = "Порожній сечовий міхур повністю схований позаду лобкових кісток малого таза."
        ),
        QuizQuestion(
            id = "ql_c8", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Який орган знаходиться спереду від стравоходу в ділянці шиї?",
            targetPartId = "trachea", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Трахея", "Аорта", "Печінка", "Підшлункова залоза"),
            correctOptionIndex = 0,
            explanation = "Трахея з хрящовими півкільцями легко промацується попереду шиї перед м'яким стравоходом."
        ),
        QuizQuestion(
            id = "ql_c9", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Яка м'язово-сухожильна перегородка відділяє грудну порожнину від черевної?",
            targetPartId = "conn_fascia_diaphragm", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Діафрагма", "Окістя", "Реберні хрящі", "Шийні м'язи"),
            correctOptionIndex = 0,
            explanation = "Купол діафрагми лежить безпосередньо під легенями та серцем і над печінкою зі шлунком."
        ),
        QuizQuestion(
            id = "ql_c10", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Усередині якої кістки черепа заховані слухові кісточки (молоточок, коваделко, стремінце)?",
            targetPartId = "temporal_bone", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Скронева кістка", "Лобна кістка", "Потилична кістка", "Вилична кістка"),
            correctOptionIndex = 0,
            explanation = "Піраміда скроневої кістки надійно захищає середнє і внутрішнє вухо."
        ),
        QuizQuestion(
            id = "ql_c11", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Яка частина головного мозку спирається на задню черепну ямку над потиличною кісткою?",
            targetPartId = "brain", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Мозочок і стовбур", "Лобні частки", "Нюхові цибулини", "Верхня щелепа"),
            correctOptionIndex = 0,
            explanation = "Мозочок розміщений позаду під потиличними частками над потиличною кісткою."
        ),
        QuizQuestion(
            id = "ql_c12", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Де розміщена найбільша скупчена маса кишечника?",
            targetPartId = "intestines", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("У центральній і нижній частині черевної порожнини", "За грудиною", "Над ключицями", "У черепній коробці"),
            correctOptionIndex = 0,
            explanation = "Тонкий кишечник займає центр живота, а товстий оточує його своєрідною рамкою."
        ),
        QuizQuestion(
            id = "ql_c13", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Між якими структурами розташовані меніски?",
            targetPartId = "conn_knee_cartilage", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Між стегновою та великогомілковою кістками", "Між ключицею та грудиною", "Між шийними хребцями", "Між ребрами та хребтом"),
            correctOptionIndex = 0,
            explanation = "Два С-подібні меніски лежать у колінному суглобі, пом'якшуючи удари."
        ),
        QuizQuestion(
            id = "ql_c14", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Де кріпиться ахіллове (п'яткове) сухожилля?",
            targetPartId = "conn_achilles", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Між литковим м'язом і п'ятковою кісткою", "Між біцепсом і променевою кісткою", "Між коліном і тазом", "Між лопаткою і ребрами"),
            correctOptionIndex = 0,
            explanation = "Найміцніше сухожилля людини йде ззаду гомілки до бугра п'яткової кістки."
        ),
        QuizQuestion(
            id = "ql_c15", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "З якого боку гомілки проходить тонка малогомілкова кістка?",
            targetPartId = "fibula", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Ззовні (латерально)", "Зсередини (медіально)", "Спереду коліна", "Усередині стегна"),
            correctOptionIndex = 0,
            explanation = "Малогомілкова кістка розташована з зовнішнього боку гомілки й утворює латеральну кісточку."
        ),
        QuizQuestion(
            id = "ql_c16", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Де розташований ядровмісний командний центр еукаріотичної клітини?",
            targetPartId = "cell_nucleus", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.CELL,
            options = listOf("У центрі клітини, оточений ЕПС", "На зовнішній поверхні мембрани", "Усередині лізосом", "У мітохондріальному матриксі"),
            correctOptionIndex = 0,
            explanation = "Ядро з ядерцем зазвичай розташоване центрально та обгорнуте ендоплазматичною сіткою."
        ),
        QuizQuestion(
            id = "ql_c17", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Де безпосередньо розташована шорстка ендоплазматична сітка?",
            targetPartId = "cell_er", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.CELL,
            options = listOf("Навколо ядерної оболонки", "Поза межами клітини", "Тільки всередині ядра", "У товщі лізосом"),
            correctOptionIndex = 0,
            explanation = "Мембрани ЕПС переходять безпосередньо від зовнішньої мембрани ядра."
        ),
        QuizQuestion(
            id = "ql_c18", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "У якому організмі та де знаходяться центріолі (центросома)?",
            targetPartId = "cell_centrosome", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.CELL,
            options = listOf("У цитоплазмі тваринної клітини біля ядра", "У мембрані еритроцита", "У матриксі кістки", "Всередині рибосоми"),
            correctOptionIndex = 0,
            explanation = "Пара центріолей лежить під прямим кутом поруч із ядром і організує веретено поділу."
        ),
        QuizQuestion(
            id = "ql_c19", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Який великий м'яз покриває передню поверхню стегна?",
            targetPartId = "muscle_quadriceps", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Чотириголовий м'яз стегна", "Литковий м'яз", "Великий сідничний м'яз", "Двоголовий м'яз плеча"),
            correctOptionIndex = 0,
            explanation = "Квадрицепс формує всю передню масу стегна й кріпиться через надколінок до гомілки."
        ),
        QuizQuestion(
            id = "ql_c20", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Ззаду якого відділу тулуба розташована крижова кістка?",
            targetPartId = "sacrum", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Задньої стінки таза", "Передньої стінки грудей", "Шийного поясу", "Бічної стінки черепа"),
            correctOptionIndex = 0,
            explanation = "Криж клином замикає заднє тазове кільце між правою та лівою клубовими кістками."
        ),
        QuizQuestion(
            id = "ql_c21", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Де розміщена під'язикова кістка?",
            targetPartId = "hyoid_bone", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("У передній частині шиї між щелепою і гортанню", "Усередині вуха", "Між лопатками", "На тильній поверхні стопи"),
            correctOptionIndex = 0,
            explanation = "Під'язикова кістка лежить на рівні шийних хребців C3–C4 під нижньою щелепою."
        ),
        QuizQuestion(
            id = "ql_c22", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Яка кістка формує задньо-нижню стінку черепної коробки?",
            targetPartId = "occipital_bone", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Потилична кістка", "Носова кістка", "Лобна кістка", "Верхня щелепа"),
            correctOptionIndex = 0,
            explanation = "У потиличній кістці міститься великий отвір, через який проходить спинний мозок."
        ),
        QuizQuestion(
            id = "ql_c23", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Де знаходяться міжхребцеві диски?",
            targetPartId = "conn_intervertebral_discs", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Між тілами сусідніх хребців", "Між ребрами та ключицями", "Усередині грудини", "На поверхні лопаток"),
            correctOptionIndex = 0,
            explanation = "Міжхребцеві диски розташовані від C2 до крижів і становлять близько чверті висоти хребта."
        ),
        QuizQuestion(
            id = "ql_c24", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "На якій поверхні плечової кістки знаходиться біцепс?",
            targetPartId = "muscle_biceps", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("На передній поверхні плеча", "На задній поверхні стегна", "На передній поверхні гомілки", "На задній стінці таза"),
            correctOptionIndex = 0,
            explanation = "Двоголовий м'яз плеча розташований спереду й згинає руку в ліктьовому суглобі."
        ),
        QuizQuestion(
            id = "ql_c25", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Які реберні структури з'єднують передні кінці ребер із грудиною?",
            targetPartId = "conn_costal_cartilage", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Реберні хрящі", "Меніски", "Ахіллове сухожилля", "Іонні канали"),
            correctOptionIndex = 0,
            explanation = "Гіалінові реберні хрящі розташовані попереду грудної клітки, додаючи їй еластичності при диханні."
        ),
        QuizQuestion(
            id = "ql_c26", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Де розташований дельтоподібний м'яз?",
            targetPartId = "muscle_deltoid", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Зовнішньо охоплює плечовий суглоб", "Уздовж передньої стінки живота", "Позаду гомілки", "Між лобковими кістками"),
            correctOptionIndex = 0,
            explanation = "Дельтоподібний м'яз формує округлий контур плеча і відводить руку вбік."
        ),
        QuizQuestion(
            id = "ql_c27", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "З якого боку грудної клітки проходить трахея до поділу на головні бронхи?",
            targetPartId = "trachea", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("По серединній лінії зверху вниз", "З лівого боку під ребрами", "Позаду тазового кільця", "Збоку вздовж лопатки"),
            correctOptionIndex = 0,
            explanation = "Трахея опускається строго по центру шиї та ділиться на два бронхи приблизно на рівні хребця T4–T5."
        ),
        QuizQuestion(
            id = "ql_c28", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "У якій частині кисті розташовані 5 п'ясткових кісток?",
            targetPartId = "metacarpals", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Між зап'ястком і фалангами пальців", "У плечовому поясі", "У передпліччі", "У склепінні стопи"),
            correctOptionIndex = 0,
            explanation = "П'ясткові кістки формують кістковий каркас долоні."
        ),
        QuizQuestion(
            id = "ql_c29", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Де розміщена лобкова кістка?",
            targetPartId = "pubis", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("У передньо-нижній частині таза", "На задній поверхні черепа", "Між ключицями", "Збоку гомілки"),
            correctOptionIndex = 0,
            explanation = "Права та ліва лобкові кістки з'єднуються попереду через хрящовий лобковий симфіз."
        ),
        QuizQuestion(
            id = "ql_c30", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Яка частина тазової кістки сприймає вагу тіла в положенні сидячи?",
            targetPartId = "ischium", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Сіднична кістка (сідничні горби)", "Ключиця", "Потилична кістка", "Крижовий відросток"),
            correctOptionIndex = 0,
            explanation = "Сідничні горби внизу таза приймають вагу тулуба під час сидіння."
        ),
        QuizQuestion(
            id = "ql_c31", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Між якими двома відділами розташована грудна частина хребта (T1–T12)?",
            targetPartId = "thoracic_spine", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Між шийним і поперековим", "Між поперековим і крижами", "Між черепом і атлантом", "Між крижами і куприком"),
            correctOptionIndex = 0,
            explanation = "Грудний відділ з'єднує шийний відділ (C7) зверху й поперековий (L1) знизу."
        ),
        QuizQuestion(
            id = "ql_c32", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Яка кістка черепа межує спереду з очницями та лежить між ними?",
            targetPartId = "ethmoid_bone", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Решітчаста кістка", "Потилична кістка", "Тім'яна кістка", "Скронева кістка"),
            correctOptionIndex = 0,
            explanation = "Решітчаста кістка лежить у центрі між очними ямками й формує склепіння порожнини носа."
        ),
        QuizQuestion(
            id = "ql_c33", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Зовні якого суглоба розташована зв'язка надколінка?",
            targetPartId = "conn_patellar_tendon", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Спереду колінного суглоба", "Позаду ліктя", "Усередині зап'ястка", "Під п'ятковою кісткою"),
            correctOptionIndex = 0,
            explanation = "Зв'язка надколінка спускається від нижнього краю колінної чашечки до горбистості великогомілкової кістки."
        ),
        QuizQuestion(
            id = "ql_c34", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Де розміщений великий сідничний м'яз?",
            targetPartId = "muscle_glutes", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Позаду тазового пояса й кульшового суглоба", "На передній поверхні грудей", "На тильній стороні передпліччя", "Уздовж шийного відділу"),
            correctOptionIndex = 0,
            explanation = "Великий сідничний м'яз розгинає стегно та утримує вертикальну поставу людини."
        ),
        QuizQuestion(
            id = "ql_c35", category = QuizCategory.ORGAN_LOCATION, mode = QuizMode.CLASSIC,
            prompt = "Де в клітині закріплені іонні канали?",
            targetPartId = "cell_channels", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.CELL,
            options = listOf("У ліпідному бішарі клітинної мембрани", "Усередині ядерця", "Між рибосомами", "У просвіті апарату Гольджі"),
            correctOptionIndex = 0,
            explanation = "Білки-канали пронизують усю товщину клітинної мембрани для вибіркового транспорту іонів."
        )
    )

    // ==================== CURATED: FUNCTIONS, INTERACTIONS, CONNECTIVE & CELLS ====================

    private fun curatedFunctionQuestions(): List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "qf_c1", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Яка головна функція легень у взаємодії із серцем?",
            targetPartId = "lungs", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Синтез інсуліну та жовчі", "Насичення крові киснем і виведення CO₂", "Створення червоних кров'яних тілець", "Подрібнення білків"),
            correctOptionIndex = 1,
            explanation = "В альвеолах легень кисень переходить у капіляри крові, а вуглекислий газ видихається назовні."
        ),
        QuizQuestion(
            id = "qf_c2", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Як нирки допомагають підтримувати міцність скелета?",
            targetPartId = "kidneys", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Виробляють жовч", "Активують вітамін D для засвоєння кальцію", "Фізично скріплюють ребра", "Утворюють меніски"),
            correctOptionIndex = 1,
            explanation = "Активний вітамін D (кальцитріол) з нирок забезпечує всмоктування кальцію в кишечнику."
        ),
        QuizQuestion(
            id = "qf_c3", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Який внутрішній орган має найвищу здатність до регенерації тканини?",
            targetPartId = "liver", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Серце", "Печінка", "Легені", "Сечовий міхур"),
            correctOptionIndex = 1,
            explanation = "Гепатоцити печінки здатні відновити повний об'єм органу навіть із 25% збереженої тканини."
        ),
        QuizQuestion(
            id = "qf_c4", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Які органели клітини виробляють основну частину енергії АТФ?",
            targetPartId = "cell_mitochondria", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.CELL,
            options = listOf("Рибосоми", "Лізосоми", "Мітохондрії", "Центріолі"),
            correctOptionIndex = 2,
            explanation = "Мітохондрії виконують клітинне дихання й утворюють молекули АТФ для роботи м'язів та мозку."
        ),
        QuizQuestion(
            id = "qf_c5", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Які клітини кісткової тканини БУДУЮТЬ нову кістку?",
            targetPartId = "bone_cells", showTargetHighlightedIn3D = false, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Остеобласти", "Остеокласти", "Нейрони", "Гепатоцити"),
            correctOptionIndex = 0,
            explanation = "Остеобласти відкладають колагеновий матрикс і мінералізують його солями кальцію."
        ),
        QuizQuestion(
            id = "qf_c6", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Які клітини, навпаки, розсмоктують стару кісткову тканину під час оновлення скелета?",
            targetPartId = "bone_cells", showTargetHighlightedIn3D = false, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Остеобласти", "Остеокласти", "Міоцити", "Еритроцити"),
            correctOptionIndex = 1,
            explanation = "Баланс між остеобластами та остеокластами підтримує кістки міцними й легкими."
        ),
        QuizQuestion(
            id = "qf_c7", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Які зрілі клітини сидять у лакунах кісткового матриксу та реагують на навантаження?",
            targetPartId = "bone_cells", showTargetHighlightedIn3D = false, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Остеоцити", "Альвеолоцити", "Кардіоміоцити", "Лейкоцити"),
            correctOptionIndex = 0,
            explanation = "Остеоцити утворюють мережу відростків і сигналізують, де потрібно посилити кістку."
        ),
        QuizQuestion(
            id = "qf_c8", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Які клітини переважають у гіаліновому та менісковому хрящі?",
            targetPartId = "conn_knee_cartilage", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Хондроцити", "Гепатоцити", "Остеокласти", "Кератиноцити"),
            correctOptionIndex = 0,
            explanation = "Хондроцити синтезують гнучкий матрикс із колагену II типу та протеогліканів."
        ),
        QuizQuestion(
            id = "qf_c9", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Які клітини синтезують міцні колагенові волокна у зв'язках і сухожиллях?",
            targetPartId = "conn_achilles", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Фібробласти (теноцити)", "Еритроцити", "Нейрони", "Подоцити"),
            correctOptionIndex = 0,
            explanation = "Фібробласти й спеціалізовані теноцити формують паралельні пучки колагену I типу."
        ),
        QuizQuestion(
            id = "qf_c10", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "У чому полягає головна роль апарату Гольджі?",
            targetPartId = "cell_golgi", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.CELL,
            options = listOf("Модифікація та пакування білків у везикули", "Зберігання ДНК", "Окислення глюкози до CO₂", "Створення кісток"),
            correctOptionIndex = 0,
            explanation = "Апарат Гольджі сортує синтезовані білки й відправляє їх до мембрани або лізосом."
        ),
        QuizQuestion(
            id = "qf_c11", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Які органели синтезують білки за матрицею мРНК?",
            targetPartId = "cell_ribosomes", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.CELL,
            options = listOf("Рибосоми", "Лізосоми", "Центріолі", "Мітохондрії"),
            correctOptionIndex = 0,
            explanation = "Рибосоми збирають поліпептидні ланцюжки з амінокислот (процес трансляції)."
        ),
        QuizQuestion(
            id = "qf_c12", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Яку функцію виконують лізосоми в клітині?",
            targetPartId = "cell_lysosomes", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.CELL,
            options = listOf("Перетравлюють відпрацьовані структури та мікроби", "Кодують гени", "Відводять CO₂", "Передають нервові імпульси"),
            correctOptionIndex = 0,
            explanation = "Лізосоми містять кислі ферменти гідролази для утилізації клітинного «сміття»."
        ),
        QuizQuestion(
            id = "qf_c13", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Який тип клітин утворює функціональну одиницю нирки (нефрон)?",
            targetPartId = "kidneys", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Фільтраційні клітини (подоцити) й епітелій канальців", "Кардіоміоцити", "Хондроцити", "Остеобласти"),
            correctOptionIndex = 0,
            explanation = "У кожній нирці близько мільйона нефронів очищають кров і регулюють баланс води та солей."
        ),
        QuizQuestion(
            id = "qf_c14", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Яку головну речовину виділяє печінка для розщеплення жирів у кишечнику?",
            targetPartId = "liver", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Жовч", "Хлоридну кислоту", "Інсулін", "Адреналін"),
            correctOptionIndex = 0,
            explanation = "Жовч емульгує жири, полегшуючи їх подальше розщеплення травними ферментами."
        ),
        QuizQuestion(
            id = "qf_c15", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Яка роль хлоридної кислоти в шлунку?",
            targetPartId = "stomach", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Активує пепсин і знешкоджує бактерії", "Переносить кисень", "Будує хрящі", "Виробляє сечу"),
            correctOptionIndex = 0,
            explanation = "Кисле середовище (pH ≈ 1,5–2) запускає розщеплення білків та захищає травний канал від мікробів."
        ),
        QuizQuestion(
            id = "qf_c16", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Який орган відповідає за утворення червоних і білих клітин крові (гемопоез)?",
            targetPartId = "pelvis", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Червоний кістковий мозок у плоских кістках", "Легені", "Сечовий міхур", "Хрящ коліна"),
            correctOptionIndex = 0,
            explanation = "Кістки таза, грудина, ребра та тіла хребців містять червоний кістковий мозок — головну «фабрику» крові."
        ),
        QuizQuestion(
            id = "qf_c17", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Чим сухожилля принципово відрізняється від зв'язки?",
            targetPartId = "conn_achilles", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Сухожилля з'єднує м'яз із кісткою, а зв'язка — кістку з кісткою", "Сухожилля є лише в черепі", "Зв'язки виробляють кров", "Між ними немає різниці"),
            correctOptionIndex = 0,
            explanation = "Сухожилля передає силу м'язового скорочення, тоді як зв'язка стабілізує суглоб."
        ),
        QuizQuestion(
            id = "qf_c18", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Яку функцію виконують мікротрубочки цитоскелета?",
            targetPartId = "cell_cytoskeleton", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.CELL,
            options = listOf("Тримають форму клітини й слугують «рейками» для везикул", "Здійснюють фотосинтез", "Зберігають кальцій у кістці", "Переробляють жовч"),
            correctOptionIndex = 0,
            explanation = "Білки-мотори (кінезин, динеїн) переміщують вантажі вздовж мікротрубочок."
        ),
        QuizQuestion(
            id = "qf_c19", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Яка роль центросоми під час мітозу (поділу клітини)?",
            targetPartId = "cell_centrosome", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.CELL,
            options = listOf("Організує веретено поділу для розтягування хромосом", "Виробляє соляну кислоту", "Синтезує колаген", "Розчиняє кістку"),
            correctOptionIndex = 0,
            explanation = "Центріолі розходяться до полюсів клітини й гарантують точний розподіл ДНК."
        ),
        QuizQuestion(
            id = "qf_c20", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Що забезпечує клітинна мембрана (плазмалема)?",
            targetPartId = "cell_membrane", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.CELL,
            options = listOf("Вибіркову проникність і захист внутрішнього середовища клітини", "Лише механічне руйнування", "Засвоєння кальцію в нирках", "Дихання легень"),
            correctOptionIndex = 0,
            explanation = "Фосфоліпідний бішар із білками контролює вхід поживних речовин і вихід продуктів обміну."
        ),
        QuizQuestion(
            id = "qf_c21", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Яка роль іонних каналів у мембрані нервових та м'язових клітин?",
            targetPartId = "cell_channels", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.CELL,
            options = listOf("Пропускають іони Na⁺, K⁺, Ca²⁺ для генерації імпульсу", "Синтезують рибосоми", "Накопичують глікоген", "Формують волосся"),
            correctOptionIndex = 0,
            explanation = "Швидке відкриття іонних каналів створює потенціал дії для передачі сигналу й скорочення м'язів."
        ),
        QuizQuestion(
            id = "qf_c22", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Які основні білки взаємодіють для скорочення м'язових волокон?",
            targetPartId = "muscle_biceps", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Актин і міозин", "Колаген і еластин", "Кератин і меланін", "Інсулін і пепсин"),
            correctOptionIndex = 0,
            explanation = "Ковзання ниток актину й міозину з витратою АТФ створює м'язову силу."
        ),
        QuizQuestion(
            id = "qf_c23", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Яка функція хрестоподібних зв'язок у колінному суглобі?",
            targetPartId = "conn_knee_cartilage", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Запобігають зміщенню гомілки вперед і назад відносно стегна", "Виробляють синовіальну рідину", "Розгинають стопу", "Зберігають залізо"),
            correctOptionIndex = 0,
            explanation = "Передня й задня хрестоподібні зв'язки є ключовими стабілізаторами коліна під час бігу та поворотів."
        ),
        QuizQuestion(
            id = "qf_c24", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Яку функцію виконує пульпозне ядро міжхребцевого диска?",
            targetPartId = "conn_intervertebral_discs", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Амортизує поштовхи та рівномірно розподіляє тиск", "Утворює нервові імпульси", "Синтезує еритроцити", "Виділяє ферменти"),
            correctOptionIndex = 0,
            explanation = "Желеподібне ядро, оточене фіброзним кільцем, гасить удари при ходьбі та стрибках."
        ),
        QuizQuestion(
            id = "qf_c25", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Як скорочення діафрагми впливає на дихання?",
            targetPartId = "conn_fascia_diaphragm", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ALL,
            options = listOf("Опускається вниз, збільшує об'єм грудей і викликає вдих", "Піднімає печінку вгору", "Виштовхує їжу з кишечника", "Зупиняє кровообіг"),
            correctOptionIndex = 0,
            explanation = "Опускання купола діафрагми створює від'ємний тиск у грудній клітці, затягуючи повітря в легені."
        ),
        QuizQuestion(
            id = "qf_c26", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Яку функцію виконують синоартрози (шви) черепа?",
            targetPartId = "parietal_bone", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Міцно зрощують кістки черепа, захищаючи мозок", "Забезпечують обертання голови на 180°", "Скорочуються при вдиху", "Накопичують жовч"),
            correctOptionIndex = 0,
            explanation = "Нерухомі фіброзні шви формують цілісну захисну коробку навколо головного мозку."
        ),
        QuizQuestion(
            id = "qf_c27", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Чим зумовлене подвійне серцеве скорочення («луб-дуб»)?",
            targetPartId = "heart", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Закриттям стулкових та півмісяцевих клапанів серця", "Тертям серця об ребра", "Скороченням діафрагми", "Рухом повітря в трахеї"),
            correctOptionIndex = 0,
            explanation = "Перший тон виникає при закритті AV-клапанів, другий — при закритті аортального та легеневого клапанів."
        ),
        QuizQuestion(
            id = "qf_c28", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Яка основна відмінність між гладкою та шорсткою ЕПС?",
            targetPartId = "cell_er", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.CELL,
            options = listOf("Шорстка вкрита рибосомами (синтез білків), гладка створює ліпіди", "Гладка лежить поза клітиною", "Шорстка виробляє АТФ", "Різниці немає"),
            correctOptionIndex = 0,
            explanation = "Рибосоми надають шорсткій ЕПС зернистого вигляду та спеціалізують її на секреторних білках."
        ),
        QuizQuestion(
            id = "qf_c29", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Які клітини утворюють зовнішній ізолюючий шар, а також передають нервові сигнали у мозку?",
            targetPartId = "brain", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Нейрони та клітини глії", "Остеоцити та остеобласти", "Міоцити та теноцити", "Хондроцити"),
            correctOptionIndex = 0,
            explanation = "Нейрони проводять електричні імпульси, а глія живить, підтримує й мієлінізує їхні відростки."
        ),
        QuizQuestion(
            id = "qf_c30", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Який процес відбувається у ворсинках тонкого кишечника?",
            targetPartId = "intestines", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Всмоктування поживних речовин у кров і лімфу", "Газообмін кисню", "Вироблення жовчі", "Синтез інсуліну"),
            correctOptionIndex = 0,
            explanation = "Мільйони мікроворсинок збільшують площу всмоктування кишечника у сотні разів."
        ),
        QuizQuestion(
            id = "qf_c31", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Що робить м'яз детрузор стінки сечового міхура?",
            targetPartId = "bladder", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Розслабляється при наповненні та скорочується під час сечовипускання", "Перекачує артеріальну кров", "Згинає стегно", "Підтримує хребет"),
            correctOptionIndex = 0,
            explanation = "Гладкомязовий шар детрузора дозволяє міхуру розтягуватися до 400–600 мл."
        ),
        QuizQuestion(
            id = "qf_c32", category = QuizCategory.ORGAN_FUNCTIONS, mode = QuizMode.CLASSIC,
            prompt = "Чому в трахеї хрящові кільця не замкнені ззаду (у формі літери С)?",
            targetPartId = "trachea", showTargetHighlightedIn3D = true, layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Щоб стравохід позаду міг розширюватися під час ковтання їжі", "Для кращого перетравлення жирів", "Щоб серце могло пульсувати", "Для економії кальцію"),
            correctOptionIndex = 0,
            explanation = "Задня м'яка стінка трахеї прилягає до стравоходу й легко пропускає харчову грудку."
        )
    )

    // ==================== DERIVED: BONE NAMES (Latin <-> Ukrainian for ALL catalog bones) ====================

    private fun derivedBoneNameQuestions(parts: List<AnatomyPart>): List<QuizQuestion> {
        val bones = parts.filter { it.category == AnatomyCategory.BONE && it.nameLat.isNotBlank() }
        val allUk = bones.map { shortUkName(it.nameUk) }.distinct()
        val allLat = bones.map { it.nameLat.trim() }.distinct()
        val out = ArrayList<QuizQuestion>(bones.size * 2 + 10)

        bones.forEachIndexed { idx, bone ->
            val uk = shortUkName(bone.nameUk)
            val lat = bone.nameLat.trim()

            // Question 1: Latin -> Ukrainian
            val (ukOpts, ukCorrect) = buildFourOptions(uk, allUk, seed = 1001 + idx * 17)
            out.add(
                QuizQuestion(
                    id = "qb_lat2uk_${bone.id}",
                    category = QuizCategory.BONE_NAMES,
                    mode = QuizMode.CLASSIC,
                    prompt = "Як українською перекладається латинська назва кістки «$lat»?",
                    targetPartId = bone.id,
                    showTargetHighlightedIn3D = true,
                    layerModeFor3D = LayerMode.SKELETON,
                    options = ukOpts,
                    correctOptionIndex = ukCorrect,
                    explanation = "$uk ($lat) — ${bone.shortSummary}",
                    hintUk = "Ділянка: ${bone.region}"
                )
            )

            // Question 2: Ukrainian -> Latin
            val (latOpts, latCorrect) = buildFourOptions(lat, allLat, seed = 2003 + idx * 23)
            out.add(
                QuizQuestion(
                    id = "qb_uk2lat_${bone.id}",
                    category = QuizCategory.BONE_NAMES,
                    mode = QuizMode.CLASSIC,
                    prompt = "Яка офіційна латинська назва відповідає кістці «$uk»?",
                    targetPartId = bone.id,
                    showTargetHighlightedIn3D = true,
                    layerModeFor3D = LayerMode.SKELETON,
                    options = latOpts,
                    correctOptionIndex = latCorrect,
                    explanation = "$uk у міжнародній номенклатурі Terminologia Anatomica позначається як «$lat».",
                    hintUk = "Ділянка: ${bone.region}"
                )
            )
        }

        return out
    }

    // ==================== DERIVED: ORGAN & ANATOMY LOCATION (for organs, muscles, tissues, bones) ====================

    private fun derivedLocationQuestions(parts: List<AnatomyPart>): List<QuizQuestion> {
        val locParts = parts.filter { it.region.isNotBlank() && it.id != "bone_cells" }
        val allRegions = locParts.map { it.region.trim() }.distinct()
        val allNames = locParts.map { shortUkName(it.nameUk) }.distinct()
        val out = ArrayList<QuizQuestion>(locParts.size + 40)

        locParts.forEachIndexed { idx, part ->
            val uk = shortUkName(part.nameUk)
            val region = part.region.trim()
            val layer = when (part.category) {
                AnatomyCategory.CELL -> LayerMode.CELL
                AnatomyCategory.ORGAN -> LayerMode.ORGANS
                AnatomyCategory.BONE -> LayerMode.SKELETON
                else -> LayerMode.ALL
            }

            // 1. Structure -> anatomical region
            val (regOpts, regCorrect) = buildFourOptions(region, allRegions, seed = 3107 + idx * 31)
            out.add(
                QuizQuestion(
                    id = "ql_reg_${part.id}",
                    category = QuizCategory.ORGAN_LOCATION,
                    mode = QuizMode.CLASSIC,
                    prompt = "У якій анатомічній ділянці знаходиться «$uk» (${part.nameLat})?",
                    targetPartId = part.id,
                    showTargetHighlightedIn3D = true,
                    layerModeFor3D = layer,
                    options = regOpts,
                    correctOptionIndex = regCorrect,
                    explanation = "$uk розташовується у ділянці «$region». ${part.shortSummary}",
                    hintUk = "Зверни увагу на підсвічену зону 3D-моделі"
                )
            )

            // 2. For organs, muscles, connective tissue, and organelles -> ask reverse "What lies in..."
            if (part.category != AnatomyCategory.BONE) {
                val sameCatNames = locParts
                    .filter { it.category == part.category }
                    .map { shortUkName(it.nameUk) }
                val distractors = if (sameCatNames.size >= 4) sameCatNames else allNames
                val (nameOpts, nameCorrect) = buildFourOptions(uk, distractors, seed = 4211 + idx * 19)
                val catHint = when (part.category) {
                    AnatomyCategory.ORGAN -> "внутрішній орган"
                    AnatomyCategory.MUSCLE -> "м'яз"
                    AnatomyCategory.CONNECTIVE -> "сполучнотканинна структура"
                    AnatomyCategory.CELL -> "клітинна органела"
                    AnatomyCategory.BONE -> "кістка"
                }
                out.add(
                    QuizQuestion(
                        id = "ql_rev_${part.id}",
                        category = QuizCategory.ORGAN_LOCATION,
                        mode = QuizMode.CLASSIC,
                        prompt = "Яка структура ($catHint) розташована у зоні «$region»?",
                        targetPartId = part.id,
                        showTargetHighlightedIn3D = true,
                        layerModeFor3D = layer,
                        options = nameOpts,
                        correctOptionIndex = nameCorrect,
                        explanation = "У ділянці «$region» розміщується $uk (${part.nameLat}).",
                        hintUk = part.shortSummary
                    )
                )
            }
        }

        return out
    }

    // ==================== DERIVED: FUNCTIONS, INTERACTIONS & CELL STRUCTURES ====================

    private fun derivedFunctionQuestions(parts: List<AnatomyPart>): List<QuizQuestion> {
        val functionalParts = parts.filter { it.functions.isNotEmpty() && it.nameUk.isNotBlank() }
        val out = ArrayList<QuizQuestion>(functionalParts.size + 40)

        functionalParts.forEachIndexed { idx, part ->
            val uk = shortUkName(part.nameUk)
            val sameCatNames = functionalParts
                .filter { it.category == part.category }
                .map { shortUkName(it.nameUk) }
                .distinct()
            val allNames = functionalParts.map { shortUkName(it.nameUk) }.distinct()
            val pool = if (sameCatNames.size >= 4) sameCatNames else allNames
            val layer = when (part.category) {
                AnatomyCategory.CELL -> if (part.id == "bone_cells") LayerMode.SKELETON else LayerMode.CELL
                AnatomyCategory.ORGAN -> LayerMode.ORGANS
                AnatomyCategory.BONE -> LayerMode.SKELETON
                else -> LayerMode.ALL
            }

            // First primary function -> ask which part performs it
            val fnText = part.functions.first().trim()
            val (opts, correctIdx) = buildFourOptions(uk, pool, seed = 5309 + idx * 29)
            out.add(
                QuizQuestion(
                    id = "qf_fn1_${part.id}",
                    category = QuizCategory.ORGAN_FUNCTIONS,
                    mode = QuizMode.CLASSIC,
                    prompt = "Яка анатомічна структура виконує функцію: «$fnText»?",
                    targetPartId = part.id,
                    showTargetHighlightedIn3D = true,
                    layerModeFor3D = layer,
                    options = opts,
                    correctOptionIndex = correctIdx,
                    explanation = "$uk (${part.nameLat}): $fnText.",
                    hintUk = "Ділянка: ${part.region}"
                )
            )

            // Secondary function for organs, muscles, connective tissue, and cells
            if (part.category != AnatomyCategory.BONE && part.functions.size >= 2) {
                val fn2 = part.functions[1].trim()
                val (opts2, correctIdx2) = buildFourOptions(uk, pool, seed = 6733 + idx * 37)
                out.add(
                    QuizQuestion(
                        id = "qf_fn2_${part.id}",
                        category = QuizCategory.ORGAN_FUNCTIONS,
                        mode = QuizMode.CLASSIC,
                        prompt = "Для якої структури характерна роль: «$fn2»?",
                        targetPartId = part.id,
                        showTargetHighlightedIn3D = true,
                        layerModeFor3D = layer,
                        options = opts2,
                        correctOptionIndex = correctIdx2,
                        explanation = "$uk (${part.nameLat}) також забезпечує: $fn2.",
                        hintUk = "Шукай у розділі «${part.region}»"
                    )
                )
            }
        }

        return out
    }

    // ==================== DEDICATED: TYPE BONE NAME IN LATIN (ALL 42+ BONES + TINY SUB-BONES) ====================

    private fun expandAcceptedLatin(primary: String, extra: List<String> = emptyList()): List<String> {
        val base = LinkedHashSet<String>()
        val clean = primary.substringBefore("(").trim()
        base.add(clean)
        if (clean.startsWith("Os ", ignoreCase = true)) {
            base.add(clean.removePrefix("Os ").removePrefix("os ").trim())
        }
        if (clean.startsWith("Ossa ", ignoreCase = true)) {
            base.add(clean.removePrefix("Ossa ").removePrefix("ossa ").trim())
        }
        if (clean.contains("/")) {
            clean.split("/").forEach { part ->
                val p = part.trim()
                if (p.isNotEmpty()) {
                    base.add(p)
                    if (p.startsWith("Os ", ignoreCase = true)) base.add(p.substring(3).trim())
                }
            }
        }
        extra.forEach { base.add(it.trim()) }
        return base.filter { it.isNotBlank() }.toList()
    }

    private fun derivedTypeLatinBoneQuestions(parts: List<AnatomyPart>): List<QuizQuestion> {
        val partById = parts.associateBy { it.id }
        val allEntries = Full206BonesData.all206Bones + Full206BonesData.extraSubPartsForLatin
        val out = ArrayList<QuizQuestion>(allEntries.size + 4)

        allEntries.forEach { entry ->
            val part = partById[entry.targetPartId]
            val summary = part?.shortSummary ?: entry.hintUk
            val firstLetters = entry.latinName.take(3)
            val aliases = LinkedHashSet<String>()
            aliases.addAll(expandAcceptedLatin(entry.latinName, entry.extraLatinAliases))
            entry.extraLatinAliases.forEach { alias ->
                aliases.addAll(expandAcceptedLatin(alias))
            }
            val sceneTargetId = when {
                entry.id.startsWith("b_") -> entry.id
                entry.id.startsWith("sub_manubrium") || entry.id.startsWith("sub_corpus") || entry.id.startsWith("sub_xiphoideus") -> "b_sternum"
                else -> "b_coxae_dx"
            }
            out.add(
                QuizQuestion(
                    id = "qt_lat_${entry.id}",
                    category = QuizCategory.BONE_NAMES,
                    mode = QuizMode.TYPE_LATIN,
                    prompt = "Введи латинську назву кістки: «${entry.ukName}».",
                    targetPartId = sceneTargetId,
                    showTargetHighlightedIn3D = true,
                    layerModeFor3D = LayerMode.SKELETON,
                    explanation = "Офіційна назва за Terminologia Anatomica: ${entry.latinName}. $summary",
                    hintUk = "${entry.region} · ${entry.hintUk} · починається на «$firstLetters…»",
                    canonicalLatinAnswer = entry.latinName,
                    acceptedLatinAnswers = aliases.filter { it.isNotBlank() }.toList()
                )
            )
        }

        return out
    }

    // ==================== EXPANDED INTERACTIVE 3D FIND CHALLENGES (ALL 206 BONES + ORGANS + CELLS) ====================

    private fun curated3DFindQuestions(): List<QuizQuestion> {
        val out = ArrayList<QuizQuestion>(240)

        // 1. ALL 206 individual human bones mapped strictly 1-to-1 to their own 3D ScenePart IDs
        Full206BonesData.all206Bones.forEach { bone ->
            out.add(
                QuizQuestion(
                    id = "q3d_${bone.id}",
                    category = QuizCategory.BONE_NAMES,
                    mode = QuizMode.FIND_IN_3D,
                    prompt = "Знайди та торкнися в 3D: ${bone.ukName} (${bone.latinName}).",
                    targetPartId = bone.id,
                    showTargetHighlightedIn3D = false,
                    layerModeFor3D = LayerMode.SKELETON,
                    explanation = "${bone.ukName} (${bone.latinName}) — розділ «${bone.region}». ${bone.hintUk}.",
                    hintUk = bone.hintUk
                )
            )
        }

        // Pelvic anatomical landmarks mapped to the individual fused Os coxae bones
        out.add(
            QuizQuestion(
                "q3d_sub_ischium",
                QuizCategory.BONE_NAMES,
                QuizMode.FIND_IN_3D,
                "Знайди та торкнися правої ТАЗОВОЇ кістки в ділянці сідничного горба (Os coxae dextrum).",
                "b_coxae_dx",
                false,
                LayerMode.SKELETON,
                explanation = "Сіднична частина входить до складу зрощеної правої тазової кістки (Os coxae dextrum).",
                hintUk = "Права сторона таза, нижній задній край"
            )
        )
        out.add(
            QuizQuestion(
                "q3d_sub_pubis",
                QuizCategory.BONE_NAMES,
                QuizMode.FIND_IN_3D,
                "Знайди та торкнися лівої ТАЗОВОЇ кістки в ділянці лобкового симфізу (Os coxae sinistrum).",
                "b_coxae_sin",
                false,
                LayerMode.SKELETON,
                explanation = "Лобкова частина входить до складу зрощеної лівої тазової кістки (Os coxae sinistrum).",
                hintUk = "Ліва сторона таза спереду знизу"
            )
        )

        // 2. ORGAN_LOCATION (3D)
        out.addAll(
            listOf(
                QuizQuestion("q3d_l1", QuizCategory.ORGAN_LOCATION, QuizMode.FIND_IN_3D, "Знайди та торкнися СЕРЦЯ (Cor).", "heart", false, LayerMode.ORGANS, explanation = "Розташоване між легенями трохи ліворуч за грудиною.", hintUk = "Пульсує в центрі грудей"),
                QuizQuestion("q3d_l2", QuizCategory.ORGAN_LOCATION, QuizMode.FIND_IN_3D, "Торкнися ПЕЧІНКИ (Hepar).", "liver", false, LayerMode.ORGANS, explanation = "Займає праве підребер'я під діафрагмою.", hintUk = "Справа під ребрами"),
                QuizQuestion("q3d_l3", QuizCategory.ORGAN_LOCATION, QuizMode.FIND_IN_3D, "Оберни модель спиною та торкнися НИРОК (Renes).", "kidneys", false, LayerMode.ORGANS, explanation = "Лежать заочеревинно з боків поперекового хребта.", hintUk = "Поверни модель спиною"),
                QuizQuestion("q3d_l4", QuizCategory.ORGAN_LOCATION, QuizMode.FIND_IN_3D, "Знайди ШЛУНОК (Gaster).", "stomach", false, LayerMode.ORGANS, explanation = "Лежить ліворуч у верхній частині живота.", hintUk = "Зліва від печінки"),
                QuizQuestion("q3d_l5", QuizCategory.ORGAN_LOCATION, QuizMode.FIND_IN_3D, "Натисни на ТРАХЕЮ (Trachea).", "trachea", false, LayerMode.ORGANS, explanation = "Іде строго по серединній лінії шиї.", hintUk = "Трубка над легенями"),
                QuizQuestion("q3d_l6", QuizCategory.ORGAN_LOCATION, QuizMode.FIND_IN_3D, "Знайди ЛЕГЕНІ (Pulmones).", "lungs", false, LayerMode.ORGANS, explanation = "Заповнюють більшу частину грудної порожнини.", hintUk = "Парні органи по боках серця"),
                QuizQuestion("q3d_l7", QuizCategory.ORGAN_LOCATION, QuizMode.FIND_IN_3D, "Знайди СЕЧОВИЙ МІХУР (Vesica urinaria).", "bladder", false, LayerMode.ORGANS, explanation = "Схований за лобковими кістками малого таза.", hintUk = "Низ тазової порожнини"),
                QuizQuestion("q3d_l8", QuizCategory.ORGAN_LOCATION, QuizMode.FIND_IN_3D, "Торкнися ГОЛОВНОГО МОЗКУ (Encephalon).", "brain", false, LayerMode.ORGANS, explanation = "Повністю захищений черепною коробкою.", hintUk = "Усередині черепа"),
                QuizQuestion("q3d_l9", QuizCategory.ORGAN_LOCATION, QuizMode.FIND_IN_3D, "Знайди КИШЕЧНИК (Intestinum).", "intestines", false, LayerMode.ORGANS, explanation = "Займає центр і низ черевної порожнини.", hintUk = "Нижче шлунка")
            )
        )

        // 3. ORGAN_FUNCTIONS, CONNECTIVE TISSUES & EXPANDED 3D CELL ORGANELLES
        out.addAll(
            listOf(
                QuizQuestion("q3d_f1", QuizCategory.ORGAN_FUNCTIONS, QuizMode.FIND_IN_3D, "Торкнися органу, що насичує кров киснем і виводить CO₂.", "lungs", false, LayerMode.ORGANS, explanation = "Газообмін відбувається в альвеолах легень.", hintUk = "Парні органи в грудній клітці"),
                QuizQuestion("q3d_f2", QuizCategory.ORGAN_FUNCTIONS, QuizMode.FIND_IN_3D, "Торкнися органу, що активує вітамін D і фільтрує кров.", "kidneys", false, LayerMode.ORGANS, explanation = "Нирки підтримують чистоту крові та міцність кісток.", hintUk = "Оберни модель ззаду"),
                QuizQuestion("q3d_f3", QuizCategory.ORGAN_FUNCTIONS, QuizMode.FIND_IN_3D, "Торкнися органу, який виробляє жовч і очищає кров від токсинів.", "liver", false, LayerMode.ORGANS, explanation = "Печінка — головна біохімічна лабораторія організму.", hintUk = "Праве підребер'я"),
                QuizQuestion("q3d_f4", QuizCategory.ORGAN_FUNCTIONS, QuizMode.FIND_IN_3D, "У 3D-клітині натисни на «командний центр» із ДНК (Ядро).", "cell_nucleus", false, LayerMode.CELL, explanation = "Ядро зберігає генетичний код.", hintUk = "Велика фіолетова сфера в центрі клітини"),
                QuizQuestion("q3d_f5", QuizCategory.ORGAN_FUNCTIONS, QuizMode.FIND_IN_3D, "Знайди в 3D-клітині «електростанції» АТФ (Мітохондрії).", "cell_mitochondria", false, LayerMode.CELL, explanation = "Виробляють енергію клітинного дихання.", hintUk = "Овальні структури з гребенями"),
                QuizQuestion("q3d_f6", QuizCategory.ORGAN_FUNCTIONS, QuizMode.FIND_IN_3D, "Торкнися структури, яка пакує білки у везикули (Апарат Гольджі).", "cell_golgi", false, LayerMode.CELL, explanation = "Сплющені цистерни поруч із ЕПС.", hintUk = "Шаруваті дуги біля центру"),
                QuizQuestion("q3d_f7", QuizCategory.ORGAN_FUNCTIONS, QuizMode.FIND_IN_3D, "Знайди в 3D-клітині шорстку ЕПС навколо ядра.", "cell_er", false, LayerMode.CELL, explanation = "Синтезує мембранні та секреторні білки.", hintUk = "Мембранні канали біля ядра"),
                QuizQuestion("q3d_f8", QuizCategory.ORGAN_FUNCTIONS, QuizMode.FIND_IN_3D, "Знайди органели перетравлення відходів (Лізосоми).", "cell_lysosomes", false, LayerMode.CELL, explanation = "Містять ферменти гідролази при кислому pH.", hintUk = "Зеленуваті пухирці в цитоплазмі"),
                QuizQuestion("q3d_f9", QuizCategory.ORGAN_FUNCTIONS, QuizMode.FIND_IN_3D, "Торкнися найміцнішого сухожилля гомілки (Ахіллове сухожилля).", "conn_achilles", false, LayerMode.ALL, explanation = "З'єднує литковий м'яз із п'ятковою кісткою.", hintUk = "Позаду гомілковостопного суглоба"),
                QuizQuestion("q3d_f10", QuizCategory.ORGAN_FUNCTIONS, QuizMode.FIND_IN_3D, "У 3D-клітині знайди ПЕРОКСИСОМИ (знешкоджують перекис водню).", "cell_peroxisomes", false, LayerMode.CELL, explanation = "Пероксисоми містять каталазу для розщеплення H₂O₂ і довгих жирних кислот.", hintUk = "Оранжеві кулясті органели в цитоплазмі"),
                QuizQuestion("q3d_f11", QuizCategory.ORGAN_FUNCTIONS, QuizMode.FIND_IN_3D, "У 3D-клітині знайди ГЛАДКУ ЕПС (синтез ліпідів і депо кальцію).", "cell_smooth_er", false, LayerMode.CELL, explanation = "Гладка ЕПС не має рибосом і відповідає за ліпіди й детоксикацію.", hintUk = "Сині гладкі трубочки позаду/внизу шорсткої ЕПС"),
                QuizQuestion("q3d_f12", QuizCategory.ORGAN_FUNCTIONS, QuizMode.FIND_IN_3D, "Знайди в 3D-клітині СЕКРЕТОРНІ ВЕЗИКУЛИ біля апарату Гольджі.", "cell_vesicles", false, LayerMode.CELL, explanation = "Перевозять білки, гормони та нейромедіатори до клітинної мембрани.", hintUk = "Малі бірюзові кульки біля краю Гольджі"),
                QuizQuestion("q3d_f13", QuizCategory.ORGAN_FUNCTIONS, QuizMode.FIND_IN_3D, "Знайди в 3D-клітині ЦЕНТРОСОМУ (центріолі поділу).", "cell_centrosome", false, LayerMode.CELL, explanation = "Організує веретено поділу та мікротрубочки цитоскелета.", hintUk = "Пара перпендикулярних золотистих циліндрів")
            )
        )

        return out
    }
}
