package com.example.data.model

import com.example.i18n.AppLanguage

import java.net.URLEncoder

enum class VisualPatternType {
    DARK_NECROTIC_BLIGHT,
    CONCENTRIC_TARGET_SPOTS,
    POWDERY_WHITE_COATING,
    RUST_ORANGE_PUSTULES,
    YELLOW_CHLOROSIS_MOSAIC,
    ANGULAR_WATER_SOAKED,
    SCAB_CANKER_GALL,
    CHEWING_HOLES_MINES,
    WEB_STIPPLING_SUCKING,
    PARASITIC_DODDER_THREADS,
}

data class VisualFeatureWeights(
    val brownDark: Float = 0f,
    val yellowChlorosis: Float = 0f,
    val whitePowdery: Float = 0f,
    val rustOrange: Float = 0f,
    val spotContrast: Float = 0f,
)

data class DiseaseVisualProfile(
    val threatId: String,
    val patternType: VisualPatternType,
    val plantPart: LocalizedText,
    val visualCue: LocalizedText,
    val weights: VisualFeatureWeights,
    val referenceImageUrl: String,
    val imageAttribution: String = "Wikimedia Commons",
)

object DiseaseVisualCatalog {

    fun resizedUrl(baseUrl: String, width: Int): String =
        baseUrl.replace(Regex("width=\\d+"), "width=$width")

    private fun commonsImage(fileTitle: String, width: Int = 640): String {
        val encoded = URLEncoder.encode(fileTitle.trim().replace(' ', '_'), "UTF-8")
            .replace("+", "%20")
        return "https://commons.wikimedia.org/wiki/Special:FilePath/$encoded?width=$width"
    }

    private fun partLeafBoth() = LocalizedText("Yarpaq (üst və alt səth)", "Foliage (upper & lower leaf)", "Листья (верх и низ)")
    private fun partLeafLower() = LocalizedText("Yarpaq alt səthi və gövdə", "Underside of leaves & stems", "Нижняя сторона листьев и стебли")
    private fun partFruit() = LocalizedText("Meyvə / Salxım / Qoz", "Fruit / Cluster / Nut husk", "Плоды / Кисти / Орехи")
    private fun partTuberStem() = LocalizedText("Yarpaq, gövdə və yumru", "Foliage, stems & tubers", "Ботва, стебли и клубни")
    private fun partSpike() = LocalizedText("Sünbül və bayraq yarpaq", "Wheat head / spike & flag leaf", "Колос и флаговый лист")
    private fun partShoots() = LocalizedText("Təpə zoğları və yarpaq", "Young shoots, buds & leaves", "Молодые побеги, почки и листья")

    val profilesByThreatId: Map<String, DiseaseVisualProfile> = listOf(
        // POMIDOR / TOMATO
        DiseaseVisualProfile(
            threatId = "tomato_late_blight",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Kənarlardan mərkəzə doğru sürətlə yayılan sulu qəhvəyi-qara ləkələr və rütubətdə alt səthdə ağ-boz halə.",
                "Rapidly expanding water-soaked dark brown blotches with pale white mold ring underneath.",
                "Быстро растущие мокнущие тёмно-бурые пятна со светлым налётом снизу.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.65f, whitePowdery = 0.15f, spotContrast = 0.2f),
            referenceImageUrl = commonsImage("Late_blight_of_tomato_caused_by_Phytophthora_infestans_(5815188381).jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "tomato_alternaria",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Aşağı yaşlı yarpaqlarda hədəf taxtasına bənzər iç-içə halqalı tünd-qəhvəyi ləkələr və ətrafında sarı haşiyə.",
                "Sharp bull's-eye concentric dark rings surrounded by a thin yellow chlorotic halo.",
                "Чёткие концентрические бурые кольца («мишень») с жёлтым ореолом.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.50f, yellowChlorosis = 0.25f, spotContrast = 0.25f),
            referenceImageUrl = commonsImage("Alternaria_solani_-_leaf_lesions.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "tomato_powdery_mildew",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Yarpağın üst səthində un səpilmiş kimi ağ tozvari ləkələrin birləşməsi.",
                "Talc-white dusty colonies spreading over the upper leaf epidermis.",
                "Белый мучнистый налёт на верхней стороне листа.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.70f, yellowChlorosis = 0.20f, spotContrast = 0.10f),
            referenceImageUrl = commonsImage("5573619-PPT-powdery_mildew_(Leveillula_taurica).jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "tomato_whitefly_aphid",
            patternType = VisualPatternType.WEB_STIPPLING_SUCKING,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Yarpaqların sarımtıl büzüşməsi, yapışqan şirə parıltısı və üstündə qara hisli örtük.",
                "Curled yellowed foliage with sticky honeydew sheen and dark sooty mold specks.",
                "Скрученные пожелтевшие листья с липкой падью и чёрным сажистым грибком.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.45f, whitePowdery = 0.25f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Bemisia_tabaci_from_USDA_1.jpg"),
            imageAttribution = "Wikimedia Commons • USDA",
        ),
        DiseaseVisualProfile(
            threatId = "tomato_tuta",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Yarpaq dərisinin arasında şəffaf-ağ kağızabənzər geniş lağımlar (minalar) və içində qara tırtıl ifrazatı.",
                "Translucent papery blotch mines between leaf layers containing dark frass pellets.",
                "Прозрачные широкие мины в мякоти листа с чёрными точками экскрементов.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.35f, yellowChlorosis = 0.30f, spotContrast = 0.35f),
            referenceImageUrl = commonsImage("Tuta_absoluta_Tomato_loss.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "tomato_bacterial_speck",
            patternType = VisualPatternType.SCAB_CANKER_GALL,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Sarı haşiyəli xırda iynə ucu boyda qara nöqtələr və meyvədə qabarıq qabıqcıq xalları.",
                "Tiny pinpoint black specks ringed with bright yellow halos and raised fruit scabs.",
                "Мелкие чёрные точки с жёлтой каймой на листьях и коростинки на плодах.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.40f, yellowChlorosis = 0.25f, spotContrast = 0.35f),
            referenceImageUrl = commonsImage("Smart-tomato-speck.JPG"),
        ),

        // XIYAR / CUCUMBER
        DiseaseVisualProfile(
            threatId = "cucumber_downy_mildew",
            patternType = VisualPatternType.ANGULAR_WATER_SOAKED,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Yarpaq damarları ilə hüdudlanan dördbucaqlı sarı-qəhvəyi mozaika ləkələri, alt səthdə tünd-bənövşəyi toz.",
                "Sharp angular yellow-tan spots strictly bounded by leaf veins with dark fuzz underneath.",
                "Угловатые жёлто-бурые пятна строго между жилками и тёмно-серый налёт снизу.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.50f, brownDark = 0.30f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Komkommer_valse_meeldauw_(Pseudoperonospora_cubensis_on_cucumber)_(1).jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "cucumber_spider_mite",
            patternType = VisualPatternType.WEB_STIPPLING_SUCKING,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Səthdə minlərlə xırda sarı-ağ iynə nöqtəsi (mərmərləşmə) və yarpaq altında incə ipək tor.",
                "Dense fine yellow-silver stippling across leaf surface and delicate webbing underneath.",
                "Мелкая жёлто-серебристая крапчатость листа и тонкая паутина снизу.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.45f, whitePowdery = 0.25f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Tetranychus_urticae_with_silk_threads.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "cucumber_powdery_mildew",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Yarpaq üstündə dairəvi ağ təbaşirvari ləkələrin bütün səthi örtməsi və sonra saralıb quruması.",
                "Circular chalk-white powdery patches merging across the leaf blade.",
                "Округлые белые мучнистые пятна, сливающиеся на всей поверхности листа.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.72f, yellowChlorosis = 0.18f, spotContrast = 0.10f),
            referenceImageUrl = commonsImage("Powderymildewwatermelon.jpg"),
        ),

        // BUĞDA / WHEAT
        DiseaseVisualProfile(
            threatId = "wheat_rust_septoria",
            patternType = VisualPatternType.RUST_ORANGE_PUSTULES,
            plantPart = partSpike(),
            visualCue = LocalizedText(
                "Qəhvəyi-narıncı dağınıq pustullar (qonur pas) və ya uzunsov sarı-qonur ləkə içində xırda qara nöqtələr (septorioz).",
                "Reddish-orange scattered spore pustules or elongated tan lesions speckled with black pycnidia.",
                "Буро-оранжевые разбросанные пустулы или бурые пятна с чёрными точками пикнид.",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.55f, brownDark = 0.25f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Wheat_leaf_rust_on_wheat.jpg"),
            imageAttribution = "Wikimedia Commons • USDA ARS",
        ),
        DiseaseVisualProfile(
            threatId = "wheat_sunn_pest",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partSpike(),
            visualCue = LocalizedText(
                "Sünbüllərin vaxtından əvvəl ağarması ('ağ sünbül'), bayraq yarpaqda sorulmuş ləkə izləri və cılız dən.",
                "Bleached white empty wheat spikes ('white heads') above feeding punctures and shriveled grain.",
                "Белоколосость, следы уколов на стебле/колосе и щуплое деформированное зерно.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.45f, whitePowdery = 0.35f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Eurygaster_integriceps.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "wheat_yellow_rust_stem",
            patternType = VisualPatternType.RUST_ORANGE_PUSTULES,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Damarlar boyu tikiş maşını xətti kimi düzülən parlaq limon-sarı və ya pas-qəhvəyi pustul zolaqları.",
                "Bright yellow-orange spore pustules aligned in parallel stripes along leaf veins.",
                "Яркие лимонно-жёлтые или ржавые пустулы, вытянутые ровными полосами вдоль жилок.",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.55f, yellowChlorosis = 0.30f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Stripe_rust_on_wheat.jpg"),
            imageAttribution = "Wikimedia Commons • USDA ARS",
        ),
        DiseaseVisualProfile(
            threatId = "wheat_powdery_mildew",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Alt qınlarda və yarpaq üstündə ağ-boz pambığabənzər yastıqcıqlar, sonradan qara xırda nöqtələr.",
                "Cottony white-gray mycelial cushions dotted later with dark pinhead cleistothecia.",
                "Бело-серые ватообразные подушечки на влагалищах листьев с чёрными точками позже.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.65f, brownDark = 0.15f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Blumeria_graminis_on_winter_wheat.JPG"),
        ),
        DiseaseVisualProfile(
            threatId = "wheat_fusarium_head_blight",
            patternType = VisualPatternType.RUST_ORANGE_PUSTULES,
            plantPart = partSpike(),
            visualCue = LocalizedText(
                "Yaşıl sünbüldə bir neçə sünbülcüyün ağarması və qabıq kənarında çəhrayı-qızılı kif zolağı.",
                "Bleached tan spikelets in an otherwise green head with salmon-pink mold along glume edges.",
                "Обесцвеченные колоски на зелёном колосе и розовато-оранжевый налёт у чешуек.",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.40f, whitePowdery = 0.35f, yellowChlorosis = 0.25f),
            referenceImageUrl = commonsImage("Wheat_scab.jpg"),
            imageAttribution = "Wikimedia Commons • USDA ARS",
        ),
        DiseaseVisualProfile(
            threatId = "wheat_bunt_smut",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partSpike(),
            visualCue = LocalizedText(
                "Sünbülün içi və ya tamamı his kimi qara toz kütləsinə çevrilməsi, sünbül oxunun çılpaq qalması.",
                "Wheat heads completely transformed into black powdery soot masses replacing kernels.",
                "Превращение колоса и зёрен в чёрную сажистую споровую массу.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.70f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Ustilago_tritici.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "wheat_tan_spot",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Yarpaqda mərkəzi tünd qəhvəyi nöqtəli, ətrafı parlaq sarı haləli linzavarı (gözcükşəkilli) ləkələr.",
                "Tan diamond/lens-shaped lesions with a dark central pinpoint and bright yellow halo.",
                "Линзовидные светло-бурые пятна с тёмным центром и ярко-жёлтой каймой.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.45f, brownDark = 0.35f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Triticale_tan_spot.JPG"),
        ),

        // ARPA / BARLEY
        DiseaseVisualProfile(
            threatId = "barley_smut_spot",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partSpike(),
            visualCue = LocalizedText(
                "Yarpaqlarda çarpaz qəhvəyi tor zolaqları və ya sünbüldə qara tozlu sürmə kütləsi.",
                "Dark brown net-like leaf streaks or black dusty smut replacing barley heads.",
                "Сетчатые тёмно-бурые полосы на листьях или чёрная пылящая головня колоса.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.60f, spotContrast = 0.25f, yellowChlorosis = 0.15f),
            referenceImageUrl = commonsImage("Pyrenophora_graminea_at_Hordeum_vulgare.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "barley_aphid",
            patternType = VisualPatternType.YELLOW_CHLOROSIS_MOSAIC,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Üst yarpaqların və sünbül altının saralması, sıx yaşıl-qara mənənə topaları.",
                "Chlorotic yellowing of upper shoots with dense clusters of green/dark aphids.",
                "Пожелтение верхних листьев и плотные колонии тли на колосьях.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.60f, spotContrast = 0.25f, brownDark = 0.15f),
            referenceImageUrl = commonsImage("Rhopalosiphum_padi.jpg"),
        ),

        // PAMBIQ / COTTON
        DiseaseVisualProfile(
            threatId = "cotton_bollworm",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Qönçə və qozalarda yumru dəliklər, çiçək tacının quruyub düşməsi və qara tırtıl tullantısı.",
                "Circular entry boreholes in cotton squares/bolls with dark larval frass outside.",
                "Круглые отверстия в бутонах и коробочках с тёмными экскрементами гусениц.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.50f, spotContrast = 0.35f, yellowChlorosis = 0.15f),
            referenceImageUrl = commonsImage("Helicoverpa_armigera_larva.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "cotton_aphid_mite",
            patternType = VisualPatternType.WEB_STIPPLING_SUCKING,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Yarpaqlarda tunc-qırmızımtıl ləkələnmə (gənə) və qıvrılıb şirələnmə (mənənə).",
                "Reddish-bronze blotching across leaves from mites and cupped glossy foliage from aphids.",
                "Красновато-бронзовые пятна (клещ) и скручивание с липкой падью (тля).",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.40f, yellowChlorosis = 0.35f, spotContrast = 0.25f),
            referenceImageUrl = commonsImage("Cotton_Aphids.jpg"),
        ),

        // KARTOF / POTATO
        DiseaseVisualProfile(
            threatId = "potato_colorado",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Yarpaq ayasının kənarlardan tamamilə gəmirilib yeyilməsi, çəhrayı-narıncı sürfə və zolaqlı böcəklər.",
                "Ragged chewed foliage reduced to bare veins alongside orange larvae or striped beetles.",
                "Объеденная до жилок ботва с оранжевыми личинками и полосатыми жуками.",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.45f, spotContrast = 0.35f, brownDark = 0.20f),
            referenceImageUrl = commonsImage("Leptinotarsa-decemlineata-beetle.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "potato_late_blight",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partTuberStem(),
            visualCue = LocalizedText(
                "Yarpaq kənarında sarı-yaşıl sərhədli geniş tünd-qara ləkə, gövdədə qara zolaq və altda ağ halə.",
                "Large dark-brown marginal blight patches bordered by pale green tissue and white mold underneath.",
                "Крупные буро-чёрные пятна по краям листа, почернение стеблей и белый налёт снизу.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.65f, whitePowdery = 0.15f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Phytophthora_infestans_potato.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "potato_early_blight",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Damarlarla məhdudlaşan, içində aydın hədəf halqaları olan quru qəhvəyi-qara dairəvi ləkələr.",
                "Dry brown angular-round lesions etched with distinct concentric 'target-board' rings.",
                "Сухие буро-чёрные пятна с чёткими концентрическими кольцами («мишенями»).",
            ),
            weights = VisualFeatureWeights(brownDark = 0.50f, yellowChlorosis = 0.25f, spotContrast = 0.25f),
            referenceImageUrl = commonsImage("Alternaria_solani_IMG_1661.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "potato_rhizoctonia",
            patternType = VisualPatternType.SCAB_CANKER_GALL,
            plantPart = partTuberStem(),
            visualCue = LocalizedText(
                "Yumruda yuyanda getməyən qara torpaq ləkəsinə bənzər qabıqlar və gövdə kökündə ağ örtük.",
                "Black crusty sclerotia clinging like 'stuck dirt' to tubers plus white stem-base mycelium.",
                "Чёрные несмываемые коростинки на клубнях и «белая ножка» у основания стебля.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.60f, whitePowdery = 0.20f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Black_scurf_of_potato_rizoktonioza_ziemniaka.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "potato_blackleg_soft_rot",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partTuberStem(),
            visualCue = LocalizedText(
                "Gövdə dibinin mürəkkəb-qara rəngdə yaş çürüməsi və təpə yarpaqların boru kimi yuxarı saralması.",
                "Inky-black wet decay of lower stems causing stiff upward rolling and yellowing of top leaves.",
                "Чернильно-чёрная мокрая гниль основания стебля и скручивание жёлтой верхушки.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.55f, yellowChlorosis = 0.35f, spotContrast = 0.10f),
            referenceImageUrl = commonsImage("Blackleg_of_Potato_Stem_Wilt.png"),
        ),
        DiseaseVisualProfile(
            threatId = "potato_common_scab",
            patternType = VisualPatternType.SCAB_CANKER_GALL,
            plantPart = partTuberStem(),
            visualCue = LocalizedText(
                "Kartof yumrusunun qabığında quru, nahamar, qabarıq və ya batıq ulduzvari qəhvəyi qabıqcıqlar.",
                "Dry corky brown star-shaped or pitted scabs roughening the potato skin surface.",
                "Сухие пробковые бурые язвы и выпуклые шероховатые корки на кожуре клубней.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.55f, spotContrast = 0.35f, yellowChlorosis = 0.10f),
            referenceImageUrl = commonsImage("Streptomyces_Scabies.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "potato_aphid_wireworm",
            patternType = VisualPatternType.YELLOW_CHLOROSIS_MOSAIC,
            plantPart = partTuberStem(),
            visualCue = LocalizedText(
                "Yarpaqlarda ləkəli sarı-açıq yaşıl mozaika, yarpaq qıvrılması (virus) və yumruda dəlik kanalları.",
                "Mottled yellow-green leaf mosaic, upward leaf roll, or clean round pinholes through tubers.",
                "Мозаичная жёлто-зелёная пятнистость, скручивание листьев и узкие ходы в клубнях.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.60f, spotContrast = 0.25f, brownDark = 0.15f),
            referenceImageUrl = commonsImage("Myzus_persicae.jpg"),
        ),

        // ÜZÜM / GRAPE
        DiseaseVisualProfile(
            threatId = "grape_downy_mildew",
            patternType = VisualPatternType.ANGULAR_WATER_SOAKED,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Yarpaq üstündə şəffaf sarımtıl 'yağ ləkəsi', eyni yerin alt səthində isə ağ-duzvari kif yastığı.",
                "Translucent yellow 'oil spots' on upper leaf surface paired with dense white downy mold underneath.",
                "Светло-жёлтые «маслянистые пятна» сверху и плотный белый пушок точно под ними снизу.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.40f, whitePowdery = 0.40f, brownDark = 0.20f),
            referenceImageUrl = commonsImage("Plasmopara_viticola_305150900.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "grape_oidium",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Gilə və yarpaqlarda boz-küllü toz örtüyü, yetişmədə gilələrin partlayıb çəyirdəyinin görünməsi.",
                "Ash-gray floury coating on leaves and berries causing split skins showing exposed seeds.",
                "Серо-пепельный пылящий налёт и растрескивание ягод до семян.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.70f, brownDark = 0.15f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Erysiphe_necator_on_fruits.jpg"),
        ),

        // ALMA / APPLE
        DiseaseVisualProfile(
            threatId = "apple_scab_monilia",
            patternType = VisualPatternType.SCAB_CANKER_GALL,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Yarpaq və almada məxməri zeytunu-qara dəmgil ləkələri və ya konsentrik boz spor yastıqlı meyvə çürüməsi.",
                "Velvety olive-black scab spots with cracking fruit or concentric tan spore rings of brown rot.",
                "Бархатистые оливково-чёрные пятна парши или бурая гниль с серыми кругами спор.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.65f, spotContrast = 0.25f, yellowChlorosis = 0.10f),
            referenceImageUrl = commonsImage("Venturia_inaequalis_01.JPG"),
        ),
        DiseaseVisualProfile(
            threatId = "apple_codling_aphid",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Alma meyvəsində qəhvəyi qurd girişi dəliyi və cavan zoğlarda qıvrılmış yaşıl yarpaq dəstələri.",
                "Plugged brown worm entry holes in fruit and tightly curled shoot-tip leaves from aphids.",
                "Червоточины в плодах с бурой трухой и скрученные листья на концах побегов.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.45f, yellowChlorosis = 0.30f, spotContrast = 0.25f),
            referenceImageUrl = commonsImage("Cydia.pomonella.7162.jpg"),
        ),

        // YONCA / ALFALFA
        DiseaseVisualProfile(
            threatId = "alfalfa_weevil",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Təpə yarpaqcıqlarının yaşıl toxumasının gəmirilib ağ şəbəkə halına salınması (tarla uzaqdan bozarmış görünür).",
                "Shredded skeletonized upper leaflets turning the canopy frosted white-gray.",
                "Объеденные скелетированные верхние листочки с белёсым оттенком поля.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.45f, yellowChlorosis = 0.25f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Hypera_postica_04.JPG"),
        ),
        DiseaseVisualProfile(
            threatId = "alfalfa_leaf_spot",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Hər yonca yarpaqcığında xırda (1–3 mm) tünd qəhvəyi-qara dairəvi nöqtələr və ətrafının sürətlə saralması.",
                "Peppered circular dark-brown pinhead lesions (1–3 mm) across leaflets causing rapid yellow drop.",
                "Мелкие (1–3 мм) округлые тёмно-бурые точки по всему листочку и пожелтение.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.45f, yellowChlorosis = 0.35f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Pseudopeziza_medicaginis_83219857.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "alfalfa_downy_mildew",
            patternType = VisualPatternType.ANGULAR_WATER_SOAKED,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Üst yarpaqların açıq limon-sarı rəngdə aşağı burulması və alt səthdə boz-bənövşəyi məxməri örtük.",
                "Pale greenish-yellow curled upper leaflets topped with violet-gray downy growth underneath.",
                "Бледно-жёлтые закрученные вниз листочки с серо-фиолетовым налётом снизу.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.55f, whitePowdery = 0.30f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Downy_mildew_(Peronospora_sparsa)_5487855.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "alfalfa_anthracnose_root",
            patternType = VisualPatternType.SCAB_CANKER_GALL,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Gövdədə tünd haşiyəli açıq rombşəkilli yaralar, təpə zoğların çoban dəyənəyi kimi əyilib quruması.",
                "Diamond-shaped bleached stem cankers with black borders and 'shepherd's crook' wilted tips.",
                "Светлые ромбовидные язвы с тёмной каймой на стеблях и поникшая верхушка («крючок»).",
            ),
            weights = VisualFeatureWeights(brownDark = 0.45f, yellowChlorosis = 0.30f, whitePowdery = 0.15f, spotContrast = 0.10f),
            referenceImageUrl = commonsImage("Anthracnose_Colletotrichum_graminicola_(Ces.)_G.W._Wilson_1235209.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "alfalfa_rust",
            patternType = VisualPatternType.RUST_ORANGE_PUSTULES,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Yarpaq və gövdədə toxunanda barmağa bulaşan darçını-narıncı qabarıq pas tozcuqları.",
                "Raised cinnamon-rusty brown dusty pustules bursting through both leaf surfaces and stems.",
                "Выпуклые корично-рыжие пылящие пустулы на листьях и стеблях люцерны.",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.65f, brownDark = 0.20f, yellowChlorosis = 0.15f),
            referenceImageUrl = commonsImage("Uromyces_viciae-fabae.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "alfalfa_dodder_aphid",
            patternType = VisualPatternType.PARASITIC_DODDER_THREADS,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Yonca kollarına sarılan yarpaqsız parlaq narıncı-sarı parazit sapları (kuskuta) və ya şirəli saralma.",
                "Tangled leafless bright orange-yellow parasitic threads smothering patches (or sticky aphid curl).",
                "Спутанные ярко-оранжевые безлистные нити паразита (или жёлтое скручивание от тли).",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.60f, yellowChlorosis = 0.30f, spotContrast = 0.10f),
            referenceImageUrl = commonsImage("Cuscuta_europaea_bgiu.jpg"),
        ),

        // FINDIQ / HAZELNUT
        DiseaseVisualProfile(
            threatId = "hazelnut_powdery_mildew",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Fındıq yarpaqlarında və yaşıl qərzəkdə ağ-boz tozlu örtük, yarpaq qıvrılması və qəhvəyiləşmə.",
                "White-gray dusty mycelium patches across hazelnut leaves and husks followed by edge browning.",
                "Бело-серый мучнистый налёт на листьях и плюске фундука.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.70f, yellowChlorosis = 0.15f, brownDark = 0.15f),
            referenceImageUrl = commonsImage("Phyllactinia_guttata_a1_(4).jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "hazelnut_bacterial_blight",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Gənc yarpaqlarda qırmızımtıl-qəhvəyi küncşəkilli ləkələr, budaq uclarının qara yanması.",
                "Water-soaked reddish-brown angular leaf spots paired with blackened dead shoot tips and buds.",
                "Бурые угловатые мокнущие пятна на листьях и чёрный ожог верхушечных побегов.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.65f, rustOrange = 0.15f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Bacterial_leaf_spot_symptoms.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "hazelnut_brown_rot",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Fındıq qərzəyində qəhvəyi çürümə və üzərində halqa şəklində düzülən boz-sarı kif qabarcıqları.",
                "Spreading brown husk/nut rot studded with concentric buff-gray spore tufts.",
                "Бурая гниль скорлупы и плюски с концентрическими серо-жёлтыми подушечками спор.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.55f, yellowChlorosis = 0.20f, whitePowdery = 0.15f, spotContrast = 0.10f),
            referenceImageUrl = commonsImage("Monilinia_fructigena_01.JPG"),
        ),
        DiseaseVisualProfile(
            threatId = "hazelnut_weevil_bud_mite",
            patternType = VisualPatternType.SCAB_CANKER_GALL,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Budaqlarda kələm başı kimi şişmiş açılmayan 'böyük tumurcuqlar' və qabıqda yuvarlaq dəlik.",
                "Swollen cabbage-like 'big buds' that fail to open, or neat circular beetle exit holes on shells.",
                "Вздутые кочаноподобные «большие почки» весной или круглые отверстия на скорлупе.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.45f, yellowChlorosis = 0.25f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Phytoptus_avellanae_-_close_up_of_big_bud.JPG"),
        ),

        // QARĞIDALI / CORN
        DiseaseVisualProfile(
            threatId = "corn_borer",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Yarpaq boyunca düz cərgə halında yumru deşiklər ('güllə deşiyi') və gövdə qırılması yerində uncuq.",
                "Straight rows of shot-holes across unrolled leaves and sawdust-like frass at stalk holes.",
                "Ровные ряды круглых отверстий на листьях и буровая мука у входа в стебель.",
            ),
            weights = VisualFeatureWeights(spotContrast = 0.45f, brownDark = 0.35f, yellowChlorosis = 0.20f),
            referenceImageUrl = commonsImage("Ostrinia_nubilalis01.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "corn_leaf_blight_smut",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Yarpaqda uzun siqaret formalı boz-qəhvəyi ləkələr (helmintosporioz) və qıçada gümüşü-qara şiş.",
                "Long cigar-shaped gray-tan leaf lesions or large silvery galls bursting into black smut spores.",
                "Удлинённые сигарообразные серо-бурые пятна или крупные серебристо-чёрные вздутия.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.60f, whitePowdery = 0.20f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Northern_corn_leaf_blight.JPG"),
        ),

        // NAR / POMEGRANATE
        DiseaseVisualProfile(
            threatId = "pomegranate_alternaria_heart_rot",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Nar qabığında batıq qəhvəyi-qara ləkələr, meyvənin kasacıqdan içəri qaralması və dənələrin çürüməsi.",
                "Sunken brown-black pomegranate rind patches and blackened decaying internal arils.",
                "Вдавленные буро-чёрные пятна на кожуре граната и почернение зёрен внутри.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.65f, spotContrast = 0.25f, yellowChlorosis = 0.10f),
            referenceImageUrl = commonsImage("Alternaria_solani_-_leaf_lesions.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "pomegranate_zythia_cercospora",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Nar yarpağı və qabığında dairəvi tünd qəhvəyi-qara ləkələr, sarı haşiyəli xallar.",
                "Circular dark brown-black spots on pomegranate leaves and fruit rind.",
                "Округлые тёмно-бурые пятна на листьях и кожуре плодов граната.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.55f, spotContrast = 0.30f, yellowChlorosis = 0.15f),
            referenceImageUrl = commonsImage("Cercospora_leaf_spot.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "pomegranate_moth_aphid",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Kasacıqda tırtıl girişi, şirə axıntısı və təpə zoğlarında sıx yaşıl-qara mənənə topaları.",
                "Calyx entry holes with sap ooze and dense aphid clusters crowding tender pomegranate shoots.",
                "Отверстия у чашечки с вытеканием сока и колонии тли на молодых побегах.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.45f, yellowChlorosis = 0.30f, spotContrast = 0.25f),
            referenceImageUrl = commonsImage("Cotton_Aphids.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "pomegranate_mealybug_mite",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Nar saplağı və tacında ağ pambıqvari yastıca kütləsi, hisli kif və pas rəngli çatlar.",
                "White cottony mealybug clusters at calyx and stem with sooty mold and russeted rind.",
                "Белый ватообразный налёт червеца у плодоножки, сажистый грибок и оржавление.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.55f, brownDark = 0.25f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Planococcus_citri.jpg"),
        ),

        // XURMA / PERSIMMON
        DiseaseVisualProfile(
            threatId = "persimmon_anthracnose",
            patternType = VisualPatternType.SCAB_CANKER_GALL,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Xurma meyvə və cavan zoğlarında qara batıq ləkələr, meyvə tökülməsi.",
                "Sunken black anthracnose lesions on persimmon twigs and ripening fruit.",
                "Вдавленные чёрные пятна антракноза на побегах и плодах хурмы.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.65f, spotContrast = 0.25f, yellowChlorosis = 0.10f),
            referenceImageUrl = commonsImage("Colletotrichum_gloeosporioides.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "persimmon_botrytis_gray_mold",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Meyvə kasacığı altında yumşaq çürümə və üzərində sıx boz tozlu kif örtüyü.",
                "Soft decay under persimmon calyx developing fuzzy gray Botrytis mold.",
                "Мягкая гниль под чашечкой с серым пушистым налётом плесени.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.50f, brownDark = 0.35f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Botrytis_cinerea_on_strawberry.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "persimmon_scale_mealybug",
            patternType = VisualPatternType.SCAB_CANKER_GALL,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Budaqlarda mumşəkilli ağ-çəhrayı qabarcıq yastıcalar və qara hisli kif.",
                "Waxy pink-white scale bumps along branches accompanied by heavy black sooty mold.",
                "Восковидные беловатые наросты ложнощитовки на ветвях и чёрный сажистый налёт.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.45f, brownDark = 0.35f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Ceroplastes_japonicus.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "persimmon_stink_bug",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Xurma qabığında batıq deşimlər və altında ağ süngərimsi toxuma zədələnməsi.",
                "Dimpled stink bug punctures on persimmon skin with corky white tissue underneath.",
                "Вдавленные проколы клопов на плодах хурмы с пробковой тканью под кожурой.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.45f, spotContrast = 0.35f, yellowChlorosis = 0.20f),
            referenceImageUrl = commonsImage("Halyomorpha_halys_lab.jpg"),
        ),

        // GİLAS VƏ ALBALI / CHERRY & SOUR CHERRY
        DiseaseVisualProfile(
            threatId = "cherry_monilia_blight",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Çiçək və gənc zoğların birdən yanmış kimi qaralıb quruması, meyvədə boz kif dairələri.",
                "Scorched wilt of cherry blossoms and twig tips plus brown fruit rot with gray tufts.",
                "Почерневшие усохшие цветки и побеги вишни, бурая гниль плодов с серыми кругами.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.65f, whitePowdery = 0.15f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Monilinia_laxa_cherry.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "cherry_coccomyces_shot_hole",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Yarpaqlarda xırda qırmızı-bənövşəyi ləkələr və toxuması düşmüş yumru deşiklər.",
                "Small purple-red cherry leaf spots dropping out as circular shot-holes.",
                "Мелкие пурпурные пятна и дырочки на листьях вишни и черешни.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.50f, rustOrange = 0.25f, spotContrast = 0.25f),
            referenceImageUrl = commonsImage("Blumeriella_jaapii.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "cherry_fruit_fly",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Gilas meyvəsində yumşalmış batıq ləkə və çəyirdək ətrafında ağ sürfə.",
                "Softened sunken spot on ripening cherry with white maggot feeding inside.",
                "Размягчённое вдавленное пятно на черешне и белая личинка у косточки.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.45f, rustOrange = 0.25f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Rhagoletis_cerasi.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "cherry_black_aphid",
            patternType = VisualPatternType.WEB_STIPPLING_SUCKING,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Zoğ uclarında sıx qara mənənə topaları, büzüşmüş yarpaqlar və yapışqan şirə.",
                "Glossy black aphids curling young cherry shoot tips with sticky honeydew.",
                "Скопления чёрной тли на верхушках побегов и скрученные листья.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.50f, spotContrast = 0.35f, yellowChlorosis = 0.15f),
            referenceImageUrl = commonsImage("Myzus_cerasi.jpg"),
        ),

        // ŞAFTALI VƏ NEKTARİN / PEACH & NECTARINE
        DiseaseVisualProfile(
            threatId = "peach_leaf_curl",
            patternType = VisualPatternType.SCAB_CANKER_GALL,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Yaz yarpaqlarının qalınlaşıb qırmızımtıl-sarı qabarcıqlı burulması.",
                "Thickened blistered reddish-yellow curled peach leaves in spring.",
                "Утолщённые пузырчатые красно-жёлтые скрученные листья персика.",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.45f, yellowChlorosis = 0.30f, spotContrast = 0.25f),
            referenceImageUrl = commonsImage("Taphrina_deformans_peach_leaf_curl.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "peach_powdery_mildew_monilia",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Meyvə və yarpaqlarda ağ unlu örtük, nektarində qabıq paslanması və çürümə.",
                "White powdery mildew patches on young peaches/shoots and concentric brown rot.",
                "Белый мучнистый налёт на побегах и плодах персика, бурая гниль.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.65f, brownDark = 0.20f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Podosphaera_pannosa_peach.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "peach_oriental_moth_aphid",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Gənc zoğ uclarının solub sallanması və qıvrılmış yapışqan yarpaqlar.",
                "Wilted flagging shoot tips from larvae and curled aphid-infested leaves.",
                "Увядание верхушек побегов (плодожорка) и скрученные листья (тля).",
            ),
            weights = VisualFeatureWeights(brownDark = 0.45f, yellowChlorosis = 0.35f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Myzus_persicae.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "peach_twig_borer_mite",
            patternType = VisualPatternType.WEB_STIPPLING_SUCKING,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Tumurcuqda kitrə damcıları və ya isti yayda bürüncü-sarı xallı yarpaqlar.",
                "Gummy ooze at shoot/fruit entries and bronzed stippled peach leaves.",
                "Камедетечение у почек и бронзовато-жёлтая крапчатость листьев.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.45f, rustOrange = 0.30f, brownDark = 0.25f),
            referenceImageUrl = commonsImage("Tetranychus_urticae_with_silk_threads.jpg"),
        ),

        // ƏRİK / APRICOT
        DiseaseVisualProfile(
            threatId = "apricot_monilia",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Çiçək və birillik ərik budaqlarının sürətlə qəhvəyiləşib quruması.",
                "Rapid spring blossom and twig blight turning apricot shoots brown-black.",
                "Быстрое усыхание цветков и веточек абрикоса (монилиальный ожог).",
            ),
            weights = VisualFeatureWeights(brownDark = 0.65f, spotContrast = 0.20f, yellowChlorosis = 0.15f),
            referenceImageUrl = commonsImage("Monilinia_laxa_apricot.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "apricot_shothole_clasterosporium",
            patternType = VisualPatternType.SCAB_CANKER_GALL,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Ərik meyvəsində qabarıq qırmızı-qəhvəyi xoralı xallar və yarpaqlarda deşiklər.",
                "Raised corky scabby spots on apricot fruit and shot-holes in leaves.",
                "Выпуклые корковые пятна на плодах абрикоса и дырочки на листьях.",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.40f, brownDark = 0.40f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Wilsonomyces_carpophilus.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "apricot_moth_aphid",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Hörümçək toru ilə bükülmüş gəmirilmiş yarpaqlar və zədələnmiş meyvə səthi.",
                "Silk-rolled chewed apricot foliage and scarred young fruits.",
                "Скрученные паутиной объеденные листья и повреждённые завязи абрикоса.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.40f, yellowChlorosis = 0.30f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Archips_podana.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "apricot_bark_beetle_scale",
            patternType = VisualPatternType.SCAB_CANKER_GALL,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Qabıqda iynə ucu boyda dəliklər, kitrə axıntısı və boz yastıca qabıqları.",
                "Pinhead bark holes oozing gum alongside gray scale crusts on apricot branches.",
                "Мелкие отверстия в коре с камедью и серые щитки на ветвях абрикоса.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.60f, spotContrast = 0.30f, whitePowdery = 0.10f),
            referenceImageUrl = commonsImage("Quadraspidiotus_perniciosus.jpg"),
        ),

        // ARMUD / PEAR
        DiseaseVisualProfile(
            threatId = "pear_fire_blight",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Gənc zoğların kömür kimi qaralıb 'çoban dəyənəyi' şəklində aşağı əyilməsi.",
                "Scorched blackened pear shoots bending like a shepherd's crook.",
                "Почерневшие побеги груши, сгибающиеся «крючком пастуха».",
            ),
            weights = VisualFeatureWeights(brownDark = 0.75f, spotContrast = 0.20f, yellowChlorosis = 0.05f),
            referenceImageUrl = commonsImage("Erwinia_amylovora_pear.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "pear_scab_rust",
            patternType = VisualPatternType.RUST_ORANGE_PUSTULES,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Yarpaqlarda parlaq narıncı-qırmızı pas ləkələri və ya meyvədə qara dəmgil çatları.",
                "Bright orange-red pear rust spots or dark olive-black scabby fruit cracks.",
                "Яркие оранжево-красные пятна ржавчины на листьях или чёрные трещины парши.",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.60f, brownDark = 0.25f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Gymnosporangium_sabinae_pear_rust.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "pear_psylla",
            patternType = VisualPatternType.WEB_STIPPLING_SUCKING,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Yarpaq və armud meyvəsində qalın yapışqan şirə və qara hisli kif örtüyü.",
                "Heavy sticky honeydew dripping onto pear foliage/fruit with black sooty mold.",
                "Липкая падь грушевой медяницы и чёрный сажистый налёт на листьях и плодах.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.50f, yellowChlorosis = 0.25f, spotContrast = 0.25f),
            referenceImageUrl = commonsImage("Cacopsylla_pyri.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "pear_blister_mite",
            patternType = VisualPatternType.SCAB_CANKER_GALL,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Armud yarpaqlarında əvvəl qırmızımtıl, sonra qara qabarcıq şişkinlikləri.",
                "Tiny leaf blisters turning from reddish-green to black corky spots on pear.",
                "Вздутия-галлы на листьях груши, темнеющие до чёрного цвета.",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.35f, brownDark = 0.45f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Eriophyes_pyri.jpg"),
        ),

        // GAVALI VƏ ALÇA / PLUM & CHERRY PLUM
        DiseaseVisualProfile(
            threatId = "plum_pockets_polystigma",
            patternType = VisualPatternType.RUST_ORANGE_PUSTULES,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Çəyirdəksiz uzunsov şişmiş yaşıl meyvələr və ya yarpaqda parlaq qırmızı-narıncı ləkələr.",
                "Inflated hollow plum pockets or bright orange-red thickened leaf spots.",
                "Вздутые пустотелые плоды («кармашки») или ярко-красные пятна на листьях сливы.",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.55f, yellowChlorosis = 0.25f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Polystigma_rubrum.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "plum_monilia_brown_rot",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Yetişən gavalılarda qəhvəyi çürümə və üzərində konsentrik boz-sarı kif dairələri.",
                "Brown rot on ripening plums dotted with concentric rings of buff-gray mold.",
                "Бурая гниль сливы с концентрическими кругами серо-жёлтых подушечек спор.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.55f, whitePowdery = 0.25f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Monilinia_fructigena_plum.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "plum_fruit_moth_sawfly",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Gavalı qabığında kitrə damcılı giriş dəliyi və içində qırmızımtıl tırtıl.",
                "Gumming larval entry holes on plums with pink caterpillars inside.",
                "Отверстия с каплей камеди на плодах сливы и розовая гусеница внутри.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.45f, rustOrange = 0.25f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Grapholita_funebrana.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "plum_mealy_aphid",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Gavalı yarpaqlarının alt səthini tam örtən ağ-mavi tozlu mənənə layı.",
                "Dense white-powdery blue-green mealy aphid layer coating plum leaf undersides.",
                "Сплошной беловато-сизый налёт тли на нижней стороне листьев сливы.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.65f, yellowChlorosis = 0.20f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Hyalopterus_pruni.jpg"),
        ),

        // QOZ / WALNUT
        DiseaseVisualProfile(
            threatId = "walnut_bacterial_blight",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Yaşıl qoz qabığında qara suvarılmış ləkələr və yarpaqda qara küncşəkilli xallar.",
                "Black water-soaked lesions on young green walnut husks and angular leaf spots.",
                "Чёрные мокнущие пятна на молодых плодах ореха и угловатые пятна на листьях.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.70f, spotContrast = 0.20f, yellowChlorosis = 0.10f),
            referenceImageUrl = commonsImage("Xanthomonas_arboricola_pv._juglandis.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "walnut_anthracnose",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Qoz yarpaqlarında sarı haşiyəli dairəvi qəhvəyi ləkələr və qabığın qaralması.",
                "Circular brown leaf blotches with yellow margins and darkened walnut husks.",
                "Округлые бурые пятна с жёлтой каймой на листьях ореха и потемнение кожуры.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.55f, yellowChlorosis = 0.25f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Ophiognomonia_leptostyla.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "walnut_codling_moth",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Qoz qabığından ləpəyə açılan deşiklər və ya budaqlarda ağ kəpənək tor yuvaları.",
                "Entry boreholes into walnut kernels or dense silk web nests stripped by caterpillars.",
                "Червоточины в плодах грецкого ореха или паутинные гнёзда белой бабочки.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.50f, whitePowdery = 0.20f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Cydia.pomonella.7162.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "walnut_aphid_gall_mite",
            patternType = VisualPatternType.SCAB_CANKER_GALL,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Qoz yarpağının üstündə qabarıq keçəvari şişkinliklər (qal) və ya yapışqan şirə.",
                "Raised felt-lined blister galls across walnut leaflets or sticky aphid honeydew.",
                "Выпуклые войлочные галлы на листьях грецкого ореха и липкая падь.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.40f, brownDark = 0.30f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Aceria_erinea.jpg"),
        ),

        // BADAM / ALMOND
        DiseaseVisualProfile(
            threatId = "almond_monilia_blight",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Erkən yazda çiçək və cavan badam zoğlarının quruması, meyvədə kitrəli ləkə.",
                "Spring blossom and shoot dieback with gummy lesions on young almond hulls.",
                "Весеннее усыхание цветков и побегов миндаля, камедеточащие пятна.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.65f, spotContrast = 0.20f, yellowChlorosis = 0.15f),
            referenceImageUrl = commonsImage("Monilinia_laxa_almond.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "almond_polystigma_rust",
            patternType = VisualPatternType.RUST_ORANGE_PUSTULES,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Badam yarpaqlarında qalınlaşmış narıncı-qırmızı ləkələr və qonur pas tozcuqları.",
                "Thickened orange-red leaf blotches or dusty brown rust pustules underneath.",
                "Утолщённые оранжево-красные пятна и бурые пустулы ржавчины на листьях миндаля.",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.60f, yellowChlorosis = 0.25f, brownDark = 0.15f),
            referenceImageUrl = commonsImage("Polystigma_amygdalinum.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "almond_seed_wasp",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Badam qabığında xırda yumru çıxış dəliyi və ağacda qalan qaralmış boş meyvələr.",
                "Pinpoint round exit holes in almond shells and shriveled black mummified nuts.",
                "Мелкие круглые отверстия в скорлупе миндаля и чёрные пустые плоды на дереве.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.60f, spotContrast = 0.30f, yellowChlorosis = 0.10f),
            referenceImageUrl = commonsImage("Eurytoma_amygdali.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "almond_aphid_mite",
            patternType = VisualPatternType.WEB_STIPPLING_SUCKING,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Badam yarpaqlarının qıvrılması və ya yayda bozumtul-gümüşü gənə xalları.",
                "Curled shoot tips from aphids and silvery-bronzed stippled foliage from mites.",
                "Скрученные побеги (тля) и серебристо-бронзовая крапчатость листьев (клещ).",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.45f, whitePowdery = 0.25f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Bryobia_rubrioculus.jpg"),
        ),

        // ZEYTUN / OLIVE
        DiseaseVisualProfile(
            threatId = "olive_peacock_spot",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Zeytun yarpaqlarında sarı haşiyəli tünd yaşıl-qəhvəyi 'tovuz gözü' dairələri.",
                "Circular dark green-brown spots ringed with yellow halos ('peacock eyes') on olive leaves.",
                "Округлые тёмные пятна с жёлтым ореолом («павлиний глаз») на листьях оливы.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.50f, yellowChlorosis = 0.30f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Spilocaea_oleagina.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "olive_knot_verticillium",
            patternType = VisualPatternType.SCAB_CANKER_GALL,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Zeytun budaqlarında kələ-kötür oduncaq şişləri və ya birtərəfli budaq quruması.",
                "Woody knobby bacterial galls on olive twigs or one-sided branch dieback.",
                "Древесные бугорчатые наросты на ветвях оливы или усыхание части кроны.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.65f, spotContrast = 0.25f, yellowChlorosis = 0.10f),
            referenceImageUrl = commonsImage("Pseudomonas_savastanoi_olive_knot.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "olive_fruit_fly_moth",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Zeytun meyvəsində üçbucaq deşik, yumşalmış ət və erkən meyvə tökülməsi.",
                "Triangular oviposition stings, darkened softened spots, and maggot tunnels in olives.",
                "Проколы на плодах оливы, размягчённые тёмные пятна и ходы личинок.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.55f, spotContrast = 0.30f, yellowChlorosis = 0.15f),
            referenceImageUrl = commonsImage("Bactrocera_oleae_damage.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "olive_black_scale_psyllid",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Çiçək salxımında ağ pambıq kütləsi və ya budaqda qara yastıca və hisli kif.",
                "White cottony psyllid wax on olive blossoms or H-ridged black scales with sooty mold.",
                "Белый ватообразный налёт листоблошки на соцветиях и чёрные щитки с сажистым налётом.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.45f, brownDark = 0.40f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Saissetia_oleae.jpg"),
        ),

        // SİTRUS / CITRUS
        DiseaseVisualProfile(
            threatId = "citrus_malsecco_gummosis",
            patternType = VisualPatternType.YELLOW_CHLOROSIS_MOSAIC,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Zoğ uclarının saralıb quruması, kəsikdə narıncı oduncaq və gövdədə kitrə.",
                "Twig dieback with orange wood stain (Mal Secco) or trunk bark cracking and gum ooze.",
                "Пожелтение и усыхание побегов с оранжевой древесиной и камедью на штамбе.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.45f, rustOrange = 0.30f, brownDark = 0.25f),
            referenceImageUrl = commonsImage("Mal_secco_citrus.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "citrus_anthracnose_scab",
            patternType = VisualPatternType.SCAB_CANKER_GALL,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Sitrus qabığında qəhvəyi-qara batıq ləkələr və qabarıq qabıqcıq xalları.",
                "Brown-black sunken rind spots or raised corky scab lesions on citrus fruit.",
                "Вдавленные буро-чёрные пятна или корковая парша на кожуре цитрусовых.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.55f, rustOrange = 0.25f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Citrus_scab.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "citrus_scale_whitefly_mealybug",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Sitrus yarpaqlarında qalın qara hisli kif təbəqəsi və altında ağqanad/yastıca.",
                "Heavy black sooty mold layer coating citrus leaves above whitefly/scale colonies.",
                "Плотный чёрный сажистый налёт на листьях цитрусовых от белокрылки и червецов.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.65f, whitePowdery = 0.20f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Dialeurodes_citri.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "citrus_red_mite_leafminer",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Gənc sitrus yarpaqlarında gümüşü dolanbac minalar və ya boz-sarı gənə xalları.",
                "Serpentine silvery mines curling tender citrus flush leaves and stippled older leaves.",
                "Серебристые извилистые мины на молодых листьях цитрусовых и крапчатость.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.40f, yellowChlorosis = 0.30f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Phyllocnistis_citrella_damage.jpg"),
        ),

        // ÇAY / TEA
        DiseaseVisualProfile(
            threatId = "tea_grey_brown_blight",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Çay yarpağının kənarından içəri yayılan konsentrik boz-qəhvəyi qurumuş ləkələr.",
                "Concentric gray-brown necrotic blotches advancing from tea leaf margins with black dots.",
                "Концентрические серо-бурые пятна от края чайного листа с чёрными точками.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.55f, whitePowdery = 0.20f, spotContrast = 0.25f),
            referenceImageUrl = commonsImage("Pestalotiopsis_theae.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "tea_blister_root_rot",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Cavan çay fleşlərində alt səthi ağ məxməri tozlu şəffaf qabarcıqlar.",
                "Translucent blisters on young tea flush leaves with white velvety undersides.",
                "Прозрачные вздутия на молодых чайных листьях с белым налётом снизу.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.55f, yellowChlorosis = 0.25f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Exobasidium_vexans.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "tea_red_spider_thrips",
            patternType = VisualPatternType.WEB_STIPPLING_SUCKING,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Çay yarpağının üstündə qırmızı-bürüncü ləkələr, tor və fleşlərdə gümüşü cızıqlar.",
                "Reddish-bronze discoloration on mature tea leaves and silvery streaks on buds.",
                "Красно-бронзовые пятна сверху чайных листьев и серебристые штрихи на флешах.",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.45f, brownDark = 0.30f, spotContrast = 0.25f),
            referenceImageUrl = commonsImage("Oligonychus_coffeae.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "tea_aphid_tortrix",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Fleş uclarında sıx qara çay mənənəsi və ya ipəklə bükülmüş yarpaqlar.",
                "Black aphid clusters on tender tea shoots and silk-rolled flush leaves.",
                "Чёрная чайная тля на верхушках побегов и свёрнутые паутиной листочки.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.50f, spotContrast = 0.30f, yellowChlorosis = 0.20f),
            referenceImageUrl = commonsImage("Toxoptera_aurantii.jpg"),
        ),

        // ÇİYƏLƏK / STRAWBERRY
        DiseaseVisualProfile(
            threatId = "strawberry_gray_mold",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Çiyələk giləmeyvələrində sürətli qəhvəyi çürümə və üzərində sıx boz tozlu kif.",
                "Soft brown decay on ripening strawberries covered with fuzzy gray Botrytis mold.",
                "Мягкая гниль ягод клубники с обильным серым пушистым налётом.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.50f, brownDark = 0.35f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Botrytis_cinerea_on_strawberry.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "strawberry_powdery_mildew_phytophthora",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Yarpaqların qayıq kimi yuxarı bükülüb altının ağarması və ya kolların solması.",
                "Upward-cupped strawberry leaves with white powdery undersides or crown wilt.",
                "Закручивание листьев вверх с белым налётом снизу или увядание куста.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.60f, brownDark = 0.20f, yellowChlorosis = 0.20f),
            referenceImageUrl = commonsImage("Podosphaera_aphanis.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "strawberry_spider_mite",
            patternType = VisualPatternType.WEB_STIPPLING_SUCKING,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Yarpaqlarda sarı-ağ xırda nöqtələr, altda tor və qırışmış cırtdan ürək yarpaqları.",
                "Bronzed stippled strawberry leaves with fine webbing or crinkled heart leaves.",
                "Бронзовая крапчатость и паутинка на листьях или сморщенные молодые листочки.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.45f, rustOrange = 0.25f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Tetranychus_urticae_with_silk_threads.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "strawberry_thrips_weevil",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Kəsilib sallanmış çiçək qönçələri və ya bürüncü-çatlaq xırda çiyələklər.",
                "Severed drooping strawberry flower buds (weevil) or bronzed cracked berries (thrips).",
                "Подгрызенные поникшие бутоны (долгоносик) или бронзовые мелкие ягоды (трипс).",
            ),
            weights = VisualFeatureWeights(brownDark = 0.45f, rustOrange = 0.30f, spotContrast = 0.25f),
            referenceImageUrl = commonsImage("Anthonomus_rubi.jpg"),
        ),

        // QARPIZ VƏ QOVUN / WATERMELON & MELON
        DiseaseVisualProfile(
            threatId = "melon_downy_powdery_mildew",
            patternType = VisualPatternType.ANGULAR_WATER_SOAKED,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Bostan yarpaqlarında damararası küncşəkilli sarı ləkə və ya ağ unlu toz örtüyü.",
                "Angular yellow vein-bounded spots on melon/watermelon leaves or white powdery patches.",
                "Угловатые жёлтые пятна между жилками на бахчевых или белый мучнистый налёт.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.45f, whitePowdery = 0.35f, brownDark = 0.20f),
            referenceImageUrl = commonsImage("Pseudoperonospora_cubensis.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "melon_fusarium_anthracnose",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Tağların solması və qarpız/qovun qabığında batıq çəhrayı-qara ləkələr.",
                "Midday vine wilt or sunken black-pink anthracnose lesions on watermelon/melon rind.",
                "Увядание плетей и вдавленные чёрно-розовые пятна антракноза на плодах.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.60f, rustOrange = 0.20f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Colletotrichum_orbiculare_watermelon.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "melon_aphid_spider_mite",
            patternType = VisualPatternType.WEB_STIPPLING_SUCKING,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Bostan yarpaqlarının qıvrılıb şirələnməsi və ya qızmar yayda sarı-qonur quruma.",
                "Curled sticky leaves from melon aphids and scorched stippled foliage from mites.",
                "Скрученные листья с падью (тля) и жёлто-бурое усыхание от паутинного клеща.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.50f, brownDark = 0.25f, spotContrast = 0.25f),
            referenceImageUrl = commonsImage("Aphis_gossypii.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "melon_fly_wireworm",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Kiçik qovun qabığında batıq deşik və içəridə çürüyən ağ qurd kanalları.",
                "Dimpled oviposition stings with maggot tunnels spoiling young melons.",
                "Вдавленные проколы на молодых дынях и ходы белых личинок внутри плода.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.50f, yellowChlorosis = 0.25f, spotContrast = 0.25f),
            referenceImageUrl = commonsImage("Myiopardalis_pardalina.jpg"),
        ),

        // BİBƏR VƏ BADIMCAN / PEPPER & EGGPLANT
        DiseaseVisualProfile(
            threatId = "pepper_phytophthora_blight",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partTuberStem(),
            visualCue = LocalizedText(
                "Kök boğazında qara-qəhvəyi halqavari çürümə və bütün kolun yaşıl solması.",
                "Dark girdling collar necrosis on pepper/eggplant stems causing rapid green wilt.",
                "Тёмно-бурая перетяжка у корневой шейки перца и баклажана, увядание куста.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.70f, spotContrast = 0.20f, yellowChlorosis = 0.10f),
            referenceImageUrl = commonsImage("Phytophthora_capsici_pepper.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "pepper_powdery_cercospora",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Yarpaq üstündə sarı ləkələr və alt səthdə ağ unlu toz örtüyü.",
                "Yellow upper leaf blotches with white powdery colonies underneath on pepper.",
                "Жёлтые пятна сверху листа и белый мучнистый налёт снизу на перце.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.55f, yellowChlorosis = 0.30f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("5573619-PPT-powdery_mildew_(Leveillula_taurica).jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "pepper_colorado_borer",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Badımcan yarpaqlarının gəmirilməsi və ya bibər meyvəsində qurd girişi deşiyi.",
                "Defoliated eggplants from beetles or bored peppers filled with caterpillar frass.",
                "Объеденные листья баклажана (жук) или дыры в плодах перца (совка).",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.40f, brownDark = 0.35f, spotContrast = 0.25f),
            referenceImageUrl = commonsImage("Leptinotarsa-decemlineata-beetle.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "pepper_thrips_mite_whitefly",
            patternType = VisualPatternType.WEB_STIPPLING_SUCKING,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Meyvə səthində gümüşü-qəhvəyi cızıqlar, əyrilik və altda yapışqan ağqanad.",
                "Silvery scarred streaks on pepper fruit, distorted shoots, and whiteflies.",
                "Серебристые штрихи и пробковые полосы на плодах перца и белокрылка.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.35f, yellowChlorosis = 0.35f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Frankliniella_occidentalis_damage.jpg"),
        ),

        // KƏLƏM / CABBAGE
        DiseaseVisualProfile(
            threatId = "cabbage_downy_alternaria",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Kələm yarpaqlarında sarı-boz ləkələr və ya konsentrik qara dairəvi xallar.",
                "Yellow-gray downy spots or black concentric Alternaria target spots on cabbage.",
                "Жёлто-серые пятна (пероноспороз) или чёрные концентрические пятна на капусте.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.55f, yellowChlorosis = 0.25f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Alternaria_brassicae_cabbage.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "cabbage_black_rot_clubroot",
            patternType = VisualPatternType.YELLOW_CHLOROSIS_MOSAIC,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Kələm yarpağının kənarından içəri V-formalı sarı ləkə və qara damarlar.",
                "V-shaped yellow lesions extending inward from cabbage leaf margins with black veins.",
                "V-образные жёлтые пятна от края листа капусты с почерневшими жилками.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.55f, brownDark = 0.30f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Xanthomonas_campestris_pv._campestris_cabbage.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "cabbage_moth_whitefly",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Kələm yarpaqlarında 'pəncərə' kimi gəmirilmələr, deşiklər və ağqanad buludları.",
                "Windowpane leaf feeding and holes chewed into cabbage heads by green larvae.",
                "Выеденные «окошечки» и дыры в листьях/кочанах капусты от гусениц.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.35f, spotContrast = 0.40f, brownDark = 0.25f),
            referenceImageUrl = commonsImage("Plutella_xylostella_damage.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "cabbage_aphid_flea_beetle",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Kələmin ürək hissəsində boz-mum təbəqəli sıx mənənə koloniyaları və xırda dəliklər.",
                "Waxy gray-green cabbage aphid colonies in crowns or tiny flea-beetle shot-holes.",
                "Серо-восковые колонии капустной тли или мелкие дырочки от блошек.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.50f, spotContrast = 0.30f, yellowChlorosis = 0.20f),
            referenceImageUrl = commonsImage("Brevicoryne_brassicae.jpg"),
        ),

        // SOĞAN VƏ SARIMSAQ / ONION & GARLIC
        DiseaseVisualProfile(
            threatId = "onion_downy_mildew",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Boru soğan yarpaqlarında bənövşəyi-boz məxməri kif, saralma və qırılıb çökmə.",
                "Velvety violet-gray mold on tubular onion leaves followed by yellowing collapse.",
                "Серо-фиолетовый бархатистый налёт на перьях лука и полегание ботвы.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.45f, yellowChlorosis = 0.35f, brownDark = 0.20f),
            referenceImageUrl = commonsImage("Peronospora_destructor_onion.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "onion_purple_blotch_white_rot",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partTuberStem(),
            visualCue = LocalizedText(
                "Yarpaqda ağ mərkəzli bənövşəyi oval ləkə və soğan boğazında boz/ağ çürümə.",
                "Purplish sunken leaf lesions or spongy gray mold at onion bulb neck.",
                "Фиолетовые овальные пятна на листьях или гниль у шейки луковицы.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.55f, whitePowdery = 0.25f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Alternaria_porri.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "onion_thrips",
            patternType = VisualPatternType.WEB_STIPPLING_SUCKING,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Soğan yarpaqlarında gümüşü-ağ cızıq ləkələr və ucların burulub quruması.",
                "Silvery-white feeding streaks and twisted dying tips on onion foliage.",
                "Серебристо-белые штрихи на перьях лука и засыхающие кончики.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.50f, yellowChlorosis = 0.30f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Thrips_tabaci_damage_onion.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "onion_maggot",
            patternType = VisualPatternType.YELLOW_CHLOROSIS_MOSAIC,
            plantPart = partTuberStem(),
            visualCue = LocalizedText(
                "Mərkəz boru yarpağın saralıb solması və soğan dibində ağ qurdlar.",
                "Yellowing wilted central onion shoot above rotting bulb packed with white maggots.",
                "Пожелтение центрального пера и белые личинки внутри загнившей луковицы.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.55f, brownDark = 0.30f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Delia_antiqua.jpg"),
        ),

        // ŞƏKƏR ÇUĞUNDURU / SUGAR BEET
        DiseaseVisualProfile(
            threatId = "sugar_beet_cercospora",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Çuğundur yarpağında qırmızı-bənövşəyi haşiyəli xırda dairəvi boz ləkələr.",
                "Small circular gray leaf spots bordered by reddish-purple rings on sugar beet.",
                "Мелкие округлые серые пятна с пурпурной каймой на листьях свёклы.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.50f, rustOrange = 0.20f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Cercospora_beticola.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "sugar_beet_powdery_root_rot",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partTuberStem(),
            visualCue = LocalizedText(
                "Çuğundur yarpaqlarında ağ tozlu örtük və ya kök yumrusunda quru qara çürümə.",
                "White powdery mildew coating beet foliage or dark dry crown root rot.",
                "Белый мучнистый налёт на листьях свёклы или сухая бурая гниль корнеплода.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.55f, brownDark = 0.30f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Erysiphe_betae.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "sugar_beet_weevil_flea",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Yaz cücərtilərində kəsilmiş ləpə yarpaqları və iynə boyda xırda deşiklər.",
                "Severed cotyledons and shot-holed sugar beet seedlings.",
                "Выгрызенные всходы и мелкие дырочки на семядолях сахарной свёклы.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.45f, spotContrast = 0.35f, yellowChlorosis = 0.20f),
            referenceImageUrl = commonsImage("Asproparthenis_punctiventris.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "sugar_beet_armyworm_aphid",
            patternType = VisualPatternType.WEB_STIPPLING_SUCKING,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Damara qədər yeyilmiş yarpaqlar və ya mərkəzdə qıvrılmış qara mənənə topaları.",
                "Skeletonized beet leaves from webworms or black aphid colonies curling crowns.",
                "Скелетированные листья (мотылёк) или скрученная розетка с чёрной тлёй.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.45f, spotContrast = 0.35f, yellowChlorosis = 0.20f),
            referenceImageUrl = commonsImage("Aphis_fabae.jpg"),
        ),

        // GÜNƏBAXAN / SUNFLOWER
        DiseaseVisualProfile(
            threatId = "sunflower_downy_sclerotinia",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Günəbaxan səbətində və gövdəsində pambıqvari ağ çürümə və qara daşcıqlar.",
                "White cottony Sclerotinia mold with black sclerotia on sunflower stems/heads.",
                "Белая ватообразная гниль с чёрными склероциями на стебле и корзинке.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.60f, brownDark = 0.25f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Sclerotinia_sclerotiorum_sunflower.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "sunflower_phomopsis_rust",
            patternType = VisualPatternType.RUST_ORANGE_PUSTULES,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Gövdədə saplaq ətrafında geniş boz-qəhvəyi ləkə və ya yarpaqda qonur pas tozcuqları.",
                "Large gray-brown stem cankers at petioles or cinnamon-brown rust pustules.",
                "Крупные серо-бурые пятна на стебле (фомопсис) и пустулы ржавчины на листьях.",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.45f, brownDark = 0.40f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Puccinia_helianthi.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "sunflower_moth_aphid",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Günəbaxan səbətində hörümçək toru ilə qarışmış yeyilmiş tumlar və qıvrılmış yarpaq.",
                "Webbed tunnels destroying seeds in sunflower heads and curled upper leaves.",
                "Оплетённые паутиной ходы в корзинках и скрученные тлёй листья.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.50f, whitePowdery = 0.20f, spotContrast = 0.30f),
            referenceImageUrl = commonsImage("Homoeosoma_nebulellum.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "sunflower_broomrape_bug",
            patternType = VisualPatternType.PARASITIC_DODDER_THREADS,
            plantPart = partTuberStem(),
            visualCue = LocalizedText(
                "Günəbaxan kökündən çıxan yarpaqsız solğun-sarı parazit zoğlar (şumxər) və tumda ləkə.",
                "Pale leafless parasitic broomrape stalks emerging beside sunflower stems.",
                "Бледные безлистные побеги паразита заразихи у основания подсолнечника.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.45f, rustOrange = 0.30f, brownDark = 0.25f),
            referenceImageUrl = commonsImage("Orobanche_cumana.jpg"),
        ),

        // TÜTÜN / TOBACCO
        DiseaseVisualProfile(
            threatId = "tobacco_blue_mold",
            patternType = VisualPatternType.ANGULAR_WATER_SOAKED,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Tütün yarpaqlarında sarı ləkələr və alt səthində boz-mavi məxməri kif örtüyü.",
                "Yellow spots on tobacco leaves with bluish-gray velvety mold underneath.",
                "Жёлтые пятна на листьях табака с синевато-серым пушистым налётом снизу.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.45f, whitePowdery = 0.35f, brownDark = 0.20f),
            referenceImageUrl = commonsImage("Peronospora_hyoscyami.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "tobacco_powdery_black_shank",
            patternType = VisualPatternType.POWDERY_WHITE_COATING,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Tütün yarpağında ağ unlu örtük və ya kök boğazının qara çürüməsi.",
                "White powdery mildew patches on tobacco foliage or blackened basal stalks.",
                "Белый мучнистый налёт на листьях табака и почернение стебля у корня.",
            ),
            weights = VisualFeatureWeights(whitePowdery = 0.55f, brownDark = 0.30f, spotContrast = 0.15f),
            referenceImageUrl = commonsImage("Golovinomyces_cichoracearum_tobacco.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "tobacco_thrips_aphid",
            patternType = VisualPatternType.YELLOW_CHLOROSIS_MOSAIC,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Yarpaq damarları boyu gümüşü xətlər və mozaika-büzüşmə virusu əlamətləri.",
                "Silvery vein necrosis streaks from thrips and viral leaf mosaic distortion.",
                "Серебристые штрихи вдоль жилок табака и вирусная мозаика/морщинистость.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.55f, whitePowdery = 0.25f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Tomato_spotted_wilt_virus_tobacco.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "tobacco_budworm_cutworm",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Təpə qönçə yarpaqlarının deşilməsi, iri yarpaqlarda dəliklər və kəsilmiş şitil.",
                "Ragged holes chewed in tobacco bud terminals and mature broad leaves.",
                "Выгрызенные верхушечные почки и крупные дыры на листьях табака.",
            ),
            weights = VisualFeatureWeights(spotContrast = 0.45f, brownDark = 0.35f, yellowChlorosis = 0.20f),
            referenceImageUrl = commonsImage("Helicoverpa_armigera_larva.jpg"),
        ),

        // ÇƏLTİK / RICE
        DiseaseVisualProfile(
            threatId = "rice_blast",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partSpike(),
            visualCue = LocalizedText(
                "Çəltik yarpağında rombşəkilli boz mərkəzli ləkə və süpürgə boynunun qaralması.",
                "Diamond-shaped gray-centered rice leaf lesions and blackened panicle necks.",
                "Ромбовидные серо-бурые пятна на листьях риса и почернение шейки метёлки.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.55f, whitePowdery = 0.20f, spotContrast = 0.25f),
            referenceImageUrl = commonsImage("Magnaporthe_oryzae_rice_blast.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "rice_brown_spot_sheath_blight",
            patternType = VisualPatternType.DARK_NECROTIC_BLIGHT,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Yarpaq və dənlərdə oval tünd qəhvəyi xallar, su xətti boyu yaşıl-boz qın ləkələri.",
                "Oval dark-brown leaf/hull spots or greenish-gray lesions climbing rice sheaths.",
                "Овальные тёмно-бурые пятна на листьях и зёрнах или поражение влагалищ стебля.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.60f, yellowChlorosis = 0.20f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Bipolaris_oryzae.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "rice_stem_borer_weevil",
            patternType = VisualPatternType.YELLOW_CHLOROSIS_MOSAIC,
            plantPart = partSpike(),
            visualCue = LocalizedText(
                "Çəltikdə mərkəz yarpağın quruması ('ölü ürək') və ağ boş süpürgələr.",
                "Dead central rice shoots ('deadhearts') and empty white panicles above water.",
                "Отмирание центрального листа и пустые белые метёлки у риса.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.50f, whitePowdery = 0.30f, brownDark = 0.20f),
            referenceImageUrl = commonsImage("Chilo_suppressalis_damage.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "rice_leafhopper_midge",
            patternType = VisualPatternType.WEB_STIPPLING_SUCKING,
            plantPart = partLeafBoth(),
            visualCue = LocalizedText(
                "Çəltik tarlasında dairəvi sarı-qəhvəyi 'yanıq' ocaqları və üzən cücərtidə minalar.",
                "Circular yellowing 'hopperburn' patches and mined floating seedling leaves.",
                "Очаги пожелтения и усыхания от цикадок и мины на листьях всходов риса.",
            ),
            weights = VisualFeatureWeights(yellowChlorosis = 0.55f, brownDark = 0.25f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Nilaparvata_lugens_hopperburn.jpg"),
        ),

        // NOXUD VƏ LOBYA / CHICKPEA & BEAN
        DiseaseVisualProfile(
            threatId = "legumes_ascochyta",
            patternType = VisualPatternType.CONCENTRIC_TARGET_SPOTS,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Noxud və lobya yarpaq/paxlalarında konsentrik qara nöqtəli qəhvəyi ləkələr.",
                "Brown circular lesions with concentric black pycnidia rings on pods and stems.",
                "Бурые пятна с концентрическими чёрными точками на стеблях и бобах нута/фасоли.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.60f, spotContrast = 0.25f, yellowChlorosis = 0.15f),
            referenceImageUrl = commonsImage("Ascochyta_rabiei.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "legumes_rust_powdery",
            patternType = VisualPatternType.RUST_ORANGE_PUSTULES,
            plantPart = partLeafLower(),
            visualCue = LocalizedText(
                "Yarpaq altında darçını-qonur tozlu pas pustulları və ya üstündə ağ unlu örtük.",
                "Cinnamon-brown dusty rust pustules under bean/pea leaves or powdery mildew above.",
                "Корично-бурые пустулы ржавчины снизу листа или белый мучнистый налёт.",
            ),
            weights = VisualFeatureWeights(rustOrange = 0.60f, whitePowdery = 0.20f, brownDark = 0.20f),
            referenceImageUrl = commonsImage("Uromyces_appendiculatus.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "legumes_pod_borer_bruchus",
            patternType = VisualPatternType.CHEWING_HOLES_MINES,
            plantPart = partFruit(),
            visualCue = LocalizedText(
                "Yaşıl paxlalarda iri gəmirilmiş deşiklər və ya quru toxumda yumru dənyeyən dəliyi.",
                "Large chewed holes in green pods or neat round bruchid exit holes in dry seeds.",
                "Выеденные отверстия в зелёных бобах и круглые дырочки зерновки в семенах.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.50f, spotContrast = 0.35f, yellowChlorosis = 0.15f),
            referenceImageUrl = commonsImage("Bruchus_pisorum.jpg"),
        ),
        DiseaseVisualProfile(
            threatId = "legumes_aphid_mite",
            patternType = VisualPatternType.WEB_STIPPLING_SUCKING,
            plantPart = partShoots(),
            visualCue = LocalizedText(
                "Təpə zoğlarının sıx qara lobya mənənəsi ilə örtülməsi və yarpaq büzüşməsi.",
                "Upper bean stems packed with dull black aphids and distorted yellow foliage.",
                "Верхушки побегов фасоли и нута, покрытые чёрной тлёй, и скрученные листья.",
            ),
            weights = VisualFeatureWeights(brownDark = 0.50f, yellowChlorosis = 0.30f, spotContrast = 0.20f),
            referenceImageUrl = commonsImage("Aphis_fabae.jpg"),
        ),
    ).associateBy { it.threatId }

    fun profileFor(threatId: String): DiseaseVisualProfile? = profilesByThreatId[threatId]

    fun patternLabel(pattern: VisualPatternType, language: AppLanguage): String = when (pattern) {
        VisualPatternType.DARK_NECROTIC_BLIGHT -> when (language) {
            AppLanguage.AZ -> "Tünd nekroz / Yanğın ləkəsi"
            AppLanguage.EN -> "Dark Necrotic Blight"
            AppLanguage.RU -> "Тёмный некроз / Фитофтора"
        }
        VisualPatternType.CONCENTRIC_TARGET_SPOTS -> when (language) {
            AppLanguage.AZ -> "Konsentrik halqalı / Dairəvi ləkə"
            AppLanguage.EN -> "Concentric / Target Spots"
            AppLanguage.RU -> "Концентрическая / Пятнистость"
        }
        VisualPatternType.POWDERY_WHITE_COATING -> when (language) {
            AppLanguage.AZ -> "Ağ-boz unlu toz örtüyü"
            AppLanguage.EN -> "White Powdery Coating"
            AppLanguage.RU -> "Белый мучнистый налёт"
        }
        VisualPatternType.RUST_ORANGE_PUSTULES -> when (language) {
            AppLanguage.AZ -> "Narıncı-darçını pas pustulları"
            AppLanguage.EN -> "Orange-Rust Pustules"
            AppLanguage.RU -> "Ржавчинно-оранжевые пустулы"
        }
        VisualPatternType.YELLOW_CHLOROSIS_MOSAIC -> when (language) {
            AppLanguage.AZ -> "Saralma / Xloroz / Mozaika"
            AppLanguage.EN -> "Yellow Chlorosis / Mosaic"
            AppLanguage.RU -> "Хлороз / Пожелтение / Мозаика"
        }
        VisualPatternType.ANGULAR_WATER_SOAKED -> when (language) {
            AppLanguage.AZ -> "Damararası küncşəkilli ləkə"
            AppLanguage.EN -> "Vein-Bounded Angular Spots"
            AppLanguage.RU -> "Угловатые пятна между жилками"
        }
        VisualPatternType.SCAB_CANKER_GALL -> when (language) {
            AppLanguage.AZ -> "Qabıq / Xora / Şişkinlik"
            AppLanguage.EN -> "Scab / Canker / Swollen Bud"
            AppLanguage.RU -> "Парша / Язва / Вздутие"
        }
        VisualPatternType.CHEWING_HOLES_MINES -> when (language) {
            AppLanguage.AZ -> "Gəmirilmə / Deşik / Yarpaq minası"
            AppLanguage.EN -> "Chewing Holes / Leaf Mines"
            AppLanguage.RU -> "Погрызы / Отверстия / Мины"
        }
        VisualPatternType.WEB_STIPPLING_SUCKING -> when (language) {
            AppLanguage.AZ -> "Xırda nöqtələnmə / Tor / Şirə"
            AppLanguage.EN -> "Fine Stippling / Webbing"
            AppLanguage.RU -> "Крапчатость / Паутинка / Падь"
        }
        VisualPatternType.PARASITIC_DODDER_THREADS -> when (language) {
            AppLanguage.AZ -> "Narıncı parazit sapları"
            AppLanguage.EN -> "Orange Parasitic Threads"
            AppLanguage.RU -> "Оранжевые нити паразита"
        }
    }
}
