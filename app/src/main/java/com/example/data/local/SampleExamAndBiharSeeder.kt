package com.example.data.local

import com.example.data.model.ContentStatus
import com.example.data.model.NewsCategory

object SampleExamAndBiharSeeder {

    fun initialMcqs(): List<McqEntity> {
        val today = SampleContentSeeder.dateOffset(0)
        val yesterday = SampleContentSeeder.dateOffset(1)
        val twoDaysAgo = SampleContentSeeder.dateOffset(2)

        return listOf(
            McqEntity(
                id = "mcq_001",
                articleId = "art_nat_001",
                date = today,
                category = NewsCategory.NATIONAL.name,
                topic = "Renewable Energy & Missions",
                examTags = "UPSC,BPSC,State PCS,SSC",
                difficulty = "MEDIUM",
                questionEn = "What is India's annual green hydrogen production target by 2030 under the National Green Hydrogen Mission?",
                questionHi = "राष्ट्रीय हरित हाइड्रोजन मिशन के तहत 2030 तक भारत का वार्षिक हरित हाइड्रोजन उत्पादन लक्ष्य कितना है?",
                optionAEn = "2 Million Metric Tonnes (MMT)",
                optionAHi = "2 मिलियन मीट्रिक टन (MMT)",
                optionBEn = "5 Million Metric Tonnes (MMT)",
                optionBHi = "5 मिलियन मीट्रिक टन (MMT)",
                optionCEn = "10 Million Metric Tonnes (MMT)",
                optionCHi = "10 मिलियन मीट्रिक टन (MMT)",
                optionDEn = "12 Million Metric Tonnes (MMT)",
                optionDHi = "12 मिलियन मीट्रिक टन (MMT)",
                correctIndex = 1,
                explanationEn = "The National Green Hydrogen Mission targets at least 5 MMT of green hydrogen production capacity per annum by 2030, backed by 125 GW renewable energy capacity.",
                explanationHi = "राष्ट्रीय हरित हाइड्रोजन मिशन का लक्ष्य 2030 तक प्रति वर्ष कम से कम 5 MMT हरित हाइड्रोजन उत्पादन क्षमता हासिल करना है।",
                whyOthersIncorrectEn = "2 MMT was an early pilot milestone; 10 MMT and 12 MMT exceed the approved 2030 national target of 5 MMT.",
                whyOthersIncorrectHi = "2 MMT प्रारंभिक पायलट चरण था; 10 और 12 MMT स्वीकृत 2030 लक्ष्य से अधिक हैं।",
                sourceReference = "PIB / MNRE Official",
                status = ContentStatus.PUBLISHED
            ),
            McqEntity(
                id = "mcq_002",
                articleId = "art_eco_002",
                date = today,
                category = NewsCategory.ECONOMY.name,
                topic = "Digital Payments & RBI",
                examTags = "Banking,UPSC,BPSC,SSC",
                difficulty = "EASY",
                questionEn = "What is the enhanced per-transaction limit for offline payments via UPI Lite?",
                questionHi = "यूपीआई लाइट के माध्यम से ऑफलाइन भुगतान के लिए बढ़ाई गई प्रति-लेनदेन सीमा क्या है?",
                optionAEn = "₹200",
                optionAHi = "₹200",
                optionBEn = "₹500",
                optionBHi = "₹500",
                optionCEn = "₹1,000",
                optionCHi = "₹1,000",
                optionDEn = "₹2,000",
                optionDHi = "₹2,000",
                correctIndex = 2,
                explanationEn = "RBI raised the per-transaction UPI Lite offline limit from ₹500 to ₹1,000 while raising the overall wallet balance cap to ₹5,000.",
                explanationHi = "आरबीआई ने प्रति-लेनदेन यूपीआई लाइट ऑफलाइन सीमा को ₹500 से बढ़ाकर ₹1,000 कर दिया है।",
                whyOthersIncorrectEn = "₹200 was the initial UPI Lite pilot cap; ₹500 was the previous limit before revision; ₹2,000 applies to other UPI mandate tiers.",
                whyOthersIncorrectHi = "₹200 और ₹500 पुरानी सीमाएँ थीं; ₹2,000 अन्य यूपीआई श्रेणियों के लिए है।",
                sourceReference = "RBI Press Release",
                status = ContentStatus.PUBLISHED
            ),
            McqEntity(
                id = "mcq_003",
                articleId = "art_state_003",
                date = today,
                category = NewsCategory.STATE_GK.name,
                topic = "Bihar Wetlands & Geography",
                examTags = "BPSC,BSSC,Bihar Police,Teaching",
                difficulty = "EASY",
                isPyq = true,
                pyqYear = "BPSC 67th",
                questionEn = "Kanwar Taal (Kabartal), Bihar's first Ramsar Wetland site, is located in which district?",
                questionHi = "बिहार का पहला रामसर आर्द्रभूमि स्थल कांवर ताल (कबरताल) किस जिले में स्थित है?",
                optionAEn = "Jamui",
                optionAHi = "जमुई",
                optionBEn = "Begusarai",
                optionBHi = "बेगूसराय",
                optionCEn = "Darbhanga",
                optionCHi = "दरभंगा",
                optionDEn = "Bhagalpur",
                optionDHi = "भागलपुर",
                correctIndex = 1,
                explanationEn = "Kanwar Lake (Kabartal) in Begusarai district was formed by the meandering Burhi Gandak river and designated a Ramsar site in 2020.",
                explanationHi = "बेगूसराय जिले में कांवर झील बूढ़ी गंडक नदी के विसर्पण से बनी है और 2020 में रामसर स्थल घोषित हुई।",
                whyOthersIncorrectEn = "Jamui hosts Nagi & Nakti Bird Sanctuaries; Darbhanga hosts Kusheshwar Asthan; Bhagalpur has Vikramshila Gangetic Dolphin Sanctuary.",
                whyOthersIncorrectHi = "जमुई में नागी-नकटी, दरभंगा में कुशेश्वर स्थान और भागलपुर में विक्रमशिला डॉल्फिन अभयारण्य स्थित हैं।",
                sourceReference = "Bihar DIPR / Ramsar",
                status = ContentStatus.PUBLISHED
            ),
            McqEntity(
                id = "mcq_004",
                articleId = "art_sci_004",
                date = yesterday,
                category = NewsCategory.SCIENCE_TECH.name,
                topic = "Space & Propulsion",
                examTags = "UPSC,BPSC,SSC,Railway",
                difficulty = "MEDIUM",
                questionEn = "Where is the ISRO Propulsion Complex (IPRC), where the SE-2000 semi-cryogenic engine was tested, located?",
                questionHi = "इसरो प्रणोदन परिसर (IPRC), जहाँ SE-2000 सेमी-क्रायोजेनिक इंजन का परीक्षण किया गया, कहाँ स्थित है?",
                optionAEn = "Sriharikota, Andhra Pradesh",
                optionAHi = "श्रीहरिकोटा, आंध्र प्रदेश",
                optionBEn = "Mahendragiri, Tamil Nadu",
                optionBHi = "महेंद्रगिरि, तमिलनाडु",
                optionCEn = "Thumba, Kerala",
                optionCHi = "थुंबा, केरल",
                optionDEn = "Hassan, Karnataka",
                optionDHi = "हासन, कर्नाटक",
                correctIndex = 1,
                explanationEn = "IPRC is located at Mahendragiri in Tirunelveli district, Tamil Nadu, dedicated to testing liquid and cryogenic propulsion stages.",
                explanationHi = "IPRC तमिलनाडु के तिरुनेलवेली जिले के महेंद्रगिरि में स्थित है।",
                whyOthersIncorrectEn = "Sriharikota (SDSC) is the launchport; Thumba (TERLS) is sounding rocket launch station; Hassan houses Master Control Facility.",
                whyOthersIncorrectHi = "श्रीहरिकोटा प्रक्षेपण केंद्र है; थुंबा साउंडिंग रॉकेट स्टेशन और हासन मास्टर कंट्रोल फैसिलिटी है।",
                sourceReference = "ISRO Official",
                status = ContentStatus.PUBLISHED
            ),
            McqEntity(
                id = "mcq_005",
                articleId = "art_intl_005",
                date = yesterday,
                category = NewsCategory.INTERNATIONAL.name,
                topic = "Regional Organizations",
                examTags = "UPSC,BPSC,Banking,SSC",
                difficulty = "EASY",
                isPyq = true,
                pyqYear = "UPSC / State PCS",
                questionEn = "Where is the Secretariat of ASEAN headquartered?",
                questionHi = "आसियान (ASEAN) का सचिवालय मुख्यालय कहाँ स्थित है?",
                optionAEn = "Bangkok, Thailand",
                optionAHi = "बैंकॉक, थाईलैंड",
                optionBEn = "Kuala Lumpur, Malaysia",
                optionBHi = "कुआलालंपुर, मलेशिया",
                optionCEn = "Jakarta, Indonesia",
                optionCHi = "जकार्ता, इंडोनेशिया",
                optionDEn = "Singapore",
                optionDHi = "सिंगापुर",
                correctIndex = 2,
                explanationEn = "The ASEAN Secretariat is permanently located in Jakarta, Indonesia, while ASEAN was founded via the 1967 Bangkok Declaration.",
                explanationHi = "आसियान का स्थायी सचिवालय इंडोनेशिया के जकार्ता में है, जबकि इसकी स्थापना 1967 के बैंकॉक घोषणापत्र से हुई थी।",
                whyOthersIncorrectEn = "Bangkok hosted the founding declaration in 1967, not the permanent Secretariat; Kuala Lumpur & Singapore are member capitals.",
                whyOthersIncorrectHi = "बैंकॉक में 1967 की स्थापना घोषणा हुई थी, स्थायी सचिवालय जकार्ता में है।",
                sourceReference = "MEA India / ASEAN",
                status = ContentStatus.PUBLISHED
            ),
            McqEntity(
                id = "mcq_006",
                articleId = "art_def_006",
                date = twoDaysAgo,
                category = NewsCategory.DEFENCE.name,
                topic = "Missiles & DRDO",
                examTags = "UPSC,BPSC,SSC,Railway,Bihar Police",
                difficulty = "HARD",
                questionEn = "What minimum Mach speed threshold classifies a missile system as hypersonic?",
                questionHi = "किस न्यूनतम मैक गति सीमा से किसी मिसाइल प्रणाली को हाइपरसोनिक माना जाता है?",
                optionAEn = "Mach 2.0",
                optionAHi = "मैक 2.0",
                optionBEn = "Mach 3.5",
                optionBHi = "मैक 3.5",
                optionCEn = "Mach 5.0",
                optionCHi = "मैक 5.0",
                optionDEn = "Mach 10.0",
                optionDHi = "मैक 10.0",
                correctIndex = 2,
                explanationEn = "Speeds at or above Mach 5 (five times the speed of sound) are classified as hypersonic.",
                explanationHi = "ध्वनि की गति से पांच गुना या उससे अधिक (मैक 5+) गति को हाइपरसोनिक कहा जाता है।",
                whyOthersIncorrectEn = "Mach 2.0 and Mach 3.5 fall in the supersonic regime (Mach 1.2 to 5.0); Mach 10+ is high-hypersonic.",
                whyOthersIncorrectHi = "मैक 2.0 और 3.5 सुपरसोनिक श्रेणी में आते हैं; मैक 10+ उच्च-हाइपरसोनिक श्रेणी है।",
                sourceReference = "PIB Defence",
                status = ContentStatus.PUBLISHED
            ),
            McqEntity(
                id = "mcq_007",
                articleId = "art_env_008",
                date = twoDaysAgo,
                category = NewsCategory.ENVIRONMENT.name,
                topic = "Wetlands & Ramsar Convention",
                examTags = "UPSC,BPSC,State PCS,Teaching",
                difficulty = "MEDIUM",
                isPyq = true,
                pyqYear = "UPSC Prelims",
                questionEn = "Which pair of Indian wetlands were the very first to be designated as Ramsar sites in 1981?",
                questionHi = "1981 में भारत के कौन से दो आर्द्रभूमि स्थल सबसे पहले रामसर स्थल घोषित किए गए थे?",
                optionAEn = "Chilika Lake and Keoladeo National Park",
                optionAHi = "चिल्का झील और केवलादेव राष्ट्रीय उद्यान",
                optionBEn = "Loktak Lake and Wular Lake",
                optionBHi = "लोकतक झील और वुलर झील",
                optionCEn = "Sambhar Lake and Harike Wetland",
                optionCHi = "सांभर झील और हरिके आर्द्रभूमि",
                optionDEn = "Kabartal and Sundarbans",
                optionDHi = "कबरताल और सुंदरबन",
                correctIndex = 0,
                explanationEn = "Chilika Lake (Odisha) and Keoladeo National Park (Rajasthan) became India's first Ramsar sites on 1 October 1981.",
                explanationHi = "1 अक्टूबर 1981 को ओडिशा की चिल्का झील और राजस्थान के केवलादेव राष्ट्रीय उद्यान भारत के पहले रामसर स्थल बने।",
                whyOthersIncorrectEn = "Loktak, Wular, Sambhar, and Harike were added in 1990; Sundarbans in 2019; Kabartal in 2020.",
                whyOthersIncorrectHi = "लोकतक व वुलर 1990 में, सुंदरबन 2019 में और कबरताल 2020 में शामिल किए गए।",
                sourceReference = "MoEFCC / Ramsar",
                status = ContentStatus.PUBLISHED
            ),
            McqEntity(
                id = "mcq_008",
                articleId = "art_spt_007",
                date = twoDaysAgo,
                category = NewsCategory.SPORTS.name,
                topic = "Olympics & Archery",
                examTags = "SSC,Railway,BPSC,Bihar Police",
                difficulty = "MEDIUM",
                questionEn = "Which archery discipline is set to make its Olympic debut as a mixed team medal event at Los Angeles 2028?",
                questionHi = "लॉस एंजिल्स 2028 ओलंपिक में मिश्रित टीम स्पर्धा के रूप में कौन सी तीरंदाजी श्रेणी पदार्पण करेगी?",
                optionAEn = "Recurve Archery",
                optionAHi = "रिकर्व तीरंदाजी",
                optionBEn = "Compound Archery",
                optionBHi = "कंपाउंड तीरंदाजी",
                optionCEn = "Barebow Archery",
                optionCHi = "बेयरबो तीरंदाजी",
                optionDEn = "Mounted Archery",
                optionDHi = "माउंटेड तीरंदाजी",
                correctIndex = 1,
                explanationEn = "The IOC approved Compound Mixed Team Archery for the Los Angeles 2028 Olympic Games alongside Recurve events.",
                explanationHi = "अंतर्राष्ट्रीय ओलंपिक समिति ने LA 2028 के लिए कंपाउंड मिश्रित टीम तीरंदाजी को मंजूरी दी है।",
                whyOthersIncorrectEn = "Recurve has been in the modern Olympics since 1972; Barebow and Mounted are non-Olympic disciplines.",
                whyOthersIncorrectHi = "रिकर्व 1972 से ओलंपिक में है; बेयरबो और माउंटेड ओलंपिक स्पर्धा नहीं हैं।",
                sourceReference = "SAI / IOC",
                status = ContentStatus.PUBLISHED
            ),
            McqEntity(
                id = "mcq_pending_001",
                articleId = "art_pending_001",
                date = today,
                category = NewsCategory.AWARDS.name,
                topic = "Indus Valley & Heritage",
                examTags = "UPSC,BPSC,SSC",
                difficulty = "MEDIUM",
                questionEn = "[AI Draft] Lothal, site of the National Maritime Heritage Complex, is situated near which river?",
                questionHi = "[AI ड्राफ्ट] राष्ट्रीय समुद्री विरासत परिसर का स्थल लोथल किस नदी के पास स्थित है?",
                optionAEn = "Bhogava River",
                optionAHi = "भोगवा नदी",
                optionBEn = "Ghaggar River",
                optionBHi = "घग्गर नदी",
                optionCEn = "Ravi River",
                optionCHi = "रावी नदी",
                optionDEn = "Luni River",
                optionDHi = "लूनी नदी",
                correctIndex = 0,
                explanationEn = "Lothal in Gujarat's Bhal region sits along the Bhogava river, a tributary of the Sabarmati.",
                explanationHi = "गुजरात के भाल क्षेत्र में स्थित लोथल साबरमती की सहायक भोगवा नदी के किनारे स्थित है।",
                whyOthersIncorrectEn = "Kalibangan sits on Ghaggar; Harappa on Ravi; Dholavira is in Rann of Kutch.",
                whyOthersIncorrectHi = "कालीबंगा घग्गर पर और हड़प्पा रावी नदी पर स्थित है।",
                sourceReference = "PIB Automation Feed",
                isAiGenerated = true,
                status = ContentStatus.PENDING_REVIEW
            )
        )
    }

    fun initialOneLiners(): List<OneLinerEntity> {
        val today = SampleContentSeeder.dateOffset(0)
        val yesterday = SampleContentSeeder.dateOffset(1)
        val twoDaysAgo = SampleContentSeeder.dateOffset(2)

        return listOf(
            OneLinerEntity(
                id = "ol_001",
                date = today,
                category = NewsCategory.NATIONAL.name,
                examTags = "UPSC,BPSC,SSC",
                textEn = "Union Cabinet approved ₹14,200 crore Green Hydrogen Hub Corridors Phase-II linking Kandla, Paradip, and Tuticorin ports.",
                textHi = "केंद्रीय मंत्रिमंडल ने कांडला, पारादीप और तूतीकोरिन बंदरगाहों को जोड़ने वाले ₹14,200 करोड़ के हरित हाइड्रोजन हब कॉरिडोर चरण-II को मंजूरी दी।"
            ),
            OneLinerEntity(
                id = "ol_002",
                date = today,
                category = NewsCategory.ECONOMY.name,
                examTags = "Banking,SSC,BPSC",
                textEn = "RBI raised the per-transaction offline UPI Lite limit from ₹500 to ₹1,000 with a ₹5,000 wallet ceiling.",
                textHi = "आरबीआई ने ₹5,000 वॉलेट सीमा के साथ ऑफलाइन यूपीआई लाइट की प्रति-लेनदेन सीमा ₹500 से बढ़ाकर ₹1,000 कर दी।"
            ),
            OneLinerEntity(
                id = "ol_003",
                date = today,
                category = NewsCategory.STATE_GK.name,
                examTags = "BPSC,BSSC,Bihar Police",
                textEn = "Bihar's Jal-Jeevan-Hariyali 2.0 allocates ₹320 crore for Kanwar Lake (Begusarai) ecological restoration.",
                textHi = "बिहार के जल-जीवन-हरियाली 2.0 में बेगूसराय की कांवर झील के पुनरुद्धार के लिए ₹320 करोड़ आवंटित किए गए।"
            ),
            OneLinerEntity(
                id = "ol_004",
                date = yesterday,
                category = NewsCategory.SCIENCE_TECH.name,
                examTags = "UPSC,SSC,Railway",
                textEn = "ISRO hot-tested the 2,000 kN SE-2000 semi-cryogenic engine using Isrosene and LOX at IPRC Mahendragiri.",
                textHi = "इसरो ने IPRC महेंद्रगिरि में इसरोसीन और LOX आधारित 2,000 kN SE-2000 सेमी-क्रायोजेनिक इंजन का सफल हॉट-टेस्ट किया।"
            ),
            OneLinerEntity(
                id = "ol_005",
                date = yesterday,
                category = NewsCategory.INTERNATIONAL.name,
                examTags = "UPSC,Banking,BPSC",
                textEn = "India & ASEAN finalized a Digital Public Infrastructure (DPI) interoperability pact enabling cross-border QR payments.",
                textHi = "भारत और आसियान ने सीमा-पार क्यूआर भुगतान को सक्षम करने हेतु डिजिटल पब्लिक इंफ्रास्ट्रक्चर (DPI) समझौते को अंतिम रूप दिया।"
            ),
            OneLinerEntity(
                id = "ol_006",
                date = twoDaysAgo,
                category = NewsCategory.DEFENCE.name,
                examTags = "UPSC,SSC,Railway,Bihar Police",
                textEn = "DRDO successfully flight-tested a long-range Mach 6+ anti-ship hypersonic glide missile from Abdul Kalam Island, Odisha.",
                textHi = "डीआरडीओ ने ओडिशा के अब्दुल कलाम द्वीप से मैक 6+ लंबी दूरी की एंटी-शिप हाइपरसोनिक मिसाइल का सफल परीक्षण किया।"
            ),
            OneLinerEntity(
                id = "ol_007",
                date = twoDaysAgo,
                category = NewsCategory.SPORTS.name,
                examTags = "SSC,Railway,BPSC",
                textEn = "Indian women's compound archery team scored 238/240 to win gold at the Asian Archery Championships in Bangkok.",
                textHi = "भारतीय महिला कंपाउंड तीरंदाजी टीम ने बैंकॉक में एशियाई तीरंदाजी चैंपियनशिप में 238/240 स्कोर के साथ स्वर्ण पदक जीता।"
            ),
            OneLinerEntity(
                id = "ol_pending_001",
                date = today,
                category = NewsCategory.AWARDS.name,
                examTags = "UPSC,BPSC",
                textEn = "[AI Draft] National Maritime Heritage Complex at Lothal (Gujarat) cleared for Phase-II expansion.",
                textHi = "[AI ड्राफ्ट] गुजरात के लोथल में राष्ट्रीय समुद्री विरासत परिसर के चरण-II विस्तार को मंजूरी।",
                status = ContentStatus.PENDING_REVIEW
            )
        )
    }

    fun initialMockTests(): List<MockTestEntity> = listOf(
        MockTestEntity(
            id = "mock_daily_mini",
            title = "Daily Current Affairs Mini Test (8 Qs)",
            testType = "DAILY_MINI",
            examTag = "UPSC / BPSC / SSC",
            durationMinutes = 8,
            positiveMarks = 2.0f,
            negativeMarks = 0.66f,
            questionIdsCsv = "mcq_001,mcq_002,mcq_003,mcq_004,mcq_005,mcq_006,mcq_007,mcq_008",
            isPremium = false
        ),
        MockTestEntity(
            id = "mock_weekly_bpsc",
            title = "BPSC & Bihar Special Weekly Mock",
            testType = "WEEKLY",
            examTag = "BPSC / BSSC / Bihar Police",
            durationMinutes = 10,
            positiveMarks = 1.0f,
            negativeMarks = 0.33f,
            questionIdsCsv = "mcq_003,mcq_001,mcq_005,mcq_006,mcq_007",
            isPremium = false
        ),
        MockTestEntity(
            id = "mock_pyq_series",
            title = "Previous Year Questions (PYQ) High-Yield Set",
            testType = "PYQ",
            examTag = "UPSC / BPSC",
            durationMinutes = 10,
            positiveMarks = 2.0f,
            negativeMarks = 0.66f,
            questionIdsCsv = "mcq_003,mcq_005,mcq_007,mcq_001",
            isPremium = false
        ),
        MockTestEntity(
            id = "mock_monthly_full",
            title = "Monthly Grand Current Affairs Mock (Full-Length)",
            testType = "FULL_LENGTH",
            examTag = "All Govt Exams",
            durationMinutes = 15,
            positiveMarks = 2.0f,
            negativeMarks = 0.50f,
            questionIdsCsv = "mcq_001,mcq_002,mcq_003,mcq_004,mcq_005,mcq_006,mcq_007,mcq_008",
            isPremium = false
        )
    )

    fun initialMonthlyMagazines(): List<MonthlyMagazineEntity> = listOf(
        MonthlyMagazineEntity(
            id = "mag_2026_12",
            monthLabel = "December 2026",
            titleEn = "SF Monthly Current Affairs Digest — Dec 2026",
            titleHi = "SF मासिक समसामयिकी संकलन — दिसंबर 2026",
            highlightsEn = "• Green Hydrogen Hub Corridors Phase-II\n• RBI UPI Lite ₹1,000 Offline Cap\n• Bihar Jal-Jeevan-Hariyali 2.0\n• ISRO SE-2000 Semi-Cryogenic Test",
            highlightsHi = "• हरित हाइड्रोजन हब कॉरिडोर चरण-II\n• आरबीआई यूपीआई लाइट ₹1,000 सीमा\n• बिहार जल-जीवन-हरियाली 2.0\n• इसरो SE-2000 सेमी-क्रायोजेनिक परीक्षण",
            timelineItems = "Dec 16: Green Hydrogen Phase-II & UPI Lite ₹1,000 cap\nDec 15: ISRO SE-2000 & India-ASEAN DPI Pact\nDec 14: DRDO Hypersonic Glide Test & Asian Archery Gold\nDec 13: New Ramsar Wetlands Notification",
            articleCount = 48,
            mcqCount = 120,
            isPremium = false
        ),
        MonthlyMagazineEntity(
            id = "mag_2026_11",
            monthLabel = "November 2026",
            titleEn = "SF Monthly Current Affairs Digest — Nov 2026",
            titleHi = "SF मासिक समसामयिकी संकलन — नवंबर 2026",
            highlightsEn = "• National Logistics Policy Port Metrics\n• Bihar Industrial Corridor & Ethanol Hubs\n• COP Climate Finance Agreements\n• RBI Financial Stability Highlights",
            highlightsHi = "• राष्ट्रीय लॉजिस्टिक्स नीति बंदरगाह आंकड़े\n• बिहार औद्योगिक गलियारा एवं एथेनॉल हब\n• COP जलवायु वित्त समझौते\n• आरबीआई वित्तीय स्थिरता मुख्य बिंदु",
            timelineItems = "Nov 28: National Milk Day & Livestock Census Update\nNov 21: World Fisheries Day Blue Economy Summit\nNov 15: Janjatiya Gaurav Divas Tribal Mission\nNov 09: National Legal Services Day",
            articleCount = 56,
            mcqCount = 150,
            isPremium = false
        ),
        MonthlyMagazineEntity(
            id = "mag_2026_10",
            monthLabel = "October 2026",
            titleEn = "SF Monthly Current Affairs Digest — Oct 2026",
            titleHi = "SF मासिक समसामयिकी संकलन — अक्टूबर 2026",
            highlightsEn = "• Nobel Prizes 2026 Complete Exam Notes\n• Global Hunger & Innovation Indexes\n• Bihar Flood Mitigation & Koshi-Mechi Link\n• IMF World Economic Outlook India Projections",
            highlightsHi = "• नोबेल पुरस्कार 2026 संपूर्ण परीक्षा नोट्स\n• वैश्विक भूख और नवाचार सूचकांक\n• बिहार बाढ़ नियंत्रण एवं कोसी-मेची लिंक\n• IMF विश्व आर्थिक परिदृश्य भारत अनुमान",
            timelineItems = "Oct 31: Rashtriya Ekta Diwas\nOct 24: United Nations Day & BRICS Highlights\nOct 11: Nobel Peace & Economics Laureates\nOct 02: Swachh Bharat 12-Year Milestone",
            articleCount = 62,
            mcqCount = 160,
            isPremium = true
        )
    )

    fun initialBiharNotes(): List<BiharSpecialNoteEntity> = listOf(
        BiharSpecialNoteEntity(
            id = "br_scheme_01",
            section = "Schemes",
            titleEn = "Saat Nischay Part-2 & Mukhyamantri Udyami Yojana",
            titleHi = "सात निश्चय भाग-2 एवं मुख्यमंत्री उद्यमी योजना",
            contentEn = "Focuses on Yuva Shakti Bihar Ki Pragati, Sashakt Mahila Saksham Mahila, Har Khet Tak Sinchai Ka Pani, and Clean & Prosperous Villages. Mukhyamantri Udyami Yojana provides up to ₹10 lakh (50% grant + 50% interest-free/1% loan) for SC/ST/EBC/Women/Youth entrepreneurs.",
            contentHi = "युवा शक्ति बिहार की प्रगति, सशक्त महिला सक्षम महिला, हर खेत तक सिंचाई का पानी और स्वच्छ गांव-समृद्ध गांव पर केंद्रित। मुख्यमंत्री उद्यमी योजना में ₹10 लाख तक (50% अनुदान + 50% ऋण) सहायता दी जाती है।"
        ),
        BiharSpecialNoteEntity(
            id = "br_budget_02",
            section = "Budget & Survey",
            titleEn = "Bihar Budget & Economic Survey Key Exam Takeaways",
            titleHi = "बिहार बजट एवं आर्थिक सर्वेक्षण मुख्य परीक्षा तथ्य",
            contentEn = "Bihar continues high GSDP growth driven by construction, trade, hotels, transport, and agro-processing. Major allocations prioritize Education (~20% of budget), Rural Development, Health Mission, and Industrial Investment Promotion (Patna, Bihta, Gaya, Muzaffarpur IT & Textile Parks).",
            contentHi = "बिहार की GSDP वृद्धि निर्माण, व्यापार, परिवहन और कृषि-प्रसंस्करण द्वारा संचालित है। शिक्षा, ग्रामीण विकास, स्वास्थ्य मिशन और औद्योगिक निवेश (पटना, बिहटा, गया, मुजफ्फरपुर) को सर्वोच्च प्राथमिकता।"
        ),
        BiharSpecialNoteEntity(
            id = "br_geo_03",
            section = "Geography & Districts",
            titleEn = "Bihar 38 Districts, Rivers, Waterfalls & Protected Areas",
            titleHi = "बिहार के 38 जिले, नदियाँ, जलप्रपात और संरक्षित क्षेत्र",
            contentEn = "Area: 94,163 sq km (12th largest state; 2.86% of India). Longest river: Ganga (445 km in Bihar; enters at Chausa, Buxar; exits near Katihar). Valmiki Tiger Reserve (West Champaran) is Bihar's Tiger Reserve; Kaimur Wildlife Sanctuary is the largest wildlife sanctuary. Kakolat Waterfall is in Nawada.",
            contentHi = "क्षेत्रफल: 94,163 वर्ग किमी। गंगा बिहार में 445 किमी बहती है (चौसा, बक्सर से प्रवेश)। वाल्मीकि टाइगर रिजर्व (पश्चिम चंपारण) एकमात्र बाघ अभयारण्य है; ककोलत जलप्रपात नवादा में है।"
        ),
        BiharSpecialNoteEntity(
            id = "br_hist_04",
            section = "History & Culture",
            titleEn = "Ancient Magadha, Champaran Satyagraha & Bihar Cultural Heritage",
            titleHi = "प्राचीन मगध, चंपारण सत्याग्रह एवं बिहार की सांस्कृतिक विरासत",
            contentEn = "Key Buddhist Councils: 1st at Rajgir (483 BCE), 2nd at Vaishali (383 BCE), 3rd at Pataliputra (250 BCE under Ashoka). Champaran Satyagraha (1917) — Mahatma Gandhi's first Satyagraha in India on Tinkathia (3/20) indigo issue invited by Rajkumar Shukla. Madhubani Painting & Chhath Puja hold global recognition.",
            contentHi = "प्रमुख बौद्ध संगीतियाँ: प्रथम राजगीर, द्वितीय वैशाली, तृतीय पाटलिपुत्र। चंपारण सत्याग्रह (1917) राजकुमार शुक्ल के निमंत्रण पर तीनकठिया प्रणाली के विरुद्ध गांधीजी का भारत में पहला सत्याग्रह था।"
        ),
        BiharSpecialNoteEntity(
            id = "br_pol_05",
            section = "Polity & Personalities",
            titleEn = "Bihar Legislature, Panchayati Raj & Eminent Personalities",
            titleHi = "बिहार विधानमंडल, पंचायती राज एवं प्रमुख व्यक्तित्व",
            contentEn = "Bicameral legislature: Vidhan Sabha (243 seats) & Vidhan Parishad (75 seats). Lok Sabha seats: 40; Rajya Sabha: 16. Bihar was the first state in India to reserve 50% seats for women in Panchayati Raj Institutions (2006). Eminent leaders: Dr. Rajendra Prasad, Jayaprakash Narayan, Karpoori Thakur (Bharat Ratna 2024), Kunwar Singh.",
            contentHi = "द्विसदनीय विधानमंडल: विधानसभा (243 सीटें) और विधानपरिषद (75 सीटें)। लोकसभा: 40, राज्यसभा: 16। पंचायती राज में महिलाओं को 50% आरक्षण देने वाला बिहार पहला राज्य (2006) है। कर्पूरी ठाकुर को 2024 में भारत रत्न मिला।"
        )
    )
}
