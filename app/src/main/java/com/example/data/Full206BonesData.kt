package com.example.data

/**
 * Complete catalog of ALL 206 individual bones of the adult human skeleton
 * (Terminologia Anatomica), mapped to their exact 3D ScenePart mesh IDs.
 *
 * Breakdown:
 * - Axial skeleton: 80 bones (8 cranial + 14 facial + 6 ear ossicles + 1 hyoid + 26 vertebral + 25 thoracic cage)
 * - Appendicular skeleton: 126 bones (64 upper limb + 62 lower limb)
 * Total = 206 bones.
 */
object Full206BonesData {

    data class SingleBoneEntry(
        val id: String,
        val ukName: String,
        val latinName: String,
        val targetPartId: String,
        val region: String,
        val hintUk: String,
        val extraLatinAliases: List<String> = emptyList()
    )

    private val ROMAN = listOf("", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII")

    val all206Bones: List<SingleBoneEntry> by lazy { buildList(206) {
        // ==================== CRANIUM (8) ====================
        add(SingleBoneEntry("b_frontale", "Лобна кістка", "Os frontale", "frontal_bone", "Череп (мозковий)", "Передня верхня частина черепа", listOf("Frontale")))
        addPair("parietale", "Тім'яна кістка", "Os parietale", "parietal_bone", "Череп (мозковий)", "Склепіння й бічна стінка черепа", neuter = true, baseAliases = listOf("Parietale"))
        add(SingleBoneEntry("b_occipitale", "Потилична кістка", "Os occipitale", "occipital_bone", "Череп (мозковий)", "Задня стінка та основа черепа", listOf("Occipitale")))
        addPair("temporale", "Скронева кістка", "Os temporale", "temporal_bone", "Череп (мозковий)", "Збоку черепа біля вушного ходу", neuter = true, baseAliases = listOf("Temporale"))
        add(SingleBoneEntry("b_sphenoidale", "Клиноподібна кістка", "Os sphenoidale", "sphenoid_bone", "Череп (основа)", "Центр основи черепа у формі метелика", listOf("Sphenoidale")))
        add(SingleBoneEntry("b_ethmoidale", "Решітчаста кістка", "Os ethmoidale", "ethmoid_bone", "Череп (основа)", "Між очницями за переніссям", listOf("Ethmoidale")))

        // ==================== FACIAL SKELETON (14) ====================
        addPair("nasale", "Носова кістка", "Os nasale", "nasal_bone", "Череп (лицьовий)", "Верхня спинка та перенісся носа", neuter = true, baseAliases = listOf("Nasale"))
        addPair("maxilla", "Верхня щелепа", "Maxilla", "maxilla", "Череп (лицьовий)", "Середня зона обличчя з верхніми зубами", feminine = true)
        addPair("lacrimale", "Слізна кістка", "Os lacrimale", "lacrimal_palatine_vomer", "Череп (лицьовий)", "Внутрішня передня стінка очниці", neuter = true, baseAliases = listOf("Lacrimale"))
        addPair("zygomaticum", "Вилична кістка", "Os zygomaticum", "zygomatic_bone", "Череп (лицьовий)", "Виступаючий рельєф щоки під оком", neuter = true, baseAliases = listOf("Zygomaticum"))
        addPair("palatinum", "Піднебінна кістка", "Os palatinum", "lacrimal_palatine_vomer", "Череп (лицьовий)", "Задня частина твердого піднебіння", neuter = true, baseAliases = listOf("Palatinum"))
        addPair("concha_nasalis_inf", "Нижня носова раковина", "Concha nasalis inferior", "lacrimal_palatine_vomer", "Череп (лицьовий)", "Бічна стінка носової порожнини", feminine = true, baseAliases = listOf("Concha inferior"))
        add(SingleBoneEntry("b_vomer", "Леміш", "Vomer", "lacrimal_palatine_vomer", "Череп (лицьовий)", "Задня кісткова частина носової перегородки"))
        add(SingleBoneEntry("b_mandibula", "Нижня щелепа", "Mandibula", "mandible", "Череп (лицьовий)", "Єдина рухома кістка черепа"))

        // ==================== AUDITORY OSSICLES (6) ====================
        addPair("malleus", "Молоточок (слухова кісточка)", "Malleus", "ear_ossicles", "Середнє вухо", "Всередині скроневої кістки біля барабанної перетинки", masculine = true)
        addPair("incus", "Коваделко (слухова кісточка)", "Incus", "ear_ossicles", "Середнє вухо", "Між молоточком і стремінцем", feminine = true)
        addPair("stapes", "Стремінце (найменша кістка тіла)", "Stapes", "ear_ossicles", "Середнє вухо", "Глибина барабанної порожнини біля овального вікна", masculine = true)

        // ==================== HYOID (1) ====================
        add(SingleBoneEntry("b_hyoideum", "Під'язикова кістка", "Os hyoideum", "hyoid_bone", "Шия", "На шиї під нижньою щелепою над гортанню", listOf("Hyoideum")))

        // ==================== VERTEBRAL COLUMN (26) ====================
        add(SingleBoneEntry("b_c1", "Атлант — 1-й шийний хребець (C1)", "Atlas", "atlas_c1", "Хребет (шийний)", "Кісткове кільце безпосередньо під потилицею", listOf("Vertebra cervicalis I", "C1")))
        add(SingleBoneEntry("b_c2", "Аксис — 2-й шийний хребець (C2)", "Axis", "axis_c2", "Хребет (шийний)", "Одразу під атлантом, має зубоподібний відросток", listOf("Vertebra cervicalis II", "C2")))
        for (i in 3..7) {
            add(
                SingleBoneEntry(
                    id = "b_c$i",
                    ukName = "$i-й шийний хребець (C$i)",
                    latinName = "Vertebra cervicalis ${ROMAN[i]}",
                    targetPartId = "cervical_spine",
                    region = "Хребет (шийний)",
                    hintUk = "Шийний відділ хребта (C3–C7), рівень C$i",
                    extraLatinAliases = listOf("C$i", "Vertebra cervicalis $i")
                )
            )
        }
        for (i in 1..12) {
            add(
                SingleBoneEntry(
                    id = "b_t$i",
                    ukName = "$i-й грудний хребець (T$i)",
                    latinName = "Vertebra thoracica ${ROMAN[i]}",
                    targetPartId = "thoracic_spine",
                    region = "Хребет (грудний)",
                    hintUk = "Грудний відділ хребта (T1–T12), з'єднується з $i-ю парою ребер",
                    extraLatinAliases = listOf("T$i", "Th$i", "Vertebra thoracica $i")
                )
            )
        }
        for (i in 1..5) {
            add(
                SingleBoneEntry(
                    id = "b_l$i",
                    ukName = "$i-й поперековий хребець (L$i)",
                    latinName = "Vertebra lumbalis ${ROMAN[i]}",
                    targetPartId = "lumbar_spine",
                    region = "Хребет (поперековий)",
                    hintUk = "Поперековий відділ хребта (L1–L5), рівень L$i",
                    extraLatinAliases = listOf("L$i", "Vertebra lumbalis $i")
                )
            )
        }
        add(SingleBoneEntry("b_sacrum", "Крижова кістка", "Os sacrum", "sacrum", "Хребет (крижі)", "5 зрослих хребців між крилами таза", listOf("Sacrum")))
        add(SingleBoneEntry("b_coccyx", "Куприкова кістка", "Os coccygis", "coccyx", "Хребет (куприк)", "Самий низ хребта під крижами", listOf("Coccyx")))

        // ==================== THORACIC CAGE (25) ====================
        add(SingleBoneEntry("b_sternum", "Грудина", "Sternum", "sternum", "Грудна клітка", "Центральна плоска кістка спереду грудей"))
        for (i in 1..12) {
            val (partId, ribGroup) = when (i) {
                in 1..7 -> "ribs_true" to "справжнє"
                in 8..10 -> "ribs_false" to "несправжнє"
                else -> "ribs_floating" to "коливне"
            }
            add(
                SingleBoneEntry(
                    id = "b_rib_${i}_dx",
                    ukName = "Праве $i-е ребро ($ribGroup)",
                    latinName = "Costa ${ROMAN[i]} dextra",
                    targetPartId = partId,
                    region = "Грудна клітка",
                    hintUk = "Права сторона грудної клітки, $i-й рівень зверху",
                    extraLatinAliases = listOf("Costa ${ROMAN[i]}", "Costa $i dextra", "Costa $i")
                )
            )
            add(
                SingleBoneEntry(
                    id = "b_rib_${i}_sin",
                    ukName = "Ліве $i-е ребро ($ribGroup)",
                    latinName = "Costa ${ROMAN[i]} sinistra",
                    targetPartId = partId,
                    region = "Грудна клітка",
                    hintUk = "Ліва сторона грудної клітки, $i-й рівень зверху",
                    extraLatinAliases = listOf("Costa ${ROMAN[i]}", "Costa $i sinistra", "Costa $i")
                )
            )
        }

        // ==================== UPPER LIMB (64 = 32 × 2) ====================
        addPair("clavicula", "Ключиця", "Clavicula", "clavicle", "Плечовий пояс", "Горизонтально над першим ребром", feminine = true)
        addPair("scapula", "Лопатка", "Scapula", "scapula", "Плечовий пояс", "Плоска трикутна кістка зверху спини", feminine = true)
        addPair("humerus", "Плечова кістка", "Humerus", "humerus", "Верхня кінцівка", "Від плечового до ліктьового суглоба", masculine = true)
        addPair("radius", "Променева кістка", "Radius", "radius", "Верхня кінцівка", "Передпліччя з боку великого пальця", masculine = true)
        addPair("ulna", "Ліктьова кістка", "Ulna", "ulna", "Верхня кінцівка", "Передпліччя з боку мізинця", feminine = true)

        // Carpals (8 × 2 = 16)
        val carpals = listOf(
            "scaphoideum" to Pair("Човноподібна кістка зап'ястка", "Os scaphoideum"),
            "lunatum" to Pair("Півмісяцева кістка зап'ястка", "Os lunatum"),
            "triquetrum" to Pair("Тригранна кістка зап'ястка", "Os triquetrum"),
            "pisiforme" to Pair("Горохоподібна кістка зап'ястка", "Os pisiforme"),
            "trapezium" to Pair("Трапеція (зап'ясток)", "Os trapezium"),
            "trapezoideum" to Pair("Трапецієподібна кістка зап'ястка", "Os trapezoideum"),
            "capitatum" to Pair("Головчаста кістка зап'ястка", "Os capitatum"),
            "hamatum" to Pair("Гачкувата кістка зап'ястка", "Os hamatum")
        )
        for ((key, pair) in carpals) {
            addPair("carpal_$key", pair.first, pair.second, "carpals", "Кисть (зап'ясток)", "Основа кисті (дрібні кістки зап'ястка)", neuter = true, baseAliases = listOf(pair.second.removePrefix("Os ")))
        }

        // Metacarpals (5 × 2 = 10)
        for (i in 1..5) {
            addPair(
                "metacarpal_$i",
                "$i-а п'ясткова кістка",
                "Os metacarpi ${ROMAN[i]}",
                "metacarpals",
                "Кисть (п'ясток)",
                "Середня частина долоні, палець ${ROMAN[i]}",
                neuter = true,
                baseAliases = listOf("Os metacarpale ${ROMAN[i]}", "Os metacarpi $i", "Metacarpal $i")
            )
        }

        // Hand phalanges (14 × 2 = 28)
        addPair("h_ph_1_prox", "Проксимальна фаланга великого пальця кисті", "Phalanx proximalis pollicis", "hand_phalanges", "Кисть (фаланги)", "I палець кисті (ближче до долоні)", feminine = true)
        addPair("h_ph_1_dist", "Дистальна фаланга великого пальця кисті", "Phalanx distalis pollicis", "hand_phalanges", "Кисть (фаланги)", "Кінчик I пальця кисті", feminine = true)
        for (d in 2..5) {
            addPair("h_ph_${d}_prox", "Проксимальна фаланга $d-го пальця кисті", "Phalanx proximalis digiti ${ROMAN[d]} manus", "hand_phalanges", "Кисть (фаланги)", "Основа $d-го пальця руки", feminine = true, baseAliases = listOf("Phalanx proximalis digiti ${ROMAN[d]}", "Phalanx proximalis"))
            addPair("h_ph_${d}_med", "Середня фаланга $d-го пальця кисті", "Phalanx media digiti ${ROMAN[d]} manus", "hand_phalanges", "Кисть (фаланги)", "Середина $d-го пальця руки", feminine = true, baseAliases = listOf("Phalanx media digiti ${ROMAN[d]}", "Phalanx media"))
            addPair("h_ph_${d}_dist", "Дистальна фаланга $d-го пальця кисті", "Phalanx distalis digiti ${ROMAN[d]} manus", "hand_phalanges", "Кисть (фаланги)", "Нігтьовий кінчик $d-го пальця руки", feminine = true, baseAliases = listOf("Phalanx distalis digiti ${ROMAN[d]}", "Phalanx distalis"))
        }

        // ==================== LOWER LIMB (62 = 31 × 2) ====================
        addPair("coxae", "Тазова кістка", "Os coxae", "pelvis", "Тазовий пояс", "Велика кістка таза (зрощені клубова, сіднична й лобкова)", neuter = true, baseAliases = listOf("Os ilium", "Ilium", "Pelvis"))
        addPair("femur", "Стегнова кістка", "Femur", "femur", "Нижня кінцівка", "Найдовша кістка ноги між тазом і коліном", neuter = true)
        addPair("patella", "Колінна чашечка (надколінок)", "Patella", "patella", "Нижня кінцівка", "Спереду колінного суглоба", feminine = true)
        addPair("tibia", "Великогомілкова кістка", "Tibia", "tibia", "Нижня кінцівка", "Товста медіальна кістка гомілки", feminine = true)
        addPair("fibula", "Малогомілкова кістка", "Fibula", "fibula", "Нижня кінцівка", "Тонка зовнішня кістка гомілки", feminine = true)

        // Tarsals (7 × 2 = 14)
        addPair("tarsal_talus", "Таранна кістка стопи", "Talus", "tarsals", "Стопа (передплесно)", "Гомілковостопний суглоб над п'ятковою кісткою", masculine = true)
        addPair("tarsal_calcaneus", "П'яткова кістка стопи", "Calcaneus", "tarsals", "Стопа (передплесно)", "Найбільша кістка п'яти", masculine = true)
        addPair("tarsal_naviculare", "Човноподібна кістка стопи", "Os naviculare", "tarsals", "Стопа (передплесно)", "Внутрішній край склепіння стопи", neuter = true, baseAliases = listOf("Naviculare"))
        addPair("tarsal_cuboideum", "Кубоподібна кістка стопи", "Os cuboideum", "tarsals", "Стопа (передплесно)", "Зовнішній край передплесна стопи", neuter = true, baseAliases = listOf("Cuboideum"))
        addPair("tarsal_cun_med", "Медіальна клиноподібна кістка стопи", "Os cuneiforme mediale", "tarsals", "Стопа (передплесно)", "Внутрішній ряд за човноподібною кісткою", neuter = true, baseAliases = listOf("Cuneiforme mediale"))
        addPair("tarsal_cun_int", "Проміжна клиноподібна кістка стопи", "Os cuneiforme intermedium", "tarsals", "Стопа (передплесно)", "Середня з трьох клиноподібних кісток", neuter = true, baseAliases = listOf("Cuneiforme intermedium"))
        addPair("tarsal_cun_lat", "Латеральна клиноподібна кістка стопи", "Os cuneiforme laterale", "tarsals", "Стопа (передплесно)", "Зовнішня з трьох клиноподібних кісток", neuter = true, baseAliases = listOf("Cuneiforme laterale"))

        // Metatarsals (5 × 2 = 10)
        for (i in 1..5) {
            addPair(
                "metatarsal_$i",
                "$i-а плеснова кістка стопи",
                "Os metatarsi ${ROMAN[i]}",
                "metatarsals",
                "Стопа (плесно)",
                "Середня частина склепіння стопи, промінь ${ROMAN[i]}",
                neuter = true,
                baseAliases = listOf("Os metatarsale ${ROMAN[i]}", "Os metatarsi $i", "Metatarsal $i")
            )
        }

        // Foot phalanges (14 × 2 = 28)
        addPair("f_ph_1_prox", "Проксимальна фаланга великого пальця стопи", "Phalanx proximalis hallucis", "foot_phalanges", "Стопа (фаланги)", "Основа I пальця стопи", feminine = true)
        addPair("f_ph_1_dist", "Дистальна фаланга великого пальця стопи", "Phalanx distalis hallucis", "foot_phalanges", "Стопа (фаланги)", "Кінчик I пальця стопи", feminine = true)
        for (d in 2..5) {
            addPair("f_ph_${d}_prox", "Проксимальна фаланга $d-го пальця стопи", "Phalanx proximalis digiti ${ROMAN[d]} pedis", "foot_phalanges", "Стопа (фаланги)", "Основа $d-го пальця стопи", feminine = true, baseAliases = listOf("Phalanx proximalis digiti ${ROMAN[d]}", "Phalanx proximalis"))
            addPair("f_ph_${d}_med", "Середня фаланга $d-го пальця стопи", "Phalanx media digiti ${ROMAN[d]} pedis", "foot_phalanges", "Стопа (фаланги)", "Середина $d-го пальця стопи", feminine = true, baseAliases = listOf("Phalanx media digiti ${ROMAN[d]}", "Phalanx media"))
            addPair("f_ph_${d}_dist", "Дистальна фаланга $d-го пальця стопи", "Phalanx distalis digiti ${ROMAN[d]} pedis", "foot_phalanges", "Стопа (фаланги)", "Кінчик $d-го пальця стопи", feminine = true, baseAliases = listOf("Phalanx distalis digiti ${ROMAN[d]}", "Phalanx distalis"))
        }
    } }

    private fun MutableList<SingleBoneEntry>.addPair(
        key: String,
        ukBase: String,
        latBase: String,
        partId: String,
        region: String,
        hintBase: String,
        masculine: Boolean = false,
        feminine: Boolean = false,
        neuter: Boolean = false,
        baseAliases: List<String> = emptyList()
    ) {
        val (dxAdj, sinAdj) = when {
            masculine -> "dexter" to "sinister"
            feminine -> "dextra" to "sinistra"
            neuter -> "dextrum" to "sinistrum"
            else -> "dextrum" to "sinistrum"
        }
        val cleanAliases = (listOf(latBase) + baseAliases).distinct()
        add(
            SingleBoneEntry(
                id = "b_${key}_dx",
                ukName = "$ukBase (права)",
                latinName = "$latBase $dxAdj",
                targetPartId = partId,
                region = region,
                hintUk = "Права сторона тіла · $hintBase",
                extraLatinAliases = cleanAliases
            )
        )
        add(
            SingleBoneEntry(
                id = "b_${key}_sin",
                ukName = "$ukBase (ліва)",
                latinName = "$latBase $sinAdj",
                targetPartId = partId,
                region = region,
                hintUk = "Ліва сторона тіла · $hintBase",
                extraLatinAliases = cleanAliases
            )
        )
    }

    /** Extra anatomical sub-parts (sternal divisions & pelvic ossification bones) for Latin typing. */
    val extraSubPartsForLatin: List<SingleBoneEntry> = listOf(
        SingleBoneEntry("sub_manubrium", "Ручка грудини (верхня частина)", "Manubrium sterni", "sternum", "Грудна клітка", "Верхня частина грудини", listOf("Manubrium")),
        SingleBoneEntry("sub_corpus_sterni", "Тіло грудини (середня частина)", "Corpus sterni", "sternum", "Грудна клітка", "Центральна частина грудини", listOf("Corpus")),
        SingleBoneEntry("sub_xiphoideus", "Мечоподібний відросток грудини", "Processus xiphoideus", "sternum", "Грудна клітка", "Нижній загострений кінець грудини", listOf("Xiphoideus")),
        SingleBoneEntry("sub_ilium", "Клубова кістка таза", "Os ilium", "pelvis", "Тазовий пояс", "Широке верхнє крило таза", listOf("Ilium")),
        SingleBoneEntry("sub_ischium", "Сіднична кістка таза", "Os ischii", "ischium", "Тазовий пояс", "Нижньо-задня частина таза", listOf("Ischium")),
        SingleBoneEntry("sub_pubis", "Лобкова кістка таза", "Os pubis", "pubis", "Тазовий пояс", "Передня нижня частина таза", listOf("Pubis"))
    )
}
