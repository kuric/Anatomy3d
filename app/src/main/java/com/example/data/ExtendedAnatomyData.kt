package com.example.data

import com.example.R

/**
 * Complete anatomical breakdown covering ALL 206 human bones,
 * realistic connective tissue structures, and upgraded cellular organelles.
 */
object ExtendedAnatomyData {

    val extraBones: List<AnatomyPart> = listOf(
        // ==================== SKULL & NECK (29 bones total incl. mandible) ====================
        AnatomyPart(
            id = "frontal_bone",
            nameUk = "Лобна кістка",
            nameLat = "Os frontale",
            category = AnatomyCategory.BONE,
            region = "Череп (мозковий)",
            shortSummary = "Формує лоб, верхній край очниць і передній купол черепа",
            description = "Непарна плоска повітроносна кістка (містить лобні пазухи), що надійно прикриває лобні частки головного мозку та утворює дах обох очних ямок.",
            functions = listOf(
                "Захист лобних часток головного мозку",
                "Формування верхньої частини очниць і надбрівних дуг",
                "Полегшення ваги черепа й резонанс голосу через лобні пазухи"
            ),
            interactions = listOf(
                "З'єднується вінцевим швом із тім'яними кістками",
                "Прикриває спереду головний мозок"
            ),
            cellStructure = "Компактні пластинки зовнішньої та внутрішньої поверхонь і губчасте диплое всередині з остеоцитами.",
            interestingFact = "У немовлят лобна кістка складається з двох половин, які зростаються до 2–6 років.",
            focusCamera = CameraTarget(Vec3(0f, 1.54f, 0.10f), yaw = 14f, pitch = 10f, distance = 0.88f),
            relatedPartIds = listOf("parietal_bone", "brain", "nasal_bone", "zygomatic_bone"),
            boneCount = 1,
            illustrationRes = R.drawable.img_bone_micro
        ),
        AnatomyPart(
            id = "parietal_bone",
            nameUk = "Тім'яна кістка",
            nameLat = "Os parietale",
            category = AnatomyCategory.BONE,
            region = "Череп (мозковий)",
            shortSummary = "Парна купольна кістка, що формує верх і боки склепіння черепа",
            description = "Дві широкі опуклі чотирикутні кістки, з'єднані по центру сагітальним швом. Вони утворюють головний захисний звід мозкового черепа.",
            functions = listOf(
                "Захист тім'яних часток головного мозку",
                "Разом із лобною й потиличною кістками розподіляє удари по арці черепа"
            ),
            interactions = listOf(
                "Стикується з лобною, скроневою, потиличною та клиноподібною кістками"
            ),
            cellStructure = "Купольна архітектура з диплое — природний амортизатор, наповнений червоним кістковим мозком.",
            interestingFact = "Зубчасті черепні шви між тім'яними кістками діють як природні мікроамортизатори.",
            focusCamera = CameraTarget(Vec3(0.08f, 1.59f, -0.02f), yaw = 65f, pitch = 24f, distance = 0.92f),
            relatedPartIds = listOf("frontal_bone", "occipital_bone", "temporal_bone", "brain"),
            boneCount = 2,
            illustrationRes = R.drawable.img_bone_micro
        ),
        AnatomyPart(
            id = "occipital_bone",
            nameUk = "Потилична кістка",
            nameLat = "Os occipitale",
            category = AnatomyCategory.BONE,
            region = "Череп (мозковий)",
            shortSummary = "Задня й нижня кістка черепа з великим отвором для спинного мозку",
            description = "Міцна непарна кістка, що утворює задню стінку та основу черепа. Має великий потиличний отвір (foramen magnum) і виростки для з'єднання з атлантом.",
            functions = listOf(
                "Захист мозочка, потиличних часток і стовбура мозку",
                "Шарнірне з'єднання черепа з першим шийним хребцем (C1)"
            ),
            interactions = listOf(
                "Передає спинний мозок із черепа всередину хребетного каналу"
            ),
            cellStructure = "Потовщена кісткова тканина в ділянці потиличного виступу для кріплення м'язів шиї.",
            interestingFact = "Потилична кістка — одна з найтовстіших кісток усього склепіння черепа.",
            focusCamera = CameraTarget(Vec3(0f, 1.44f, -0.14f), yaw = 166f, pitch = 8f, distance = 0.92f),
            relatedPartIds = listOf("parietal_bone", "atlas_c1", "brain"),
            boneCount = 1,
            illustrationRes = R.drawable.img_bone_micro
        ),
        AnatomyPart(
            id = "temporal_bone",
            nameUk = "Скронева кістка",
            nameLat = "Os temporale",
            category = AnatomyCategory.BONE,
            region = "Череп (мозковий)",
            shortSummary = "Парна кістка біля вух, що містить орган слуху й рівноваги",
            description = "Складна парна кістка на боковій стінці черепа. Усередині її надміцної кам'янистої частини сховані завитка внутрішнього вуха та слухові кісточки.",
            functions = listOf(
                "Захист середнього і внутрішнього вуха та вестибулярного апарату",
                "Утворює суглобову ямку для нижньої щелепи"
            ),
            interactions = listOf(
                "Містить 6 слухових кісточок (по 3 з кожного боку)",
                "Утворює виличну дугу разом із виличною кісткою"
            ),
            cellStructure = "Кам'яниста піраміда скроневої кістки — найщільніша кісткова тканина в організмі людини.",
            interestingFact = "Навіть через тисячі років саме скронева кістка найкраще зберігає давню ДНК.",
            focusCamera = CameraTarget(Vec3(0.12f, 1.43f, -0.01f), yaw = 84f, pitch = 6f, distance = 0.85f),
            relatedPartIds = listOf("ear_ossicles", "mandible", "zygomatic_bone"),
            boneCount = 2,
            illustrationRes = R.drawable.img_bone_micro
        ),
        AnatomyPart(
            id = "sphenoid_bone",
            nameUk = "Клиноподібна кістка",
            nameLat = "Os sphenoidale",
            category = AnatomyCategory.BONE,
            region = "Череп (основа)",
            shortSummary = "«Ключова кістка» у формі метелика в центрі основи черепа",
            description = "Складна центральна кістка, що з'єднується майже з усіма іншими кістками черепа та містить заглиблення («турецьке сідло») для гіпофіза.",
            functions = listOf(
                "Об'єднує мозковий і лицьовий відділи черепа в єдину конструкцію",
                "Захищає головну ендокринну залозу — гіпофіз",
                "Формує задню стінку очниць"
            ),
            interactions = listOf(
                "Через її отвори проходять зорові нерви прямо до мозку"
            ),
            cellStructure = "Тонкі крила компактної кістки з повітряними клиноподібними пазухами.",
            interestingFact = "За свою симетричну форму з великими та малими крилами її називають «кісткою-метеликом».",
            focusCamera = CameraTarget(Vec3(0.10f, 1.41f, 0.04f), yaw = 58f, pitch = 4f, distance = 0.82f),
            relatedPartIds = listOf("ethmoid_bone", "temporal_bone", "frontal_bone"),
            boneCount = 1,
            illustrationRes = R.drawable.img_bone_micro
        ),
        AnatomyPart(
            id = "ethmoid_bone",
            nameUk = "Решітчаста кістка",
            nameLat = "Os ethmoidale",
            category = AnatomyCategory.BONE,
            region = "Череп (основа)",
            shortSummary = "Легка пориста кістка між очницями, що формує носову перегородку",
            description = "Кубоподібна кістка з крихітними отворами для нюхових нервів і численними повітряними комірками в основі носа.",
            functions = listOf(
                "Проведення нюхових волокон від носа до головного мозку",
                "Утворення частини носової перегородки та стінок очниць"
            ),
            interactions = listOf(
                "Тісно співпрацює з носовими кістками, лемешем і мозком"
            ),
            cellStructure = "Надзвичайно тонкі губчасті пластинки, вкриті слизовою оболонкою носа.",
            interestingFact = "Саме через отвори цієї кістки запахи потрапляють у нюхові цибулини мозку.",
            focusCamera = CameraTarget(Vec3(0f, 1.41f, 0.09f), yaw = 14f, pitch = 4f, distance = 0.72f),
            relatedPartIds = listOf("nasal_bone", "sphenoid_bone", "brain"),
            boneCount = 1
        ),
        AnatomyPart(
            id = "nasal_bone",
            nameUk = "Носова кістка",
            nameLat = "Os nasale",
            category = AnatomyCategory.BONE,
            region = "Череп (лицьовий)",
            shortSummary = "Парні маленькі пластинки, що утворюють перенісся",
            description = "Дві симетричні прямокутні кісточки, що формують тверду верхню спинку носа та переходять унизу в гнучкі носові хрящі.",
            functions = listOf(
                "Формування верхнього контуру й перенісся",
                "Захист верхнього відділу носової порожнини"
            ),
            interactions = listOf(
                "З'єднуються з лобною кісткою та верхньою щелепою"
            ),
            cellStructure = "Тонкі компактні кісткові пластинки, прикріплені до гіалінового хряща.",
            interestingFact = "Нижня частина носа складається не з кістки, а зі сполучної хрящової тканини.",
            focusCamera = CameraTarget(Vec3(0f, 1.40f, 0.145f), yaw = 18f, pitch = 4f, distance = 0.68f),
            relatedPartIds = listOf("frontal_bone", "maxilla", "ethmoid_bone"),
            boneCount = 2
        ),
        AnatomyPart(
            id = "zygomatic_bone",
            nameUk = "Вилична кістка",
            nameLat = "Os zygomaticum",
            category = AnatomyCategory.BONE,
            region = "Череп (лицьовий)",
            shortSummary = "Парна кістка щік, що формує зовнішній край очниць",
            description = "Міцна кутова кістка обличчя, яка створює виличну дугу разом зі скроневою кісткою та захищає очне яблуко збоку.",
            functions = listOf(
                "Формування рельєфу щік та бічної стінки очниці",
                "Місце кріплення жувальних м'язів"
            ),
            interactions = listOf(
                "З'єднує верхню щелепу зі скроневою і лобною кістками"
            ),
            cellStructure = "Щільна компактна тканина для опору ударам і жувальному навантаженню.",
            interestingFact = "Саме виличні кістки значною мірою визначають пропорції й індивідуальний вираз обличчя.",
            focusCamera = CameraTarget(Vec3(0.08f, 1.37f, 0.12f), yaw = 42f, pitch = 6f, distance = 0.78f),
            relatedPartIds = listOf("maxilla", "temporal_bone", "frontal_bone"),
            boneCount = 2
        ),
        AnatomyPart(
            id = "maxilla",
            nameUk = "Верхня щелепа",
            nameLat = "Maxilla",
            category = AnatomyCategory.BONE,
            region = "Череп (лицьовий)",
            shortSummary = "Парна нерухома кістка з верхнім зубним рядом і гайморовими пазухами",
            description = "Найбільша центральна кістка обличчя, що утворює піднебіння, нижній край очниць, стінки носа й утримує верхні зуби.",
            functions = listOf(
                "Фіксація верхніх зубів для жування",
                "Утворення твердого піднебіння та гайморових пазух"
            ),
            interactions = listOf(
                "Працює в парі з рухомою нижньою щелепою під час жування та мовлення"
            ),
            cellStructure = "Легка стінчаста будова з великими повітряними порожнинами всередині.",
            interestingFact = "Гайморові пазухи верхньої щелепи — найбільші приносові пазухи людини.",
            focusCamera = CameraTarget(Vec3(0f, 1.33f, 0.13f), yaw = 18f, pitch = 4f, distance = 0.76f),
            relatedPartIds = listOf("mandible", "nasal_bone", "zygomatic_bone"),
            boneCount = 2
        ),
        AnatomyPart(
            id = "lacrimal_palatine_vomer",
            nameUk = "Слізні, піднебінні, раковини й леміш",
            nameLat = "Os lacrimale, Os palatinum, Concha nasalis inf., Vomer",
            category = AnatomyCategory.BONE,
            region = "Череп (лицьовий)",
            shortSummary = "7 делікатних внутрішніх кісток очниць та носової порожнини",
            description = "Включає 2 слізні кістки (у внутрішньому куті очниці), 2 піднебінні кістки, 2 нижні носові раковини та 1 леміш (задня перегородка носа).",
            functions = listOf(
                "Зігрівання, зволоження й очищення вдихуваного повітря",
                "Відведення слізної рідини в носову порожнину"
            ),
            interactions = listOf(
                "Постачають очищене повітря до трахеї та легень"
            ),
            cellStructure = "Надтонкі прозорі кісткові пластинки, вкриті миготливим епітелієм.",
            interestingFact = "Слізна кістка — найменша та найкрихкіша кістка всього обличчя.",
            focusCamera = CameraTarget(Vec3(0f, 1.37f, 0.12f), yaw = 10f, pitch = 4f, distance = 0.70f),
            relatedPartIds = listOf("ethmoid_bone", "maxilla", "trachea"),
            boneCount = 7
        ),
        AnatomyPart(
            id = "hyoid_bone",
            nameUk = "Під'язикова кістка",
            nameLat = "Os hyoideum",
            category = AnatomyCategory.BONE,
            region = "Шия",
            shortSummary = "Єдина кістка людини, що не з'єднана суглобом із жодною іншою",
            description = "Мініатюрна підковоподібна кістка в передній частині шиї, підвішена виключно на зв'язках і м'язах між підборіддям і гортанню.",
            functions = listOf(
                "Опора для кореня язика та м'язів ковтання",
                "Утримання гортані й забезпечення чіткої мови"
            ),
            interactions = listOf(
                "Лежить просто над хрящами гортані й трахеї"
            ),
            cellStructure = "Мале губчасте тіло з великими та малими рогами для кріплення зв'язок.",
            interestingFact = "Унікальна «плаваюча» кістка, що тримається лише на еластичних зв'язках і м'язах.",
            focusCamera = CameraTarget(Vec3(0f, 1.17f, 0.08f), yaw = 22f, pitch = 0f, distance = 0.70f),
            relatedPartIds = listOf("mandible", "trachea", "cervical_spine"),
            boneCount = 1
        ),
        AnatomyPart(
            id = "ear_ossicles",
            nameUk = "Слухові кісточки (6 шт.)",
            nameLat = "Ossicula auditus: Malleus, Incus, Stapes",
            category = AnatomyCategory.BONE,
            region = "Середнє вухо",
            shortSummary = "Найменші кістки людини: молоточок, коваделко і стремінце",
            description = "По 3 мікроскопічні кісточки у кожному вусі (усього 6). Вони утворюють мініатюрний важіль, що підсилює звукові коливання від барабанної перетинки.",
            functions = listOf(
                "Механічне підсилення звукових хвиль у ~20 разів",
                "Передача вібрації до внутрішнього вуха та слухового нерва"
            ),
            interactions = listOf(
                "Сховані всередині кам'янистої частини скроневої кістки"
            ),
            cellStructure = "Повністю сформовані ще до народження й майже не змінюють розмір усе життя.",
            interestingFact = "Стремінце (Stapes) має довжину всього ~3 мм — це найменша кістка в людському тілі!",
            focusCamera = CameraTarget(Vec3(0.14f, 1.42f, -0.01f), yaw = 86f, pitch = 4f, distance = 0.72f),
            relatedPartIds = listOf("temporal_bone", "brain"),
            boneCount = 6
        ),

        // ==================== SPINE DETAILS (C1, C2, Sacrum, Coccyx) ====================
        AnatomyPart(
            id = "atlas_c1",
            nameUk = "Атлант (1-й шийний хребець)",
            nameLat = "Atlas (C1)",
            category = AnatomyCategory.BONE,
            region = "Хребет",
            shortSummary = "Кільцеподібний хребець, що безпосередньо тримає череп",
            description = "Не має тіла чи остистого відростка — складається з передньої та задньої дуг. Названий на честь міфічного титана Атланта, що тримав небо.",
            functions = listOf(
                "Опора для потиличної кістки черепа",
                "Забезпечує кивальний рух головою («так»)"
            ),
            interactions = listOf(
                "Обертається навколо зубоподібного відростка аксиса (C2)"
            ),
            cellStructure = "Міцне компактне кільце з широким каналом для спинного мозку.",
            interestingFact = "Коли ви киваєте «так», череп плавно гойдається саме на поверхнях атланта.",
            focusCamera = CameraTarget(Vec3(0f, 1.24f, -0.05f), yaw = 148f, pitch = 8f, distance = 0.76f),
            relatedPartIds = listOf("occipital_bone", "axis_c2", "cervical_spine"),
            boneCount = 1
        ),
        AnatomyPart(
            id = "axis_c2",
            nameUk = "Аксис (2-й шийний хребець)",
            nameLat = "Axis (C2)",
            category = AnatomyCategory.BONE,
            region = "Хребет",
            shortSummary = "Хребець-вісь із зубом, навколо якого обертається голова",
            description = "Має вертикальний зубоподібний відросток (dens), що входить усередину атланта та утворює осьовий суглоб шиї.",
            functions = listOf(
                "Забезпечує повороти голови вліво і вправо («ні»)",
                "Захищає верхній сегмент спинного мозку"
            ),
            interactions = listOf(
                "Утримується потужною поперечною зв'язкою атланта"
            ),
            cellStructure = "Щільна губчаста тканина зубоподібного відростка з міцним кортикальним шаром.",
            interestingFact = "Близько 50% усього повороту голови відбувається саме між атлантом і аксисом!",
            focusCamera = CameraTarget(Vec3(0f, 1.19f, -0.05f), yaw = 146f, pitch = 6f, distance = 0.76f),
            relatedPartIds = listOf("atlas_c1", "cervical_spine"),
            boneCount = 1
        ),
        AnatomyPart(
            id = "sacrum",
            nameUk = "Крижова кістка",
            nameLat = "Os sacrum",
            category = AnatomyCategory.BONE,
            region = "Хребет / Таз",
            shortSummary = "5 зрощених хребців у формі клина, що замикають тазове кільце",
            description = "Велика трикутна кістка між поперековим відділом та куприком. З боків з'єднується з клубовими кістками таза, передаючи вагу тулуба на ноги.",
            functions = listOf(
                "Передача ваги тіла з хребта на тазове кільце",
                "Захист тазових нервів і задньої стінки малого таза"
            ),
            interactions = listOf(
                "Утворює міцні крижово-клубові суглоби з тазом"
            ),
            cellStructure = "У дорослих 5 окремих крижових хребців повністю зростаються в одну суцільну кістку.",
            interestingFact = "У жінок крижі ширші й коротші, ніж у чоловіків.",
            focusCamera = CameraTarget(Vec3(0f, -0.05f, -0.10f), yaw = 166f, pitch = 8f, distance = 1.0f),
            relatedPartIds = listOf("lumbar_spine", "coccyx", "pelvis"),
            boneCount = 1,
            illustrationRes = R.drawable.img_bone_micro
        ),
        AnatomyPart(
            id = "coccyx",
            nameUk = "Куприк",
            nameLat = "Os coccygis",
            category = AnatomyCategory.BONE,
            region = "Хребет",
            shortSummary = "Кінцевий сегмент хребта із 3–5 зрощених дрібних хребців",
            description = "Рудиментарна трикутна кістка під крижами. Слугує точкою кріплення м'язів та зв'язок тазового дна.",
            functions = listOf(
                "Опорна точка при сидінні",
                "Кріплення зв'язок і м'язів тазового дна"
            ),
            interactions = listOf(
                "Підтримує органи малого таза знизу"
            ),
            cellStructure = "Короткі зрощені рудиментарні хребці з тонкою компактною оболонкою.",
            interestingFact = "Це еволюційний залишок хвоста прадавніх предків людини.",
            focusCamera = CameraTarget(Vec3(0f, -0.19f, -0.09f), yaw = 168f, pitch = 10f, distance = 0.85f),
            relatedPartIds = listOf("sacrum", "ischium"),
            boneCount = 1
        ),

        // ==================== THORAX SPLIT (True/False/Floating ribs = 24) ====================
        AnatomyPart(
            id = "ribs_false",
            nameUk = "Несправжні ребра (VIII–X)",
            nameLat = "Costae spuriae (VIII–X)",
            category = AnatomyCategory.BONE,
            region = "Грудна клітка",
            shortSummary = "3 пари ребер, що кріпляться хрящем не до грудини, а до 7-го ребра",
            description = "Нижня передня дуга грудної клітки. Хрящі 8–10 пар ребер зливаються разом, утворюючи еластичну реберну дугу над печінкою та шлунком.",
            functions = listOf(
                "Захист верхньої частини печінки та шлунка",
                "Гнучке розширення нижньої частини грудей під час вдиху"
            ),
            interactions = listOf(
                "Разом із діафрагмою формують купол між грудьми і животом"
            ),
            cellStructure = "Пружний гіаліновий хрящ поєднує кісткову дугу з реберною аркою.",
            interestingFact = "Реберна дуга добре промацується під грудьми і є важливим орієнтиром для лікарів.",
            focusCamera = CameraTarget(Vec3(0f, 0.45f, 0.08f), yaw = 30f, pitch = 8f, distance = 1.25f),
            relatedPartIds = listOf("ribs_true", "liver", "stomach", "conn_costal_cartilage"),
            boneCount = 6
        ),
        AnatomyPart(
            id = "ribs_floating",
            nameUk = "Коливні ребра (XI–XII)",
            nameLat = "Costae fluctuantes (XI–XII)",
            category = AnatomyCategory.BONE,
            region = "Грудна клітка",
            shortSummary = "2 нижні пари вільних ребер, що захищають нирки ззаду",
            description = "Короткі задні ребра, передні кінці яких вільно лежать у м'язах черевної стінки й не кріпляться до грудини.",
            functions = listOf(
                "Захист нирок та верхньої частини попереку ззаду",
                "Збереження рухливості талії при нахилах"
            ),
            interactions = listOf(
                "Безпосередньо прикривають задню верхню поверхню обох нирок"
            ),
            cellStructure = "Короткі вигнуті кістки з невеликими хрящовими наконечниками.",
            interestingFact = "12-та пара ребер у деяких людей буває зовсім короткою або асиметричною.",
            focusCamera = CameraTarget(Vec3(0f, 0.34f, -0.10f), yaw = 148f, pitch = 8f, distance = 1.15f),
            relatedPartIds = listOf("kidneys", "thoracic_spine", "lumbar_spine"),
            boneCount = 4
        ),

        // ==================== HANDS & FEET INDIVIDUAL GROUPS ====================
        AnatomyPart(
            id = "carpals",
            nameUk = "Кістки зап'ястка (16 шт.)",
            nameLat = "Ossa carpi",
            category = AnatomyCategory.BONE,
            region = "Кисть",
            shortSummary = "По 8 дрібних кісток у два ряди в кожному зап'ястку",
            description = "Човноподібна, півмісяцева, тригранна, горохоподібна, трапеція, трапецієподібна, головчаста й гачкувата кістки створюють гнучку основу долоні.",
            functions = listOf(
                "Надзвичайна гнучкість зап'ястка в усіх напрямках",
                "Формування зап'ястного каналу для сухожиль і серединного нерва"
            ),
            interactions = listOf(
                "З'єднують променеву кістку з п'ястковими кістками"
            ),
            cellStructure = "Короткі губчасті кістки, щільно вкриті суглобовим гіаліновим хрящем.",
            interestingFact = "Усі 8 кісточок одного зап'ястка зв'язані більш ніж десятком дрібних зв'язок.",
            focusCamera = CameraTarget(Vec3(-0.50f, -0.20f, 0.03f), yaw = -20f, pitch = 10f, distance = 0.65f),
            relatedPartIds = listOf("radius", "metacarpals"),
            boneCount = 16
        ),
        AnatomyPart(
            id = "metacarpals",
            nameUk = "П'ясткові кістки (10 шт.)",
            nameLat = "Ossa metacarpi",
            category = AnatomyCategory.BONE,
            region = "Кисть",
            shortSummary = "По 5 трубчастих кісток, що утворюють каркас долоні",
            description = "Пронумеровані від I (великий палець) до V (мізинець). Утворюють кісточки кулака в нижній частині долоні.",
            functions = listOf(
                "Опора для пальців і формування склепіння долоні",
                "Передача сили захвату від передпліччя"
            ),
            interactions = listOf(
                "І-а п'ясткова кістка має унікальний сідлоподібний суглоб для протиставлення великого пальця"
            ),
            cellStructure = "Мініатюрні довгі трубчасті кістки з кістковомозковим каналом.",
            interestingFact = "Протиставлений великий палець — одна з головних еволюційних переваг людини.",
            focusCamera = CameraTarget(Vec3(-0.51f, -0.27f, 0.04f), yaw = -18f, pitch = 8f, distance = 0.66f),
            relatedPartIds = listOf("carpals", "hand_phalanges"),
            boneCount = 10
        ),
        AnatomyPart(
            id = "hand_phalanges",
            nameUk = "Фаланги пальців кисті (28 шт.)",
            nameLat = "Phalanges manus",
            category = AnatomyCategory.BONE,
            region = "Кисть",
            shortSummary = "По 14 кісточок у кожній руці: проксимальні, середні та дистальні",
            description = "Великий палець має 2 фаланги, а решта чотири пальці — по 3 фаланги, що дає ювелірну точність рухів.",
            functions = listOf(
                "Письмо, гра на інструментах, дотик і дрібна моторика",
                "Опора для нігтьових пластин та чутливих подушечок пальців"
            ),
            interactions = listOf(
                "Приводяться в рух довгими сухожиллями від м'язів передпліччя"
            ),
            cellStructure = "Витончені трубчасті кістки з шарнірними міжфаланговими суглобами.",
            interestingFact = "У кистях рук міститься 54 із 206 кісток скелета — понад чверть усього набору!",
            focusCamera = CameraTarget(Vec3(-0.53f, -0.37f, 0.04f), yaw = -16f, pitch = 6f, distance = 0.68f),
            relatedPartIds = listOf("metacarpals", "muscle_forearm"),
            boneCount = 28
        ),
        AnatomyPart(
            id = "ischium",
            nameUk = "Сіднична кістка (частина таза)",
            nameLat = "Os ischii",
            category = AnatomyCategory.BONE,
            region = "Таз",
            shortSummary = "Нижньо-задній опорний сегмент тазового кільця",
            description = "Разом із клубовою та лобковою кістками зростається у єдину тазову кістку дорослої людини. Несе вагу тіла під час сидіння.",
            functions = listOf(
                "Головна опора для тіла в положенні сидячи",
                "Кріплення задніх м'язів стегна"
            ),
            interactions = listOf(
                "Бере участь у формуванні кульшової западини для головки стегна"
            ),
            cellStructure = "Масивний сідничний горб із щільною трабекулярною тканиною.",
            interestingFact = "У дітей клубова, сіднична та лобкова кістки розділені хрящем і зростаються лише до 16–20 років.",
            focusCamera = CameraTarget(Vec3(0.12f, -0.22f, -0.02f), yaw = 148f, pitch = 10f, distance = 0.92f),
            relatedPartIds = listOf("pelvis", "pubis", "femur"),
            boneCount = 0
        ),
        AnatomyPart(
            id = "pubis",
            nameUk = "Лобкова кістка (частина таза)",
            nameLat = "Os pubis",
            category = AnatomyCategory.BONE,
            region = "Таз",
            shortSummary = "Передній місток тазового кільця, що прикриває сечовий міхур",
            description = "Складається з верхньої та нижньої гілок. Права й ліва лобкові кістки з'єднані спереду міцним хрящовим лобковим симфізом.",
            functions = listOf(
                "Замикання тазового кільця спереду",
                "Надійний захист сечового міхура"
            ),
            interactions = listOf(
                "Утримується спереду хрящовим диском лобкового симфізу"
            ),
            cellStructure = "Фіброзно-хрящовий симфіз забезпечує легку амортизацію таза.",
            interestingFact = "Саме за кутом лобкової дуги антропологи легко розрізняють чоловічий і жіночий скелети.",
            focusCamera = CameraTarget(Vec3(0f, -0.19f, 0.13f), yaw = 16f, pitch = 6f, distance = 0.85f),
            relatedPartIds = listOf("pelvis", "bladder", "conn_hip_ligaments"),
            boneCount = 0
        ),
        AnatomyPart(
            id = "tarsals",
            nameUk = "Кістки передплесна (14 шт.)",
            nameLat = "Ossa tarsi",
            category = AnatomyCategory.BONE,
            region = "Стопа",
            shortSummary = "По 7 міцних кісток у задній частині кожної стопи",
            description = "Включає масивну п'яткову, надп'яткову (таранну), човноподібну, кубоподібну та 3 клиноподібні кістки, що формують п'яту і склепіння стопи.",
            functions = listOf(
                "Поглинання ударного навантаження під час ходьби й бігу",
                "Передача ваги від гомілки до переднього відділу стопи"
            ),
            interactions = listOf(
                "П'яткова кістка приймає тягу найміцнішого ахіллового сухожилля"
            ),
            cellStructure = "Пружні губчасті трабекули п'яткової кістки розташовані за векторами навантаження.",
            interestingFact = "П'яткова кістка (Calcaneus) — найбільша кістка всієї стопи.",
            focusCamera = CameraTarget(Vec3(0.16f, -1.66f, -0.02f), yaw = 54f, pitch = 14f, distance = 0.78f),
            relatedPartIds = listOf("tibia", "fibula", "conn_achilles", "metatarsals"),
            boneCount = 14
        ),
        AnatomyPart(
            id = "metatarsals",
            nameUk = "Плеснові кістки (10 шт.)",
            nameLat = "Ossa metatarsi",
            category = AnatomyCategory.BONE,
            region = "Стопа",
            shortSummary = "По 5 довгих арочних кісток, що формують середину стопи",
            description = "Працюють як природні ресори, розтягуючись та стискаючись на кожному кроці для м'якої ходи.",
            functions = listOf(
                "Утримання поздовжнього та поперечного склепінь стопи",
                "Розподіл ваги на пальці під час відштовхування"
            ),
            interactions = listOf(
                "З'єднують передплесно з фалангами пальців стопи"
            ),
            cellStructure = "Аркова трубчаста будова з потовщеною 1-ю плесновою кісткою.",
            interestingFact = "При відриві п'яти від землі головки плеснових кісток витримують подвійну вагу тіла.",
            focusCamera = CameraTarget(Vec3(0.165f, -1.68f, 0.11f), yaw = 42f, pitch = 16f, distance = 0.78f),
            relatedPartIds = listOf("tarsals", "foot_phalanges"),
            boneCount = 10
        ),
        AnatomyPart(
            id = "foot_phalanges",
            nameUk = "Фаланги пальців стопи (28 шт.)",
            nameLat = "Phalanges pedis",
            category = AnatomyCategory.BONE,
            region = "Стопа",
            shortSummary = "По 14 коротких кісточок у кожній стопі для балансу",
            description = "Великий палець стопи має 2 міцні фаланги, інші чотири — по 3. Вони стабілізують тіло під час стояння та завершують крок.",
            functions = listOf(
                "Тонка стабілізація рівноваги при стоянні та бігу",
                "Фінальний поштовх під час кроку"
            ),
            interactions = listOf(
                "Працюють разом із плесновими кістками та підошовною фасцією"
            ),
            cellStructure = "Короткі міцні трубчасті кістки.",
            interestingFact = "Великий палець стопи забезпечує до 40% сили відштовхування при бігу!",
            focusCamera = CameraTarget(Vec3(0.17f, -1.69f, 0.21f), yaw = 34f, pitch = 22f, distance = 0.72f),
            relatedPartIds = listOf("metatarsals", "tarsals"),
            boneCount = 28
        )
    )

    val connectiveTissues: List<AnatomyPart> = listOf(
        AnatomyPart(
            id = "conn_costal_cartilage",
            nameUk = "Реберні хрящі",
            nameLat = "Cartilagines costales",
            category = AnatomyCategory.CONNECTIVE,
            region = "Грудна клітка",
            shortSummary = "Гіалінові хрящові дуги, що гнучко з'єднують ребра з грудиною",
            description = "Пружна перлинно-блакитна сполучна тканина без судин, наповнена колагеном II типу та клітинами хондроцитами в лакунах.",
            functions = listOf(
                "Надання еластичності грудній клітці під час вдиху та видиху",
                "Пом'якшення ударних навантажень на грудину"
            ),
            interactions = listOf(
                "З'єднують кісткові дуги I–X пар ребер із грудиною"
            ),
            cellStructure = "Хондроцити всередині гладкого гідратованого матриксу з колагену II типу та протеогліканів.",
            interestingFact = "Гіаліновий хрящ живиться шляхом дифузії, тому відновлюється повільніше за кістку.",
            focusCamera = CameraTarget(Vec3(0f, 0.66f, 0.16f), yaw = 20f, pitch = 8f, distance = 1.2f),
            relatedPartIds = listOf("ribs_true", "ribs_false", "sternum"),
            accentColorHex = 0xFF7EC8E3,
            illustrationRes = R.drawable.img_connective_tissue
        ),
        AnatomyPart(
            id = "conn_intervertebral_discs",
            nameUk = "Міжхребцеві диски",
            nameLat = "Disci intervertebrales",
            category = AnatomyCategory.CONNECTIVE,
            region = "Хребет",
            shortSummary = "23 волокнисто-хрящові амортизатори між кожною парою хребців",
            description = "Складаються з міцного зовнішнього фіброзного кільця (колагенові шари під кутом) і желеподібного драглистого ядра всередині.",
            functions = listOf(
                "Амортизація вертикальних ударів під час ходьби, бігу та стрибків",
                "Забезпечення гнучкості хребта у всіх напрямках"
            ),
            interactions = listOf(
                "Розділяють усі шийні, грудні та поперекові хребці й бережуть нерви"
            ),
            cellStructure = "Щільна волокнисто-хрящова тканина (annulus fibrosus) навколо гідрофільного ядра (nucleus pulposus).",
            interestingFact = "До вечора людина стає на 1–2 см нижчою через стискання дисків, а за ніч уві сні вони знову набирають воду!",
            focusCamera = CameraTarget(Vec3(0f, 0.30f, -0.06f), yaw = 42f, pitch = 6f, distance = 1.05f),
            relatedPartIds = listOf("lumbar_spine", "thoracic_spine", "cervical_spine"),
            accentColorHex = 0xFF7EC8E3,
            illustrationRes = R.drawable.img_connective_tissue
        ),
        AnatomyPart(
            id = "conn_fascia_diaphragm",
            nameUk = "Сухожильний купол діафрагми",
            nameLat = "Centrum tendineum diaphragmatis",
            category = AnatomyCategory.CONNECTIVE,
            region = "Межа грудей і живота",
            shortSummary = "М'язово-сполучна перегородка, що відокремлює легені від печінки",
            description = "Широкий купол із блискучим колагеновим центром у формі трилисника. Головний дихальний м'яз та опорна фасціальна мембрана тіла.",
            functions = listOf(
                "Опускаючись при вдиху, створює вакуум для заповнення легень повітрям",
                "Чітко розділяє грудну та черевну порожнини"
            ),
            interactions = listOf(
                "Згори на ній лежать серце й легені, а знизу — печінка та шлунок"
            ),
            cellStructure = "Щільно переплетені колагенові пучки з фібробластами, що витримують ~20 000 рухів на добу.",
            interestingFact = "Спазм діафрагми — це те, що ми називаємо гикавкою.",
            focusCamera = CameraTarget(Vec3(0f, 0.48f, 0.06f), yaw = 22f, pitch = 10f, distance = 1.25f),
            relatedPartIds = listOf("lungs", "heart", "liver", "stomach"),
            accentColorHex = 0xFF7EC8E3,
            illustrationRes = R.drawable.img_connective_tissue
        ),
        AnatomyPart(
            id = "conn_knee_cartilage",
            nameUk = "Меніски та хрестоподібні зв'язки",
            nameLat = "Menisci et ligamenta cruciata",
            category = AnatomyCategory.CONNECTIVE,
            region = "Колінний суглоб",
            shortSummary = "Волокнисті прокладки й хрестоподібні канати всередині коліна",
            description = "Два С-подібні меніски пом'якшують контакт між стегновою та великогомілковою кістками, а передня й задня хрестоподібні зв'язки не дають гомілці зміщуватися.",
            functions = listOf(
                "Амортизація й розподіл навантаження у колінному суглобі",
                "Запобігання ковзанню стегна відносно гомілки"
            ),
            interactions = listOf(
                "Міцно зв'язують стегнову кістку з великогомілковою"
            ),
            cellStructure = "Щільна оформлена волокниста сполучна тканина з паралельними колагеновими тросами I типу.",
            interestingFact = "Передня хрестоподібна зв'язка витримує навантаження на розрив понад 200 кг!",
            focusCamera = CameraTarget(Vec3(0.165f, -0.96f, 0.02f), yaw = 28f, pitch = 6f, distance = 0.78f),
            relatedPartIds = listOf("femur", "tibia", "patella", "conn_patellar_tendon"),
            accentColorHex = 0xFF7EC8E3,
            illustrationRes = R.drawable.img_connective_tissue
        ),
        AnatomyPart(
            id = "conn_patellar_tendon",
            nameUk = "Зв'язка надколінка",
            nameLat = "Ligamentum patellae",
            category = AnatomyCategory.CONNECTIVE,
            region = "Коліно",
            shortSummary = "Міцна колагенова стрічка від колінної чашечки до гомілки",
            description = "Продовження сухожилля чотириголового м'яза стегна, що кріпиться до горбистості великогомілкової кістки.",
            functions = listOf(
                "Передача сили м'яза стегна для розгинання ноги",
                "Фіксація колінної чашечки на місці"
            ),
            interactions = listOf(
                "Поєднує чотириголовий м'яз, надколінок і великогомілкову кістку"
            ),
            cellStructure = "Щільні пучки колагену I типу з клітинами-теноцитами.",
            interestingFact = "Саме легкий удар неврологічним молоточком по цій зв'язці викликає відомий колінний рефлекс.",
            focusCamera = CameraTarget(Vec3(0.165f, -1.0f, 0.08f), yaw = 20f, pitch = 4f, distance = 0.80f),
            relatedPartIds = listOf("patella", "tibia", "muscle_quadriceps"),
            accentColorHex = 0xFF7EC8E3,
            illustrationRes = R.drawable.img_connective_tissue
        ),
        AnatomyPart(
            id = "conn_achilles",
            nameUk = "Ахіллове (п'яткове) сухожилля",
            nameLat = "Tendo calcaneus",
            category = AnatomyCategory.CONNECTIVE,
            region = "Гомілка / Стопа",
            shortSummary = "Найтовще та найміцніше сухожилля в тілі людини",
            description = "Потужний сріблясто-білий канат зі щільної сполучної тканини, що з'єднує литковий м'яз із п'ятковою кісткою.",
            functions = listOf(
                "Передача гігантської тяги литкового м'яза при бігу та стрибках",
                "Пружне повернення енергії на кожному кроці"
            ),
            interactions = listOf(
                "З'єднує м'язовий шар (литки) із кістками стопи (п'ятка)"
            ),
            cellStructure = "Високовпорядковані колагенові волокна з еластином для ефекту пружини.",
            interestingFact = "Ахіллове сухожилля здатне витримувати піковий натяг до 400–500 кг під час спринту.",
            focusCamera = CameraTarget(Vec3(0.165f, -1.52f, -0.06f), yaw = 148f, pitch = 8f, distance = 0.88f),
            relatedPartIds = listOf("muscle_calf", "tarsals"),
            accentColorHex = 0xFF7EC8E3,
            illustrationRes = R.drawable.img_connective_tissue
        ),
        AnatomyPart(
            id = "conn_hip_ligaments",
            nameUk = "Зв'язки таза та кульшового суглоба",
            nameLat = "Ligamentum iliofemorale et symphysis pubica",
            category = AnatomyCategory.CONNECTIVE,
            region = "Таз / Стегно",
            shortSummary = "Найміцніші суглобові капсули та хрящ лобкового симфізу",
            description = "Клубово-стегнова зв'язка (Y-подібна) утримує головку стегнової кістки в тазу без витрат енергії м'язів при стоянні, а лобковий симфіз пружинить спереду.",
            functions = listOf(
                "Утримання вертикального положення без перенапруги м'язів",
                "Стабілізація головки стегнової кістки та лобкового зчленування"
            ),
            interactions = listOf(
                "Зв'язують таз, лобкові кістки та стегнову кістку"
            ),
            cellStructure = "Надщільна волокниста сполучна тканина товщиною до 10–14 мм.",
            interestingFact = "Клубово-стегнова зв'язка (зв'язка Біґелоу) — найміцніша зв'язка людського організму.",
            focusCamera = CameraTarget(Vec3(0.12f, -0.16f, 0.08f), yaw = 22f, pitch = 10f, distance = 1.05f),
            relatedPartIds = listOf("pelvis", "pubis", "femur"),
            accentColorHex = 0xFF7EC8E3,
            illustrationRes = R.drawable.img_connective_tissue
        ),
        AnatomyPart(
            id = "conn_rotator_tendons",
            nameUk = "Зв'язки плечового й ліктьового суглобів",
            nameLat = "Ligamenta articularia membri superioris",
            category = AnatomyCategory.CONNECTIVE,
            region = "Плече / Лікоть",
            shortSummary = "Еластичні фіброзні стрічки, що стабілізують рухливі суглоби руки",
            description = "Охоплюють головку плечової кістки та кістки ліктя, дозволяючи великий діапазон рухів без вивихів.",
            functions = listOf(
                "Стабілізація найрухливішого суглоба тіла — плечового",
                "Запобігання боковому зміщенню у ліктьовому суглобі"
            ),
            interactions = listOf(
                "Поєднують ключицю, лопатку, плечову, променеву й ліктьову кістки"
            ),
            cellStructure = "Еластичні переплетені волокна колагену та еластину.",
            interestingFact = "Завдяки м'яким зв'язкам плеча рука може описувати майже повну сферу.",
            focusCamera = CameraTarget(Vec3(0.36f, 0.86f, 0.02f), yaw = 28f, pitch = 8f, distance = 1.0f),
            relatedPartIds = listOf("scapula", "clavicle", "humerus", "muscle_deltoid"),
            accentColorHex = 0xFF7EC8E3,
            illustrationRes = R.drawable.img_connective_tissue
        )
    )

    val extraCellOrganelles: List<AnatomyPart> = listOf(
        AnatomyPart(
            id = "cell_cytoskeleton",
            nameUk = "Цитоскелет (мікротрубочки)",
            nameLat = "Cytoskeleton",
            category = AnatomyCategory.CELL,
            region = "Уся цитоплазма",
            shortSummary = "Білковий каркас і «рейки» для транспорту всередині клітини",
            description = "Тонка тривимірна мережа з мікротрубочок (тубулін) та актинових філаментів, що утримує форму клітини й дозволяє органелам пересуватися.",
            functions = listOf(
                "Підтримання форми клітини та механічної міцності",
                "Транспорт везикул за допомогою моторних білків",
                "Участь у поділі клітини (веретено поділу)"
            ),
            interactions = listOf(
                "Пов'язує ядро, апарат Гольджі та клітинну мембрану"
            ),
            cellStructure = "Порожнисті білкові трубочки діаметром ~25 нм.",
            interestingFact = "Моторні білки (кінезини) буквально «крокують» по мікротрубочках, переносячи вантажі!",
            focusCamera = CameraTarget(Vec3(0f, 0.08f, 0f), yaw = 32f, pitch = 14f, distance = 2.4f),
            relatedPartIds = listOf("cell_centrosome", "cell_membrane", "cell_nucleus"),
            accentColorHex = 0xFF67E8F9,
            illustrationRes = R.drawable.img_cell_banner
        ),
        AnatomyPart(
            id = "cell_centrosome",
            nameUk = "Центросома (центріолі)",
            nameLat = "Centrosoma",
            category = AnatomyCategory.CELL,
            region = "Біля ядра",
            shortSummary = "Парні білкові циліндри — організатор поділу клітини",
            description = "Дві перпендикулярно розташовані центріолі з 9 триплетів мікротрубочок, які координують розходження хромосом при діленні клітини.",
            functions = listOf(
                "Організація мікротрубочок цитоскелета",
                "Створення веретена поділу під час мітозу"
            ),
            interactions = listOf(
                "Працює поруч із ядром та апаратом Гольджі"
            ),
            cellStructure = "Геометрично точні бочечки із 9 трійок тубулінових трубочок.",
            interestingFact = "Орієнтація двох центріолей майже завжди становить рівно 90 градусів.",
            focusCamera = CameraTarget(Vec3(0.24f, 0.28f, 0.16f), yaw = 26f, pitch = 14f, distance = 1.45f),
            relatedPartIds = listOf("cell_cytoskeleton", "cell_nucleus"),
            accentColorHex = 0xFFF59E0B,
            illustrationRes = R.drawable.img_cell_banner
        ),
        AnatomyPart(
            id = "cell_channels",
            nameUk = "Іонні канали мембрани",
            nameLat = "Canales ionici",
            category = AnatomyCategory.CELL,
            region = "Клітинна мембрана",
            shortSummary = "Білкові «ворота» крізь ліпідний бішар для іонів Ca²⁺, Na⁺, K⁺",
            description = "Спеціалізовані трансмембранні білки, вбудовані прямо в подвійний шар мембрани, які вибірково пропускають іони й сигнали.",
            functions = listOf(
                "Проведення електричних імпульсів у нейронах і серці",
                "Транспорт кальцію та поживних молекул всередину клітини"
            ),
            interactions = listOf(
                "Безпосередньо забезпечують скорочення серця (кардіоміоцитів) та м'язів"
            ),
            cellStructure = "Білкові комплекси з гідрофільною порою посередині ліпідної оболонки.",
            interestingFact = "Один іонний канал здатен пропускати понад 100 мільйонів іонів за секунду!",
            focusCamera = CameraTarget(Vec3(0.75f, 0.35f, 0.48f), yaw = 46f, pitch = 16f, distance = 1.8f),
            relatedPartIds = listOf("cell_membrane", "heart", "brain"),
            accentColorHex = 0xFF38BDF8,
            illustrationRes = R.drawable.img_cell_banner
        )
    )
}
