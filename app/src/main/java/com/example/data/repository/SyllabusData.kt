package com.example.data.repository

import com.example.data.model.SemesterSyllabus
import com.example.data.model.Subject
import com.example.data.model.Technology

object SyllabusData {

    val technologies = listOf(
        Technology(
            id = "cmt",
            code = "66",
            nameEn = "Computer Technology",
            nameBn = "কম্পিউটার টেকনোলজি",
            shortName = "CMT",
            descriptionBn = "সফটওয়্যার, হার্ডওয়্যার, নেটওয়ার্কিং, ডাটাবেজ ও কৃত্রিম বুদ্ধিমত্তা সম্পর্কিত প্রকৌশল।"
        ),
        Technology(
            id = "civil",
            code = "64",
            nameEn = "Civil Technology",
            nameBn = "সিভিল টেকনোলজি",
            shortName = "CIVIL",
            descriptionBn = "ভবন নির্মাণ, রাস্তা ও সেতু ডিজাইন, সার্ভেয়িং ও স্ট্রাকচারাল ইঞ্জিনিয়ারিং।"
        ),
        Technology(
            id = "electrical",
            code = "67",
            nameEn = "Electrical Technology",
            nameBn = "ইলেকট্রিক্যাল টেকনোলজি",
            shortName = "EET",
            descriptionBn = "বিদ্যুৎ উৎপাদন, সঞ্চালন, মোটর-জেনারেটর, সুইচগিয়ার ও সাবস্টেশন প্রকৌশল।"
        ),
        Technology(
            id = "mechanical",
            code = "70",
            nameEn = "Mechanical Technology",
            nameBn = "মেকানিক্যাল টেকনোলজি",
            shortName = "MECH",
            descriptionBn = "যন্ত্রপাতি ডিজাইন, থার্মোডাইনামিক্স, সিএনসি মেশিন, পাওয়ার প্ল্যান্ট ও অটোমোবাইল।"
        )
    )

    fun getSyllabusForTech(techId: String): List<SemesterSyllabus> {
        return when (techId) {
            "cmt" -> computerSyllabus
            "civil" -> civilSyllabus
            "electrical" -> electricalSyllabus
            "mechanical" -> mechanicalSyllabus
            else -> computerSyllabus
        }
    }

    private val computerSyllabus = listOf(
        SemesterSyllabus(
            semesterNumber = 1,
            semesterNameBn = "১ম পর্ব (1st Semester)",
            totalCredit = 20.0,
            subjects = listOf(
                Subject("61011", "Engineering Drawing", "ইঞ্জিনিয়ারিং ড্রয়িং", 0, 6, 2.0, "বেসিক ড্রয়িং ও অর্থোগ্রাফিক প্রজেকশন"),
                Subject("66712", "Electrical Engineering Fundamentals", "ইলেকট্রিক্যাল ইঞ্জিনিয়ারিং ফান্ডামেন্টালস", 3, 3, 4.0, "সার্কিট ও কারেন্ট প্রবাহের মূল ধারণা"),
                Subject("66811", "Basic Electronics", "বেসিক ইলেকট্রনিক্স", 2, 3, 3.0, "সেমিকন্ডাক্টর ও ডায়োড লজিক"),
                Subject("65911", "Mathematics-1", "ম্যাথমেটিক্স-১", 3, 3, 4.0, "বীজগণিত ও ত্রিকোণমিতি"),
                Subject("65912", "Physics-1", "ফিজিক্স-১", 3, 3, 4.0, "বলবিদ্যা ও তাপগতিবিদ্যা"),
                Subject("65711", "Bangla", "বাংলা", 2, 2, 3.0, "মাতৃভাষা ও দাপ্তরিক যোগাযোগ")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 2,
            semesterNameBn = "২য় পর্ব (2nd Semester)",
            totalCredit = 21.0,
            subjects = listOf(
                Subject("66621", "Object Oriented Programming (C++)", "অবজেক্ট ওরিয়েন্টেড প্রোগ্রামিং (C++)", 2, 3, 3.0, "ক্লাস, অবজেক্ট ও ইনহেরিট্যান্স"),
                Subject("66821", "Electronic Devices & Circuits", "ইলেকট্রনিক ডিভাইসেস অ্যান্ড সার্কিট", 2, 3, 3.0, "ট্রানজিস্টর ও অ্যামপ্লিফায়ার সার্কিট"),
                Subject("66622", "Discrete Mathematics", "ডিসক্রিট ম্যাথমেটিক্স", 2, 0, 2.0, "সেট থিওরি, গ্রাফ থিওরি ও লজিক"),
                Subject("65921", "Mathematics-2", "ম্যাথমেটিক্স-২", 3, 3, 4.0, "ক্যালকুলাস ও ডিফারেন্সিয়াল সমীকরণ"),
                Subject("65922", "Physics-2", "ফিজিক্স-২", 3, 3, 4.0, "আলো, চুম্বকত্ব ও আধুনিক পদার্থবিজ্ঞান"),
                Subject("65722", "Communicative English", "কমিউনিকেটিভ ইংলিশ", 2, 2, 3.0, "স্পোকেন ও রিটেন প্রফেশনাল ইংরেজি"),
                Subject("65811", "Social Science", "সোশ্যাল সায়েন্স", 2, 0, 2.0, "অর্থনীতি ও নাগরিক দায়িত্ব")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 3,
            semesterNameBn = "৩য় পর্ব (3rd Semester)",
            totalCredit = 21.0,
            subjects = listOf(
                Subject("66631", "Data Structure & Algorithm", "ডাটা স্ট্রাকচার অ্যান্ড অ্যালগরিদম", 2, 3, 3.0, "অ্যারে, লিঙ্কড লিস্ট, স্ট্যাক ও কিউ"),
                Subject("66831", "Digital Electronics-1", "ডিজিটাল ইলেকট্রনিক্স-১", 2, 3, 3.0, "লজিক গেটস, বুলিয়ান বীজগণিত ও ফ্লিপ-ফ্লপ"),
                Subject("66632", "Web Development", "ওয়েব ডেভেলপমেন্ট", 1, 3, 2.0, "HTML5, CSS3 ও রেসপনসিভ ডিজাইন"),
                Subject("66633", "Java Programming", "জাভা প্রোগ্রামিং", 2, 3, 3.0, "কোর জাভা ও ইভেন্ট হ্যান্ডলিং"),
                Subject("65931", "Mathematics-3", "ম্যাথমেটিক্স-৩", 3, 3, 4.0, "ইন্টিগ্রাল ক্যালকুলাস ও ভেক্টর বিশ্লেষণ"),
                Subject("65913", "Chemistry", "কেমিস্ট্রি", 2, 3, 3.0, "রাসায়নিক বিক্রিয়া ও ধাতু নিষ্কাশন"),
                Subject("65851", "Accounting", "অ্যাকাউন্টিং", 2, 2, 3.0, "জাবেদা, খতিয়ান ও আর্থিক বিবরণী")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 4,
            semesterNameBn = "৪র্থ পর্ব (4th Semester)",
            totalCredit = 20.0,
            subjects = listOf(
                Subject("66641", "Database Management System (DBMS)", "ডাটাবেজ ম্যানেজমেন্ট সিস্টেম", 2, 3, 3.0, "SQL, রিলেশনাল ডাটাবেজ ও কোয়েরি"),
                Subject("66642", "Microprocessor & Interfacing", "মাইক্রোপ্রসেসর অ্যান্ড ইন্টারফেসিং", 2, 3, 3.0, "৮০৮৬ আর্কিটেকচার ও অ্যাসেম্বলি"),
                Subject("66643", "Data Communication", "ডাটা কমিউনিকেশন", 2, 3, 3.0, "সিগন্যাল এনকোডিং ও নেটওয়ার্ক ট্রান্সমিশন"),
                Subject("66644", "Operating System Fundamentals", "অপারেটিং সিস্টেম ফান্ডামেন্টালস", 2, 3, 3.0, "প্রসেস সিডিউলিং ও মেমোরি ম্যানেজমেন্ট"),
                Subject("66841", "Digital Electronics-2", "ডিজিটাল ইলেকট্রনিক্স-২", 2, 3, 3.0, "কাউন্টার, রেজিস্টার ও মেমোরি চিপ"),
                Subject("69054", "Environmental Studies", "পরিবেশ বিদ্যা", 2, 0, 2.0, "পরিবেশ সংরক্ষণ ও বর্জ্য ব্যবস্থাপনা"),
                Subject("65852", "Industrial Management", "ইন্ডাস্ট্রিয়াল ম্যানেজমেন্ট", 2, 2, 3.0, "উৎপাদন ও শিল্প কারখানা পরিচালনা")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 5,
            semesterNameBn = "৫ম পর্ব (5th Semester)",
            totalCredit = 21.0,
            subjects = listOf(
                Subject("66651", "Web Development (Full-Stack)", "ফুল স্ট্যাক ওয়েব ডেভেলপমেন্ট", 2, 3, 3.0, "জাভাস্ক্রিপ্ট, নোডজেএস ও ব্যাকএন্ড API"),
                Subject("66652", "Software Engineering", "সফটওয়্যার ইঞ্জিনিয়ারিং", 2, 3, 3.0, "SDLC, অ্যাজাইল মেথডোলজি ও টেস্টিং"),
                Subject("66653", "Python Programming", "পাইথন প্রোগ্রামিং", 2, 3, 3.0, "ডাটা প্রসেসিং, স্ক্রিপ্টিং ও লাইব্রেরি"),
                Subject("66654", "Computer Peripherals & Interfacing", "কম্পিউটার পেরিফেরালস", 2, 3, 3.0, "হার্ডওয়্যার ইন্টারফেসিং ও ট্রাবলশুটিং"),
                Subject("66655", "Computer Network & Switching", "কম্পিউটার নেটওয়ার্কিং ও সুইচিং", 2, 3, 3.0, "TCP/IP, সাবনেটিং, রাউটিং ও সুইচ"),
                Subject("65853", "Innovation & Entrepreneurship", "উদ্ভাবন ও উদ্যোক্তা উন্নয়ন", 2, 0, 2.0, "বিজনেস প্ল্যানিং ও স্টার্টআপ গাইড"),
                Subject("66656", "Cloud Computing Basics", "ক্লাউড কম্পিউটিং বেসিকস", 2, 3, 3.0, "ভার্চুয়ালাইজেশন ও ক্লাউড স্টোরেজ")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 6,
            semesterNameBn = "৬ষ্ঠ পর্ব (6th Semester)",
            totalCredit = 20.0,
            subjects = listOf(
                Subject("66661", "Advanced Database Management", "অ্যাডভান্সড ডাটাবেজ সিস্টেম", 2, 3, 3.0, "NoSQL, ট্রানজেকশন ও ইনডেক্সিং"),
                Subject("66662", "Mobile Application Development", "মোবাইল অ্যাপ্লিকেশন ডেভেলপমেন্ট", 2, 3, 3.0, "অ্যান্ড্রয়েড আর্কিটেকচার ও অ্যাপ ডিজাইন"),
                Subject("66663", "Cyber Security & Ethical Hacking", "সাইবার সিকিউরিটি ও এথিক্যাল হ্যাকিং", 2, 3, 3.0, "ক্রিপ্টোগ্রাফি, ফায়ারওয়াল ও সুরক্ষা"),
                Subject("66664", "Internet of Things (IoT)", "ইন্টারনেট অব থিংস (IoT)", 2, 3, 3.0, "আর্ডুইনো, রাস্পবেরি পাই ও সেন্সর নেটওয়ার্ক"),
                Subject("66665", "System Analysis & Design", "সিস্টেম অ্যানালাইসিস অ্যান্ড ডিজাইন", 2, 3, 3.0, "DFD, ERD ও সফটওয়্যার আর্কিটেকচার"),
                Subject("66666", "Digital Marketing & Freelancing", "ডিজিটাল মার্কেটিং ও ফ্রিল্যান্সিং", 1, 3, 2.0, "এসইও, অনলাইন পোর্টফোলিও ও মার্কেটপ্লেস"),
                Subject("66667", "Multimedia & Animation", "মাল্টিমিডিয়া অ্যান্ড অ্যানিমেশন", 1, 3, 2.0, "ভিজ্যুয়াল আর্ট ও ভিডিও এডিটিং")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 7,
            semesterNameBn = "৭ম পর্ব (7th Semester)",
            totalCredit = 18.0,
            subjects = listOf(
                Subject("66671", "Artificial Intelligence & Machine Learning", "আর্টিফিশিয়াল ইন্টেলিজেন্স ও এমএল", 2, 3, 3.0, "সুপারভাইজড ও আনসুপারভাইজড লার্নিং"),
                Subject("66672", "Engineering Project & Thesis", "প্রজেক্ট ওয়ার্ক ও ভাইভা", 0, 6, 2.0, "বাস্তবমুখী সফটওয়্যার বা হার্ডওয়্যার প্রকল্প"),
                Subject("66673", "E-Commerce & CMS", "ই-কমার্স ও সিএমএস", 2, 3, 3.0, "পেমেন্ট গেটওয়ে ও ওয়ার্ডপ্রেস ডেভেলপমেন্ট"),
                Subject("66674", "Computer Maintenance & Troubleshooting", "কম্পিউটার রক্ষণাবেক্ষণ", 1, 3, 2.0, "পিসি অ্যাসেম্বলি ও নেটওয়ার্ক সমস্যা সমাধান"),
                Subject("66675", "Network Administration", "নেটওয়ার্ক অ্যাডমিনিস্ট্রেশন", 2, 3, 3.0, "উইন্ডোজ ও লিনাক্স সার্ভার কনফিগারেশন"),
                Subject("66676", "Professional Ethics & Law", "প্রফেশনাল এথিক্স ও সাইবার আইন", 2, 0, 2.0, "আইটি আইন, কপিরাইট ও প্রকৌশল নীতি")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 8,
            semesterNameBn = "৮ম পর্ব (8th Semester)",
            totalCredit = 16.0,
            subjects = listOf(
                Subject("66681", "Industrial Training & Internship", "ইন্ডাস্ট্রিয়াল ট্রেনিং ও ইন্টার্নশিপ", 0, 0, 12.0, "শিল্প প্রতিষ্ঠানে বাস্তব কাজের প্রশিক্ষণ ও অভিজ্ঞতা"),
                Subject("66682", "Industrial Training Report & Defense", "ট্রেনিং রিপোর্ট ডিফেন্স ও ভাইভা", 0, 0, 4.0, "শিল্প প্রশিক্ষণ মূল্যায়ন ও ফাইনাল প্রেজেন্টেশন")
            )
        )
    )

    private val civilSyllabus = listOf(
        SemesterSyllabus(
            semesterNumber = 1,
            semesterNameBn = "১ম পর্ব (1st Semester)",
            totalCredit = 20.0,
            subjects = listOf(
                Subject("66411", "Civil Engineering Drawing", "সিভিল ইঞ্জিনিয়ারিং ড্রয়িং", 0, 6, 2.0, "প্ল্যান, এলিভেশন ও সেকশন ড্রয়িং"),
                Subject("66412", "Surveying-1", "সার্ভেয়িং-১", 2, 3, 3.0, "চেইন ও কম্পাস জরিপ পদ্ধতি"),
                Subject("65911", "Mathematics-1", "ম্যাথমেটিক্স-১", 3, 3, 4.0, "ত্রিকোণমিতি ও বীজগণিত"),
                Subject("65912", "Physics-1", "ফিজিক্স-১", 3, 3, 4.0, "বলবিদ্যা ও গতিসূত্র"),
                Subject("67011", "Basic Workshop Practice", "বেসিক ওয়ার্কশপ প্র্যাকটিস", 0, 6, 2.0, "কার্পেন্ট্রি ও মেটাল জয়েনিং"),
                Subject("65711", "Bangla", "বাংলা", 2, 2, 3.0, "বাংলা ব্যাকরণ ও রচনা")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 2,
            semesterNameBn = "২য় পর্ব (2nd Semester)",
            totalCredit = 21.0,
            subjects = listOf(
                Subject("66421", "Surveying-2", "সার্ভেয়িং-২", 2, 3, 3.0, "লেভেলিং ও থিওডোলাইট ব্যবহার"),
                Subject("66422", "Civil Engineering Materials", "সিভিল ইঞ্জিনিয়ারিং ম্যাটেরিয়ালস", 2, 3, 3.0, "সিমেন্ট, বালি, ইট ও রডের গুণাগুণ"),
                Subject("65921", "Mathematics-2", "ম্যাথমেটিক্স-২", 3, 3, 4.0, "ক্যালকুলাস ও মেট্রিক্স"),
                Subject("65922", "Physics-2", "ফিজিক্স-২", 3, 3, 4.0, "তরঙ্গ ও আলোকবিজ্ঞান"),
                Subject("66711", "Basic Electricity", "বেসিক ইলেকট্রিসিটি", 2, 3, 3.0, "বিদ্যুৎ সার্কিট ও ওয়ারিং"),
                Subject("65722", "Communicative English", "কমিউনিকেটিভ ইংলিশ", 2, 2, 3.0, "ইংরেজি কথোপকথন ও চিঠিপত্র")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 3,
            semesterNameBn = "৩য় পর্ব (3rd Semester)",
            totalCredit = 21.0,
            subjects = listOf(
                Subject("66431", "Advanced Surveying", "অ্যাডভান্সড সার্ভেয়িং", 2, 3, 3.0, "টোটাল স্টেশন ও জিপিএস সার্ভে"),
                Subject("66432", "Construction Process-1", "কনস্ট্রাকশন প্রসেস-১", 2, 3, 3.0, "ফাউন্ডেশন ও গাথুনি নির্মাণ কৌশল"),
                Subject("66433", "Mechanics of Structures", "মেকানিক্স অব স্ট্রাকচারস", 3, 3, 4.0, "মোমেন্ট, স্ট্রেস ও স্ট্রেইন হিসাব"),
                Subject("66434", "Estimating & Costing-1", "এস্টিমেটিং অ্যান্ড কস্টিং-১", 2, 3, 3.0, "বিল্ডিং নির্মাণ ব্যয় নির্ধারণ"),
                Subject("65931", "Mathematics-3", "ম্যাথমেটিক্স-৩", 3, 3, 4.0, "ডিফারেনশিয়াল ক্যালকুলাস"),
                Subject("65913", "Chemistry", "কেমিস্ট্রি", 2, 3, 3.0, "সিমেন্ট কেমিস্ট্রি ও ওয়াটার টেস্ট")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 4,
            semesterNameBn = "৪র্থ পর্ব (4th Semester)",
            totalCredit = 20.0,
            subjects = listOf(
                Subject("66441", "Structural Mechanics", "স্ট্রাকচারাল মেকানিক্স", 3, 3, 4.0, "বিম, কলাম ও ট্রাস বিশ্লেষণ"),
                Subject("66442", "Geotechnical Engineering", "জিওটেকনিক্যাল ইঞ্জিনিয়ারিং", 2, 3, 3.0, "মাটির ভারবহন ক্ষমতা ও সয়েল টেস্ট"),
                Subject("66443", "Estimating & Costing-2", "এস্টিমেটিং অ্যান্ড কস্টিং-২", 2, 3, 3.0, "আরসিসি কাজ ও রেট অ্যানালাইসিস"),
                Subject("66444", "CAD in Civil Engineering", "ক্যাড ইন সিভিল ইঞ্জিনিয়ারিং", 1, 3, 2.0, "অটোক্যাড দিয়ে ২ডি ড্রয়িং তৈরি"),
                Subject("66445", "Hydraulics & Fluid Mechanics", "হাইড্রোলিক্স ও ফ্লুইড মেকানিক্স", 2, 3, 3.0, "পাইপ ফ্লো ও ওপেন চ্যানেল ফ্লো"),
                Subject("69054", "Environmental Studies", "পরিবেশ বিদ্যা", 2, 0, 2.0, "পরিবেশ দূষণ নিয়ন্ত্রণ")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 5,
            semesterNameBn = "৫ম পর্ব (5th Semester)",
            totalCredit = 21.0,
            subjects = listOf(
                Subject("66451", "Design of Structure-1 (RCC)", "ডিজাইন অব স্ট্রাকচার-১ (RCC)", 3, 3, 4.0, "আরসিসি স্ল্যাব ও বিম ডিজাইন"),
                Subject("66452", "Transportation Engineering-1", "ট্রান্সপোর্টেশন ইঞ্জিনিয়ারিং-১", 2, 3, 3.0, "হাইওয়ে ও সড়ক নির্মাণ কৌশল"),
                Subject("66453", "Foundation Engineering", "ফাউন্ডেশন ইঞ্জিনিয়ারিং", 2, 3, 3.0, "পাইল ও রাফট ফাউন্ডেশন"),
                Subject("66454", "Water Resources Engineering", "ওয়াটার রিসোর্স ইঞ্জিনিয়ারিং", 2, 3, 3.0, "সেচ ও বন্যা নিয়ন্ত্রণ ব্যবস্থা"),
                Subject("65851", "Accounting", "অ্যাকাউন্টিং", 2, 2, 3.0, "বিল্ডার ও প্রজেক্ট হিসাব")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 6,
            semesterNameBn = "৬ষ্ঠ পর্ব (6th Semester)",
            totalCredit = 20.0,
            subjects = listOf(
                Subject("66461", "Design of Structure-2", "ডিজাইন অব স্ট্রাকচার-২", 3, 3, 4.0, "কলাম ও রিটেইনিং ওয়াল ডিজাইন"),
                Subject("66462", "Transportation Engineering-2", "ট্রান্সপোর্টেশন ইঞ্জিনিয়ারিং-২", 2, 3, 3.0, "রেলওয়ে ও ব্রিজ ইঞ্জিনিয়ারিং"),
                Subject("66463", "Environmental Engineering", "এনভায়রনমেন্টাল ইঞ্জিনিয়ারিং", 2, 3, 3.0, "পানি সরবরাহ ও স্যানিটেশন সিস্টেম"),
                Subject("66464", "Construction Management", "কনস্ট্রাকশন ম্যানেজমেন্ট", 2, 3, 3.0, "সিভিল সাইট তদারকি ও সেফটি")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 7,
            semesterNameBn = "৭ম পর্ব (7th Semester)",
            totalCredit = 18.0,
            subjects = listOf(
                Subject("66471", "Steel Structure Design", "স্টিল স্ট্রাকচার ডিজাইন", 3, 3, 4.0, "স্টিল ফ্রেম ও রুফ ট্রাস"),
                Subject("66472", "Civil Engineering Project", "সিভিল প্রজেক্ট ও ভাইভা", 0, 6, 2.0, "মডেল বা ফিল্ড রিসার্চ রিপোর্ট"),
                Subject("66473", "Quality Control in Construction", "কনস্ট্রাকশন কোয়ালিটি কন্ট্রোল", 2, 3, 3.0, "কনক্রিট টেস্ট ও সাইট স্পেসিফিকেশন"),
                Subject("65853", "Innovation & Entrepreneurship", "উদ্যোক্তা উন্নয়ন", 2, 0, 2.0, "কনস্ট্রাকশন ফার্ম গঠন গাইড")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 8,
            semesterNameBn = "৮ম পর্ব (8th Semester)",
            totalCredit = 16.0,
            subjects = listOf(
                Subject("66481", "Industrial Training (Civil)", "ইন্ডাস্ট্রিয়াল ট্রেনিং (সিভিল)", 0, 0, 12.0, "নির্মাণ প্রতিষ্ঠান বা এলজিইডিতে বাস্তব প্রশিক্ষণ"),
                Subject("66482", "Industrial Training Defense", "ট্রেনিং ডিফেন্স ও প্রেজেন্টেশন", 0, 0, 4.0, "ইন্টার্নশিপ মূল্যায়ন পরীক্ষা")
            )
        )
    )

    private val electricalSyllabus = listOf(
        SemesterSyllabus(
            semesterNumber = 1,
            semesterNameBn = "১ম পর্ব (1st Semester)",
            totalCredit = 20.0,
            subjects = listOf(
                Subject("66711", "Electrical Engineering Fundamentals-1", "ইলেকট্রিক্যাল ফান্ডামেন্টালস-১", 3, 3, 4.0, "ওহমের সূত্র ও ডিসি নেটওয়ার্ক"),
                Subject("66811", "Basic Electronics", "বেসিক ইলেকট্রনিক্স", 2, 3, 3.0, "পিএন জংশন ও রেকটিফায়ার"),
                Subject("61011", "Engineering Drawing", "ড্রয়িং", 0, 6, 2.0, "ইলেকট্রিক্যাল সিম্বল ও লেআউট"),
                Subject("65911", "Mathematics-1", "ম্যাথমেটিক্স-১", 3, 3, 4.0, "বীজগণিত ও পরিমিতি"),
                Subject("65912", "Physics-1", "ফিজিক্স-১", 3, 3, 4.0, "বলবিদ্যা ও মহাকর্ষ"),
                Subject("65711", "Bangla", "বাংলা", 2, 2, 3.0, "বাংলা সাহিত্য ও ব্যাকরণ")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 2,
            semesterNameBn = "২য় পর্ব (2nd Semester)",
            totalCredit = 21.0,
            subjects = listOf(
                Subject("66721", "Electrical Circuits-1", "ইলেকট্রিক্যাল সার্কিট-১", 3, 3, 4.0, "এসি সার্কিট, রেজোন্যান্স ও পাওয়ার ফ্যাক্টর"),
                Subject("66722", "Electrical Appliances & Wiring", "অ্যাপ্লায়েন্স ও ওয়্যারিং", 2, 3, 3.0, "হাউজ ওয়্যারিং ও লাইটিং লোড"),
                Subject("65921", "Mathematics-2", "ম্যাথমেটিক্স-২", 3, 3, 4.0, "ডিফারেনশিয়েশন ও ইন্টিগ্রেশন"),
                Subject("65922", "Physics-2", "ফিজিক্স-২", 3, 3, 4.0, "স্থির ও চলতড়িৎ বিদ্যা"),
                Subject("65913", "Chemistry", "কেমিস্ট্রি", 2, 3, 3.0, "ব্যাটারি কেমিস্ট্রি ও ইলেক্ট্রোলাইট")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 3,
            semesterNameBn = "৩য় পর্ব (3rd Semester)",
            totalCredit = 21.0,
            subjects = listOf(
                Subject("66731", "Electrical Circuits-2", "ইলেকট্রিক্যাল সার্কিট-২", 3, 3, 4.0, "পলিফেজ এসি সার্কিট ও স্টার-ডেল্টা"),
                Subject("66732", "Electrical Machine-1", "ইলেকট্রিক্যাল মেশিন-১", 3, 3, 4.0, "ডিসি মোটর ও ডিসি জেনারেটর"),
                Subject("66832", "Advanced Electronics", "অ্যাডভান্সড ইলেকট্রনিক্স", 2, 3, 3.0, "অপ-অ্যাম্প ও অসিলেটর"),
                Subject("66733", "Transmission & Distribution-1", "ট্রান্সমিশন অ্যান্ড ডিস্ট্রিবিউশন-১", 2, 3, 3.0, "ওভারহেড লাইন ও ইনসুলেটর"),
                Subject("65931", "Mathematics-3", "ম্যাথমেটিক্স-৩", 3, 3, 4.0, "ভেক্টর ক্যালকুলাস ও ম্যাট্রিক্স")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 4,
            semesterNameBn = "৪র্থ পর্ব (4th Semester)",
            totalCredit = 20.0,
            subjects = listOf(
                Subject("66741", "Electrical Machine-2", "ইলেকট্রিক্যাল মেশিন-২", 3, 3, 4.0, "সিঙ্গেল ও থ্রি-ফেজ ট্রান্সফরমার"),
                Subject("66742", "Generation of Electrical Power", "বিদ্যুৎ উৎপাদন প্রকৌশল", 2, 3, 3.0, "হাইড্রো, থার্মাল ও নিউক্লিয়ার পাওয়ার"),
                Subject("66841", "Industrial Electronics", "ইন্ডাস্ট্রিয়াল ইলেকট্রনিক্স", 2, 3, 3.0, "এসসিআর, ট্রায়াক ও ইনভার্টার ড্রাইভ"),
                Subject("66743", "Instrumentation & Measurement", "মেজারমেন্ট অ্যান্ড ইন্সট্রুমেন্টেশন", 2, 3, 3.0, "এনার্জি মিটার ও মেগার টেস্ট")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 5,
            semesterNameBn = "৫ম পর্ব (5th Semester)",
            totalCredit = 21.0,
            subjects = listOf(
                Subject("66751", "Switchgear & Protection", "সুইচগিয়ার অ্যান্ড প্রটেকশন", 3, 3, 4.0, "সার্কিট ব্রেকার, রিলে ও ফিউজ"),
                Subject("66752", "Transmission & Distribution-2", "ট্রান্সমিশন অ্যান্ড ডিস্ট্রিবিউশন-২", 2, 3, 3.0, "আন্ডারগ্রাউন্ড ক্যাবল ও সাবস্টেশন লোড"),
                Subject("66753", "PLC & Industrial Automation", "পিএলসি ও অটোমেশন", 2, 3, 3.0, "ল্যাডার লজিক ও ফ্যাক্টরি অটোমেশন"),
                Subject("66851", "Microprocessor & Interfacing", "মাইক্রোপ্রসেসর ইন্টারফেসিং", 2, 3, 3.0, "ইলেকট্রিক্যাল অটোমেশনে কন্ট্রোলার")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 6,
            semesterNameBn = "৬ষ্ঠ পর্ব (6th Semester)",
            totalCredit = 20.0,
            subjects = listOf(
                Subject("66761", "Power Plant Engineering", "পাওয়ার প্ল্যান্ট ইঞ্জিনিয়ারিং", 2, 3, 3.0, "লোড কার্ভ ও পাওয়ার প্ল্যান্ট অর্থনীতি"),
                Subject("66762", "Electrical Machine Design", "ইলেকট্রিক্যাল মেশিন ডিজাইন", 2, 3, 3.0, "ট্রান্সফরমার ও মোটর ওয়াইন্ডিং ডিজাইন"),
                Subject("66763", "Renewable Energy Technology", "নবায়নযোগ্য শক্তি প্রযুক্তি", 2, 3, 3.0, "সোলার পিভি সেল ও উইন্ড টারবাইন"),
                Subject("66764", "Substation Engineering", "সাবস্টেশন ইঞ্জিনিয়ারিং", 2, 3, 3.0, "গ্রিড সাবস্টেশন ও ট্রান্সফরমার বে")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 7,
            semesterNameBn = "৭ম পর্ব (7th Semester)",
            totalCredit = 18.0,
            subjects = listOf(
                Subject("66771", "Smart Grid & High Voltage", "স্মার্ট গ্রিড অ্যান্ড হাই ভোল্টেজ", 2, 3, 3.0, "এইচভিডিসি ও আধুনিক পাওয়ার গ্রিড"),
                Subject("66772", "Electrical Project & Viva", "ইলেকট্রিক্যাল প্রজেক্ট", 0, 6, 2.0, "অটোমেশন বা পাওয়ার সিস্টেম প্রজেক্ট"),
                Subject("66773", "Energy Auditing & Management", "এনার্জি অডিটিং ও সংরক্ষণ", 2, 3, 3.0, "শিল্প প্রতিষ্ঠানে বিদ্যুৎ অপচয় রোধ")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 8,
            semesterNameBn = "৮ম পর্ব (8th Semester)",
            totalCredit = 16.0,
            subjects = listOf(
                Subject("66781", "Industrial Training (Electrical)", "ইন্ডাস্ট্রিয়াল ট্রেনিং (ইলেকট্রিক্যাল)", 0, 0, 12.0, "পাওয়ার প্ল্যান্ট, নেসকো, ডেসকো বা সাবস্টেশনে বাস্তব কাজ"),
                Subject("66782", "Industrial Training Defense", "ট্রেনিং ডিফেন্স ও প্রেজেন্টেশন", 0, 0, 4.0, "ইন্টার্নশিপ রিপোর্ট ভাইভা")
            )
        )
    )

    private val mechanicalSyllabus = listOf(
        SemesterSyllabus(
            semesterNumber = 1,
            semesterNameBn = "১ম পর্ব (1st Semester)",
            totalCredit = 20.0,
            subjects = listOf(
                Subject("67011", "Mechanical Engineering Drawing", "মেকানিক্যাল ড্রয়িং", 0, 6, 2.0, "আইসোমেট্রিক ও পারসপেক্টিভ ড্রয়িং"),
                Subject("67012", "Machine Shop Practice-1", "মেশিন শপ প্র্যাকটিস-১", 0, 6, 2.0, "লেদ মেশিন ও ফাইলিং ওয়ার্ক"),
                Subject("65911", "Mathematics-1", "ম্যাথমেটিক্স-১", 3, 3, 4.0, "ফাংশন ও ত্রিকোণমিতি"),
                Subject("65912", "Physics-1", "ফিজিক্স-১", 3, 3, 4.0, "ঘূর্ণন গতি ও পদার্থের বৈশিষ্ট্য"),
                Subject("66711", "Basic Electricity", "বেসিক ইলেকট্রিসিটি", 2, 3, 3.0, "মোটর ও ইলেকট্রিক্যাল ড্রাইভ বেসিক"),
                Subject("65711", "Bangla", "বাংলা", 2, 2, 3.0, "দাপ্তরিক বাংলা ও ব্যাকরণ")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 2,
            semesterNameBn = "২য় পর্ব (2nd Semester)",
            totalCredit = 21.0,
            subjects = listOf(
                Subject("67021", "Foundry & Welding", "ফাউন্ড্রি ও ওয়েল্ডিং", 1, 6, 3.0, "আর্ক ওয়েল্ডিং ও গ্যাস কাটিং"),
                Subject("67022", "Machine Shop Practice-2", "মেশিন শপ প্র্যাকটিস-২", 0, 6, 2.0, "শেপার ও ড্রিলিং অপারেশন"),
                Subject("65921", "Mathematics-2", "ম্যাথমেটিক্স-২", 3, 3, 4.0, "অন্তরীকরণ ও যোগজীকরণ"),
                Subject("65922", "Physics-2", "ফিজিক্স-২", 3, 3, 4.0, "চৌম্বক আবেশ ও আধুনিক পদার্থবিজ্ঞান"),
                Subject("65913", "Chemistry", "কেমিস্ট্রি", 2, 3, 3.0, "ধাতুবিদ্যা ও ক্ষয়রোধ")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 3,
            semesterNameBn = "৩য় পর্ব (3rd Semester)",
            totalCredit = 21.0,
            subjects = listOf(
                Subject("67031", "Engineering Mechanics", "ইঞ্জিনিয়ারিং মেকানিক্স", 3, 3, 4.0, "স্ট্যাটিক্স ও ডাইনামিক্স সমস্যা সমাধান"),
                Subject("67032", "Metallurgy & Material Science", "মেটালার্জি অ্যান্ড ম্যাটেরিয়াল সায়েন্স", 2, 3, 3.0, "লোহা, অ্যালয় ও হিট ট্রিটমেন্ট"),
                Subject("67033", "Machine Shop Practice-3", "মেশিন শপ প্র্যাকটিস-৩", 0, 6, 2.0, "মিলিং ও প্রিসিশন গ্রাইন্ডিং"),
                Subject("67034", "Thermodynamics", "থার্মোডাইনামিক্স", 3, 3, 4.0, "গ্যাসের সূত্র ও হিট ইঞ্জিন সাইকেল"),
                Subject("65931", "Mathematics-3", "ম্যাথমেটিক্স-৩", 3, 3, 4.0, "আংশিক অন্তরীকরণ")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 4,
            semesterNameBn = "৪র্থ পর্ব (4th Semester)",
            totalCredit = 20.0,
            subjects = listOf(
                Subject("67041", "Strength of Materials", "স্ট্রেংথ অব ম্যাটেরিয়ালস", 3, 3, 4.0, "টর্শন, বেন্ডিং ও ডিফ্লেকশন হিসাব"),
                Subject("67042", "Fluid Mechanics & Machinery", "ফ্লুইড মেকানিক্স ও মেশিনারি", 3, 3, 4.0, "পাম্প, টারবাইন ও হাইড্রোলিক প্রেস"),
                Subject("67043", "Manufacturing Process", "ম্যানুফ্যাকচারিং প্রসেস", 2, 3, 3.0, "ঢালাই ও ফোরজিং টেকনোলজি"),
                Subject("67044", "Thermal Engineering", "থার্মাল ইঞ্জিনিয়ারিং", 2, 3, 3.0, "বয়লার, নজল ও বাষ্প টারবাইন")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 5,
            semesterNameBn = "৫ম পর্ব (5th Semester)",
            totalCredit = 21.0,
            subjects = listOf(
                Subject("67051", "Theory of Machines", "থিওরি অব মেশিনস", 3, 3, 4.0, "গিয়ার ট্রেন, ক্যাম ও ব্যালান্সিং"),
                Subject("67052", "Hydraulics & Pneumatics", "হাইড্রোলিক্স ও নিউমেটিক্স", 2, 3, 3.0, "সিলিন্ডার ও ভালভ কন্ট্রোল সার্কিট"),
                Subject("67053", "Tool Design & Jig-Fixture", "টুল ডিজাইন", 2, 3, 3.0, "কাটিং টুল ও ডাই মেকিং"),
                Subject("67054", "CAD / CAM", "ক্যাড / ক্যাম", 1, 3, 2.0, "সলিডওয়ার্কস ও ৩ডি কম্পিউটার ডিজাইন")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 6,
            semesterNameBn = "৬ষ্ঠ পর্ব (6th Semester)",
            totalCredit = 20.0,
            subjects = listOf(
                Subject("67061", "Machine Design", "মেশিন ডিজাইন", 3, 3, 4.0, "শ্যাফট, কাপলিং ও স্প্রিং ডিজাইন"),
                Subject("67062", "Refrigeration & Air Conditioning", "রেফ্রিজারেশন ও এয়ার কন্ডিশনিং", 2, 3, 3.0, "ভ্যাপার কম্প্রেশন ও এইচভিএসি সিস্টেম"),
                Subject("67063", "Power Plant Engineering", "পাওয়ার প্ল্যান্ট ইঞ্জিনিয়ারিং", 2, 3, 3.0, "আইসি ইঞ্জিন ও পাওয়ার উৎপাদন"),
                Subject("67064", "Automobile Engineering", "অটোমোবাইল ইঞ্জিনিয়ারিং", 2, 3, 3.0, "গাড়ির চেসিস, ব্রেক ও ট্রান্সমিশন")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 7,
            semesterNameBn = "৭ম পর্ব (7th Semester)",
            totalCredit = 18.0,
            subjects = listOf(
                Subject("67071", "CNC Machine & Automation", "সিএনসি মেশিন ও অটোমেশন", 2, 3, 3.0, "G-Code, M-Code ও রোবটিক্স"),
                Subject("67072", "Mechanical Project Work", "মেকানিক্যাল প্রজেক্ট", 0, 6, 2.0, "মেকানিক্যাল মডেল ও মেশিন প্রকল্প"),
                Subject("67073", "Maintenance Engineering", "মেইনটেন্যান্স ইঞ্জিনিয়ারিং", 2, 3, 3.0, "কারখানার যন্ত্রপাতি রক্ষনাবেক্ষণ ও লুব্রিকেশন")
            )
        ),
        SemesterSyllabus(
            semesterNumber = 8,
            semesterNameBn = "৮ম পর্ব (8th Semester)",
            totalCredit = 16.0,
            subjects = listOf(
                Subject("67081", "Industrial Training (Mechanical)", "ইন্ডাস্ট্রিয়াল ট্রেনিং (মেকানিক্যাল)", 0, 0, 12.0, "হেভি ইন্ডাস্ট্রি, টেক্সটাইল বা অটোমোবাইল কারখানায় ইন্টার্নশিপ"),
                Subject("67082", "Industrial Training Defense", "ট্রেনিং ডিফেন্স ও প্রেজেন্টেশন", 0, 0, 4.0, "শিল্প প্রশিক্ষণ মূল্যায়ন পরীক্ষা")
            )
        )
    )
}
