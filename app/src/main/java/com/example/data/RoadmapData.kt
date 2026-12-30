package com.example.data

/**
 * Interactive guided Learning Roadmap from beginner 3D orientation to molecular biology,
 * viruses, and bacteriophages.
 */
enum class RoadmapStepKind {
    LESSON,
    ATLAS_3D,
    PROCESSES,
    QUIZ
}

data class RoadmapStep(
    val id: String,
    val title: String,
    val description: String,
    val kind: RoadmapStepKind,
    val estimatedMinutes: Int,
    val targetLessonId: String? = null,
    val link3D: Textbook3DLink? = null,
    val quizCategory: QuizCategory? = null
)

data class RoadmapStage(
    val id: String,
    val order: Int,
    val title: String,
    val subtitle: String,
    val goalUk: String,
    val levelUk: String,
    val estimatedHours: String,
    val accentHex: Long,
    val steps: List<RoadmapStep>
)

object RoadmapData {

    val stages: List<RoadmapStage> = listOf(
        RoadmapStage(
            id = "rm_stage_1",
            order = 1,
            title = "Фундамент організму та 3D-орієнтація",
            subtitle = "Рівні життя, гомеостаз, анатомічні площини й навігація в атласі",
            goalUk = "Зрозуміти, як молекули, клітини, тканини й органи об'єднуються в єдине тіло.",
            levelUk = "База",
            estimatedHours = "~1 год",
            accentHex = 0xFF38BDF8,
            steps = listOf(
                RoadmapStep(
                    id = "rm_1_levels",
                    title = "Рівні організації та гомеостаз",
                    description = "Стартовий урок підручника про ієрархію від атома до цілого організму.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 4,
                    targetLessonId = "les_levels"
                ),
                RoadmapStep(
                    id = "rm_1_3d_all",
                    title = "Перший огляд у 3D Атласі",
                    description = "Покрутіть 3D-модель тіла, спробуйте кнопку «Шари» та прозорість кісток.",
                    kind = RoadmapStepKind.ATLAS_3D,
                    estimatedMinutes = 10,
                    link3D = Textbook3DLink(
                        label = "Відкрити 3D-тіло",
                        layerMode = LayerMode.ALL,
                        focusCamera = AnatomyRepository.DEFAULT_BODY_CAMERA
                    )
                ),
                RoadmapStep(
                    id = "rm_1_long_anatomy",
                    title = "Монографія: осі, порожнини та системні зв'язки",
                    description = "Велика стаття про анатомічну позицію, суглобові осі та головні системи тіла.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_long_anatomy"
                )
            )
        ),
        RoadmapStage(
            id = "rm_stage_2",
            order = 2,
            title = "Скелет (206 кісток) і суглоби",
            subtitle = "Осьовий і додатковий скелет, череп, хребет, кисть, стопа та латина",
            goalUk = "Опанувати всі 206 кісток людини, розуміти їхню мікробудову та знаходити в 3D.",
            levelUk = "База+",
            estimatedHours = "~3,5 год",
            accentHex = 0xFFF0E8D8,
            steps = listOf(
                RoadmapStep(
                    id = "rm_2_axial",
                    title = "Осьовий скелет: череп, хребет, грудна клітка",
                    description = "80 кісток центрального захисту мозку, серця та легень.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 6,
                    targetLessonId = "les_axial_skel"
                ),
                RoadmapStep(
                    id = "rm_2_append",
                    title = "Додатковий скелет: 126 кісток кінцівок",
                    description = "Пояси кінцівок, 54 кістки кистей та 52 кістки стоп.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 5,
                    targetLessonId = "les_appendicular"
                ),
                RoadmapStep(
                    id = "rm_2_cranium",
                    title = "Мозковий череп: купол, шви та основа",
                    description = "Глибока стаття про 8 кісток нейрокраніуму й захист мозку.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_ost_cranium"
                ),
                RoadmapStep(
                    id = "rm_2_spine",
                    title = "Хребетний стовп: S-подібна ресора та диски",
                    description = "Чому хребет у 10 разів міцніший за пряму колону і як живляться диски.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_ost_spine_biomech"
                ),
                RoadmapStep(
                    id = "rm_2_lower",
                    title = "Нижня кінцівка: стегно, коліно та стопа",
                    description = "Меніски, надколінок, ахіллове сухожилля й 3 склепіння стопи.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_ost_lower_limb"
                ),
                RoadmapStep(
                    id = "rm_2_3d_skel",
                    title = "Практика на повному 3D-скелеті",
                    description = "Перемкніться на шар «Скелет» і знайдіть атлант C1, грудину та стегнову кістку.",
                    kind = RoadmapStepKind.ATLAS_3D,
                    estimatedMinutes = 15,
                    link3D = Textbook3DLink(
                        label = "Відкрити 3D-скелет",
                        layerMode = LayerMode.SKELETON,
                        focusCamera = AnatomyRepository.DEFAULT_BODY_CAMERA
                    )
                ),
                RoadmapStep(
                    id = "rm_2_quiz_bones",
                    title = "Перевірка: тест по кістках",
                    description = "Закріпіть українські й латинські назви та 3D-пошук усіх 206 кісток.",
                    kind = RoadmapStepKind.QUIZ,
                    estimatedMinutes = 15,
                    quizCategory = QuizCategory.BONE_NAMES
                )
            )
        ),
        RoadmapStage(
            id = "rm_stage_3",
            order = 3,
            title = "Тканини, сполучний каркас і м'язи",
            subtitle = "Колаген, фасції, хрящ, кров, саркомер і біомеханіка руху",
            goalUk = "Зрозуміти, як епітелій, сполучні тканини й м'язи створюють міцність і силу.",
            levelUk = "Середній",
            estimatedHours = "~3 год",
            accentHex = 0xFFD9C5A3,
            steps = listOf(
                RoadmapStep(
                    id = "rm_3_conn_long",
                    title = "Сполучні тканини та позаклітинний матрикс",
                    description = "Монографія про колаген I–IV типів, еластин, фасції та фази загоєння.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_long_connective"
                ),
                RoadmapStep(
                    id = "rm_3_cartilage",
                    title = "Хрящові тканини: тертя менше за лід",
                    description = "Як гіаліновий, еластичний та волокнистий хрящі витримують мільйони кроків.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_tis_cartilage"
                ),
                RoadmapStep(
                    id = "rm_3_blood",
                    title = "Кров і лімфа: рідка сполучна тканина",
                    description = "Еритроцити, гемоглобін, альбумін, гемостаз та групи крові.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_tis_blood"
                ),
                RoadmapStep(
                    id = "rm_3_sarcomere",
                    title = "Саркомер: двигун м'язового скорочення",
                    description = "Актин, міозин, гігантський білок тітин і роль кальцію з АТФ.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_myo_sarcomere"
                ),
                RoadmapStep(
                    id = "rm_3_core",
                    title = "М'язи спини, пресу та циліндр кору",
                    description = "Чому стабільність хребта — це 360° робота діафрагми, тазу й м'язів живота.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_myo_back_core"
                ),
                RoadmapStep(
                    id = "rm_3_hypertrophy",
                    title = "Гіпертрофія, відновлення та саркопенія",
                    description = "Шлях mTORC1, клітини-сателіти, міокіни та роль сну.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_myo_hypertrophy"
                )
            )
        ),
        RoadmapStage(
            id = "rm_stage_4",
            order = 4,
            title = "Внутрішні органи та системи життєзабезпечення",
            subtitle = "Серце, судини, легені, травлення, печінка та нирковий нефрон",
            goalUk = "Зв'язати роботу органів грудної, черевної порожнин і малого таза в єдиний ланцюг.",
            levelUk = "Середній",
            estimatedHours = "~3 год",
            accentHex = 0xFFFF6B6B,
            steps = listOf(
                RoadmapStep(
                    id = "rm_4_heart",
                    title = "Серце: 4 камери, клапани та коронарне коло",
                    description = "Як здвоєний насос качає кров під різним тиском без жодної зупинки.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_org_heart_chambers"
                ),
                RoadmapStep(
                    id = "rm_4_ecg",
                    title = "Провідна система серця та ЕКГ",
                    description = "СА-вузол, затримка в АВ-вузлі та волокна Пуркіньє.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_org_heart_ecg"
                ),
                RoadmapStep(
                    id = "rm_4_lungs",
                    title = "Легені, альвеоли та сурфактант",
                    description = "Будова бронхіального дерева площею як квартира.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_org_airways"
                ),
                RoadmapStep(
                    id = "rm_4_liver",
                    title = "Печінка, жовчний міхур та ворітна вена",
                    description = "500 біохімічних функцій, детоксикація P450 і унікальна регенерація.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_org_liver"
                ),
                RoadmapStep(
                    id = "rm_4_kidneys",
                    title = "Нирки й нефрон: фільтрація 180 літрів плазми",
                    description = "Клубочкова фільтрація, петля Генле, РААС і активація вітаміну D.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_org_kidneys"
                ),
                RoadmapStep(
                    id = "rm_4_3d_organs",
                    title = "Ізоляція органів у 3D Атласі",
                    description = "Розгляньте серце, легені, печінку та нирки в окремому 3D-шарі.",
                    kind = RoadmapStepKind.ATLAS_3D,
                    estimatedMinutes = 10,
                    link3D = Textbook3DLink(
                        label = "Відкрити 3D-органи",
                        layerMode = LayerMode.ORGANS,
                        focusCamera = AnatomyRepository.DEFAULT_BODY_CAMERA
                    )
                ),
                RoadmapStep(
                    id = "rm_4_quiz_organs",
                    title = "Тест: розташування та функції органів",
                    description = "Закріпіть знання про системи життєзабезпечення на практиці.",
                    kind = RoadmapStepKind.QUIZ,
                    estimatedMinutes = 15,
                    quizCategory = QuizCategory.ORGAN_FUNCTIONS
                )
            )
        ),
        RoadmapStage(
            id = "rm_stage_5",
            order = 5,
            title = "Нервова система, гормони й обмін речовин",
            subtitle = "Нейрони, синапси, пам'ять, сон, гормональні осі та цикл Кребса",
            goalUk = "Зрозуміти, як мозок і ендокринна система керують усім тілом та енергією.",
            levelUk = "Середній+",
            estimatedHours = "~3 год",
            accentHex = 0xFFA78BFA,
            steps = listOf(
                RoadmapStep(
                    id = "rm_5_neuron",
                    title = "Нейрон, потенціал дії та мієлін",
                    description = "Біофізика нервового сигналу швидкістю до 120 м/с.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_neu_neuron"
                ),
                RoadmapStep(
                    id = "rm_5_synapse",
                    title = "Синапси, нейромедіатори та нейропластичність",
                    description = "Як дофамін, глутамат, ГАМК і правило Хебба створюють пам'ять.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_neu_synapse"
                ),
                RoadmapStep(
                    id = "rm_5_sleep",
                    title = "Сон, циркадні ритми та глімфатичне очищення",
                    description = "Чому вночі простір між нейронами розширюється на 60% для промивки.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_neu_sleep"
                ),
                RoadmapStep(
                    id = "rm_5_hp",
                    title = "Гіпоталамо-гіпофізарна вісь",
                    description = "Принцип термостата і 3 рівні гормональної регуляції.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_end_hp_axis"
                ),
                RoadmapStep(
                    id = "rm_5_insulin",
                    title = "Інсулін, глюкагон та інсулінорезистентність",
                    description = "Тонкий баланс цукру крові та каналів GLUT4.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_end_insulin"
                ),
                RoadmapStep(
                    id = "rm_5_krebs",
                    title = "Цикл Кребса й окисне фосфорилювання",
                    description = "Енергетичний двигун мітохондрій та турбіна АТФ-синтази.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_end_krebs"
                ),
                RoadmapStep(
                    id = "rm_5_cranial",
                    title = "12 пар черепних нервів та Вілізієве коло",
                    description = "Обов'язковий екзаменаційний конспект із нейроанатомії та судин мозку.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_anat_cranial_nerves"
                ),
                RoadmapStep(
                    id = "rm_5_quiz_nmt",
                    title = "Тест: м'язи, тканини, НС та ембріологія",
                    description = "100+ екзаменаційних питань із черепних нервів, сплетень і гістології.",
                    kind = RoadmapStepKind.QUIZ,
                    estimatedMinutes = 15,
                    quizCategory = QuizCategory.NEURO_MUSCLES_TISSUES
                )
            )
        ),
        RoadmapStage(
            id = "rm_stage_6",
            order = 6,
            title = "Клітина та її внутрішні процеси",
            subtitle = "Мембрана, ЕПС, Гольджі, лізосоми, цитоскелет, мітоз і автофагія",
            goalUk = "Вільно орієнтуватися в усіх 3D-органелах і 12 ключових процесах живої клітини.",
            levelUk = "Поглиблений",
            estimatedHours = "~3 год",
            accentHex = 0xFF2DD4BF,
            steps = listOf(
                RoadmapStep(
                    id = "rm_6_3d_cell",
                    title = "Екскурсія всередину 3D-клітини",
                    description = "Огляньте ядро, мітохондрії, ЕПС, Гольджі, лізосоми й цитоскелет.",
                    kind = RoadmapStepKind.ATLAS_3D,
                    estimatedMinutes = 10,
                    link3D = Textbook3DLink(
                        label = "Відкрити 3D-клітину",
                        layerMode = LayerMode.CELL,
                        focusCamera = AnatomyRepository.DEFAULT_CELL_CAMERA
                    )
                ),
                RoadmapStep(
                    id = "rm_6_processes",
                    title = "12 ключових процесів клітини",
                    description = "Перегляньте інтерактивний розділ «Процеси» із покроковими схемами.",
                    kind = RoadmapStepKind.PROCESSES,
                    estimatedMinutes = 20
                ),
                RoadmapStep(
                    id = "rm_6_long_cells",
                    title = "Монографія: архітектура живої клітини",
                    description = "Ліпідні рафти, мотори, сигнальні каскади GPCR/RTK і контакти.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_long_cells"
                ),
                RoadmapStep(
                    id = "rm_6_mito_dyn",
                    title = "Мітохондріальна динаміка та мтДНК",
                    description = "Злиття, поділ, мітофагія та роль PGC-1α.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_cel_mito_dyn"
                ),
                RoadmapStep(
                    id = "rm_6_cycle",
                    title = "Клітинний цикл, цикліни та p53",
                    description = "Контрольні точки, що не пускають мутації далі.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_cel_cycle"
                ),
                RoadmapStep(
                    id = "rm_6_stem",
                    title = "Стовбурові клітини та сенесценція",
                    description = "Фактори Яманаки, iPSC та сучасна біологія старіння.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_cel_stem_senescence"
                )
            )
        ),
        RoadmapStage(
            id = "rm_stage_7",
            order = 7,
            title = "Імунологія та мікробіом",
            subtitle = "Вроджений і адаптивний захист, антитіла, вакцини та кишкові союзники",
            goalUk = "Зрозуміти, як організм відбиває щоденні інфекції та відрізняє «своє» від «чужого».",
            levelUk = "Поглиблений",
            estimatedHours = "~2,5 год",
            accentHex = 0xFF34D399,
            steps = listOf(
                RoadmapStep(
                    id = "rm_7_innate",
                    title = "Вроджений імунітет і NK-клітини",
                    description = "Нейтрофільні пастки NETs, макрофаги, інтерферони й бар'єри.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_imm_innate"
                ),
                RoadmapStep(
                    id = "rm_7_tcells",
                    title = "Т-лімфоцити: CD4+, CD8+ та Treg",
                    description = "Як працюють командири, снайпери й миротворці клітинного захисту.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_imm_tcells"
                ),
                RoadmapStep(
                    id = "rm_7_bcells",
                    title = "В-лімфоцити й 5 класів антитіл (IgG–IgE)",
                    description = "Плазмоцити, гермінативні центри та моноклональні антитіла.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_imm_bcells"
                ),
                RoadmapStep(
                    id = "rm_7_vaccines",
                    title = "Імунологічна пам'ять та сучасні вакцини",
                    description = "Живі, субодиничні, векторні та мРНК-платформи.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_imm_vaccines"
                ),
                RoadmapStep(
                    id = "rm_7_microbiome",
                    title = "Мікробіом кишечника та вісь «мозок — кишка»",
                    description = "Трильйони союзних бактерій, бутират і ~70% імунної тканини.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_imm_microbiome"
                ),
                RoadmapStep(
                    id = "rm_7_quiz_imm",
                    title = "Тест: імунологія (екзаменаційний блок)",
                    description = "100+ питань про TLR, комплемент, MHC, антитіла, вакцини й алергію.",
                    kind = RoadmapStepKind.QUIZ,
                    estimatedMinutes = 15,
                    quizCategory = QuizCategory.IMMUNOLOGY
                )
            )
        ),
        RoadmapStage(
            id = "rm_stage_8",
            order = 8,
            title = "ДНК, РНК, віруси та бактеріофаги",
            subtitle = "Вершина курсу: геноміка, CRISPR-Cas9, ретровіруси й фаготерапія",
            goalUk = "Зрозуміти молекулярний код життя, еволюційну війну вірусів/фагів і біотехнології XXI ст.",
            levelUk = "Експерт",
            estimatedHours = "~3,5 год",
            accentHex = 0xFF818CF8,
            steps = listOf(
                RoadmapStep(
                    id = "rm_8_dna",
                    title = "ДНК: спіраль, реплікація та епігенетика",
                    description = "Повна монографія про найнадійніший архів інформації в природі.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_long_dna"
                ),
                RoadmapStep(
                    id = "rm_8_rna",
                    title = "РНК: 7 родин, сплайсинг і мРНК-технології",
                    description = "Чому життя, ймовірно, починалося саме у «Світі РНК».",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_long_rna"
                ),
                RoadmapStep(
                    id = "rm_8_crispr",
                    title = "CRISPR-Cas9, Base та Prime Editing",
                    description = "Від бактеріальної оборони до лікування спадкових хвороб.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_gen_crispr"
                ),
                RoadmapStep(
                    id = "rm_8_viruses",
                    title = "Віруси: Балтімор, латентність і еволюція",
                    description = "Велика стаття про всі 7 класів вірусів і захист хазяїна.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_long_viruses"
                ),
                RoadmapStep(
                    id = "rm_8_phages",
                    title = "Бактеріофаги: наномашини та фаготерапія",
                    description = "Літичний vs лізогенний цикл, CRISPR і перемога над супербактеріями.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_long_phages"
                ),
                RoadmapStep(
                    id = "rm_8_therapy",
                    title = "AAV-вектори та фаготерапія супербактерій",
                    description = "Сучасна генна терапія й фаго-антибіотична синергія.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_vir_therapy"
                ),
                RoadmapStep(
                    id = "rm_8_quiz_viro",
                    title = "Тест: віруси, бактеріофаги, ДНК і CRISPR",
                    description = "100+ питань із класифікації Балтімора, ВІЛ, гепатитів і генетики.",
                    kind = RoadmapStepKind.QUIZ,
                    estimatedMinutes = 15,
                    quizCategory = QuizCategory.VIROLOGY_GENETICS
                )
            )
        ),
        RoadmapStage(
            id = "rm_stage_9",
            order = 9,
            title = "Загальна мікробіологія та антибіотики",
            subtitle = "Морфологія бактерій, Грама, стерилізація, 5 мішеней антибіотиків та AMR",
            goalUk = "Закрити весь теоретичний і практичний блок загальної мікробіології до іспиту.",
            levelUk = "Екзамен",
            estimatedHours = "~3 год",
            accentHex = 0xFF10B981,
            steps = listOf(
                RoadmapStep(
                    id = "rm_9_morph",
                    title = "Морфологія та ультраструктура бактерій",
                    description = "Коки, бацили, капсули, пілі, джгутики й ендоспори.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_mic_morphology"
                ),
                RoadmapStep(
                    id = "rm_9_gram",
                    title = "Клітинна стінка, Грама та Ціля–Нільсена",
                    description = "Пептидоглікан, Ліпід A, міколові кислоти та кислотостійкість.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_mic_cell_wall"
                ),
                RoadmapStep(
                    id = "rm_9_abx",
                    title = "Антибіотики: 5 головних мішеней",
                    description = "Стінка, 30S/50S, ДНК-гіраза, РНК-полімераза та фолати.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_mic_antibiotics"
                ),
                RoadmapStep(
                    id = "rm_9_amr",
                    title = "Антибіотикорезистентність (MRSA, VRE, ESBL)",
                    description = "Чотири механізми супербактерій ESKAPE та стратегії подолання.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_mic_amr"
                ),
                RoadmapStep(
                    id = "rm_9_diag",
                    title = "Лабораторна діагностика: посів, MALDI-TOF, ПЛР",
                    description = "Кірбі–Бауер, EUCAST, ІФА та інтерпретація IgM/IgG.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_mic_diagnostics"
                )
            )
        ),
        RoadmapStage(
            id = "rm_stage_10",
            order = 10,
            title = "Спеціальна мікробіологія та фінальний іспит",
            subtitle = "Токсини, патогени, ТБ, ІПСШ, гриби, паразити та підсумковий екзамен",
            goalUk = "Скласти повний іспит з анатомії та мікробіології на відмінно!",
            levelUk = "Екзамен",
            estimatedHours = "~3,5 год",
            accentHex = 0xFFFB7185,
            steps = listOf(
                RoadmapStep(
                    id = "rm_10_toxins",
                    title = "Екзотоксини vs ендотоксин і фактори вірулентності",
                    description = "Порівняльна таблиця екзамену, A–B токсини, SNARE та суперантигени.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_med_pathogenicity"
                ),
                RoadmapStep(
                    id = "rm_10_staph",
                    title = "Грампозитивні коки: Staph, Strep, Enterococcus",
                    description = "Каталаза, коагулаза, гемоліз, MRSA та ревматична лихоманка.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_med_staph_strep"
                ),
                RoadmapStep(
                    id = "rm_10_tb",
                    title = "Респіраторні бактерії й туберкульоз (RIPE)",
                    description = "Паличка Коха, дифтерія, кашлюк, атипові пневмонії.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_med_respiratory_bact"
                ),
                RoadmapStep(
                    id = "rm_10_myco",
                    title = "Медична мікологія та паразитологія",
                    description = "Candida, Aspergillus, малярія, токсоплазма та гельмінтози.",
                    kind = RoadmapStepKind.LESSON,
                    estimatedMinutes = 20,
                    targetLessonId = "les_med_mycology"
                ),
                RoadmapStep(
                    id = "rm_10_quiz_micro",
                    title = "Іспит: Мікробіологія (100+ запитань)",
                    description = "Перевірте весь курс загальної й спеціальної мікробіології.",
                    kind = RoadmapStepKind.QUIZ,
                    estimatedMinutes = 20,
                    quizCategory = QuizCategory.MICROBIOLOGY
                ),
                RoadmapStep(
                    id = "rm_10_quiz_all",
                    title = "ФІНАЛЬНИЙ ІСПИТ: анатомія + мікробіологія",
                    description = "Повний екзаменаційний мікс із понад 900 запитань!",
                    kind = RoadmapStepKind.QUIZ,
                    estimatedMinutes = 30,
                    quizCategory = QuizCategory.ALL
                )
            )
        )
    )

    val allSteps: List<RoadmapStep> by lazy { stages.flatMap { it.steps } }
}
