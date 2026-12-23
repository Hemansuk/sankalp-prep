package com.example.data

object ExamToolkitData {

    val syllabusByExam: Map<String, List<SyllabusSection>> = mapOf(
        "UPSC CSE" to listOf(
            SyllabusSection(
                "Polity & Governance",
                listOf(
                    "Preamble & Basic Structure Doctrine",
                    "Fundamental Rights, DPSP & Duties",
                    "Parliament, Money Bills & Committees",
                    "Supreme Court, High Courts & Judicial Review",
                    "Federalism, Centre-State & Finance Commission",
                    "Panchayati Raj (73rd) & Municipalities (74th)",
                    "Constitutional Bodies (ECI, CAG, UPSC)"
                )
            ),
            SyllabusSection(
                "History & Art",
                listOf(
                    "Indus Valley, Vedic & Mauryan Period",
                    "Gupta Age, Temple Architecture & Bhakti",
                    "1857 Revolt & Socio-Religious Reforms",
                    "Gandhian Era (1915–1947) & Constitutional Acts"
                )
            ),
            SyllabusSection(
                "Economy & Environment",
                listOf(
                    "RBI Monetary Policy, Inflation & Banking",
                    "Union Budget, Fiscal Deficit & Taxation",
                    "National Parks, Ramsar Sites & COP Summits",
                    "Biodiversity Act, EIA & Climate Schemes"
                )
            ),
            SyllabusSection(
                "Geography & Science",
                listOf(
                    "Indian Monsoon, Rivers & Himalayan Passes",
                    "ISRO Missions, Biotech & Defence Tech",
                    "Current Affairs & PIB Monthly Compilations"
                )
            )
        ),
        "SSC CGL" to listOf(
            SyllabusSection(
                "Quantitative Aptitude",
                listOf(
                    "Number System, HCF/LCM & Divisibility",
                    "Percentages, Profit/Loss & Discount",
                    "Ratio, Proportion, Mixture & Alligation",
                    "Time & Work, Pipes & Cisterns",
                    "Time, Speed, Distance, Boats & Streams",
                    "Simple & Compound Interest Shortcuts",
                    "Algebra, Trigonometry & Geometry Theorems",
                    "Mensuration 2D/3D & Data Interpretation"
                )
            ),
            SyllabusSection(
                "General Intelligence & Reasoning",
                listOf(
                    "Coding-Decoding & Letter Series",
                    "Analogy, Classification & Missing Numbers",
                    "Syllogism, Blood Relations & Direction",
                    "Mirror/Water Images & Paper Folding"
                )
            ),
            SyllabusSection(
                "General Awareness & English",
                listOf(
                    "Polity Articles, Amendments & Schedules",
                    "Static GK (Dances, Awards, Books, Days)",
                    "Vocabulary, Idioms, One-Word & Cloze Test",
                    "Grammar Error Spotting & Active/Passive"
                )
            )
        ),
        "SSC CHSL" to listOf(
            SyllabusSection(
                "Core Sections",
                listOf(
                    "Arithmetic Core (%, Ratio, SI/CI, Average)",
                    "Reasoning Speed Drills (Series & Coding)",
                    "English Comprehension & Sentence Improvement",
                    "Static GK & Current Affairs (Last 6 Months)",
                    "Basic Computer & Typing Speed Practice"
                )
            )
        ),
        "RRB NTPC" to listOf(
            SyllabusSection(
                "Mathematics & Reasoning",
                listOf(
                    "BODMAS, Decimals, Fractions & LCM",
                    "Profit/Loss, Ratio, Time & Work",
                    "Elementary Algebra & Geometry Basics",
                    "Puzzles, Coding, Venn Diagrams & Seating"
                )
            ),
            SyllabusSection(
                "General Science & Railway GK",
                listOf(
                    "Physics (Optics, Electricity, Motion Laws)",
                    "Chemistry (Periodic Table, Acids/Bases, Metals)",
                    "Biology (Vitamins, Diseases, Cell & Human Body)",
                    "ISRO, Indian Geography & Railway Zones/Bridges"
                )
            )
        ),
        "RRB Group D" to listOf(
            SyllabusSection(
                "CBT-1 Essentials",
                listOf(
                    "NCERT Class 10 Physics & Numericals",
                    "Chemical Reactions & Everyday Chemistry",
                    "Human Systems, Nutrition & Genetics",
                    "Basic Arithmetic & Speed Reasoning",
                    "Current Affairs, Sports & Awards"
                )
            )
        ),
        "IBPS PO" to listOf(
            SyllabusSection(
                "Quant, Reasoning & Banking",
                listOf(
                    "Data Interpretation (Bar, Pie, Caselet)",
                    "Approximation, Number Series & Quadratics",
                    "Floor/Box Puzzles & Seating Arrangement",
                    "RBI Circulars, Monetary Policy & NPA Norms",
                    "Financial Awareness & Descriptive Essay/Letter"
                )
            )
        )
    )

    val cheatSheets: List<CheatSheetCategory> = listOf(
        CheatSheetCategory(
            id = "cs_polity",
            title = "Constitution Articles & Amendments",
            subtitle = "Most-repeated Polity anchors across 30 years of exams",
            examTag = "UPSC • SSC • RRB",
            entries = listOf(
                "Art. 14 / 15 / 17" to "Equality before law / Prohibition of discrimination / Abolition of Untouchability",
                "Art. 19(1)(a) & 21" to "Speech & Expression / Life, Personal Liberty & Privacy (Puttaswamy 2017)",
                "Art. 21A" to "Free & compulsory elementary education (86th Amendment, 2002)",
                "Art. 32 / 226" to "Constitutional Remedies & Writs — SC (Art. 32) / HC (Art. 226, wider)",
                "Art. 40 / 44 / 51A" to "Village Panchayats / Uniform Civil Code / Fundamental Duties",
                "Art. 108 / 110" to "Joint Sitting of Parliament / Money Bill (14-day RS limit)",
                "Art. 279A / 280" to "GST Council / Finance Commission (16th chaired by Dr. Arvind Panagariya)",
                "Art. 352 / 356 / 360" to "National Emergency / President's Rule / Financial Emergency",
                "42nd Amendment (1976)" to "Added Socialist, Secular, Integrity & Fundamental Duties ('Mini Constitution')",
                "44th Amendment (1978)" to "Moved Right to Property to Art. 300A; shielded Art. 20 & 21",
                "52nd Amendment (1985)" to "10th Schedule — Anti-Defection Law",
                "73rd / 74th (1992)" to "11th Schedule Panchayats (29 subjects) / 12th Schedule Municipalities",
                "101st / 103rd / 106th" to "GST (2016) / 10% EWS (2019) / 33% Women's Reservation (2023)"
            )
        ),
        CheatSheetCategory(
            id = "cs_quant",
            title = "Quant & Arithmetic Speed Formulas",
            subtitle = "Zero-time shortcuts for SSC CGL, CHSL, RRB & IBPS",
            examTag = "SSC • RRB • IBPS",
            entries = listOf(
                "Fractions ↔ %" to "1/3=33.33% • 1/6=16.67% • 1/7=14.28% • 1/8=12.5% • 1/9=11.11% • 1/12=8.33%",
                "Successive Change" to "Net % = x + y + (xy / 100). Equal +r% and -r% always gives r²/100 % LOSS.",
                "Equivalent Discount" to "Two discounts a% & b% = a + b − (ab / 100).",
                "Time & Work (LCM)" to "Total Work = LCM of days. Efficiency = Total Work / Individual Days.",
                "Average Speed" to "Equal distances at x & y km/h → Avg Speed = 2xy / (x + y).",
                "CI vs SI (2 yrs)" to "Difference = P × (R / 100)².",
                "CI vs SI (3 yrs)" to "Difference = P × (R / 100)² × (3 + R/100).",
                "Trig Identity Core" to "sin²θ + cos²θ = 1 • sec²θ − tan²θ = 1 • cosec²θ − cot²θ = 1",
                "Sum of First n" to "Natural: n(n+1)/2 • Squares: n(n+1)(2n+1)/6 • Cubes: [n(n+1)/2]²",
                "Algebra Quick" to "If x + 1/x = k → x² + 1/x² = k² − 2 • x³ + 1/x³ = k³ − 3k"
            )
        ),
        CheatSheetCategory(
            id = "cs_history",
            title = "Modern India Timeline (1857–1947)",
            subtitle = "High-frequency chronological sequence for Prelims & Tier-1",
            examTag = "UPSC • SSC",
            entries = listOf(
                "1857" to "First War of Independence — Meerut, Delhi, Kanpur, Jhansi, Lucknow",
                "1885" to "Indian National Congress founded in Bombay (A.O. Hume, W.C. Bonnerjee)",
                "1905 / 1907" to "Partition of Bengal & Swadeshi / Surat Split (Moderates vs Extremists)",
                "1909 / 1919" to "Morley-Minto Reforms / Montagu-Chelmsford, Rowlatt & Jallianwala Bagh",
                "1920 / 1922" to "Non-Cooperation Movement / Chauri Chaura withdrawal",
                "1928 / 1930" to "Simon Commission & Nehru Report / Dandi Salt March & Civil Disobedience",
                "1931 / 1932" to "Gandhi-Irwin Pact & Karachi Session / Poona Pact (Gandhi & Ambedkar)",
                "1935" to "Government of India Act — Provincial Autonomy & Federal Court",
                "1942" to "Cripps Mission & Quit India Movement ('Do or Die')",
                "1946 / 1947" to "Cabinet Mission Plan / Indian Independence Act & Partition"
            )
        ),
        CheatSheetCategory(
            id = "cs_geography",
            title = "India Rivers, Passes & Parks",
            subtitle = "Must-know static geography anchors for SSC & Railways",
            examTag = "SSC • RRB • UPSC",
            entries = listOf(
                "Tropic of Cancer" to "8 States (W→E): Gujarat, Rajasthan, MP, Chhattisgarh, Jharkhand, WB, Tripura, Mizoram",
                "Rift Valley Rivers" to "Narmada & Tapi flow WEST into Arabian Sea (form estuaries, not deltas)",
                "Zoji La / Banihal" to "Jammu & Kashmir & Ladakh (Srinagar–Leh / Jammu–Srinagar)",
                "Nathu La / Jelep La" to "Sikkim (connects India with Tibet region)",
                "Shipki La / Rohtang" to "Himachal Pradesh (Sutlej enters India near Shipki La)",
                "Bomdi La / Diphu" to "Arunachal Pradesh (Eastern Himalayas)",
                "Keibul Lamjao" to "Manipur (Loktak Lake) — world's only floating National Park",
                "Kaziranga / Gir" to "Assam (One-horned Rhino) / Gujarat (Asiatic Lion)",
                "Chenab Rail Bridge" to "359 m above Chenab River (Reasi, J&K — USBRL link)"
            )
        ),
        CheatSheetCategory(
            id = "cs_science",
            title = "General Science & SI Units",
            subtitle = "Vitamins, chemical names, laws & space missions",
            examTag = "RRB • SSC",
            entries = listOf(
                "SI Units" to "Force: Newton • Power: Watt • Pressure: Pascal • Frequency: Hertz • Energy: Joule",
                "Vitamins" to "A: Retinol (Night blindness) • B1: Thiamine • C: Ascorbic acid (Scurvy) • D: Calciferol (Rickets) • K: Clotting",
                "pH Values" to "Gastric juice ~1.2 • Lemon ~2.2 • Pure Water 7.0 • Human Blood ~7.4 • Milk of Magnesia ~10",
                "ISRO Launchers" to "Chandrayaan-1: PSLV-C11 • Chandrayaan-3: LVM3-M4 (23 Aug = Space Day) • Aditya-L1: PSLV-C57",
                "Mirror/Lens Sign" to "Concave mirror: shaving, headlights • Convex mirror: rear-view (wider erect view)"
            )
        )
    )

    val mainsPrompts: List<MainsPrompt> = listOf(
        MainsPrompt(
            id = "mp_dpi",
            exam = "UPSC CSE",
            paper = "GS Paper III • Economy",
            prompt = "Examine how India's Digital Public Infrastructure (DPI) — Aadhaar, UPI, and ONDC — has reshaped financial inclusion and governance delivery.",
            wordLimit = 150,
            keyAngles = "JAM Trinity, Direct Benefit Transfer savings, global DPI diplomacy, privacy & digital divide challenges."
        ),
        MainsPrompt(
            id = "mp_federal",
            exam = "UPSC CSE",
            paper = "GS Paper II • Polity",
            prompt = "Discuss the constitutional significance of cooperative and fiscal federalism in India with reference to the GST Council and 16th Finance Commission.",
            wordLimit = 150,
            keyAngles = "Art. 279A consensus, Art. 280 devolution criteria, vertical/horizontal imbalances, recent Supreme Court rulings."
        ),
        MainsPrompt(
            id = "mp_ai_jobs",
            exam = "IBPS PO",
            paper = "Descriptive Essay",
            prompt = "Artificial Intelligence in Indian Banking: Balancing hyper-personalized customer service with cybersecurity and employment transitions.",
            wordLimit = 200,
            keyAngles = "Fraud detection, credit scoring, vernacular chatbots, RBI governance, reskilling workforce."
        ),
        MainsPrompt(
            id = "mp_climate",
            exam = "SSC CGL",
            paper = "Essay & Comprehension",
            prompt = "India's Panchamrit climate commitments and green hydrogen push: Opportunities and bottlenecks for a developing economy.",
            wordLimit = 150,
            keyAngles = "500 GW non-fossil target 2030, Net Zero 2070, Solar Alliance, coal transition & green financing."
        )
    )

    val dailyHabits: List<DailyHabitDef> = listOf(
        DailyHabitDef("hab_news", "Read Indian News & AI Quiz", "Scan The Hindu / Express headlines & solve 3 MCQs", "20 min"),
        DailyHabitDef("hab_pyq", "Solve 20 PYQs (1995–2025)", "Practice mixed or target-exam previous questions", "30 min"),
        DailyHabitDef("hab_math", "1 Speed Math / Reasoning Sprint", "Keep calculation accuracy sharp under time pressure", "15 min"),
        DailyHabitDef("hab_rev", "Revise Flashcards & Cheat Sheets", "Active recall of Articles, formulas & weak topics", "20 min"),
        DailyHabitDef("hab_notes", "Update Mistake Vault / Notes", "Log 3 lessons learned from today's wrong answers", "15 min")
    )

    val examCountdowns: List<ExamCountdownItem> = listOf(
        ExamCountdownItem("UPSC CSE", "Prelims (Target Window)", 2027, 5, 30, "GS Paper I & CSAT • Negative 1/3rd"),
        ExamCountdownItem("SSC CGL", "Tier-I CBT (Target Window)", 2027, 8, 15, "100 Qs • 60 Min • +2 / −0.50"),
        ExamCountdownItem("SSC CHSL", "Tier-I CBT (Target Window)", 2027, 6, 20, "100 Qs • 60 Min • +2 / −0.50"),
        ExamCountdownItem("RRB NTPC", "CBT-1 (Target Window)", 2027, 4, 28, "100 Qs • 90 Min • +1 / −0.33"),
        ExamCountdownItem("RRB Group D", "CBT (Target Window)", 2027, 7, 10, "100 Qs • 90 Min • Science Heavy"),
        ExamCountdownItem("IBPS PO", "Prelims (Target Window)", 2027, 10, 18, "100 Qs • Sectional Timers")
    )

    val cutoffBands: List<ExamCutoffBand> = listOf(
        ExamCutoffBand("UPSC CSE", maxMarks = 200, penaltyPerWrong = 0.66, urCutoff = 92.0, obcCutoff = 89.0, ewsCutoff = 85.0, scCutoff = 76.0, stCutoff = 70.0),
        ExamCutoffBand("SSC CGL", maxMarks = 200, penaltyPerWrong = 0.50, urCutoff = 148.0, obcCutoff = 140.0, ewsCutoff = 138.0, scCutoff = 124.0, stCutoff = 114.0),
        ExamCutoffBand("SSC CHSL", maxMarks = 200, penaltyPerWrong = 0.50, urCutoff = 152.0, obcCutoff = 146.0, ewsCutoff = 142.0, scCutoff = 130.0, stCutoff = 118.0),
        ExamCutoffBand("RRB NTPC", maxMarks = 100, penaltyPerWrong = 0.33, urCutoff = 74.0, obcCutoff = 69.0, ewsCutoff = 66.0, scCutoff = 60.0, stCutoff = 54.0),
        ExamCutoffBand("RRB Group D", maxMarks = 100, penaltyPerWrong = 0.33, urCutoff = 68.0, obcCutoff = 63.0, ewsCutoff = 60.0, scCutoff = 56.0, stCutoff = 50.0),
        ExamCutoffBand("IBPS PO", maxMarks = 100, penaltyPerWrong = 0.25, urCutoff = 56.0, obcCutoff = 54.0, ewsCutoff = 53.0, scCutoff = 48.0, stCutoff = 43.0)
    )

    val rankLadder: List<RankTier> = listOf(
        RankTier("Foundation Aspirant", 0L, "Tier 1"),
        RankTier("Bronze Scholar", 150L, "Tier 2"),
        RankTier("Consistent Warrior", 400L, "Tier 3"),
        RankTier("Prelims Ready", 800L, "Tier 4"),
        RankTier("Officer Track", 1500L, "Tier 5"),
        RankTier("All-India Topper Tier", 3000L, "Elite")
    )

    fun currentRank(xp: Long): Pair<RankTier, RankTier?> {
        var current = rankLadder.first()
        var next: RankTier? = null
        for (i in rankLadder.indices) {
            if (xp >= rankLadder[i].minXp) {
                current = rankLadder[i]
                next = rankLadder.getOrNull(i + 1)
            }
        }
        return current to next
    }
}
