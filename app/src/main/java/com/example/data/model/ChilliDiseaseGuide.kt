package com.example.data.model

data class DiseaseGuideEntry(
    val id: String,
    val name: String,
    val scientificName: String,
    val typeLabel: String, // "Viral", "Fungal", "Bacterial", "Pest"
    val quickSymptom: String,
    val needsPesticide: Boolean,
    val precautions: List<String>,
    val pesticides: List<PesticideRecommendation>,
    val fertilizers: List<FertilizerRecommendation>,
    val wateringAdvice: String
)

object ChilliDiseaseGuide {
    val entries = listOf(
        DiseaseGuideEntry(
            id = "leaf_curl",
            name = "Leaf Curl Virus",
            scientificName = "Chilli leaf curl virus (ChiLCV)",
            typeLabel = "Viral • Vector",
            quickSymptom = "Upward/downward leaf curling, crinkling & stunted shoots",
            needsPesticide = true,
            precautions = listOf(
                "Uproot and destroy severely curled plants early.",
                "Install 10–12 yellow sticky traps per acre for whiteflies.",
                "Control weeds around bunds that shelter insect vectors."
            ),
            pesticides = listOf(
                PesticideRecommendation("Imidacloprid 17.8% SL", "Insecticide", "0.5 ml / L water", "Every 10–12 days", "Controls whitefly vectors spreading the virus."),
                PesticideRecommendation("Neem Oil 1500 ppm", "Organic", "3 ml / L water", "Weekly preventive", "Coat underside of young leaves.")
            ),
            fertilizers = listOf(
                FertilizerRecommendation("NPK 19:19:19 + Micronutrients", "5 g / L water", "Foliar spray", "Helps healthy new flushes recover faster."),
                FertilizerRecommendation("Calcium Nitrate", "2 g / L water", "Foliar / Drip", "Strengthens cell walls on tender shoots.")
            ),
            wateringAdvice = "Keep soil evenly moist; avoid drought stress which worsens curling."
        ),
        DiseaseGuideEntry(
            id = "anthracnose",
            name = "Anthracnose",
            scientificName = "Colletotrichum capsici",
            typeLabel = "Fungal",
            quickSymptom = "Sunken dark spots on red fruits & dying branch tips",
            needsPesticide = true,
            precautions = listOf(
                "Pick and bury infected fruits away from the field.",
                "Avoid overhead sprinkler watering during fruiting.",
                "Maintain good row spacing for airflow."
            ),
            pesticides = listOf(
                PesticideRecommendation("Azoxystrobin 23% SC", "Fungicide", "1 ml / L water", "Every 10 days (2 sprays)", "Apply before rain or high dew periods."),
                PesticideRecommendation("Copper Oxychloride 50% WP", "Fungicide", "3 g / L water", "Every 12–14 days", "Rotate with Azoxystrobin to avoid resistance.")
            ),
            fertilizers = listOf(
                FertilizerRecommendation("Potassium Nitrate (13:0:45)", "5 g / L water", "Foliar spray", "Improves fruit skin firmness and resistance."),
                FertilizerRecommendation("Boron 20%", "1 g / L water", "Foliar spray", "Supports healthy flowering and pod set.")
            ),
            wateringAdvice = "Water strictly at soil level in the morning so pods stay dry."
        ),
        DiseaseGuideEntry(
            id = "powdery_mildew",
            name = "Powdery Mildew",
            scientificName = "Leveillula taurica",
            typeLabel = "Fungal",
            quickSymptom = "White powdery coating on leaf undersides & yellow top blotches",
            needsPesticide = true,
            precautions = listOf(
                "Remove heavily yellowed lower leaves for better airflow.",
                "Avoid excessive nitrogen fertilizer during humid spells.",
                "Scout undersides of older leaves every 3 days."
            ),
            pesticides = listOf(
                PesticideRecommendation("Wettable Sulphur 80% WP", "Fungicide", "3 g / L water", "Every 10 days", "Avoid spraying during peak heat >35°C."),
                PesticideRecommendation("Hexaconazole 5% EC", "Fungicide", "2 ml / L water", "Every 14 days", "Effective curative spray in moderate cases.")
            ),
            fertilizers = listOf(
                FertilizerRecommendation("SOP (0:0:50)", "5 g / L water", "Foliar / Drip", "Boosts canopy vigor without excess lush growth.")
            ),
            wateringAdvice = "Irrigate moderately early in the day; keep leaves free of evening wetness."
        ),
        DiseaseGuideEntry(
            id = "thrips_mites",
            name = "Thrips & Mites",
            scientificName = "Scirtothrips dorsalis",
            typeLabel = "Pest",
            quickSymptom = "Silvery leaf streaks, upward boat-shaped curl & bronzing",
            needsPesticide = true,
            precautions = listOf(
                "Hang blue sticky traps for thrips monitoring.",
                "Spray underneath young terminal leaves where mites hide.",
                "Rotate insecticide modes of action between sprays."
            ),
            pesticides = listOf(
                PesticideRecommendation("Fipronil 5% SC", "Insecticide", "2 ml / L water", "Every 10–12 days", "Best sprayed in the cool evening hours."),
                PesticideRecommendation("Spinosad 45% SC", "Organic / Bio", "0.3 ml / L water", "As needed", "Safe and highly effective against thrips.")
            ),
            fertilizers = listOf(
                FertilizerRecommendation("Humic Acid + Seaweed Extract", "2 ml / L water", "Foliar spray", "Relieves hot-weather feeding stress.")
            ),
            wateringAdvice = "Avoid dry soil stress during hot afternoons; steady drip reduces mite buildup."
        ),
        DiseaseGuideEntry(
            id = "bacterial_wilt",
            name = "Bacterial Wilt",
            scientificName = "Ralstonia solanacearum",
            typeLabel = "Bacterial",
            quickSymptom = "Sudden green leaf drooping without yellowing; waterlogged roots",
            needsPesticide = true,
            precautions = listOf(
                "Uproot wilted plants carefully along with root soil.",
                "Disinfect pruning tools before moving between rows.",
                "Do not let irrigation water flow from infected to healthy beds."
            ),
            pesticides = listOf(
                PesticideRecommendation("Copper Oxychloride + Streptocycline", "Bactericide", "3 g + 0.1 g / L", "Soil drench near base", "Drench 100 ml per plant around neighboring roots."),
                PesticideRecommendation("Pseudomonas fluorescens", "Bio-agent", "5 g / L water", "Root drench", "Preventive biological shield against wilt.")
            ),
            fertilizers = listOf(
                FertilizerRecommendation("Trichoderma-enriched FYM", "2 kg / 10 sq.m", "Soil application", "Improves beneficial root microbes."),
                FertilizerRecommendation("Calcium + Boron mix", "1.5 g / L", "Drip fertigation", "Supports root tissue recovery.")
            ),
            wateringAdvice = "Strictly avoid waterlogging. Raise bed drainage before watering again."
        ),
        DiseaseGuideEntry(
            id = "cercospora",
            name = "Cercospora Spot",
            scientificName = "Cercospora capsici",
            typeLabel = "Fungal",
            quickSymptom = "Circular brown 'frog-eye' leaf spots with pale gray centers",
            needsPesticide = true,
            precautions = listOf(
                "Collect and remove fallen spotted leaves below plants.",
                "Avoid dense canopy shading; prune basal shoots.",
                "Rotate chilli crops with non-solanaceous crops next season."
            ),
            pesticides = listOf(
                PesticideRecommendation("Mancozeb 75% WP", "Fungicide", "2.5 g / L water", "Every 10 days", "Broad protective spray during humid weather."),
                PesticideRecommendation("Carbendazim 50% WP", "Fungicide", "1 g / L water", "Every 14 days", "Alternate with Mancozeb for best control.")
            ),
            fertilizers = listOf(
                FertilizerRecommendation("NPK 19:19:19", "4 g / L water", "Foliar spray", "Rebuilds healthy green leaf area.")
            ),
            wateringAdvice = "Use drip irrigation to keep soil moisture steady and foliage dry."
        )
    )
}
