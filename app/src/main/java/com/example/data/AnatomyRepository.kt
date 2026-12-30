package com.example.data

import com.example.R

object AnatomyRepository {

    val DEFAULT_BODY_CAMERA = CameraTarget(
        target = Vec3(0f, 0.05f, 0f),
        yaw = 18f,
        pitch = 6f,
        distance = 4.65f
    )

    val DEFAULT_CELL_CAMERA = CameraTarget(
        target = Vec3(0f, 0f, 0f),
        yaw = 22f,
        pitch = 16f,
        distance = 3.2f
    )

    private val baseParts: List<AnatomyPart> = listOf(
        // ==================== BONES (206 TOTAL: 58 here + 148 in ExtendedAnatomyData) ====================
        AnatomyPart(
            id = "mandible",
            nameUk = "Нижня щелепа",
            nameLat = "Mandibula",
            category = AnatomyCategory.BONE,
            region = "Голова",
            shortSummary = "Єдина рухома кістка черепа",
            description = "Підковоподібна кістка лицьового черепа, що утворює скронево-нижньощелепний суглоб і несе нижній зубний ряд.",
            functions = listOf(
                "Забезпечує жування та подрібнення їжі",
                "Бере участь у мовленні й артикуляції",
                "Формує контур нижньої частини обличчя"
            ),
            interactions = listOf(
                "Разом із жувальними м'язами створює силу понад 70 кг/см²",
                "Починає механічний етап травлення перед шлунком"
            ),
            cellStructure = "Дуже щільна кортикальна кістка з остеонами та альвеолярними комірками, де зуби фіксуються періодонтом.",
            interestingFact = "Нижня щелепа — найміцніша та найтвердіша кістка лицьового скелета людини.",
            focusCamera = CameraTarget(Vec3(0f, 1.27f, 0.08f), yaw = 32f, pitch = 4f, distance = 0.85f),
            relatedPartIds = listOf("frontal_bone", "maxilla", "temporal_bone", "stomach"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 1
        ),
        AnatomyPart(
            id = "cervical_spine",
            nameUk = "Шийні хребці (C3–C7)",
            nameLat = "Vertebrae cervicales (C3–C7)",
            category = AnatomyCategory.BONE,
            region = "Хребет",
            shortSummary = "5 типових гнучких хребців нижче атланта (C1) і аксиса (C2)",
            description = "Середня й нижня частини шийного відділу хребетного стовпа. Разом із відокремленими атлантом (C1) та аксисом (C2) формують 7 шийних хребців.",
            functions = listOf(
                "Утримання голови та широкий діапазон її рухів",
                "Захист спинного мозку та хребетних артерій",
                "Амортизація поштовхів під час ходьби"
            ),
            interactions = listOf(
                "Проводить нервові імпульси між головним мозком і тілом",
                "Підтримує трахею та стравохід спереду"
            ),
            cellStructure = "Тіла хребців складаються з губчастої кістки, розділеної фіброзно-хрящовими міжхребцевими дисками з хондроцитами.",
            interestingFact = "У людини стільки ж шийних хребців (7), скільки й у жирафи — різниться лише їхня висота.",
            focusCamera = CameraTarget(Vec3(0f, 1.07f, -0.02f), yaw = 45f, pitch = 10f, distance = 0.95f),
            relatedPartIds = listOf("atlas_c1", "axis_c2", "trachea", "thoracic_spine"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 5
        ),
        AnatomyPart(
            id = "clavicle",
            nameUk = "Ключиця",
            nameLat = "Clavicula",
            category = AnatomyCategory.BONE,
            region = "Плечовий пояс",
            shortSummary = "S-подібна кістка, що з'єднує руку з тулубом",
            description = "Довга зігнута кістка плечового пояса, розташована горизонтально над першим ребром між грудиною та лопаткою.",
            functions = listOf(
                "Утримує плечовий суглоб на відстані від грудної клітки",
                "Передає навантаження від руки до осьового скелета",
                "Захищає підключичні судини й нервові сплетення"
            ),
            interactions = listOf(
                "Працює в парі з лопаткою та грудиною для широких рухів рук",
                "Закриває верхівки легень спереду"
            ),
            cellStructure = "S-подібна трубчаста будова без вираженої кістковомозкової порожнини, що підвищує опір вигину.",
            interestingFact = "Ключиця починає окостеніти першою серед усіх кісток людини — вже на 5–6 тижні ембріонального розвитку.",
            focusCamera = CameraTarget(Vec3(0f, 0.94f, 0.08f), yaw = 14f, pitch = 14f, distance = 1.05f),
            relatedPartIds = listOf("sternum", "scapula", "humerus"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 2
        ),
        AnatomyPart(
            id = "scapula",
            nameUk = "Лопатка",
            nameLat = "Scapula",
            category = AnatomyCategory.BONE,
            region = "Плечовий пояс",
            shortSummary = "Плоска трикутна кістка на задній поверхні грудей",
            description = "Широка плоска кістка плечового пояса, що вільно ковзає по задній стінці грудної клітки та формує суглобову западину для плечової кістки.",
            functions = listOf(
                "Формує основу плечового суглоба",
                "Слугує важелем для 17 різних м'язів спини та плеча",
                "Частково прикриває легені зі спини"
            ),
            interactions = listOf(
                "Синхронно рухається з плечовою кісткою при підйомі руки",
                "Зміцнює задній захисний щит грудної клітки"
            ),
            cellStructure = "Тонке тіло з компактної кістки та потовщені краї з губчастою тканиною, багатою на кровотворний мозок.",
            interestingFact = "Завдяки ковзанню лопатки плече має найбільшу свободу руху серед усіх суглобів людини.",
            focusCamera = CameraTarget(Vec3(0f, 0.72f, -0.18f), yaw = 152f, pitch = 10f, distance = 1.35f),
            relatedPartIds = listOf("clavicle", "humerus", "ribs_true"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 2
        ),
        AnatomyPart(
            id = "sternum",
            nameUk = "Грудина",
            nameLat = "Sternum",
            category = AnatomyCategory.BONE,
            region = "Грудна клітка",
            shortSummary = "Плоска кістка в центрі грудей, що щитом закриває серце",
            description = "Видовжена плоска кістка, розташована попереду по серединній лінії грудей. Складається з ручки, тіла та мечоподібного відростка.",
            functions = listOf(
                "Захищає серце та великі судини спереду",
                "Об'єднує ребра за допомогою реберних хрящів",
                "Є важливим центром кровотворення у дорослих"
            ),
            interactions = listOf(
                "Разом із ребрами рухається під час кожного вдиху та видиху",
                "Безпосередньо перекриває серце та дугу аорти"
            ),
            cellStructure = "Багата губчастою речовиною із червоним кістковим мозком, де стовбурові клітини постійно утворюють еритроцити й лейкоцити.",
            interestingFact = "Через високу активність кровотворення саме з грудини лікарі найчастіше беруть аналіз кісткового мозку.",
            focusCamera = CameraTarget(Vec3(0f, 0.68f, 0.16f), yaw = 12f, pitch = 6f, distance = 1.15f),
            relatedPartIds = listOf("ribs_true", "conn_costal_cartilage", "heart", "clavicle"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 1
        ),
        AnatomyPart(
            id = "ribs_true",
            nameUk = "Справжні ребра (I–VII)",
            nameLat = "Costae verae (I–VII)",
            category = AnatomyCategory.BONE,
            region = "Грудна клітка",
            shortSummary = "7 верхніх пар ребер, що безпосередньо кріпляться до грудини",
            description = "Верхній захисний купол грудної клітки із 14 справжніх ребер. Кожне з них через власний гіаліновий реберний хрящ з'єднується прямо з грудиною.",
            functions = listOf(
                "Надійний захист серця, легень, трахеї та великих судин",
                "Створення негативного тиску для вдиху через розширення",
                "Підтримка форми верхньої частини тулуба"
            ),
            interactions = listOf(
                "Рухаються міжреберними м'язами в ритмі дихання легень",
                "Переходять спереду у пружні реберні хрящі"
            ),
            cellStructure = "Зовнішня тонка кортикальна оболонка та гнучкий губчастий центр; спереду ребра переходять у гіаліновий хрящ.",
            interestingFact = "Разом із 6 несправжніми й 4 коливними ребрами скелет людини має рівно 24 ребра.",
            focusCamera = CameraTarget(Vec3(0f, 0.68f, 0f), yaw = 26f, pitch = 10f, distance = 1.45f),
            relatedPartIds = listOf("sternum", "ribs_false", "conn_costal_cartilage", "lungs", "heart"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 14
        ),
        AnatomyPart(
            id = "thoracic_spine",
            nameUk = "Грудний відділ хребта",
            nameLat = "Columna thoracica",
            category = AnatomyCategory.BONE,
            region = "Хребет",
            shortSummary = "12 хребців (T1–T12), до яких кріпляться ребра",
            description = "Середній відділ хребетного стовпа з природним вигином (кіфозом), що формує задню опорну вісь грудної клітки.",
            functions = listOf(
                "Міцна опора для всіх 12 пар ребер",
                "Захист грудного сегмента спинного мозку",
                "Передача ваги верхньої частини тіла до попереку"
            ),
            interactions = listOf(
                "Нервові корінці T1–T5 іннервують серце та легені",
                "Захищає задню поверхню трахеї та аорти"
            ),
            cellStructure = "Губчаста тканина тіла хребців витримує вертикальне стискання завдяки щільній сітці кісткових балок (трабекул).",
            interestingFact = "Через фіксацію ребрами грудний відділ хребта значно менш рухливий, ніж шийний і поперековий.",
            focusCamera = CameraTarget(Vec3(0f, 0.62f, -0.14f), yaw = 148f, pitch = 6f, distance = 1.35f),
            relatedPartIds = listOf("ribs_true", "cervical_spine", "lumbar_spine", "conn_intervertebral_discs"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 12
        ),
        AnatomyPart(
            id = "lumbar_spine",
            nameUk = "Поперековий відділ хребта",
            nameLat = "Columna lumbalis",
            category = AnatomyCategory.BONE,
            region = "Хребет",
            shortSummary = "5 масивних хребців (L1–L5) — головна опора спини",
            description = "Найміцніші й найбільші хребці стовпа, розташовані між грудною кліткою і тазом. Мають вигин уперед (лордоз) для рівноваги.",
            functions = listOf(
                "Несе основну вагу голови, тулуба й рук",
                "Забезпечує нахили та повороти тулуба",
                "Захищає нижню частину спинного мозку та нервовий пучок"
            ),
            interactions = listOf(
                "Поруч із L1–L3 розташовані нирки, захищені м'язами спини",
                "Передає навантаження тіла на крижі та тазове кільце"
            ),
            cellStructure = "Потужні трабекулярні балки, орієнтовані вздовж ліній механічного тиску (закон Вольфа).",
            interestingFact = "Під час підняття важкого предмета з прямою спиною навантаження на диски L4–L5 сягає сотень кілограмів.",
            focusCamera = CameraTarget(Vec3(0f, 0.14f, -0.12f), yaw = 144f, pitch = 6f, distance = 1.15f),
            relatedPartIds = listOf("thoracic_spine", "sacrum", "conn_intervertebral_discs", "kidneys"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 5
        ),
        AnatomyPart(
            id = "humerus",
            nameUk = "Плечова кістка",
            nameLat = "Humerus",
            category = AnatomyCategory.BONE,
            region = "Верхня кінцівка",
            shortSummary = "Довга трубчаста кістка від плеча до ліктя",
            description = "Найдовша кістка руки. Її куляста головка входить у суглобову западину лопатки, а нижній кінець утворює ліктьовий суглоб.",
            functions = listOf(
                "Служить головним важелем для рухів руки",
                "Місце кріплення біцепса, трицепса та дельтоподібного м'яза",
                "Забезпечує велику амплітуду рухів у плечі"
            ),
            interactions = listOf(
                "Взаємодіє з лопаткою, променевою та ліктьовою кістками",
                "Проводить нерви та судини до передпліччя й кисті"
            ),
            cellStructure = "Щільна діафізарна трубка з остеонами; усередині — жовтий кістковий мозок (запас жирових клітин адипоцитів).",
            interestingFact = "Удар по внутрішньому краю ліктя зачіпає ліктьовий нерв, що лежить у борозні плечової кістки — звідси відчуття «струму».",
            focusCamera = CameraTarget(Vec3(-0.38f, 0.56f, 0f), yaw = -24f, pitch = 8f, distance = 1.25f),
            relatedPartIds = listOf("scapula", "radius", "ulna"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 2
        ),
        AnatomyPart(
            id = "radius",
            nameUk = "Променева кістка",
            nameLat = "Radius",
            category = AnatomyCategory.BONE,
            region = "Верхня кінцівка",
            shortSummary = "Зовнішня кістка передпліччя (з боку великого пальця)",
            description = "Трубчаста кістка, розташована паралельно ліктьовій. Саме вона дозволяє кисті обертатися долонею вгору та вниз.",
            functions = listOf(
                "Забезпечує обертання передпліччя (пронація й супінація)",
                "Утворює основу променево-зап'ясткового суглоба",
                "Передає силу від кисті до плеча"
            ),
            interactions = listOf(
                "Перехрещується з ліктьовою кісткою під час обертання руки",
                "Підтримує пульсацію променевої артерії біля зап'ястка"
            ),
            cellStructure = "Міцний циліндр із компактної кістки, вистелений зсередини ендостом із резервом остеобластів для відновлення.",
            interestingFact = "Лікарі вимірюють пульс саме над нижнім краєм променевої кістки, де артерія лежить найближче до шкіри.",
            focusCamera = CameraTarget(Vec3(-0.49f, 0.08f, 0.02f), yaw = -22f, pitch = 4f, distance = 1.0f),
            relatedPartIds = listOf("humerus", "ulna", "carpals"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 2
        ),
        AnatomyPart(
            id = "ulna",
            nameUk = "Ліктьова кістка",
            nameLat = "Ulna",
            category = AnatomyCategory.BONE,
            region = "Верхня кінцівка",
            shortSummary = "Внутрішня кістка передпліччя, що формує лікоть",
            description = "Довша й стабільніша з двох кісток передпліччя. Її верхній гачкоподібний відросток утворює характерний виступ ліктя.",
            functions = listOf(
                "Стабілізує вісь передпліччя під час рухів",
                "Формує шарнірний згин ліктьового суглоба",
                "Кріплення м'язів-згиначів кисті"
            ),
            interactions = listOf(
                "Фіксована вісь, навколо якої повертається променева кістка",
                "Служить опорою при спиранні на лікті"
            ),
            cellStructure = "Кортикальний шар потовщений у верхній третині для протидії важільним навантаженням трицепса.",
            interestingFact = "Долоня прикріплена переважно до променевої кістки, а до плеча основне зчеплення тримає саме ліктьова.",
            focusCamera = CameraTarget(Vec3(0.45f, 0.08f, 0f), yaw = 22f, pitch = 4f, distance = 1.0f),
            relatedPartIds = listOf("humerus", "radius", "carpals"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 2
        ),
        AnatomyPart(
            id = "pelvis",
            nameUk = "Тазова кістка (таз)",
            nameLat = "Pelvis",
            category = AnatomyCategory.BONE,
            region = "Таз",
            shortSummary = "Міцне кісткове кільце, що з'єднує хребет і ноги",
            description = "Складається з правої й лівої тазових кісток (клубової, сідничної та лобкової) і крижів. Утворює широку захисну чашу.",
            functions = listOf(
                "Передача ваги тулуба на нижні кінцівки",
                "Захист кишечника та сечового міхура",
                "Потужна основа для м'язів ніг і преса"
            ),
            interactions = listOf(
                "Утворює кульшовий суглоб зі стегновою кісткою",
                "Підтримує органи черевної порожнини знизу"
            ),
            cellStructure = "Масивні губчасті зони крил клубових кісток — одне з головних джерел стовбурових клітин крові в дорослої людини.",
            interestingFact = "Таз людини еволюційно розширився й став чашоподібним спеціально для прямоходіння.",
            focusCamera = CameraTarget(Vec3(0f, -0.09f, 0.02f), yaw = 20f, pitch = 14f, distance = 1.25f),
            relatedPartIds = listOf("femur", "sacrum", "ischium", "pubis", "bladder"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 2
        ),
        AnatomyPart(
            id = "femur",
            nameUk = "Стегнова кістка",
            nameLat = "Femur",
            category = AnatomyCategory.BONE,
            region = "Нижня кінцівка",
            shortSummary = "Найдовша та найміцніша кістка тіла людини",
            description = "Простягається від кульшового суглоба до коліна. Її куляста головка через шийку з'єднується з тілом під оптимальним кутом для амортизації.",
            functions = listOf(
                "Витримує вагу всього тіла під час ходьби та стрибків",
                "Найпотужніший важіль опорно-рухового апарату",
                "Служить депо мінералів (кальцію та фосфору)"
            ),
            interactions = listOf(
                "Пов'язана з тазом угорі та колінною чашечкою й гомілкою внизу",
                "Віддає іони кальцію в кров під контролем гормонів та нирок"
            ),
            cellStructure = "Надміцний кортикальний циліндр із щільно упакованими остеонами та колагеновими волокнами, здатний витримати тиск бетону.",
            interestingFact = "Стегнова кістка складає приблизно 27% від усього зросту людини і може витримати вертикальне навантаження до 1,5 тонни.",
            focusCamera = CameraTarget(Vec3(0.18f, -0.56f, 0f), yaw = 26f, pitch = 6f, distance = 1.38f),
            relatedPartIds = listOf("pelvis", "patella", "tibia"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 2
        ),
        AnatomyPart(
            id = "patella",
            nameUk = "Колінна чашечка (надколінок)",
            nameLat = "Patella",
            category = AnatomyCategory.BONE,
            region = "Нижня кінцівка",
            shortSummary = "Найбільша сесамоподібна кістка в сухожиллі коліна",
            description = "Трикутна плоска кістка, розташована попереду колінного суглоба всередині сухожилля чотириголового м'яза стегна.",
            functions = listOf(
                "Захищає колінний суглоб спереду",
                "Збільшує плече важеля розгинача ноги майже на 30%",
                "Зменшує тертя сухожилля об стегнову кістку"
            ),
            interactions = listOf(
                "Ковзає по поверхні стегнової кістки під час згинання ноги",
                "Працює в парі з великогомілковою кісткою"
            ),
            cellStructure = "Вкрита найтовстішим у тілі шаром суглобового гіалінового хряща (до 5 мм) для плавного ковзання.",
            interestingFact = "Немовлята народжуються без твердої колінної чашечки — вона формується з хряща в кістку лише у віці 3–5 років.",
            focusCamera = CameraTarget(Vec3(0.16f, -0.96f, 0.10f), yaw = 22f, pitch = 4f, distance = 0.85f),
            relatedPartIds = listOf("femur", "tibia"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 2
        ),
        AnatomyPart(
            id = "tibia",
            nameUk = "Великогомілкова кістка",
            nameLat = "Tibia",
            category = AnatomyCategory.BONE,
            region = "Нижня кінцівка",
            shortSummary = "Головна опорна кістка гомілки",
            description = "Друга за довжиною кістка тіла. Несе майже всю вагу, що надходить із коліна, та передає її на склепіння стопи.",
            functions = listOf(
                "Несе понад 85% навантаження на гомілку",
                "Формує нижню частину коліна й внутрішню кісточку",
                "Місце кріплення литкових і передніх м'язів гомілки"
            ),
            interactions = listOf(
                "Прилягає до малогомілкової кістки через міжкісткову перетинку",
                "Амортизує кроки разом зі стопою"
            ),
            cellStructure = "Тригранна діафізарна форма з переднім гребенем, підсиленим щільними пластинками компактної кістки.",
            interestingFact = "Саме передній край великогомілкової кістки легко промацується під шкірою — через відсутність м'язів попереду він особливо чутливий до ударів.",
            focusCamera = CameraTarget(Vec3(0.16f, -1.30f, 0f), yaw = 18f, pitch = 6f, distance = 1.25f),
            relatedPartIds = listOf("femur", "fibula", "tarsals", "conn_knee_cartilage"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 2
        ),
        AnatomyPart(
            id = "fibula",
            nameUk = "Малогомілкова кістка",
            nameLat = "Fibula",
            category = AnatomyCategory.BONE,
            region = "Нижня кінцівка",
            shortSummary = "Тонка зовнішня кістка гомілки для стабільності",
            description = "Струнка довга кістка з зовнішнього боку гомілки. Майже не несе прямої ваги, але критично важлива для стабільності гомілковостопного суглоба.",
            functions = listOf(
                "Стабілізує гомілковостопний суглоб зовні",
                "Слугує опорою для м'язів, що повертають стопу",
                "Формує зовнішню кісточку"
            ),
            interactions = listOf(
                "Разом із великогомілковою утворює вилку навколо таранної кістки стопи"
            ),
            cellStructure = "Тонка трубчаста кістка з еластичною структурою, що іноді використовується хірургами для трансплантації.",
            interestingFact = "Людина може втратити частину малогомілкової кістки й усе одно ходити, адже основну вагу тримає великогомілкова.",
            focusCamera = CameraTarget(Vec3(0.24f, -1.30f, -0.02f), yaw = 54f, pitch = 6f, distance = 1.15f),
            relatedPartIds = listOf("tibia", "tarsals"),
            accentColorHex = 0xFFF0E8D8,
            illustrationRes = R.drawable.img_bone_micro,
            boneCount = 2
        ),

        // ==================== INTERNAL ORGANS ====================
        AnatomyPart(
            id = "brain",
            nameUk = "Головний мозок",
            nameLat = "Encephalon",
            category = AnatomyCategory.ORGAN,
            region = "Порожнина черепа",
            shortSummary = "Центр керування тілом, думками, пам'яттю й рухами",
            description = "Найскладніший орган людини, захищений черепною коробкою та трьома оболонками. Складається з двох півкуль, мозочка та стовбура.",
            functions = listOf(
                "Обробка сигналів від усіх органів чуття",
                "Контроль довільних рухів м'язів та рівноваги",
                "Керування диханням, серцебиттям і сном",
                "Мислення, мова, емоції та довготривала пам'ять"
            ),
            interactions = listOf(
                "Надійно захищений кістками черепа та спинномозковою рідиною",
                "Через спинний мозок всередині хребта керує всім тілом",
                "Споживає ~20% кисню, що надходить через легені та серце"
            ),
            cellStructure = "Містить близько 86 мільярдів нейронів, з'єднаних трильйонами синапсів, і підтримувальних клітин глії.",
            interestingFact = "Хоча мозок складає лише ~2% ваги тіла, він споживає п'яту частину всієї енергії організму.",
            focusCamera = CameraTarget(Vec3(0f, 1.48f, 0.02f), yaw = 24f, pitch = 12f, distance = 0.95f),
            relatedPartIds = listOf("frontal_bone", "parietal_bone", "cervical_spine", "heart"),
            accentColorHex = 0xFFE5987B
        ),
        AnatomyPart(
            id = "trachea",
            nameUk = "Трахея",
            nameLat = "Trachea",
            category = AnatomyCategory.ORGAN,
            region = "Шия та грудна клітка",
            shortSummary = "Хрящова трубка, що проводить повітря до легень",
            description = "Еластичний дихальний шлях довжиною 10–12 см, укріплений C-подібними гіаліновими хрящовими півкільцями, які не дають їй спадатися.",
            functions = listOf(
                "Проведення очищеного та зігрітого повітря в бронхи",
                "Затримання пилу та мікробів слизом і війками",
                "Захист нижніх дихальних шляхів"
            ),
            interactions = listOf(
                "Розташована спереду від шийного й грудного відділів хребта",
                "Розгалужується на головні бронхи, живлячи обидві легені"
            ),
            cellStructure = "Вистелена миготливим епітелієм із мільйонами мікроскопічних війок та келихоподібних клітин.",
            interestingFact = "Ззаду хрящові кільця трахеї незамкнені, щоб стравохід міг вільно розширюватися під час ковтання їжі.",
            focusCamera = CameraTarget(Vec3(0f, 0.96f, 0.02f), yaw = 18f, pitch = 6f, distance = 0.95f),
            relatedPartIds = listOf("lungs", "cervical_spine", "sternum"),
            accentColorHex = 0xFF7DD3FC
        ),
        AnatomyPart(
            id = "lungs",
            nameUk = "Легені",
            nameLat = "Pulmones",
            category = AnatomyCategory.ORGAN,
            region = "Грудна порожнина",
            shortSummary = "Головний орган газообміну — насичують кров киснем",
            description = "Парний губчастий орган, що займає більшу частину грудної клітки. Права легеня має 3 частки, а ліва — 2, залишаючи місце для серця.",
            functions = listOf(
                "Поглинання кисню (O₂) з повітря в кров",
                "Виведення вуглекислого газу (CO₂) при видиху",
                "Регуляція кислотно-лужного балансу крові"
            ),
            interactions = listOf(
                "Захищені ребрами, які розширюються для створення вдиху",
                "Отримують венозну кров від серця та повертають насичену киснем"
            ),
            cellStructure = "Понад 300 мільйонів альвеол із ультратонких клітин (пневмоцитів), оточених густою мережею капілярів.",
            interestingFact = "Якщо розправити всі альвеоли легень, їхня площа сягне ~70 м² — як невелика квартира.",
            focusCamera = CameraTarget(Vec3(0f, 0.68f, 0.02f), yaw = 20f, pitch = 8f, distance = 1.35f),
            relatedPartIds = listOf("ribs_true", "heart", "trachea", "conn_fascia_diaphragm"),
            accentColorHex = 0xFFE58A94
        ),
        AnatomyPart(
            id = "heart",
            nameUk = "Серце",
            nameLat = "Cor",
            category = AnatomyCategory.ORGAN,
            region = "Грудна порожнина",
            shortSummary = "М'язовий насос, що безперервно перекачує кров",
            description = "Чотирикамерний м'язовий орган розміром із кулак, розташований у центрі грудної клітки трохи ліворуч, надійно прикритий грудиною та ребрами.",
            functions = listOf(
                "Перекачування збагаченої киснем крові до всіх тканин",
                "Спрямування венозної крові до легень для очищення",
                "Підтримання постійного артеріального тиску"
            ),
            interactions = listOf(
                "Захищене щитом грудини та лівими ребрами",
                "Працює в тісній зв'язці з легенями (мале коло кровообігу)",
                "Постачає кисень і поживні речовини кожній клітині кісток та мозку"
            ),
            cellStructure = "Кардіоміоцити — унікальні поперечносмугасті клітини, багаті на мітохондрії (понад 30% об'єму клітини!) для невтомної роботи.",
            interestingFact = "За одну добу серце робить близько 100 000 скорочень і перекачує понад 7 000 літрів крові.",
            focusCamera = CameraTarget(Vec3(0.05f, 0.63f, 0.08f), yaw = 22f, pitch = 8f, distance = 0.92f),
            relatedPartIds = listOf("sternum", "ribs_true", "lungs", "brain"),
            accentColorHex = 0xFFE04B5A
        ),
        AnatomyPart(
            id = "liver",
            nameUk = "Печінка",
            nameLat = "Hepar",
            category = AnatomyCategory.ORGAN,
            region = "Черевна порожнина (справа)",
            shortSummary = "Найбільша залоза організму — хімічна лабораторія тіла",
            description = "Масивний двочастковий орган під правим склепінням діафрагми, частково захищений нижніми ребрами справа.",
            functions = listOf(
                "Знешкодження токсинів та очищення крові",
                "Вироблення жовчі для перетравлення жирів",
                "Запасання глікогену, вітамінів і заліза",
                "Синтез білків плазми крові"
            ),
            interactions = listOf(
                "Отримує поживну кров від кишечника й шлунка через ворітну вену",
                "Переробляє старі еритроцити, утворені раніше в кістковому мозку"
            ),
            cellStructure = "Побудована з шестикутних часточок із гепатоцитами — клітинами, здатними до унікальної регенерації.",
            interestingFact = "Печінка — єдиний внутрішній орган людини, здатний відновити свій повний розмір навіть з однієї чверті тканини.",
            focusCamera = CameraTarget(Vec3(-0.08f, 0.40f, 0.06f), yaw = -24f, pitch = 8f, distance = 1.05f),
            relatedPartIds = listOf("ribs_false", "stomach", "intestines"),
            accentColorHex = 0xFFB05642
        ),
        AnatomyPart(
            id = "stomach",
            nameUk = "Шлунок",
            nameLat = "Gaster",
            category = AnatomyCategory.ORGAN,
            region = "Черевна порожнина (зліва)",
            shortSummary = "М'язовий орган для хімічної та механічної обробки їжі",
            description = "J-подібний порожнистий мішок, розташований під діафрагмою зліва від печінки, частково прикритий нижніми лівими ребрами.",
            functions = listOf(
                "Розщеплення білків за допомогою соляної кислоти й ферментів",
                "Знезараження їжі від бактерій",
                "Перемішування та поступова подача їжі в кишечник"
            ),
            interactions = listOf(
                "Продовжує роботу нижньої щелепи (механічного подрібнення)",
                "Тісно взаємодіє з печінкою та кишечником у системі травлення"
            ),
            cellStructure = "Слизова оболонка містить парієтальні клітини (виробляють HCl) та клітини, що виділяють захисний шар слизу.",
            interestingFact = "Кислотність шлункового соку настільки висока, що слизова оболонка повністю оновлюється кожні 3–5 днів.",
            focusCamera = CameraTarget(Vec3(0.08f, 0.36f, 0.07f), yaw = 24f, pitch = 6f, distance = 0.98f),
            relatedPartIds = listOf("liver", "intestines", "mandible"),
            accentColorHex = 0xFFE59D6E
        ),
        AnatomyPart(
            id = "kidneys",
            nameUk = "Нирки",
            nameLat = "Renes",
            category = AnatomyCategory.ORGAN,
            region = "Заочеревинний простір (поперек)",
            shortSummary = "Парні фільтри, що очищають кров і бережуть баланс мінералів",
            description = "Два бобоподібні органи по обидва боки від поперекового відділу хребта. Права нирка розташована трохи нижче через печінку.",
            functions = listOf(
                "Фільтрація крові та утворення сечі",
                "Регуляція об'єму води та артеріального тиску",
                "Активація вітаміну D для засвоєння кальцію кістками",
                "Вироблення гормону еритропоетину для кісткового мозку"
            ),
            interactions = listOf(
                "Прикриті ззаду поперековим хребтом та нижніми ребрами",
                "Керують міцністю кісток через вітамін D та обмін кальцію",
                "Стимулюють червоний кістковий мозок створювати еритроцити"
            ),
            cellStructure = "Кожна нирка має ~1 мільйон нефронів — мікроскопічних фільтраційних одиниць з особливими клубочковими клітинами.",
            interestingFact = "Нирки щодня фільтрують близько 180 літрів рідини, повертаючи 99% води назад у кров.",
            focusCamera = CameraTarget(Vec3(0f, 0.25f, -0.07f), yaw = 148f, pitch = 8f, distance = 1.05f),
            relatedPartIds = listOf("lumbar_spine", "bladder", "femur"),
            accentColorHex = 0xFFA85568
        ),
        AnatomyPart(
            id = "intestines",
            nameUk = "Кишечник",
            nameLat = "Intestinum",
            category = AnatomyCategory.ORGAN,
            region = "Черевна порожнина",
            shortSummary = "Довгий тракт всмоктування поживних речовин і води",
            description = "Звивиста система тонкого та товстого кишечника, компактно укладена в черевній порожнині між шлунком і тазовим дном.",
            functions = listOf(
                "Остаточне перетравлення їжі ферментами",
                "Всмоктування глюкози, амінокислот, вітамінів, кальцію та води",
                "Участь в імунітеті завдяки корисній мікробіоті"
            ),
            interactions = listOf(
                "Засвоює кальцій і фосфор для росту й відновлення всіх кісток",
                "Підтримується знизу чашею тазових кісток"
            ),
            cellStructure = "Стінки тонкого кишечника вкриті мільйонами ворсинок із клітинами-ентероцитами, що збільшують площу всмоктування.",
            interestingFact = "Близько 70% імунних клітин організму зосереджено саме навколо слизової оболонки кишечника.",
            focusCamera = CameraTarget(Vec3(0f, 0.14f, 0.08f), yaw = 16f, pitch = 8f, distance = 1.25f),
            relatedPartIds = listOf("stomach", "liver", "pelvis"),
            accentColorHex = 0xFFD9A386
        ),
        AnatomyPart(
            id = "bladder",
            nameUk = "Сечовий міхур",
            nameLat = "Vesica urinaria",
            category = AnatomyCategory.ORGAN,
            region = "Порожнина малого таза",
            shortSummary = "Еластичний резервуар у нижній частині таза",
            description = "М'язовий порожнистий орган, розташований одразу позаду лобкового зчленування тазових кісток.",
            functions = listOf(
                "Тимчасове накопичення сечі, що надходить із нирок",
                "Контрольоване виведення рідини з організму"
            ),
            interactions = listOf(
                "Надійно захищений передньою стінкою тазового кільця",
                "Отримує очищену рідину від нирок по сечоводах"
            ),
            cellStructure = "Вистелений особливим перехідним епітелієм (уротелієм), клітини якого розтягуються й складаються як гармошка.",
            interestingFact = "Порожній сечовий міхур повністю ховається за кістками таза, але наповнений здатен збільшуватися у 5–6 разів.",
            focusCamera = CameraTarget(Vec3(0f, -0.14f, 0.08f), yaw = 22f, pitch = 14f, distance = 0.92f),
            relatedPartIds = listOf("pelvis", "kidneys"),
            accentColorHex = 0xFF60A5FA
        ),

        // ==================== MUSCULAR SYSTEM (3D MUSCLE LAYER) ====================
        AnatomyPart(
            id = "muscle_pectoralis",
            nameUk = "Великий грудний м'яз",
            nameLat = "Musculus pectoralis major",
            category = AnatomyCategory.MUSCLE,
            region = "Груди",
            shortSummary = "Парний віялоподібний м'яз, що приводить руку та захищає груди",
            description = "Масивний поверхневий м'яз передньої стінки грудної клітки, що бере початок від ключиці, грудини та ребер і кріпиться до плечової кістки.",
            functions = listOf(
                "Приведення та згинання руки в плечовому суглобі",
                "Внутрішнє обертання плеча",
                "Допомога у глибокому вдиху при фіксованих руках"
            ),
            interactions = listOf(
                "Перекриває спереду грудину, ребра, серце й легені",
                "Працює разом із дельтоподібним м'язом і біцепсом під час жиму"
            ),
            cellStructure = "Поперечносмугасті м'язові волокна (міоцити) з актиновими й міозиновими нитками, багаті на мітохондрії.",
            interestingFact = "Назва походить від латинського «pectus» — груди; це один із головних силових м'язів верхньої частини тіла.",
            focusCamera = CameraTarget(Vec3(0f, 0.72f, 0.14f), yaw = 16f, pitch = 8f, distance = 1.45f),
            relatedPartIds = listOf("sternum", "ribs_true", "humerus", "heart"),
            accentColorHex = 0xFFC95E63
        ),
        AnatomyPart(
            id = "muscle_deltoid",
            nameUk = "Дельтоподібний м'яз",
            nameLat = "Musculus deltoideus",
            category = AnatomyCategory.MUSCLE,
            region = "Плече",
            shortSummary = "Округлий м'яз плеча, що піднімає руку вбік, вперед і назад",
            description = "Триголовий м'яз (передній, середній і задній пучки), який формує характерний контур плеча над головкою плечової кістки.",
            functions = listOf(
                "Відведення руки вбік до горизонталі",
                "Підйом руки вперед і відведення назад",
                "Стабілізація плечового суглоба"
            ),
            interactions = listOf(
                "Огортає ключицю, лопатку та верхню частину плечової кістки",
                "Синхронно працює з м'язами спини при обертанні руки"
            ),
            cellStructure = "Багатопериста будова м'язових пучків забезпечує велику силу при компактному об'ємі.",
            interestingFact = "Названий на честь грецької літери «Δ» (дельта) через свою трикутну форму.",
            focusCamera = CameraTarget(Vec3(0.36f, 0.84f, 0.0f), yaw = 26f, pitch = 8f, distance = 1.25f),
            relatedPartIds = listOf("clavicle", "scapula", "humerus"),
            accentColorHex = 0xFFC95E63
        ),
        AnatomyPart(
            id = "muscle_biceps",
            nameUk = "Двоголовий м'яз плеча (біцепс)",
            nameLat = "Musculus biceps brachii",
            category = AnatomyCategory.MUSCLE,
            region = "Верхня кінцівка",
            shortSummary = "Згинає руку в лікті та повертає долоню вгору",
            description = "Відомий м'яз передньої поверхні плеча з довгою та короткою головками, що тягнеться від лопатки до променевої кістки.",
            functions = listOf(
                "Згинання передпліччя в ліктьовому суглобі",
                "Супінація (поворот долоні вгору)",
                "Участь у підйомі руки вперед"
            ),
            interactions = listOf(
                "Тягне за сухожилля на променевій кістці як гнучкий трос",
                "Працює в парі з антагоністом — трицепсом"
            ),
            cellStructure = "Щільні пучки швидких і повільних міофібрил, які скорочуються за рахунок розщеплення АТФ.",
            interestingFact = "Під час обертання передпліччя біцепс є навіть потужнішим супінатором, ніж власний м'яз-супінатор!",
            focusCamera = CameraTarget(Vec3(-0.40f, 0.56f, 0.04f), yaw = -24f, pitch = 8f, distance = 1.2f),
            relatedPartIds = listOf("humerus", "radius", "muscle_deltoid"),
            accentColorHex = 0xFFC95E63
        ),
        AnatomyPart(
            id = "muscle_forearm",
            nameUk = "М'язи передпліччя",
            nameLat = "Musculi antebrachii",
            category = AnatomyCategory.MUSCLE,
            region = "Передпліччя",
            shortSummary = "Керують зап'ястям та точними рухами пальців кисті",
            description = "Щільна група згиначів і розгиначів, які огортають променеву й ліктьову кістки та переходять у довгі тонкі сухожилля кисті.",
            functions = listOf(
                "Згинання та розгинання пальців і зап'ястя",
                "Силовий захват і ювелірна моторика",
                "Обертання передпліччя"
            ),
            interactions = listOf(
                "Через сухожилля передають зусилля на 27 кісток кисті"
            ),
            cellStructure = "Тонкі веретеноподібні волокна, пристосовані до швидких та повторюваних рухів.",
            interestingFact = "У самих пальцях людини майже немає м'язів — їхніми рухами керують саме м'язи передпліччя!",
            focusCamera = CameraTarget(Vec3(-0.48f, 0.06f, 0.04f), yaw = -22f, pitch = 6f, distance = 1.05f),
            relatedPartIds = listOf("radius", "ulna", "carpals", "hand_phalanges"),
            accentColorHex = 0xFFC95E63
        ),
        AnatomyPart(
            id = "muscle_abs",
            nameUk = "Прямий м'яз живота (прес)",
            nameLat = "Musculus rectus abdominis",
            category = AnatomyCategory.MUSCLE,
            region = "Живіт",
            shortSummary = "Формує передню стінку черевної порожнини і тримає поставу",
            description = "Парний стрічкоподібний м'яз від нижніх ребер і грудини до лобкової кістки, розділений сухожильними перетинками на характерні сегменти.",
            functions = listOf(
                "Згинання тулуба вперед і стабілізація хребта",
                "Захист шлунка, печінки та кишечника спереду",
                "Підтримка внутрішньочеревного тиску та форсований видих"
            ),
            interactions = listOf(
                "Перекриває печінку, шлунок і кишечник спереду",
                "Працює як антагоніст розгиначів спини для рівноваги тіла"
            ),
            cellStructure = "Смугаста м'язова тканина, розділена щільними колагеновими апоневрозами.",
            interestingFact = "Кількість «кубиків» преса закладена генетично кількістю сухожильних перетинок і не змінюється від тренувань.",
            focusCamera = CameraTarget(Vec3(0f, 0.24f, 0.14f), yaw = 14f, pitch = 6f, distance = 1.35f),
            relatedPartIds = listOf("stomach", "liver", "intestines", "pelvis"),
            accentColorHex = 0xFFC95E63
        ),
        AnatomyPart(
            id = "muscle_back",
            nameUk = "М'язи спини (трапеція і найширший)",
            nameLat = "Musculus latissimus dorsi",
            category = AnatomyCategory.MUSCLE,
            region = "Спина",
            shortSummary = "Широкий м'язовий щит, що утримує хребет і тягне руки",
            description = "Найбільша за площею група м'язів тулуба: трапецієподібний м'яз угорі та найширший м'яз спини знизу, які захищають хребет і нирки.",
            functions = listOf(
                "Підтримання вертикальної постави",
                "Приведення плеча та підтягування тіла вгору",
                "Захист лопаток, грудних і поперекових хребців та нирок"
            ),
            interactions = listOf(
                "Прикриває ззаду ребра, лопатки та нирки",
                "Стабілізує хребет під час будь-яких нахилів"
            ),
            cellStructure = "Величезна кількість витривалих червоних волокон типу I для тривалої роботи проти сили тяжіння.",
            interestingFact = "Найширший м'яз спини (Latissimus dorsi) — найширший м'яз у всьому тілі людини.",
            focusCamera = CameraTarget(Vec3(0f, 0.56f, -0.18f), yaw = 158f, pitch = 10f, distance = 1.55f),
            relatedPartIds = listOf("scapula", "thoracic_spine", "lumbar_spine", "kidneys"),
            accentColorHex = 0xFFC95E63
        ),
        AnatomyPart(
            id = "muscle_glutes",
            nameUk = "Великий сідничний м'яз",
            nameLat = "Musculus gluteus maximus",
            category = AnatomyCategory.MUSCLE,
            region = "Таз (ззаду)",
            shortSummary = "Найпотужніший м'яз тіла для прямоходіння і стрибків",
            description = "Масивний парний м'яз задньої ділянки таза, який з'єднує клубову кістку й крижі зі стегновою кісткою.",
            functions = listOf(
                "Розгинання стегна під час бігу, ходьби та підйому сходами",
                "Утримання вертикального положення тулуба",
                "Стабілізація кульшового суглоба"
            ),
            interactions = listOf(
                "Огортає крижі та задню частину таза, допомагаючи стегновій кістці"
            ),
            cellStructure = "Масивні короткі й товсті м'язові пучки з великим запасом глікогену.",
            interestingFact = "Саме великий сідничний м'яз відрізняє людину від більшості приматів, дозволяючи легко бігати на двох ногах.",
            focusCamera = CameraTarget(Vec3(0f, -0.12f, -0.15f), yaw = 160f, pitch = 10f, distance = 1.35f),
            relatedPartIds = listOf("pelvis", "femur"),
            accentColorHex = 0xFFC95E63
        ),
        AnatomyPart(
            id = "muscle_quadriceps",
            nameUk = "Чотириголовий м'яз стегна",
            nameLat = "Musculus quadriceps femoris",
            category = AnatomyCategory.MUSCLE,
            region = "Стегно",
            shortSummary = "Найбільший м'яз передньої частини ноги — розгинає коліно",
            description = "Потужний комплекс із чотирьох головок, що охоплює стегнову кістку спереду та переходить у спільне сухожилля навколо колінної чашечки.",
            functions = listOf(
                "Розгинання ноги в колінному суглобі",
                "Амортизація тіла при приземленні та ходьбі",
                "Стабілізація колінної чашечки"
            ),
            interactions = listOf(
                "Фіксує та скеровує колінну чашечку вздовж стегнової кістки"
            ),
            cellStructure = "Висока щільність міофібрил та капілярів забезпечує вибухову силу при стрибках і присіданнях.",
            interestingFact = "Чотириголовий м'яз — найважчий м'яз тіла людини; на нього припадає близько 5% усієї маси тіла.",
            focusCamera = CameraTarget(Vec3(0.18f, -0.56f, 0.06f), yaw = 24f, pitch = 6f, distance = 1.35f),
            relatedPartIds = listOf("femur", "patella", "tibia"),
            accentColorHex = 0xFFC95E63
        ),
        AnatomyPart(
            id = "muscle_calf",
            nameUk = "Литковий м'яз",
            nameLat = "Musculus gastrocnemius",
            category = AnatomyCategory.MUSCLE,
            region = "Гомілка",
            shortSummary = "Забезпечує відштовхування стопи і допомагає повертати кров до серця",
            description = "Двоголовий рельєфний м'яз задньої поверхні гомілки, що кріпиться до п'яткової кістки найміцнішим у тілі ахілловим сухожиллям.",
            functions = listOf(
                "Підйом тіла на носки та відштовхування при ходьбі/бігу",
                "Працює як «периферичне серце», проштовхуючи венозну кров вгору",
                "Утримання рівноваги при стоянні"
            ),
            interactions = listOf(
                "Через венозну помпу гомілки допомагає серцю підтримувати кровообіг",
                "Передає силу від стегна на арочну стопу"
            ),
            cellStructure = "Поєднання швидких і повільних волокон, здатних витримувати тисячі кроків щодня.",
            interestingFact = "Литкові м'язи інколи називають «другим серцем» через їхній величезний внесок у венозний відтік.",
            focusCamera = CameraTarget(Vec3(0.18f, -1.28f, -0.10f), yaw = 148f, pitch = 8f, distance = 1.25f),
            relatedPartIds = listOf("tibia", "fibula", "tarsals", "conn_achilles", "heart"),
            accentColorHex = 0xFFC95E63
        ),

        // ==================== CELL ORGANELLES (3D CELL SCENE) ====================
        AnatomyPart(
            id = "cell_membrane",
            nameUk = "Клітинна мембрана",
            nameLat = "Membrana cellularis",
            category = AnatomyCategory.CELL,
            region = "Зовнішня межа клітини",
            shortSummary = "Вибірково проникна оболонка з подвійного шару ліпідів",
            description = "Тонка еластична оболонка, що відділяє внутрішній вміст клітини від зовнішнього середовища та регулює транспорт речовин.",
            functions = listOf(
                "Захист органел та підтримання форми клітини",
                "Вибіркове пропускання іонів, кисню та поживних молекул",
                "Сприйняття сигналів від гормонів і сусідніх клітин"
            ),
            interactions = listOf(
                "Рецептори на мембрані остеоцитів реагують на механічний тиск кістки",
                "У нейронах мембрана проводить електричний імпульс"
            ),
            cellStructure = "Фосфоліпідний бішар із вбудованими білковими каналами, помпами та глікопротеїнами.",
            interestingFact = "Товщина клітинної мембрани становить лише 7–10 нанометрів — у 10 000 разів тонша за людську волосину.",
            focusCamera = CameraTarget(Vec3(0f, 0f, 0f), yaw = 24f, pitch = 14f, distance = 3.2f),
            relatedPartIds = listOf("cell_nucleus", "cell_mitochondria"),
            accentColorHex = 0xFF22D3EE,
            illustrationRes = R.drawable.img_cell_banner
        ),
        AnatomyPart(
            id = "cell_nucleus",
            nameUk = "Ядро клітини",
            nameLat = "Nucleus",
            category = AnatomyCategory.CELL,
            region = "Центр клітини",
            shortSummary = "Командний центр клітини, що зберігає ДНК",
            description = "Найбільша органела еукаріотичної клітини, оточена подвійною мембраною з порами. Містить хромосоми з генетичною програмою людини.",
            functions = listOf(
                "Збереження й захист молекул ДНК",
                "Керування ростом, поділом та роботою всієї клітини",
                "Синтез матричної РНК для утворення білків"
            ),
            interactions = listOf(
                "Передає інструкції на рибосоми та ендоплазматичну сітку",
                "Відповідає за поділ стовбурових клітин у кістковому мозку"
            ),
            cellStructure = "Подвійна ядерна оболонка, хроматин (ДНК + білки-гістони) та щільне ядерце в центрі.",
            interestingFact = "У ядрі кожної клітини вміщено ~2 метри ДНК, щільно скрученої у простір діаметром 6 мікрометрів!",
            focusCamera = CameraTarget(Vec3(0f, 0.02f, 0f), yaw = 22f, pitch = 12f, distance = 1.65f),
            relatedPartIds = listOf("cell_er", "cell_ribosomes"),
            accentColorHex = 0xFFA78BFA,
            illustrationRes = R.drawable.img_cell_banner
        ),
        AnatomyPart(
            id = "cell_mitochondria",
            nameUk = "Мітохондрії",
            nameLat = "Mitochondria",
            category = AnatomyCategory.CELL,
            region = "Цитоплазма",
            shortSummary = "«Електростанції» клітини — виробляють енергію АТФ",
            description = "Органели бобоподібної форми з подвійною мембраною. Внутрішня мембрана утворює численні складки (кристи) для синтезу молекул енергії АТФ.",
            functions = listOf(
                "Перетворення кисню й глюкози в універсальну енергію АТФ",
                "Участь у теплообміні організму",
                "Контроль життєвого циклу клітини"
            ),
            interactions = listOf(
                "Особливо численні в клітинах серця (кардіоміоцитах) та печінки",
                "Отримують кисень завдяки спільній роботі легень і крові"
            ),
            cellStructure = "Зовнішня гладка і внутрішня складчаста мембрани, власна кільцева ДНК і матрикс.",
            interestingFact = "Мітохондрії передаються дитині виключно від матері та мають власну невелику ДНК.",
            focusCamera = CameraTarget(Vec3(0.45f, 0.16f, 0.25f), yaw = 38f, pitch = 18f, distance = 1.55f),
            relatedPartIds = listOf("heart", "cell_nucleus"),
            accentColorHex = 0xFFFB7185,
            illustrationRes = R.drawable.img_cell_banner
        ),
        AnatomyPart(
            id = "cell_er",
            nameUk = "Ендоплазматична сітка (ЕПС)",
            nameLat = "Reticulum endoplasmic",
            category = AnatomyCategory.CELL,
            region = "Навколо ядра",
            shortSummary = "Транспортна мережа мембран для синтезу білків і ліпідів",
            description = "Система сплощених мішечків і трубочок, яка безпосередньо продовжує ядерну оболонку. Буває шорсткою (із рибосомами) та гладкою.",
            functions = listOf(
                "Синтез та згортання білків на шорсткій ЕПС",
                "Утворення ліпідів і знешкодження токсинів на гладкій ЕПС",
                "Запасання іонів кальцію всередині клітини"
            ),
            interactions = listOf(
                "Приймає інформацію прямо з ядра та передає білки до апарату Гольджі",
                "У печінці гладка ЕПС особливо розвинена для детоксикації"
            ),
            cellStructure = "Розгалужений лабіринт фосфоліпідних цистерн із рибосомами на поверхні.",
            interestingFact = "Внутрішній простір ЕПС займає понад 10% загального об'єму типової клітини.",
            focusCamera = CameraTarget(Vec3(-0.34f, 0.06f, 0.16f), yaw = -26f, pitch = 16f, distance = 1.6f),
            relatedPartIds = listOf("cell_nucleus", "cell_golgi", "cell_ribosomes"),
            accentColorHex = 0xFF38BDF8,
            illustrationRes = R.drawable.img_cell_banner
        ),
        AnatomyPart(
            id = "cell_golgi",
            nameUk = "Апарат Гольджі",
            nameLat = "Apparatus Golgii",
            category = AnatomyCategory.CELL,
            region = "Цитоплазма",
            shortSummary = "Сортувальний та пакувальний центр клітини",
            description = "Стопка вигнутих сплощених мембранних цистерн із пухирцями на краях, що модифікують та відправляють молекули за призначенням.",
            functions = listOf(
                "Сортування та «маркування» білків і ліпідів",
                "Пакування речовин у транспортні везикули",
                "Створення лізосом для очищення клітини"
            ),
            interactions = listOf(
                "Працює як «пошта» після ендоплазматичної сітки",
                "У клітинах кістки (остеобластах) пакує колаген для міцного матриксу"
            ),
            cellStructure = "4–8 плоских вигнутих мембранних дисків із пухирцями брунькування.",
            interestingFact = "Названий на честь італійського лікаря Камілло Гольджі, який відкрив його ще у 1898 році.",
            focusCamera = CameraTarget(Vec3(0.28f, -0.34f, 0.28f), yaw = 24f, pitch = 10f, distance = 1.55f),
            relatedPartIds = listOf("cell_er", "cell_lysosomes"),
            accentColorHex = 0xFF2DD4BF,
            illustrationRes = R.drawable.img_cell_banner
        ),
        AnatomyPart(
            id = "cell_ribosomes",
            nameUk = "Рибосоми",
            nameLat = "Ribosomata",
            category = AnatomyCategory.CELL,
            region = "ЕПС та цитоплазма",
            shortSummary = "Мініатюрні «верстати», що збирають білки з амінокислот",
            description = "Крихітні немембранні комплекси з РНК і білків, що вільно плавають у цитоплазмі або сидять на шорсткій ендоплазматичній сітці.",
            functions = listOf(
                "Зчитування коду матричної РНК",
                "Збірка всіх білків, ферментів та антитіл організму"
            ),
            interactions = listOf(
                "Безпосередньо виконують команди ядра клітини",
                "Створюють гемоглобін у молодих клітинах кісткового мозку"
            ),
            cellStructure = "Велика та мала субодиниці, що з'єднуються під час синтезу білка.",
            interestingFact = "Одна клітина печінки містить до 10 мільйонів рибосом, що працюють безперервно.",
            focusCamera = CameraTarget(Vec3(-0.42f, 0.24f, 0.26f), yaw = -32f, pitch = 20f, distance = 1.5f),
            relatedPartIds = listOf("cell_nucleus", "cell_er"),
            accentColorHex = 0xFFFDE047,
            illustrationRes = R.drawable.img_cell_banner
        ),
        AnatomyPart(
            id = "cell_lysosomes",
            nameUk = "Лізосоми",
            nameLat = "Lysosomata",
            category = AnatomyCategory.CELL,
            region = "Цитоплазма",
            shortSummary = "Пухирці з ферментами для переробки відходів клітини",
            description = "Сферичні мембранні пухирці, наповнені травними ферментами. Вони утилізують старі органели й знищують сторонні бактерії.",
            functions = listOf(
                "Розщеплення відпрацьованих молекул та органел (аутофагія)",
                "Захист від мікробів усередині імунних клітин",
                "Оновлення клітинного матеріалу"
            ),
            interactions = listOf(
                "В імунних лейкоцитах допомагають знешкоджувати віруси й бактерії",
                "Створюються в апараті Гольджі"
            ),
            cellStructure = "Кисле внутрішнє середовище (pH ~4.8), ізольоване міцною мембраною.",
            interestingFact = "Мембрана лізосоми захищає решту клітини від самоперетравлення власними ферментами.",
            focusCamera = CameraTarget(Vec3(-0.24f, -0.36f, 0.34f), yaw = -18f, pitch = 12f, distance = 1.48f),
            relatedPartIds = listOf("cell_golgi", "cell_membrane"),
            accentColorHex = 0xFF34D399,
            illustrationRes = R.drawable.img_cell_banner
        ),
        AnatomyPart(
            id = "bone_cells",
            nameUk = "Клітини кістки (остеоцити)",
            nameLat = "Osteocyti",
            category = AnatomyCategory.CELL,
            region = "Кісткова тканина (гаверсова система)",
            shortSummary = "Остеобласти, остеоцити та остеокласти оновлюють скелет",
            description = "Кістка — не мертвий камінь, а жива тканина! Остеобласти будують нову кістку, остеокласти розбирають стару, а остеоцити керують цим балансом.",
            functions = listOf(
                "Остеобласти: синтезують колаген та відкладають кальцій",
                "Остеокласти: розсмоктують мікропошкоджену кістку",
                "Остеоцити: відчувають навантаження й запускають зміцнення"
            ),
            interactions = listOf(
                "Працюють під контролем гормонів та вітаміну D з нирок",
                "Забезпечують зростання переломів та постійну міцність скелета"
            ),
            cellStructure = "Розташовані всередині мікропорожнин (лакун) концентричних кілець остеону та з'єднані відростками.",
            interestingFact = "Увесь скелет дорослої людини повністю оновлюється на клітинному рівні приблизно кожні 10 років!",
            focusCamera = CameraTarget(Vec3(0.18f, -0.56f, 0f), yaw = 24f, pitch = 8f, distance = 1.1f),
            relatedPartIds = listOf("femur", "kidneys", "pelvis"),
            accentColorHex = 0xFF38BDF8,
            illustrationRes = R.drawable.img_bone_micro
        )
    ) + ExtendedAnatomyData.extraBones + ExtendedAnatomyData.connectiveTissues + ExtendedAnatomyData.extraCellOrganelles + RichHistologyAndCellsData.extraDetailedCells

    val parts: List<AnatomyPart> = RichHistologyAndCellsData.enrichAllParts(baseParts)

    val tissues: List<TissueInfo> = RichHistologyAndCellsData.detailedTissues

    val interactions: List<SystemInteraction> = listOf(
        SystemInteraction(
            id = "thorax_cardio",
            title = "Грудна клітка ↔ Серце і легені",
            subtitle = "Динамічний захист і механіка дихання",
            summary = "12 пар ребер і грудина створюють одночасно міцний бронещит для серця та рухомий поршень для легень.",
            mechanism = "Міжреберні м'язи піднімають ребра вгору та вбік, розширюючи грудну порожнину. Тиск усередині падає, і повітря саме заходить через трахею в легені, де насичує киснем кров, яку перекачує серце.",
            keyPoints = listOf(
                "Грудина прикриває серце безпосередньо спереду",
                "Рух ребер збільшує об'єм легень при кожному вдиху",
                "Кисень із альвеол іде до серця, а потім — до всіх клітин"
            ),
            involvedPartIds = listOf("ribs_true", "conn_costal_cartilage", "sternum", "heart", "lungs", "trachea"),
            layerMode = LayerMode.ALL,
            focusCamera = CameraTarget(Vec3(0f, 0.66f, 0.04f), yaw = 24f, pitch = 10f, distance = 1.6f),
            bannerRes = R.drawable.img_bone_micro
        ),
        SystemInteraction(
            id = "connective_joints",
            title = "Сполучні тканини ↔ Суглоби і рух",
            subtitle = "Хрящі, меніски, зв'язки та сухожилля як живі амортизатори",
            summary = "Міцні колагенові волокна об'єднують 206 кісток і м'язи в єдину гнучку біомеханічну систему без тертя.",
            mechanism = "Гіаліновий хрящ знижує тертя у суглобах краще за лід на льоду. Волокнисті меніски та міжхребцеві диски гасять удари, а щільні сухожилля (як ахіллове) передають силу м'язів без розтягнення.",
            keyPoints = listOf(
                "23 міжхребцеві диски амортизують кожен крок",
                "Реберні хрящі дозволяють грудній клітці розширюватися при вдиху",
                "Ахіллове сухожилля витримує навантаження понад 400 кг"
            ),
            involvedPartIds = listOf("conn_costal_cartilage", "conn_intervertebral_discs", "conn_knee_cartilage", "conn_patellar_tendon", "conn_achilles"),
            layerMode = LayerMode.ALL,
            focusCamera = CameraTarget(Vec3(0.16f, -0.96f, 0.05f), yaw = 26f, pitch = 8f, distance = 1.05f),
            bannerRes = R.drawable.img_connective_tissue
        ),
        SystemInteraction(
            id = "cranium_brain",
            title = "Череп і хребет ↔ Нервова система",
            subtitle = "Безпечний тунель для сигналів мозку",
            summary = "Головний мозок захищений злитими кістками черепа, а спинний мозок спускається захищеним каналом усередині хребців.",
            mechanism = "Череп гасить зовнішні удари завдяки купольній формі й губчастому прошарку диплое. Шийні, грудні та поперекові хребці формують гнучку трубку, крізь отвори якої нерви керують серцем, легенями й кожною рукою чи ногою.",
            keyPoints = listOf(
                "Мозок отримує 20% усього кисню, що вдихається",
                "Атлант і аксис дозволяють голові безпечно повертатися",
                "Міжхребцеві диски гасять вібрацію під час ходьби"
            ),
            involvedPartIds = listOf("frontal_bone", "parietal_bone", "brain", "atlas_c1", "cervical_spine", "thoracic_spine"),
            layerMode = LayerMode.ALL,
            focusCamera = CameraTarget(Vec3(0f, 1.24f, 0f), yaw = 30f, pitch = 8f, distance = 1.65f)
        ),
        SystemInteraction(
            id = "marrow_blood",
            title = "Кістки ↔ Кровотворення та імунітет",
            subtitle = "Червоний кістковий мозок народжує клітини крові",
            summary = "Усередині грудини, ребер, таза та хребців ховається фабрика крові — червоний кістковий мозок.",
            mechanism = "Стовбурові клітини всередині губчастої кістки щосекунди виробляють понад 2 мільйони нових еритроцитів, а також лейкоцити для імунного захисту й тромбоцити для згортання крові.",
            keyPoints = listOf(
                "Еритроцити переносять кисень від легень до мітохондрій",
                "Лейкоцити використовують лізосоми для боротьби з бактеріями",
                "Нирки стимулюють кістковий мозок гормоном еритропоетином"
            ),
            involvedPartIds = listOf("sternum", "pelvis", "ribs_true", "bone_cells"),
            layerMode = LayerMode.ALL,
            focusCamera = CameraTarget(Vec3(0f, 0.25f, 0.02f), yaw = 18f, pitch = 8f, distance = 2.0f),
            bannerRes = R.drawable.img_tissue_blood
        ),
        SystemInteraction(
            id = "kidney_calcium",
            title = "Нирки і кишечник ↔ Міцність кісток",
            subtitle = "Кальцієво-фосфорний обмін і вітамін D",
            summary = "Щоб кістки залишалися твердими, кишечник має засвоїти кальцій, а нирки — активувати вітамін D та втримати мінерали в крові.",
            mechanism = "Коли рівень кальцію в крові падає (він критично потрібен для скорочення серця та нервових імпульсів), спеціальні клітини остеокласти вивільняють його зі стегнової та інших кісток.",
            keyPoints = listOf(
                "99% усього кальцію в організмі зберігається у скелеті",
                "Нирки активують вітамін D для мінералізації остеоїду",
                "Тонкий кишечник всмоктує мінерали з їжі"
            ),
            involvedPartIds = listOf("kidneys", "intestines", "femur", "bone_cells"),
            layerMode = LayerMode.ORGANS,
            focusCamera = CameraTarget(Vec3(0f, -0.05f, 0.02f), yaw = 26f, pitch = 10f, distance = 2.2f)
        ),
        SystemInteraction(
            id = "pelvis_organs",
            title = "Таз ↔ Внутрішні органи нижнього поверху",
            subtitle = "Кісткова чаша опори та захисту",
            summary = "Кістки таза тримають вагу кишечника та сечового міхура і передають вагу всього тулуба на стегнові кістки.",
            mechanism = "Клубові крила охоплюють нижню частину черевної порожнини, а лобкове зчленування спереду надійно закриває сечовий міхур. При ходьбі арочна форма таза рівномірно розподіляє тиск на обидві ноги.",
            keyPoints = listOf(
                "Поперековий хребет переходить у крижі та таз",
                "Сечовий міхур захищений спереду кістковою стінкою",
                "Кульшові суглоби з'єднують таз зі стегновими кістками"
            ),
            involvedPartIds = listOf("pelvis", "bladder", "intestines", "femur"),
            layerMode = LayerMode.ALL,
            focusCamera = CameraTarget(Vec3(0f, -0.08f, 0.02f), yaw = 20f, pitch = 12f, distance = 1.65f)
        ),
        SystemInteraction(
            id = "cell_power",
            title = "Ядро → Рибосоми → Мітохондрії",
            subtitle = "Як одна клітина живить весь орган",
            summary = "Кожен орган складається з мільярдів клітин, у яких органели працюють як злагоджений завод.",
            mechanism = "Ядро віддає інструкцію ДНК, рибосоми на ендоплазматичній сітці збирають білки, апарат Гольджі пакує їх у пухирці, а мітохондрії спалюють глюкозу та кисень для створення енергії АТФ.",
            keyPoints = listOf(
                "Без кисню з легень мітохондрії зупиняють виробництво АТФ",
                "Лізосоми переробляють старі частини клітини",
                "Мембрана пропускає потрібні молекули всередину"
            ),
            involvedPartIds = listOf("cell_nucleus", "cell_er", "cell_golgi", "cell_mitochondria", "cell_ribosomes"),
            layerMode = LayerMode.CELL,
            focusCamera = DEFAULT_CELL_CAMERA,
            bannerRes = R.drawable.img_cell_banner
        )
    ) + RichHistologyAndCellsData.extraSystemInteractions

    val quizQuestions: List<QuizQuestion> = listOf(
        // ==================== BONE NAMES (CLASSIC + 3D) ====================
        QuizQuestion(
            id = "q_b1",
            category = QuizCategory.BONE_NAMES,
            mode = QuizMode.CLASSIC,
            prompt = "Яка кістка, виділена на 3D-моделі, є найдовшою та найміцнішою в тілі людини?",
            targetPartId = "femur",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Велика гомілкова кістка", "Стегнова кістка", "Плечова кістка", "Ключиця"),
            correctOptionIndex = 1,
            explanation = "Стегнова кістка (Femur) становить приблизно чверть зросту людини та здатна витримувати навантаження до 1,5 тонни.",
            hintUk = "Знаходиться між тазом і колінною чашечкою"
        ),
        QuizQuestion(
            id = "q_b2",
            category = QuizCategory.BONE_NAMES,
            mode = QuizMode.CLASSIC,
            prompt = "Назвіть плоску кістку в центрі грудної клітки, що щитом прикриває серце.",
            targetPartId = "sternum",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Лопатка", "Грудина", "Ключиця", "Поперековий хребець"),
            correctOptionIndex = 1,
            explanation = "Грудина (Sternum) розташована попереду по серединній лінії грудей, з'єднує ребра й містить червоний кістковий мозок.",
            hintUk = "До неї спереду кріпляться ребра"
        ),
        QuizQuestion(
            id = "q_b3",
            category = QuizCategory.BONE_NAMES,
            mode = QuizMode.CLASSIC,
            prompt = "Яка S-подібна кістка з'єднує верхню кінцівку з грудиною?",
            targetPartId = "clavicle",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Лопатка", "Променева кістка", "Ключиця", "Ліктьова кістка"),
            correctOptionIndex = 2,
            explanation = "Ключиця (Clavicula) утримує плече на відстані від грудей і першою серед усіх кісток починає окостеніти.",
            hintUk = "Лежить горизонтально у верхній частині плечового пояса"
        ),
        QuizQuestion(
            id = "q_b4",
            category = QuizCategory.BONE_NAMES,
            mode = QuizMode.CLASSIC,
            prompt = "Як називається єдина рухома кістка черепа людини?",
            targetPartId = "mandible",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Черепна кришка", "Ключиця", "Нижня щелепа", "Атлант"),
            correctOptionIndex = 2,
            explanation = "Нижня щелепа (Mandibula) кріпиться скронево-нижньощелепним суглобом та забезпечує жування й мовлення."
        ),
        QuizQuestion(
            id = "q_b5",
            category = QuizCategory.BONE_NAMES,
            mode = QuizMode.CLASSIC,
            prompt = "Яка кістка передпліччя розташована з боку великого пальця та дозволяє обертати кисть?",
            targetPartId = "radius",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Плечова кістка", "Ліктьова кістка", "Променева кістка", "Малогомілкова кістка"),
            correctOptionIndex = 2,
            explanation = "Променева кістка (Radius) обертається навколо ліктьової кістки, забезпечуючи пронацію та супінацію долоні."
        ),
        QuizQuestion(
            id = "q_b6",
            category = QuizCategory.BONE_NAMES,
            mode = QuizMode.CLASSIC,
            prompt = "Скільки пар ребер утворюють грудну клітку людини?",
            targetPartId = "ribs_true",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.SKELETON,
            options = listOf("8 пар", "10 пар", "12 пар", "14 пар"),
            correctOptionIndex = 2,
            explanation = "У людини 12 пар ребер (7 справжніх, 3 несправжніх та 2 коливних), які захищають серце та легені й розширюються при вдиху."
        ),
        QuizQuestion(
            id = "q_b7",
            category = QuizCategory.BONE_NAMES,
            mode = QuizMode.CLASSIC,
            prompt = "Яка з цих кісток є найбільшою сесамоподібною кісткою та розташована в сухожиллі коліна?",
            targetPartId = "patella",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Тазова кістка", "Колінна чашечка", "П'яткова кістка", "Лопатка"),
            correctOptionIndex = 1,
            explanation = "Колінна чашечка (Patella) захищає коліно спереду й збільшує силу розгинання ноги майже на 30%."
        ),
        QuizQuestion(
            id = "q_b8",
            category = QuizCategory.BONE_NAMES,
            mode = QuizMode.CLASSIC,
            prompt = "Яка тонка кістка гомілки розташована ззовні й переважно стабілізує гомілковостопний суглоб?",
            targetPartId = "fibula",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Великогомілкова", "Малогомілкова", "Стегнова", "Ліктьова"),
            correctOptionIndex = 1,
            explanation = "Малогомілкова кістка (Fibula) майже не несе прямої ваги, але утворює зовнішню кісточку й тримає суглоб."
        ),

        // ==================== ORGAN LOCATION ====================
        QuizQuestion(
            id = "q_l1",
            category = QuizCategory.ORGAN_LOCATION,
            mode = QuizMode.CLASSIC,
            prompt = "Де розташоване серце людини відносно кісток скелета?",
            targetPartId = "heart",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.ORGANS,
            options = listOf(
                "У черевній порожнині під печінкою",
                "У центрі грудної клітки трохи ліворуч, за грудиною",
                "У порожнині малого таза",
                "Справа від поперекового відділу хребта"
            ),
            correctOptionIndex = 1,
            explanation = "Серце захищене грудиною спереду, ребрами з боків та розташоване між правою і лівою легенями."
        ),
        QuizQuestion(
            id = "q_l2",
            category = QuizCategory.ORGAN_LOCATION,
            mode = QuizMode.CLASSIC,
            prompt = "У якій частині черевної порожнини розташована печінка?",
            targetPartId = "liver",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.ORGANS,
            options = listOf(
                "Ліворуч під діафрагмою",
                "Праворуч під діафрагмою і нижніми ребрами",
                "За лобковим зчленуванням таза",
                "Між шийними хребцями"
            ),
            correctOptionIndex = 1,
            explanation = "Печінка (Hepar) займає праве підребер'я, частково захищена нижніми ребрами справа та спускається до шлунка."
        ),
        QuizQuestion(
            id = "q_l3",
            category = QuizCategory.ORGAN_LOCATION,
            mode = QuizMode.CLASSIC,
            prompt = "Поруч із яким відділом хребта розміщені обидві нирки?",
            targetPartId = "kidneys",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.ORGANS,
            options = listOf(
                "Шийним відділом (C1–C7)",
                "Поперековим відділом ззаду черевної порожнини",
                "Передньою поверхнею грудини",
                "Усередині черепної коробки"
            ),
            correctOptionIndex = 1,
            explanation = "Нирки лежать заочеревинно з обох боків поперекового хребта. Права нирка трохи нижча за ліву через печінку."
        ),
        QuizQuestion(
            id = "q_l4",
            category = QuizCategory.ORGAN_LOCATION,
            mode = QuizMode.CLASSIC,
            prompt = "Які кістки формують захисну чашу навколо сечового міхура?",
            targetPartId = "bladder",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Грудна клітка", "Кістки таза", "Лопатки та ключиці", "Кістки стопи"),
            correctOptionIndex = 1,
            explanation = "Порожній сечовий міхур повністю схований позаду передньої стінки тазового кільця."
        ),
        QuizQuestion(
            id = "q_l5",
            category = QuizCategory.ORGAN_LOCATION,
            mode = QuizMode.CLASSIC,
            prompt = "Із якого боку тіла знаходиться основна частина J-подібного шлунка?",
            targetPartId = "stomach",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.ORGANS,
            options = listOf("У верхній лівій частині живота", "У правій нижній частині таза", "Між легенями над серцем", "За потиличною кісткою"),
            correctOptionIndex = 0,
            explanation = "Шлунок (Gaster) розташований ліворуч від печінки, одразу під діафрагмою і нижніми лівими ребрами."
        ),
        QuizQuestion(
            id = "q_l6",
            category = QuizCategory.ORGAN_LOCATION,
            mode = QuizMode.CLASSIC,
            prompt = "Чому ліва легеня людини менша за праву та має 2 частки замість 3?",
            targetPartId = "lungs",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.ORGANS,
            options = listOf(
                "Щоб звільнити місце для печінки",
                "Щоб звільнити простір для серця",
                "Бо через неї проходить трахея",
                "Через розмір лівої лопатки"
            ),
            correctOptionIndex = 1,
            explanation = "Ліва легеня має серцеву вирізку, адже верхівка серця зміщена ліворуч усередині грудної клітки."
        ),

        // ==================== FUNCTIONS & CELLS ====================
        QuizQuestion(
            id = "q_f1",
            category = QuizCategory.ORGAN_FUNCTIONS,
            mode = QuizMode.CLASSIC,
            prompt = "Яка головна функція легень у взаємодії із серцем?",
            targetPartId = "lungs",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.ORGANS,
            options = listOf(
                "Синтез інсуліну та жовчі",
                "Насичення крові киснем і виведення CO₂",
                "Вироблення червоних клітин крові",
                "Механічне подрібнення їжі"
            ),
            correctOptionIndex = 1,
            explanation = "У мільйонах альвеол легень відбувається газообмін: кисень потрапляє в кров, а вуглекислий газ видихається назовні."
        ),
        QuizQuestion(
            id = "q_f2",
            category = QuizCategory.ORGAN_FUNCTIONS,
            mode = QuizMode.CLASSIC,
            prompt = "Як нирки допомагають підтримувати міцність людського скелета?",
            targetPartId = "kidneys",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.ORGANS,
            options = listOf(
                "Виробляють жовч для кісток",
                "Активують вітамін D для засвоєння кальцію",
                "Фізично утримують ребра",
                "Утворюють суглобовий хрящ"
            ),
            correctOptionIndex = 1,
            explanation = "Нирки перетворюють вітамін D в активну форму, що дозволяє кишечнику засвоювати кальцій і зміцнювати кісткову тканину."
        ),
        QuizQuestion(
            id = "q_f3",
            category = QuizCategory.ORGAN_FUNCTIONS,
            mode = QuizMode.CLASSIC,
            prompt = "Який внутрішній орган єдиний здатний повністю регенерувати навіть з однієї чверті тканини?",
            targetPartId = "liver",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.ORGANS,
            options = listOf("Серце", "Печінка", "Головний мозок", "Шлунок"),
            correctOptionIndex = 1,
            explanation = "Клітини печінки (гепатоцити) очищають кров від токсинів, виробляють жовч і володіють дивовижною здатністю до відновлення."
        ),
        QuizQuestion(
            id = "q_f4",
            category = QuizCategory.ORGAN_FUNCTIONS,
            mode = QuizMode.CLASSIC,
            prompt = "Які органели клітини називають «електростанціями», бо вони виробляють енергію АТФ?",
            targetPartId = "cell_mitochondria",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.CELL,
            options = listOf("Рибосоми", "Лізосоми", "Мітохондрії", "Апарат Гольджі"),
            correctOptionIndex = 2,
            explanation = "Мітохондрії особливо численні в клітинах серця, адже воно потребує величезної кількості АТФ для безперервного скорочення."
        ),
        QuizQuestion(
            id = "q_f5",
            category = QuizCategory.ORGAN_FUNCTIONS,
            mode = QuizMode.CLASSIC,
            prompt = "Які клітини кісткової тканини безпосередньо БУДУЮТЬ нову кістку?",
            targetPartId = "bone_cells",
            showTargetHighlightedIn3D = false,
            layerModeFor3D = LayerMode.SKELETON,
            options = listOf("Остеобласти", "Остеокласти", "Еритроцити", "Гепатоцити"),
            correctOptionIndex = 0,
            explanation = "Остеобласти синтезують колагеновий матрикс і відкладають кальцій. Остеокласти, навпаки, розбирають стару кістку."
        ),
        QuizQuestion(
            id = "q_f6",
            category = QuizCategory.ORGAN_FUNCTIONS,
            mode = QuizMode.CLASSIC,
            prompt = "Яка органела відповідає за пакування білків у везикули та створення лізосом?",
            targetPartId = "cell_golgi",
            showTargetHighlightedIn3D = true,
            layerModeFor3D = LayerMode.CELL,
            options = listOf("Ядро", "Апарат Гольджі", "Мітохондрії", "Клітинна мембрана"),
            correctOptionIndex = 1,
            explanation = "Апарат Гольджі працює як сортувально-пакувальний центр клітини."
        ),

        // ==================== INTERACTIVE 3D FIND CHALLENGES ====================
        QuizQuestion(
            id = "q_3d_1",
            category = QuizCategory.BONE_NAMES,
            mode = QuizMode.FIND_IN_3D,
            prompt = "Знайди та торкнися на 3D-скелеті правої СТЕГНОВОЇ кістки (Femur dextrum).",
            targetPartId = "b_femur_dx",
            showTargetHighlightedIn3D = false,
            layerModeFor3D = LayerMode.SKELETON,
            explanation = "Стегнова кістка — найдовша й найміцніша кістка людини, розташована між тазом і коліном.",
            hintUk = "Подивися на верхню частину правої ноги"
        ),
        QuizQuestion(
            id = "q_3d_2",
            category = QuizCategory.BONE_NAMES,
            mode = QuizMode.FIND_IN_3D,
            prompt = "Обертай скелет і натисни на ЛОБНУ кістку черепа (Os frontale).",
            targetPartId = "b_frontale",
            showTargetHighlightedIn3D = false,
            layerModeFor3D = LayerMode.SKELETON,
            explanation = "Лобна кістка формує лоб, верхній край очниць і захищає лобні частки головного мозку.",
            hintUk = "Передня верхня частина черепа"
        ),
        QuizQuestion(
            id = "q_3d_3",
            category = QuizCategory.BONE_NAMES,
            mode = QuizMode.FIND_IN_3D,
            prompt = "Знайди та торкнися на моделі ГРУДИНИ (Sternum).",
            targetPartId = "b_sternum",
            showTargetHighlightedIn3D = false,
            layerModeFor3D = LayerMode.SKELETON,
            explanation = "Грудина — плоска кістка в самому центрі грудної клітки, що прикриває серце.",
            hintUk = "Центральна вертикальна кістка між ребрами"
        ),
        QuizQuestion(
            id = "q_3d_4",
            category = QuizCategory.ORGAN_LOCATION,
            mode = QuizMode.FIND_IN_3D,
            prompt = "Знайди та торкнися в 3D СЕРЦЯ (Cor).",
            targetPartId = "heart",
            showTargetHighlightedIn3D = false,
            layerModeFor3D = LayerMode.ORGANS,
            explanation = "Серце розташоване в центрі грудної порожнини між легенями, трохи зміщене ліворуч.",
            hintUk = "Воно пульсує між легенями"
        ),
        QuizQuestion(
            id = "q_3d_5",
            category = QuizCategory.ORGAN_LOCATION,
            mode = QuizMode.FIND_IN_3D,
            prompt = "Торкнися ПЕЧІНКИ (Hepar) усередині 3D-моделі.",
            targetPartId = "liver",
            showTargetHighlightedIn3D = false,
            layerModeFor3D = LayerMode.ORGANS,
            explanation = "Печінка розташована праворуч під легенями, одразу над кишечником.",
            hintUk = "Темно-теракотовий орган справа під ребрами"
        ),
        QuizQuestion(
            id = "q_3d_6",
            category = QuizCategory.ORGAN_LOCATION,
            mode = QuizMode.FIND_IN_3D,
            prompt = "Оберни модель ззаду і торкнися НИРОК (Renes).",
            targetPartId = "kidneys",
            showTargetHighlightedIn3D = false,
            layerModeFor3D = LayerMode.ORGANS,
            explanation = "Нирки розміщені ззаду по обидва боки поперекового відділу хребта.",
            hintUk = "Поверни модель спиною вперед"
        ),
        QuizQuestion(
            id = "q_3d_7",
            category = QuizCategory.ORGAN_FUNCTIONS,
            mode = QuizMode.FIND_IN_3D,
            prompt = "Натисни в 3D на орган, який насичує кров киснем (Легені).",
            targetPartId = "lungs",
            showTargetHighlightedIn3D = false,
            layerModeFor3D = LayerMode.ORGANS,
            explanation = "Легені виконують газообмін і розширюються разом із ребрами під час вдиху.",
            hintUk = "Рожеві парні органи у грудній клітці"
        ),
        QuizQuestion(
            id = "q_3d_8",
            category = QuizCategory.ORGAN_FUNCTIONS,
            mode = QuizMode.FIND_IN_3D,
            prompt = "У 3D-клітині натисни на «командний центр» із ДНК (Ядро).",
            targetPartId = "cell_nucleus",
            showTargetHighlightedIn3D = false,
            layerModeFor3D = LayerMode.CELL,
            explanation = "Ядро зберігає генетичний код і керує всією життєдіяльністю клітини.",
            hintUk = "Фіолетова сфера у центрі клітини"
        )
    )

    val allQuizQuestions: List<QuizQuestion> by lazy {
        val merged = ArrayList<QuizQuestion>(1450)
        merged.addAll(quizQuestions)
        merged.addAll(ExpandedQuizBank.buildAllQuestions(parts))
        merged.addAll(ExamQuizAnatomyNeuro.neuroMusclesTissuesQuestions())
        merged.addAll(ExamQuizAnatomyNeuro.immunologyQuestions())
        merged.addAll(ExamQuizMicroViro.microbiologyQuestions())
        merged.addAll(ExamQuizMicroViro.virologyGeneticsQuestions())
        merged.addAll(ExamQuizMicroViroExtra.extraMicrobiologyQuestions())
        merged.addAll(ExamQuizMicroViroExtra.extraVirologyGeneticsQuestions())
        val seen = HashSet<String>(merged.size)
        merged.filter { q ->
            val key = "${q.mode.name}|${q.category.name}|${q.prompt.trim().lowercase()}"
            seen.add(key)
        }
    }

    private val partsById: Map<String, AnatomyPart> by lazy {
        parts.associateBy { it.id }
    }

    private val individualBoneIdsByGroup: Map<String, List<String>> by lazy {
        Full206BonesData.all206Bones
            .groupBy({ it.targetPartId }, { it.id })
    }

    private fun sideAwareCamera(base: CameraTarget, boneId: String): CameraTarget {
        val isDx = boneId.endsWith("_dx")
        val isSin = boneId.endsWith("_sin")
        if (!isDx && !isSin) return base
        val sign = if (isDx) -1f else 1f
        val absX = kotlin.math.abs(base.target.x).coerceAtLeast(
            when {
                boneId.contains("femur") || boneId.contains("tibia") || boneId.contains("patella") -> 0.16f
                boneId.contains("fibula") -> 0.22f
                boneId.contains("coxae") -> 0.16f
                boneId.contains("humerus") -> 0.39f
                boneId.contains("radius") -> 0.49f
                boneId.contains("ulna") -> 0.44f
                boneId.contains("rib_") -> 0.24f
                boneId.contains("clavicula") -> 0.20f
                boneId.contains("scapula") -> 0.23f
                boneId.contains("carpal") || boneId.contains("metacarpal") || boneId.contains("h_ph_") -> 0.50f
                boneId.contains("tarsal") || boneId.contains("metatarsal") || boneId.contains("f_ph_") -> 0.16f
                else -> kotlin.math.abs(base.target.x)
            }
        )
        val absYaw = kotlin.math.abs(base.yaw).coerceAtLeast(18f)
        return base.copy(
            target = base.target.copy(x = sign * absX),
            yaw = if (base.yaw == 0f) 0f else sign * absYaw
        )
    }

    val individualBonePartsById: Map<String, AnatomyPart> by lazy {
        Full206BonesData.all206Bones.associate { bone ->
            val parent = partsById[bone.targetPartId]
                ?: partsById["pelvis"]
                ?: parts.first()
            val cam = sideAwareCamera(parent.focusCamera, bone.id)
            bone.id to AnatomyPart(
                id = bone.id,
                nameUk = bone.ukName,
                nameLat = bone.latinName,
                category = AnatomyCategory.BONE,
                region = bone.region,
                shortSummary = bone.hintUk,
                description = "${bone.ukName} (${bone.latinName}) — окрема анатомічна кістка скелета людини (усього 206 кісток). ${parent.description}",
                functions = parent.functions,
                interactions = parent.interactions,
                cellStructure = parent.cellStructure,
                interestingFact = parent.interestingFact,
                focusCamera = cam,
                relatedPartIds = parent.relatedPartIds,
                accentColorHex = parent.accentColorHex,
                illustrationRes = parent.illustrationRes,
                boneCount = 1,
                tissueType = parent.tissueType,
                tissueDetails = parent.tissueDetails,
                detailedInteractions = parent.detailedInteractions,
                purposeSummary = "Окрема кістка скелета людини (${bone.region}): ${bone.hintUk}. ${parent.purposeSummary}"
            )
        }
    }

    /** Returns individual b_* mesh IDs corresponding to a grouped bone ID (or singleton if already individual). */
    fun expandBoneGroupToIndividualIds(partId: String): Set<String> {
        val fromGroup = individualBoneIdsByGroup[partId]
        if (!fromGroup.isNullOrEmpty()) return fromGroup.toSet()
        if (partId == "ischium" || partId == "pubis") return setOf("b_coxae_dx", "b_coxae_sin")
        return emptySet()
    }

    /** Expands any grouped bone IDs in [ids] to their individual 3D bone ScenePart IDs for highlighting. */
    fun expandPartIdsForHighlight(ids: Set<String>): Set<String> {
        val out = LinkedHashSet<String>(ids.size * 2)
        for (id in ids) {
            val expanded = expandBoneGroupToIndividualIds(id)
            if (expanded.isNotEmpty()) {
                out.addAll(expanded)
            } else {
                out.add(id)
            }
        }
        return out
    }

    fun findPart(id: String?): AnatomyPart? = id?.let { target ->
        partsById[target] ?: individualBonePartsById[target]
    }

    fun partsByCategory(category: AnatomyCategory?): List<AnatomyPart> =
        if (category == null) parts else parts.filter { it.category == category }

    fun quizCountFor(category: QuizCategory, mode: QuizMode): Int =
        allQuizQuestions.count { question ->
            question.mode == mode && (category == QuizCategory.ALL || question.category == category)
        }

    fun buildQuizSession(
        category: QuizCategory,
        mode: QuizMode,
        limit: Int? = null
    ): List<QuizQuestion> {
        val pool = allQuizQuestions.filter { question ->
            val matchMode = question.mode == mode
            val matchCategory = category == QuizCategory.ALL || question.category == category
            matchMode && matchCategory
        }
        val shuffled = if (pool.isNotEmpty()) pool.shuffled() else allQuizQuestions.filter { it.mode == mode }.shuffled()
        return if (limit != null && limit > 0) shuffled.take(limit) else shuffled
    }
}
