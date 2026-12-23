package com.example.data

object CoursesData {

    val allCourses: List<Course> = listOf(
        Course(
            id = "course_polity_mastery",
            title = "Indian Polity & Constitution Mastery",
            subtitle = "From Preamble to 106th Amendment — crisp structured modules mapped to 30 years of UPSC & SSC PYQs.",
            instructor = "Prof. Raghavendra Nair • Ex-Faculty Delhi",
            exam = "UPSC CSE",
            subject = "Polity & Constitution",
            level = "Foundation to Pro",
            rating = 4.9,
            learnersCount = "48.2K aspirants",
            totalHours = "6.5 hrs reading",
            badge = "BESTSELLER",
            sections = listOf(
                CourseSection(
                    id = "pol_s1",
                    title = "Section 1: Constitutional Foundations & Rights",
                    lessons = listOf(
                        CourseLesson(
                            id = "pol_l1",
                            title = "Preamble, Basic Structure & Schedules",
                            durationMin = 12,
                            summary = "Decode sovereign, socialist, secular keywords, Kesavananda Bharati (1973), and all 12 Schedules.",
                            content = "The Preamble reflects the philosophy of the Indian Constitution, based on Jawaharlal Nehru's Objective Resolution (13 Dec 1946). The 42nd Amendment (1976) inserted three words: Socialist, Secular, and Integrity.\n\nIn Kesavananda Bharati v. State of Kerala (1973), a 13-judge Bench ruled that Parliament can amend any part of the Constitution under Article 368 EXCEPT its 'Basic Structure' (judicial review, federalism, secularism, democracy).\n\nHigh-yield Schedules frequently tested in SSC & UPSC include: 7th (Union/State/Concurrent Lists), 8th (22 Recognized Languages), 10th (Anti-Defection, 52nd Amendment), 11th (Panchayati Raj, 73rd Amendment), and 12th (Municipalities, 74th Amendment).",
                            keyFacts = listOf(
                                "42nd Amendment (1976) added Socialist, Secular, Integrity",
                                "Tenth Schedule = Anti-Defection Law (52nd Amendment, 1985)",
                                "Basic Structure doctrine established in Kesavananda Bharati (1973)",
                                "8th Schedule currently lists 22 official languages"
                            ),
                            examTip = "SSC & RRB often ask exact amendment numbers; UPSC tests whether a feature belongs to the Basic Structure.",
                            quizTopic = "Constitutional Schedules"
                        ),
                        CourseLesson(
                            id = "pol_l2",
                            title = "Fundamental Rights (Articles 12–35) & Writs",
                            durationMin = 15,
                            summary = "Master the six Fundamental Rights, Puttaswamy Privacy verdict, and five constitutional writs.",
                            content = "Part III of the Constitution (Articles 12–35) is called the Magna Carta of India. Fundamental Rights are justiciable and protect citizens against arbitrary state action.\n\nKey Articles:\n• Article 14: Equality before law\n• Article 17: Abolition of untouchability\n• Article 19(1)(a): Speech & Expression (basis of RTI Act 2005)\n• Article 21: Life & Personal Liberty (Right to Privacy under Puttaswamy 2017)\n• Article 21A: Free elementary education (86th Amendment, 2002)\n• Article 32: Constitutional Remedies ('Heart & Soul' — Dr. B.R. Ambedkar).\n\nFive Writs issued by SC (Art. 32) and HC (Art. 226): Habeas Corpus, Mandamus, Prohibition, Certiorari, and Quo Warranto.",
                            keyFacts = listOf(
                                "Articles 20 and 21 can NEVER be suspended during National Emergency",
                                "Right to Property moved from Art. 31 to Art. 300A (44th Amendment)",
                                "Article 226 empowers High Courts with wider writ jurisdiction than SC",
                                "Puttaswamy (2017) affirmed Right to Privacy under Article 21"
                            ),
                            examTip = "Remember 'H-M-P-C-Q' to distinguish Prohibition (stops proceedings) from Certiorari (quashes final orders).",
                            quizTopic = "Fundamental Rights"
                        )
                    )
                ),
                CourseSection(
                    id = "pol_s2",
                    title = "Section 2: Parliament, Amendments & Recent Reforms",
                    lessons = listOf(
                        CourseLesson(
                            id = "pol_l3",
                            title = "Money Bill, Ordinary Bill & Joint Sitting",
                            durationMin = 14,
                            summary = "Article 110 procedure, Rajya Sabha 14-day limit, Speaker certification, and Article 108 joint sittings.",
                            content = "A Money Bill (Article 110) deals strictly with taxation, Consolidated Fund, borrowing, or appropriation. It can be introduced ONLY in the Lok Sabha with the prior recommendation of the President.\n\nThe Speaker's decision on whether a bill is a Money Bill is final. Rajya Sabha cannot amend or reject a Money Bill; it must return it with or without recommendations within 14 days.\n\nJoint Sitting (Article 108) is summoned by the President and presided over by the Speaker of Lok Sabha. It applies ONLY to Ordinary and Financial Bills — NEVER to Money Bills or Constitutional Amendment Bills (Art. 368).",
                            keyFacts = listOf(
                                "Money Bill defined in Article 110; introduction rule in Article 117(1)",
                                "Rajya Sabha maximum delay on Money Bill = 14 days",
                                "No Joint Sitting permitted for Constitutional Amendment Bills",
                                "Speaker of Lok Sabha presides over Joint Sitting (Art. 118)"
                            ),
                            examTip = "Check every 'Only Lok Sabha' trap statement in UPSC Prelims — Rajya Sabha has equal power on Constitutional Amendments.",
                            quizTopic = "Parliamentary Procedures"
                        ),
                        CourseLesson(
                            id = "pol_l4",
                            title = "Landmark Amendments (73rd, 101st, 106th) & BNS",
                            durationMin = 13,
                            summary = "Panchayati Raj, GST Council, Nari Shakti Vandan Adhiniyam, and India's new criminal laws.",
                            content = "Recent and foundational legal changes dominate current exams:\n• 73rd Amendment (1992): Added Part IX, 11th Schedule (29 subjects), 3-tier Panchayati Raj.\n• 101st Amendment (2016): Introduced GST and Article 279A GST Council chaired by Union Finance Minister.\n• 106th Amendment (2023): Reserved 33% seats for women in Lok Sabha, State Assemblies, and Delhi Assembly.\n• New Criminal Laws (effective 1 July 2024): Bharatiya Nyaya Sanhita (BNS) replaced IPC 1860; BNSS replaced CrPC 1973; BSA replaced Indian Evidence Act 1872.",
                            keyFacts = listOf(
                                "101st Amendment = GST Council under Article 279A",
                                "106th Amendment = 33% women's reservation (post-delimitation)",
                                "BNS replaced IPC 1860 from 1 July 2024",
                                "73rd Amendment = Panchayati Raj; 74th = Municipalities"
                            ),
                            examTip = "Pairs of numbers (101st GST, 103rd EWS, 106th Women's Reservation) are SSC CGL guaranteed 2-mark questions.",
                            quizTopic = "Criminal Law Reforms"
                        )
                    )
                )
            )
        ),
        Course(
            id = "course_ssc_quant_speed",
            title = "SSC CGL Quantitative Aptitude Speed Track",
            subtitle = "Zero-fluff arithmetic shortcuts, LCM efficiency tricks, ratios, and successive percentage formulas.",
            instructor = "Ananya Deshmukh • SSC CGL AIR-42",
            exam = "SSC CGL",
            subject = "Quant & Aptitude",
            level = "Intermediate",
            rating = 4.8,
            learnersCount = "63.5K aspirants",
            totalHours = "4.8 hrs practice",
            badge = "HIGHEST RATED",
            sections = listOf(
                CourseSection(
                    id = "qnt_s1",
                    title = "Section 1: Arithmetic Core Shortcuts",
                    lessons = listOf(
                        CourseLesson(
                            id = "qnt_l1",
                            title = "Successive Percentage & Discount Engine",
                            durationMin = 10,
                            summary = "Solve markup-discount traps and population compounding in under 12 seconds.",
                            content = "Whenever a value changes successively by +x% and +y%, the net change equals: x + y + (x × y) / 100.\n\nExample 1 (Markup +25%, Discount -20%): 25 - 20 + (25 × -20)/100 = 5 - 5 = 0% (no profit, no loss).\n\nExample 2 (Two successive discounts of 20% and 10%): Net discount = 20 + 10 - (200/100) = 28% (NOT 30%!). Always subtract the cross term for discounts.",
                            keyFacts = listOf(
                                "Net change = x + y + (xy / 100)",
                                "Equivalent discount of a% & b% = a + b - (ab / 100)",
                                "Equal +r% and -r% ALWAYS yields a loss of r²/100%",
                                "Convert fractions early: 12.5% = 1/8, 16.67% = 1/6, 33.33% = 1/3"
                            ),
                            examTip = "Never write 100 → x → y equations when fractional ratios (4→5, 5→4) cancel mentally!",
                            quizTopic = "Percentages & Profit"
                        ),
                        CourseLesson(
                            id = "qnt_l2",
                            title = "Time & Work: The LCM Efficiency Method",
                            durationMin = 11,
                            summary = "Eliminate awkward fractions by assuming total work as LCM of individual days.",
                            content = "Instead of adding 1/A + 1/B, always set Total Work = LCM(days).\n\nExample: A takes 12 days, B takes 18 days.\n• LCM(12, 18) = 36 units total work.\n• A's speed = 36/12 = 3 units/day.\n• B's speed = 36/18 = 2 units/day.\n• Combined speed = 5 units/day → Time = 36 / 5 = 7.2 days.\n\nIf A leaves 2 days early, ADD A's 2 days of work (6 units) to total work and divide by combined speed!",
                            keyFacts = listOf(
                                "Total Work = LCM of all individual day counts",
                                "Efficiency is inversely proportional to time taken",
                                "Leaves X days early → Add X days of their work to total",
                                "Wages split strictly in ratio of work completed, not days"
                            ),
                            examTip = "The same LCM unit trick solves 100% of Pipes & Cisterns questions (outlet pipes = negative efficiency).",
                            quizTopic = "Time & Work"
                        )
                    )
                )
            )
        ),
        Course(
            id = "course_economy_dpi",
            title = "Indian Economy, RBI & Union Budget",
            subtitle = "Understand monetary policy, deficits, Finance Commission, GST, and Digital Public Infrastructure cleanly.",
            instructor = "Dr. Vivek Kulkarni • Policy Economist",
            exam = "IBPS PO",
            subject = "Indian Economy",
            level = "All Levels",
            rating = 4.9,
            learnersCount = "31.9K aspirants",
            totalHours = "5.2 hrs reading",
            badge = "TRENDING",
            sections = listOf(
                CourseSection(
                    id = "eco_s1",
                    title = "Section 1: Central Banking & Fiscal Framework",
                    lessons = listOf(
                        CourseLesson(
                            id = "eco_l1",
                            title = "RBI Monetary Policy & MPC Mechanics",
                            durationMin = 12,
                            summary = "Repo rate, CRR, SLR, SDF, and how the 6-member MPC anchors inflation at 4% ± 2%.",
                            content = "Under India's flexible inflation targeting framework (amended RBI Act, 1934), the 6-member Monetary Policy Committee (MPC) targets CPI inflation at 4% with a tolerance band of ±2% (2% to 6%).\n\nComposition: 3 RBI officials (Governor is ex-officio Chairperson with casting vote in a tie) + 3 external members appointed by the Central Government for 4 years.\n\nKey Instruments:\n• Repo Rate: Overnight/short-term lending rate by RBI to banks against G-Secs.\n• CRR: Cash percentage held with RBI (earns zero interest).\n• SLR: Liquid assets banks maintain internally (cash, gold, G-Secs).",
                            keyFacts = listOf(
                                "MPC has 6 members: 3 RBI + 3 Government-appointed",
                                "Inflation target: 4% CPI (±2% band)",
                                "Repo hike cools inflation by making borrowing costlier",
                                "UPI is operated by NPCI (umbrella retail payments body)"
                            ),
                            examTip = "Whenever RBI meets bi-monthly in the news, expect questions on Repo vs CRR vs Standing Deposit Facility (SDF).",
                            quizTopic = "Central Banking"
                        ),
                        CourseLesson(
                            id = "eco_l2",
                            title = "Fiscal Deficit & 16th Finance Commission",
                            durationMin = 13,
                            summary = "Master Budget deficit formulas and Article 280 Centre-State tax devolution.",
                            content = "Core Union Budget formulas:\n• Fiscal Deficit = Total Expenditure − Total Receipts (excluding borrowings). Equals total government borrowing.\n• Revenue Deficit = Revenue Expenditure − Revenue Receipts.\n• Primary Deficit = Fiscal Deficit − Interest Payments.\n\nThe Finance Commission is a constitutional body under Article 280 constituted every 5 years. The 16th Finance Commission is chaired by Dr. Arvind Panagariya (recommendations cover 2026–2031).",
                            keyFacts = listOf(
                                "Fiscal Deficit measures total borrowing requirement",
                                "Primary Deficit = Fiscal Deficit − Interest Payments",
                                "Article 280 = Finance Commission",
                                "16th Finance Commission Chairperson = Dr. Arvind Panagariya"
                            ),
                            examTip = "Zero Primary Deficit means the government borrows solely to pay interest on past debt.",
                            quizTopic = "Financial Inclusion"
                        )
                    )
                )
            )
        ),
        Course(
            id = "course_rrb_science_geo",
            title = "Railway RRB General Science & India Map",
            subtitle = "High-frequency Physics, Biology, ISRO missions, Himalayan passes, and rail infrastructure for CBT-1 & CBT-2.",
            instructor = "Sandeep Verma • Railway Mentor",
            exam = "RRB NTPC",
            subject = "General Science",
            level = "Crash Course",
            rating = 4.7,
            learnersCount = "79.4K aspirants",
            totalHours = "4.0 hrs reading",
            badge = "FAST TRACK",
            sections = listOf(
                CourseSection(
                    id = "rrb_s1",
                    title = "Section 1: Everyday Science & ISRO",
                    lessons = listOf(
                        CourseLesson(
                            id = "rrb_l1",
                            title = "Space Missions: Chandrayaan, Aditya-L1 & LVM3",
                            durationMin = 10,
                            summary = "Compare launch vehicles, landing points, and National Space Day milestones.",
                            content = "ISRO milestones are among the highest-yield Railway & SSC questions:\n• Chandrayaan-1 (2008): Launched via PSLV-C11; confirmed lunar water molecules.\n• Chandrayaan-3 (23 Aug 2023): Soft-landed near lunar south pole; landing site named 'Shiv Shakti Point'; launched via LVM3-M4. August 23 is celebrated as National Space Day.\n• Aditya-L1: India's first solar observatory placed in a halo orbit around Sun-Earth Lagrange Point L1.",
                            keyFacts = listOf(
                                "Chandrayaan-1 launched on PSLV-C11 (Oct 2008)",
                                "Chandrayaan-3 landing site = Shiv Shakti Point",
                                "National Space Day = 23 August",
                                "Aditya-L1 orbits Sun-Earth L1 point (~1.5 million km away)"
                            ),
                            examTip = "Memorize the exact vehicle pairing: Chandrayaan-1 (PSLV-C11), Chandrayaan-3 (LVM3-M4), Aditya-L1 (PSLV-C57).",
                            quizTopic = "Space Exploration"
                        ),
                        CourseLesson(
                            id = "rrb_l2",
                            title = "India Rivers, Passes & Mega Rail Bridges",
                            durationMin = 11,
                            summary = "Rift valley rivers, Tropic of Cancer states, Zoji La, and Chenab Rail Bridge facts.",
                            content = "Key geographical anchors for RRB & SSC:\n• West-flowing rift valley rivers: Narmada and Tapi (drain into Arabian Sea, form estuaries, NOT deltas).\n• Tropic of Cancer (23.5° N) crosses 8 states: Gujarat, Rajasthan, MP, Chhattisgarh, Jharkhand, West Bengal, Tripura, Mizoram.\n• Strategic Passes: Zoji La (Srinagar–Leh), Nathu La (Sikkim), Shipki La (Himachal).\n• Chenab Rail Bridge (USBRL, Reasi J&K): World's highest railway arch bridge at 359 meters above the Chenab River.",
                            keyFacts = listOf(
                                "Narmada & Tapi flow west through rift valleys",
                                "Tropic of Cancer passes through 8 Indian states",
                                "Chenab Rail Bridge height = 359 m (USBRL link)",
                                "Keibul Lamjao (Manipur) = world's only floating National Park"
                            ),
                            examTip = "Mnemonic for Tropic of Cancer states: 'G-R-M-C-J-W-T-M' moving west to east.",
                            quizTopic = "Indian Rivers"
                        )
                    )
                )
            )
        )
    )

    fun findCourse(courseId: String): Course? = allCourses.firstOrNull { it.id == courseId }
    fun findLesson(courseId: String, lessonId: String): Pair<Course, CourseLesson>? {
        val c = findCourse(courseId) ?: return null
        val l = c.allLessons.firstOrNull { it.id == lessonId } ?: return null
        return c to l
    }
}
