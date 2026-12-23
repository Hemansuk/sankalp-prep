package com.example.data

object PyqArchiveData {

    val allQuestions: List<ExamQuestion> = listOf(
        // === 1995–2004 ERA ===
        ExamQuestion(
            id = "pyq_1995_pol_01",
            year = 1995,
            exam = "UPSC CSE",
            subject = "Polity & Constitution",
            topic = "Constitutional Schedules",
            difficulty = "Medium",
            questionText = "Which Schedule of the Constitution of India contains provisions regarding Anti-Defection?",
            options = listOf("Eighth Schedule", "Ninth Schedule", "Tenth Schedule", "Eleventh Schedule"),
            correctIndex = 2,
            explanation = "The Tenth Schedule was inserted by the 52nd Constitutional Amendment Act, 1985 to curb political defections. It empowers the Presiding Officer (Speaker/Chairman) to decide disqualification petitions, subject to judicial review as held in Kihoto Hollohan (1992).",
            conceptTag = "Anti-Defection Law",
            staticReference = "UPSC Prelims 1995 • 52nd Amendment"
        ),
        ExamQuestion(
            id = "pyq_1996_his_01",
            year = 1996,
            exam = "UPSC CSE",
            subject = "History & Culture",
            topic = "Ancient India",
            difficulty = "Medium",
            questionText = "Who among the following deciphered the Brahmi script used in Ashokan inscriptions for the first time?",
            options = listOf("Alexander Cunningham", "James Prinsep", "Max Muller", "John Marshall"),
            correctIndex = 1,
            explanation = "James Prinsep, an officer in the mint of the East India Company, deciphered Brahmi and Kharosthi scripts in 1837. He identified the king referred to as 'Piyadassi' in the edicts as Emperor Ashoka.",
            conceptTag = "Mauryan Epigraphy",
            staticReference = "UPSC Prelims 1996 • Ashokan Edicts"
        ),
        ExamQuestion(
            id = "pyq_1997_geo_01",
            year = 1997,
            exam = "UPSC CSE",
            subject = "Geography",
            topic = "Indian Rivers",
            difficulty = "Easy",
            questionText = "Which one of the following rivers flows through a rift valley in India?",
            options = listOf("Krishna", "Narmada", "Cauvery", "Mahanadi"),
            correctIndex = 1,
            explanation = "The Narmada (along with Tapi and Damodar) flows westward through a structural rift valley between the Vindhya and Satpura ranges before forming an estuary in the Arabian Sea.",
            conceptTag = "Peninsular Drainage",
            staticReference = "UPSC Prelims 1997 • Rift Valley"
        ),
        ExamQuestion(
            id = "pyq_1998_eco_01",
            year = 1998,
            exam = "UPSC CSE",
            subject = "Indian Economy",
            topic = "Five-Year Plans",
            difficulty = "Medium",
            questionText = "The famous Mahalanobis Model of growth was the foundation of which Five-Year Plan of India?",
            options = listOf("First Five-Year Plan", "Second Five-Year Plan", "Third Five-Year Plan", "Fourth Five-Year Plan"),
            correctIndex = 1,
            explanation = "Designed by statistician P.C. Mahalanobis, the Second Five-Year Plan (1956–61) emphasized rapid industrialization through heavy and capital-goods industries in the public sector.",
            conceptTag = "Planning History",
            staticReference = "UPSC Prelims 1998 • 2nd FYP"
        ),
        ExamQuestion(
            id = "pyq_1999_sci_01",
            year = 1999,
            exam = "SSC CGL",
            subject = "General Science",
            topic = "Vitamins & Nutrition",
            difficulty = "Easy",
            questionText = "Which vitamin is essential for normal blood clotting in humans?",
            options = listOf("Vitamin A", "Vitamin C", "Vitamin D", "Vitamin K"),
            correctIndex = 3,
            explanation = "Vitamin K (phylloquinone) is required by the liver to synthesize prothrombin and several other clotting factors. Its deficiency leads to delayed coagulation and excessive bleeding.",
            conceptTag = "Human Physiology",
            staticReference = "SSC CGL 1999 • Biology"
        ),
        ExamQuestion(
            id = "pyq_2000_pol_01",
            year = 2000,
            exam = "SSC CGL",
            subject = "Polity & Constitution",
            topic = "Fundamental Rights",
            difficulty = "Easy",
            questionText = "Which Article of the Indian Constitution was described by Dr. B.R. Ambedkar as the 'Heart and Soul' of the Constitution?",
            options = listOf("Article 14", "Article 19", "Article 21", "Article 32"),
            correctIndex = 3,
            explanation = "Article 32 guarantees the Right to Constitutional Remedies, enabling citizens to move the Supreme Court directly for enforcement of Fundamental Rights through five writs: Habeas Corpus, Mandamus, Prohibition, Certiorari, and Quo Warranto.",
            conceptTag = "Writ Jurisdiction",
            staticReference = "SSC CGL 2000 • Part III"
        ),
        ExamQuestion(
            id = "pyq_2001_his_01",
            year = 2001,
            exam = "RRB NTPC",
            subject = "History & Culture",
            topic = "Modern Freedom Struggle",
            difficulty = "Easy",
            questionText = "The Quit India Resolution was passed by the All India Congress Committee on 8 August 1942 at which session?",
            options = listOf("Calcutta", "Bombay", "Lahore", "Tripuri"),
            correctIndex = 1,
            explanation = "At the Gowalia Tank Maidan in Bombay (now Mumbai), Mahatma Gandhi launched the Quit India Movement and gave the iconic call 'Do or Die' on 8 August 1942.",
            conceptTag = "Quit India 1942",
            staticReference = "RRB 2001 • Modern History"
        ),
        ExamQuestion(
            id = "pyq_2002_geo_01",
            year = 2002,
            exam = "SSC CGL",
            subject = "Geography",
            topic = "Latitude & Longitude",
            difficulty = "Easy",
            questionText = "The Tropic of Cancer passes through how many Indian states?",
            options = listOf("6", "7", "8", "9"),
            correctIndex = 2,
            explanation = "The Tropic of Cancer (23.5° N) passes through 8 Indian states: Gujarat, Rajasthan, Madhya Pradesh, Chhattisgarh, Jharkhand, West Bengal, Tripura, and Mizoram.",
            conceptTag = "Indian Extent",
            staticReference = "SSC CGL 2002 • Static GK"
        ),
        ExamQuestion(
            id = "pyq_2003_sci_01",
            year = 2003,
            exam = "RRB Group D",
            subject = "General Science",
            topic = "Optics & Light",
            difficulty = "Easy",
            questionText = "Why does the sky appear blue during a clear day?",
            options = listOf("Refraction of sunlight", "Dispersion by clouds", "Rayleigh scattering of shorter wavelengths", "Total internal reflection"),
            correctIndex = 2,
            explanation = "Fine atmospheric molecules scatter shorter wavelengths (blue/violet) far more strongly than longer wavelengths (red), an effect described by Rayleigh scattering.",
            conceptTag = "Light Scattering",
            staticReference = "RRB 2003 • Physics"
        ),
        ExamQuestion(
            id = "pyq_2004_eco_01",
            year = 2004,
            exam = "IBPS PO",
            subject = "Indian Economy",
            topic = "Central Banking",
            difficulty = "Medium",
            questionText = "Which rate is charged by the Reserve Bank of India when commercial banks borrow overnight funds against government securities?",
            options = listOf("Reverse Repo Rate", "Repo Rate", "Cash Reserve Ratio", "Base Rate"),
            correctIndex = 1,
            explanation = "Repo Rate (Repurchase Option Rate) is the key policy rate at which RBI lends short-term liquidity to commercial banks against eligible government securities to manage inflation and growth.",
            conceptTag = "Monetary Policy",
            staticReference = "IBPS 2004 • Banking"
        ),

        // === 2005–2014 ERA ===
        ExamQuestion(
            id = "pyq_2005_pol_01",
            year = 2005,
            exam = "UPSC CSE",
            subject = "Polity & Constitution",
            topic = "Statutory Rights",
            difficulty = "Medium",
            questionText = "The Right to Information (RTI) Act, 2005 derives its constitutional backing primarily from which Fundamental Right?",
            options = listOf("Article 15", "Article 19(1)(a)", "Article 23", "Article 25"),
            correctIndex = 1,
            explanation = "The Supreme Court held in Raj Narain v. State of UP (1975) that the right to know is implicit in Freedom of Speech and Expression under Article 19(1)(a). The RTI Act, 2005 operationalized it statutorily.",
            conceptTag = "RTI & Transparency",
            staticReference = "UPSC Prelims 2005 • Governance"
        ),
        ExamQuestion(
            id = "pyq_2006_his_01",
            year = 2006,
            exam = "SSC CGL",
            subject = "History & Culture",
            topic = "Medieval Architecture",
            difficulty = "Easy",
            questionText = "Which Mughal emperor shifted his imperial capital from Agra to Fatehpur Sikri and later built the Buland Darwaza?",
            options = listOf("Humayun", "Akbar", "Jahangir", "Shah Jahan"),
            correctIndex = 1,
            explanation = "Emperor Akbar built Fatehpur Sikri in honor of Sufi saint Salim Chishti and erected the towering Buland Darwaza in 1575 to commemorate his victory over Gujarat.",
            conceptTag = "Mughal Empire",
            staticReference = "SSC CGL 2006 • Medieval India"
        ),
        ExamQuestion(
            id = "pyq_2007_geo_01",
            year = 2007,
            exam = "UPSC CSE",
            subject = "Geography",
            topic = "National Parks & Ecology",
            difficulty = "Medium",
            questionText = "Which National Park in India is famous as the sole natural habitat of the Sangai (brow-antlered) deer?",
            options = listOf("Kaziranga", "Keibul Lamjao", "Namdapha", "Dachigam"),
            correctIndex = 1,
            explanation = "Keibul Lamjao National Park in Manipur is the world's only floating national park, resting on phumdis (floating biomass) over Loktak Lake, and shelters the endangered Sangai deer.",
            conceptTag = "Biodiversity Hotspots",
            staticReference = "UPSC Prelims 2007 • Environment"
        ),
        ExamQuestion(
            id = "pyq_2008_sci_01",
            year = 2008,
            exam = "SSC CHSL",
            subject = "General Science",
            topic = "Space & ISRO",
            difficulty = "Easy",
            questionText = "From which launch vehicle was India's first lunar probe, Chandrayaan-1, launched in October 2008?",
            options = listOf("GSLV Mk-II", "PSLV-C11", "SLV-3", "LVM3"),
            correctIndex = 1,
            explanation = "Chandrayaan-1 was launched aboard PSLV-C11 from Sriharikota on 22 October 2008. Its Moon Impact Probe famously confirmed the presence of water molecules on the lunar surface.",
            conceptTag = "ISRO Missions",
            staticReference = "SSC CHSL 2008 • Space"
        ),
        ExamQuestion(
            id = "pyq_2009_eco_01",
            year = 2009,
            exam = "UPSC CSE",
            subject = "Indian Economy",
            topic = "Financial Inclusion",
            difficulty = "Medium",
            questionText = "What does the term 'Fiscal Deficit' in the Union Budget represent?",
            options = listOf(
                "Revenue expenditure minus revenue receipts",
                "Total expenditure minus total receipts excluding borrowings",
                "Fiscal deficit minus interest payments",
                "Capital expenditure minus disinvestment"
            ),
            correctIndex = 1,
            explanation = "Fiscal Deficit equals Total Expenditure minus Total Receipts excluding borrowings — meaning it directly indicates the total borrowing requirement of the government in a financial year.",
            conceptTag = "Union Budget",
            staticReference = "UPSC Prelims 2009 • Macroeconomics"
        ),
        ExamQuestion(
            id = "pyq_2010_qnt_01",
            year = 2010,
            exam = "SSC CGL",
            subject = "Quant & Aptitude",
            topic = "Percentages & Profit",
            difficulty = "Easy",
            questionText = "If a shopkeeper increases the price of an item by 25% and then offers a discount of 20%, what is the net percentage change in price?",
            options = listOf("5% gain", "5% loss", "No profit, no loss", "2% loss"),
            correctIndex = 2,
            explanation = "Using successive percentage formula: +25 - 20 + (25 × -20)/100 = +5 - 5 = 0%. Starting from ₹100 → ₹125 → 20% off ₹125 is ₹25 → final price ₹100.",
            conceptTag = "Successive Change",
            staticReference = "SSC CGL Tier-1 2010 • Arithmetic"
        ),
        ExamQuestion(
            id = "pyq_2011_pol_01",
            year = 2011,
            exam = "UPSC CSE",
            subject = "Polity & Constitution",
            topic = "Panchayati Raj",
            difficulty = "Medium",
            questionText = "Which Constitutional Amendment gave constitutional status to Panchayati Raj Institutions across India?",
            options = listOf("42nd Amendment", "61st Amendment", "73rd Amendment", "74th Amendment"),
            correctIndex = 2,
            explanation = "The 73rd Amendment Act, 1992 added Part IX and the Eleventh Schedule (29 subjects), establishing a three-tier Panchayati Raj structure with mandatory elections every five years.",
            conceptTag = "Local Self-Government",
            staticReference = "UPSC Prelims 2011 • Part IX"
        ),
        ExamQuestion(
            id = "pyq_2012_rsn_01",
            year = 2012,
            exam = "RRB NTPC",
            subject = "Reasoning",
            topic = "Number Series",
            difficulty = "Easy",
            questionText = "Find the next number in the series: 2, 6, 12, 20, 30, ?",
            options = listOf("38", "40", "42", "44"),
            correctIndex = 2,
            explanation = "Each term equals n(n+1): 1×2=2, 2×3=6, 3×4=12, 4×5=20, 5×6=30. Thus the 6th term is 6×7 = 42. Differences also increase by 2 (+4, +6, +8, +10, +12).",
            conceptTag = "Series Patterns",
            staticReference = "RRB NTPC 2012 • Reasoning"
        ),
        ExamQuestion(
            id = "pyq_2013_pol_01",
            year = 2013,
            exam = "UPSC CSE",
            subject = "Polity & Constitution",
            topic = "Parliamentary Procedures",
            difficulty = "Hard",
            questionText = "In the Parliament of India, a Money Bill can ONLY be introduced in the Lok Sabha after whose prior recommendation?",
            options = listOf("Speaker of Lok Sabha", "Prime Minister", "President of India", "Finance Minister"),
            correctIndex = 2,
            explanation = "Under Article 117(1) and Article 110, a Money Bill requires the prior recommendation of the President and can be introduced solely in the Lok Sabha. The Rajya Sabha can retain it for at most 14 days.",
            conceptTag = "Article 110 Money Bill",
            staticReference = "UPSC Prelims 2013 • Parliament"
        ),
        ExamQuestion(
            id = "pyq_2014_sci_01",
            year = 2014,
            exam = "SSC CGL",
            subject = "General Science",
            topic = "Chemistry in Daily Life",
            difficulty = "Easy",
            questionText = "Which gas is primarily responsible for the 'greenhouse effect' and also acts as the main cause of ocean acidification?",
            options = listOf("Nitrogen", "Oxygen", "Carbon Dioxide", "Argon"),
            correctIndex = 2,
            explanation = "Carbon dioxide (CO2) traps outgoing infrared radiation in the atmosphere and dissolves in seawater to form carbonic acid (H2CO3), lowering ocean pH and threatening coral ecosystems.",
            conceptTag = "Climate Chemistry",
            staticReference = "SSC CGL 2014 • Environment"
        ),

        // === 2015–2025 ERA ===
        ExamQuestion(
            id = "pyq_2015_eco_01",
            year = 2015,
            exam = "UPSC CSE",
            subject = "Indian Economy",
            topic = "Planning & NITI Aayog",
            difficulty = "Easy",
            questionText = "Which institution replaced the Planning Commission of India on 1 January 2015 to promote cooperative federalism?",
            options = listOf("Finance Commission", "NITI Aayog", "National Development Council", "Monetary Policy Committee"),
            correctIndex = 1,
            explanation = "NITI Aayog (National Institution for Transforming India) replaced the Planning Commission via an executive resolution, serving as a policy think tank emphasizing a bottom-up cooperative federalism model.",
            conceptTag = "Cooperative Federalism",
            staticReference = "UPSC Prelims 2015 • Economy"
        ),
        ExamQuestion(
            id = "pyq_2016_eco_01",
            year = 2016,
            exam = "IBPS PO",
            subject = "Indian Economy",
            topic = "Inflation Targeting",
            difficulty = "Medium",
            questionText = "Under India's flexible inflation targeting framework, the Monetary Policy Committee (MPC) has how many total members?",
            options = listOf("4 members", "5 members", "6 members", "8 members"),
            correctIndex = 2,
            explanation = "Constituted under the amended RBI Act, 1934 (Section 45ZB), the MPC comprises 6 members: 3 from the RBI (including the Governor as ex-officio Chairperson) and 3 external members appointed by the Government.",
            conceptTag = "RBI MPC Structure",
            staticReference = "IBPS PO 2016 • Monetary Policy"
        ),
        ExamQuestion(
            id = "pyq_2017_pol_01",
            year = 2017,
            exam = "SSC CGL",
            subject = "Polity & Constitution",
            topic = "Taxation Reforms",
            difficulty = "Easy",
            questionText = "Which Constitutional Amendment Act paved the way for the Goods and Services Tax (GST) in India?",
            options = listOf("99th Amendment", "100th Amendment", "101st Amendment", "102nd Amendment"),
            correctIndex = 2,
            explanation = "The 101st Constitutional Amendment Act, 2016 introduced GST (implemented from 1 July 2017) and established the GST Council under Article 279A chaired by the Union Finance Minister.",
            conceptTag = "GST Council Art 279A",
            staticReference = "SSC CGL 2017 • Amendments"
        ),
        ExamQuestion(
            id = "pyq_2018_pol_01",
            year = 2018,
            exam = "UPSC CSE",
            subject = "Polity & Constitution",
            topic = "Landmark Judgments",
            difficulty = "Medium",
            questionText = "In the Puttaswamy judgment (2017), the Supreme Court declared 'Right to Privacy' to be an intrinsic part of which Article?",
            options = listOf("Article 14", "Article 19", "Article 21", "Article 29"),
            correctIndex = 2,
            explanation = "A 9-judge Constitution Bench in Justice K.S. Puttaswamy v. Union of India unanimously held that the Right to Privacy is a Fundamental Right protected under Article 21 (Life and Personal Liberty).",
            conceptTag = "Right to Privacy",
            staticReference = "UPSC Prelims 2018 • Judiciary"
        ),
        ExamQuestion(
            id = "pyq_2019_his_01",
            year = 2019,
            exam = "RRB NTPC",
            subject = "History & Culture",
            topic = "Classical Dances",
            difficulty = "Easy",
            questionText = "Sattriya, recognized as one of the eight classical dances of India, originated in which state?",
            options = listOf("Manipur", "Odisha", "Assam", "Kerala"),
            correctIndex = 2,
            explanation = "Sattriya was introduced in the 15th century by the Vaishnava saint and reformer Srimanta Sankardev in the monasteries (Satras) of Assam and received classical status from Sangeet Natak Akademi in 2000.",
            conceptTag = "Art & Culture",
            staticReference = "RRB NTPC 2019 • Culture"
        ),
        ExamQuestion(
            id = "pyq_2020_geo_01",
            year = 2020,
            exam = "UPSC CSE",
            subject = "Geography",
            topic = "Mountain Passes",
            difficulty = "Medium",
            questionText = "Which strategic mountain pass connects Leh in Ladakh with Srinagar in the Kashmir Valley?",
            options = listOf("Nathu La", "Zoji La", "Rohtang Pass", "Shipki La"),
            correctIndex = 1,
            explanation = "Zoji La lies in the Greater Himalayas on NH-1 connecting Srinagar and Leh. Nathu La is in Sikkim, Rohtang connects Kullu to Lahaul-Spiti, and Shipki La lies in Himachal Pradesh.",
            conceptTag = "Himalayan Passes",
            staticReference = "UPSC Prelims 2020 • Geography"
        ),
        ExamQuestion(
            id = "pyq_2021_qnt_01",
            year = 2021,
            exam = "SSC CGL",
            subject = "Quant & Aptitude",
            topic = "Time & Work",
            difficulty = "Medium",
            questionText = "A can complete a piece of work in 12 days and B can complete it in 18 days. Working together, how many days will they take?",
            options = listOf("6.4 days", "7.2 days", "8.0 days", "9.6 days"),
            correctIndex = 1,
            explanation = "LCM of 12 and 18 is 36 units. A does 3 units/day and B does 2 units/day. Combined rate = 5 units/day. Time = 36 / 5 = 7.2 days.",
            conceptTag = "LCM Efficiency Method",
            staticReference = "SSC CGL 2021 • Quant"
        ),
        ExamQuestion(
            id = "pyq_2022_cur_01",
            year = 2022,
            exam = "SSC CHSL",
            subject = "Current Affairs",
            topic = "Defense & Security",
            difficulty = "Easy",
            questionText = "India's first indigenously built aircraft carrier, commissioned in September 2022 at Cochin Shipyard, is named:",
            options = listOf("INS Viraat", "INS Vikrant", "INS Arihant", "INS Shivalik"),
            correctIndex = 1,
            explanation = "INS Vikrant (IAC-1) is India's first domestically designed and constructed aircraft carrier, built by Cochin Shipyard Limited with over 76% indigenous content.",
            conceptTag = "Indigenous Defense",
            staticReference = "SSC CHSL 2022 • Current Affairs"
        ),
        ExamQuestion(
            id = "pyq_2023_cur_01",
            year = 2023,
            exam = "UPSC CSE",
            subject = "Current Affairs",
            topic = "International Summits",
            difficulty = "Easy",
            questionText = "Which regional bloc was admitted as a permanent member of the G20 during India's New Delhi Presidency in 2023?",
            options = listOf("ASEAN", "African Union", "SAARC", "Mercosur"),
            correctIndex = 1,
            explanation = "Under India's G20 Presidency in September 2023 (theme: 'Vasudhaiva Kutumbakam'), the 55-nation African Union was inducted as a permanent member alongside the European Union.",
            conceptTag = "G20 New Delhi Summit",
            staticReference = "UPSC/SSC 2023 • Diplomacy"
        ),
        ExamQuestion(
            id = "pyq_2023_sci_01",
            year = 2023,
            exam = "RRB NTPC",
            subject = "General Science",
            topic = "Space Exploration",
            difficulty = "Easy",
            questionText = "What is the official name of the landing point of Chandrayaan-3's Vikram lander near the lunar south pole?",
            options = listOf("Tiranga Point", "Shiv Shakti Point", "Vikramaditya Point", "Aryabhata Point"),
            correctIndex = 1,
            explanation = "On 23 August 2023 (now celebrated as National Space Day), Chandrayaan-3 soft-landed near the lunar south pole. That site was named 'Shiv Shakti Point', making India the first nation to land there.",
            conceptTag = "National Space Day",
            staticReference = "RRB 2023 • ISRO"
        ),
        ExamQuestion(
            id = "pyq_2024_pol_01",
            year = 2024,
            exam = "UPSC CSE",
            subject = "Polity & Constitution",
            topic = "Women's Reservation",
            difficulty = "Medium",
            questionText = "The 106th Constitutional Amendment Act (Nari Shakti Vandan Adhiniyam) reserves what percentage of seats for women in Lok Sabha and State Assemblies?",
            options = listOf("25%", "33%", "40%", "50%"),
            correctIndex = 1,
            explanation = "The 106th Amendment Act, 2023 provides one-third (33%) reservation for women in the Lok Sabha, State Legislative Assemblies, and the Delhi Legislative Assembly, effective after the next census and delimitation.",
            conceptTag = "106th Amendment",
            staticReference = "UPSC/SSC 2024 • Polity"
        ),
        ExamQuestion(
            id = "pyq_2024_rsn_01",
            year = 2024,
            exam = "SSC CGL",
            subject = "Reasoning",
            topic = "Analogy & Coding",
            difficulty = "Easy",
            questionText = "In a certain code language, 'DELHI' is written as 'EDMGJ' (alternating +1, -1). How is 'INDIA' written?",
            options = listOf("JMEHB", "JMCHZ", "JMEHZ", "HMEJB"),
            correctIndex = 0,
            explanation = "Apply the alternating +1, -1 shift to each letter: I(+1)=J, N(-1)=M, D(+1)=E, I(-1)=H, A(+1)=B. Therefore 'INDIA' is coded as 'JMEHB'.",
            conceptTag = "Letter Coding",
            staticReference = "SSC CGL 2024 • Reasoning"
        ),
        ExamQuestion(
            id = "pyq_2024_eco_01",
            year = 2024,
            exam = "IBPS PO",
            subject = "Indian Economy",
            topic = "Digital Public Infrastructure",
            difficulty = "Easy",
            questionText = "Which organization developed and operates India's Unified Payments Interface (UPI)?",
            options = listOf("SEBI", "NPCI", "SIDBI", "NABARD"),
            correctIndex = 1,
            explanation = "The National Payments Corporation of India (NPCI), an umbrella body set up by RBI and Indian Banks' Association, developed and operates UPI, IMPS, RuPay, and FASTag.",
            conceptTag = "DPI & Fintech",
            staticReference = "IBPS PO 2024 • Economy"
        ),
        ExamQuestion(
            id = "pyq_2025_cur_01",
            year = 2025,
            exam = "UPSC CSE",
            subject = "Current Affairs",
            topic = "Finance Commission",
            difficulty = "Medium",
            questionText = "Who was appointed as the Chairperson of the 16th Finance Commission of India?",
            options = listOf("N.K. Singh", "Arvind Panagariya", "Y.V. Reddy", "Raghuram Rajan"),
            correctIndex = 1,
            explanation = "Former NITI Aayog Vice-Chairman Dr. Arvind Panagariya heads the 16th Finance Commission (constituted under Article 280) to recommend tax devolution between Centre and States for the 2026–31 cycle.",
            conceptTag = "Article 280",
            staticReference = "UPSC/SSC 2025 • Economy"
        ),
        ExamQuestion(
            id = "pyq_2025_geo_01",
            year = 2025,
            exam = "RRB NTPC",
            subject = "Geography",
            topic = "Infrastructure & Rail",
            difficulty = "Easy",
            questionText = "Which river is spanned by the Chenab Rail Bridge, recognized as the world's highest railway arch bridge?",
            options = listOf("Jhelum", "Ravi", "Chenab", "Sutlej"),
            correctIndex = 2,
            explanation = "Located in Jammu & Kashmir's Reasi district as part of the Udhampur–Srinagar–Baramulla Rail Link (USBRL), the Chenab Rail Bridge towers 359 meters above the Chenab riverbed.",
            conceptTag = "USBRL Infrastructure",
            staticReference = "RRB NTPC 2025 • Static+Current"
        ),
        ExamQuestion(
            id = "pyq_2025_pol_01",
            year = 2025,
            exam = "SSC CGL",
            subject = "Polity & Constitution",
            topic = "Criminal Law Reforms",
            difficulty = "Medium",
            questionText = "Which new criminal code replaced the Indian Penal Code (IPC), 1860 across India from 1 July 2024?",
            options = listOf(
                "Bharatiya Nagarik Suraksha Sanhita",
                "Bharatiya Nyaya Sanhita",
                "Bharatiya Sakshya Adhiniyam",
                "Bharatiya Vidhi Sanhita"
            ),
            correctIndex = 1,
            explanation = "The Bharatiya Nyaya Sanhita (BNS), 2023 replaced the IPC 1860; BNSS replaced CrPC 1973; and Bharatiya Sakshya Adhiniyam (BSA) replaced the Indian Evidence Act 1872.",
            conceptTag = "BNS / BNSS / BSA",
            staticReference = "SSC CGL 2025 • Legal Updates"
        )
    )

    val exams: List<String> = SUPPORTED_EXAMS
    val subjects: List<String> = EXAM_SUBJECTS
    val eras: List<String> = EXAM_ERAS

    fun filterQuestions(
        source: List<ExamQuestion> = allQuestions,
        exam: String = "All",
        subject: String = "All",
        era: String = "All Years",
        query: String = ""
    ): List<ExamQuestion> {
        val trimmed = query.trim().lowercase()
        return source.filter { q ->
            val matchExam = exam == "All" || q.exam.equals(exam, ignoreCase = true)
            val matchSubject = subject == "All" || q.subject.equals(subject, ignoreCase = true)
            val matchEra = when (era) {
                "1995–2004" -> q.year in 1995..2004
                "2005–2014" -> q.year in 2005..2014
                "2015–2025" -> q.year >= 2015
                else -> true
            }
            val matchQuery = trimmed.isEmpty() ||
                q.questionText.lowercase().contains(trimmed) ||
                q.topic.lowercase().contains(trimmed) ||
                q.subject.lowercase().contains(trimmed) ||
                q.conceptTag.lowercase().contains(trimmed) ||
                q.exam.lowercase().contains(trimmed) ||
                q.year.toString().contains(trimmed)
            matchExam && matchSubject && matchEra && matchQuery
        }.sortedByDescending { it.year }
    }
}
