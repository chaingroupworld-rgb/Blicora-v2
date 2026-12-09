package com.example.data.repository

data class PolytechnicInstitute(
    val sl: Int,
    val nameEn: String,
    val nameBn: String,
    val type: String, // "Government" or "Private"
    val typeBn: String, // "সরকারি" or "বেসরকারি"
    val district: String,
    val latitude: Double,
    val longitude: Double
)

data class DepartmentCategory(
    val categoryNameBn: String,
    val departments: List<DepartmentItem>
)

data class DepartmentItem(
    val nameEn: String,
    val nameBn: String,
    val shortName: String
)

object PolytechnicDirectory {

    val departmentCategories = listOf(
        DepartmentCategory(
            categoryNameBn = "মূল ও সবচেয়ে জনপ্রিয় টেকনোলজি (Core Technologies)",
            departments = listOf(
                DepartmentItem("Civil Technology", "সিভিল টেকনোলজি", "CIVIL"),
                DepartmentItem("Electrical Technology", "ইলেকট্রিক্যাল টেকনোলজি", "EET"),
                DepartmentItem("Mechanical Technology", "মেকানিক্যাল টেকনোলজি", "MECH"),
                DepartmentItem("Computer Technology", "কম্পিউটার টেকনোলজি", "CMT"),
                DepartmentItem("Electronics Technology", "ইলেকট্রনিক্স টেকনোলজি", "ENT"),
                DepartmentItem("Power Technology", "পাওয়ার টেকনোলজি", "POWER"),
                DepartmentItem("Automobile Technology", "অটোমোবাইল টেকনোলজি", "AUTO"),
                DepartmentItem("Architecture Technology", "আর্কিটেকচার টেকনোলজি", "ARCH")
            )
        ),
        DepartmentCategory(
            categoryNameBn = "কম্পিউটার ও আইটি সম্পর্কিত বিশেষায়িত টেকনোলজি",
            departments = listOf(
                DepartmentItem("Computer Science and Technology (CST)", "কম্পিউটার সায়েন্স অ্যান্ড টেকনোলজি (CST)", "CST"),
                DepartmentItem("Data Telecommunication & Networking Technology (DTNT)", "ডাটা টেলিকমিউনিকেশন ও নেটওয়ার্কিং (DTNT)", "DTNT"),
                DepartmentItem("Telecommunication Technology", "টেলিকমিউনিকেশন টেকনোলজি", "TET")
            )
        ),
        DepartmentCategory(
            categoryNameBn = "কেমিক্যাল, ফুড ও বায়ো-সায়েন্স ভিত্তিক",
            departments = listOf(
                DepartmentItem("Chemical Technology", "কেমিক্যাল টেকনোলজি", "CHEM"),
                DepartmentItem("Food Technology", "ফুড টেকনোলজি", "FOOD"),
                DepartmentItem("Environmental Technology", "এনভায়রনমেন্টাল টেকনোলজি", "ENV"),
                DepartmentItem("Glass Technology", "গ্লাস টেকনোলজি", "GLASS"),
                DepartmentItem("Ceramic Technology", "সেরামিক টেকনোলজি", "CERAMIC")
            )
        ),
        DepartmentCategory(
            categoryNameBn = "টেক্সটাইল ও গার্মেন্টস সম্পর্কিত",
            departments = listOf(
                DepartmentItem("Textile Engineering / Technology", "টেক্সটাইল টেকনোলজি", "TEXTILE"),
                DepartmentItem("Garments Design & Pattern Making (GDPM)", "গার্মেন্টস ডিজাইন অ্যান্ড প্যাটার্ন মেকিং (GDPM)", "GDPM"),
                DepartmentItem("Apparel Manufacturing Technology (AMT)", "অ্যাপারেল ম্যানুফ্যাকচারিং টেকনোলজি (AMT)", "AMT")
            )
        ),
        DepartmentCategory(
            categoryNameBn = "ইলেক্ট্রোমেডিকেল ও স্পেশালাইজড টেকনোলজি",
            departments = listOf(
                DepartmentItem("Electro-Medical Technology", "ইলেক্ট্রোমেডিকেল টেকনোলজি", "EMED"),
                DepartmentItem("Instrumentation & Process Control Technology", "ইন্সট্রুমেন্টেশন অ্যান্ড প্রসেস কন্ট্রোল", "IPCT"),
                DepartmentItem("Mechatronics Technology", "মেকাট্রনিক্স টেকনোলজি", "MCT"),
                DepartmentItem("Refrigeration & Air Conditioning Technology (RAC)", "রেফ্রিজারেশন অ্যান্ড এয়ার কন্ডিশনিং (RAC)", "RAC")
            )
        ),
        DepartmentCategory(
            categoryNameBn = "মেরিন ও শিপবিল্ডিং সম্পর্কিত",
            departments = listOf(
                DepartmentItem("Marine Technology", "মেরিন টেকনোলজি", "MARINE"),
                DepartmentItem("Shipbuilding Technology", "শিপবিল্ডিং টেকনোলজি", "SHIP")
            )
        ),
        DepartmentCategory(
            categoryNameBn = "মাইনিং ও প্রিন্টিং",
            departments = listOf(
                DepartmentItem("Mining & Mine Survey Technology", "মাইনিং অ্যান্ড মাইন সার্ভে টেকনোলজি", "MINING"),
                DepartmentItem("Graphic Arts / Printing Technology", "গ্রাফিক আর্টস ও প্রিন্টিং টেকনোলজি", "PRINT")
            )
        ),
        DepartmentCategory(
            categoryNameBn = "সার্ভেইং ও কনস্ট্রাকশন",
            departments = listOf(
                DepartmentItem("Surveying Technology", "সার্ভেয়িং টেকনোলজি", "SURVEY"),
                DepartmentItem("Construction Technology", "কনস্ট্রাকশন টেকনোলজি", "CONST")
            )
        )
    )

    // Complete 179 Government & Private Polytechnic Institutes of Bangladesh
    val institutes = listOf(
        PolytechnicInstitute(1, "Advanced Engineering Institute (AEI)", "অ্যাডভান্সড ইঞ্জিনিয়ারিং ইনস্টিটিউট (AEI)", "Private", "বেসরকারি", "Dhaka", 23.7500, 90.3800),
        PolytechnicInstitute(2, "Ahsania Mission Institute of Technology", "আহছানিয়া মিশন ইনস্টিটিউট অব টেকনোলজি", "Private", "বেসরকারি", "Chattogram", 22.3419, 91.8155),
        PolytechnicInstitute(3, "Ahsanullah Institute of Information & Communication Technology (AIICT)", "আহছানউল্লাহ ইনস্টিটিউট অব আইসিটি (AIICT)", "Private", "বেসরকারি", "Tejgaon, Dhaka", 23.7635, 90.4067),
        PolytechnicInstitute(4, "Al-Haj Mockbul Hossain University College (Polytechnic)", "আল-হাজ্ব মকবুল হোসেন কলেজ (পলিটেকনিক)", "Private", "বেসরকারি", "Mohammadpur, Dhaka", 23.7658, 90.3584),
        PolytechnicInstitute(5, "B-MAC Polytechnic Institute", "বি-ম্যাক পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Jashore", 23.1634, 89.2078),
        PolytechnicInstitute(6, "BGC Trust Polytechnic Institute", "বিজিসি ট্রাস্ট পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Chandanaish, Chattogram", 22.2154, 92.0321),
        PolytechnicInstitute(7, "Bangladesh Institute of Glass and Ceramics", "বাংলাদেশ ইনস্টিটিউট অব গ্লাস অ্যান্ড সিরামিকস", "Government", "সরকারি", "Tejgaon, Dhaka", 23.7602, 90.3986),
        PolytechnicInstitute(8, "Bangladesh Institute of Science & Technology (BIST)", "বাংলাদেশ ইনস্টিটিউট অব সায়েন্স অ্যান্ড টেকনোলজি (BIST)", "Private", "বেসরকারি", "Kakrail, Dhaka", 23.7383, 90.4072),
        PolytechnicInstitute(9, "Bangladesh-Sweden Polytechnic Institute (BSPI)", "বাংলাদেশ-সুইডেন পলিটেকনিক ইনস্টিটিউট (BSPI)", "Government", "সরকারি", "Kaptai, Rangamati", 22.4962, 92.2227),
        PolytechnicInstitute(10, "Barguna Polytechnic Institute", "বরগুনা পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Barguna", 22.1587, 90.1198),
        PolytechnicInstitute(11, "Barguna Technical Institute", "বরগুনা টেকনিক্যাল ইনস্টিটিউট", "Private", "বেসরকারি", "Barguna", 22.1550, 90.1250),
        PolytechnicInstitute(12, "Barind Polytechnic Institute", "বরেন্দ্র পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Rajshahi", 24.3745, 88.6042),
        PolytechnicInstitute(13, "Barisal Ideal Polytechnic Institute", "বরিশাল আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Barishal", 22.7010, 90.3635),
        PolytechnicInstitute(14, "Barisal Institute of Technology (BIT)", "বরিশাল ইনস্টিটিউট অব টেকনোলজি (BIT)", "Private", "বেসরকারি", "Barishal", 22.6950, 90.3580),
        PolytechnicInstitute(15, "Barisal Polytechnic Institute (BPI)", "বরিশাল পলিটেকনিক ইনস্টিটিউট (BPI)", "Government", "সরকারি", "Aleanda, Barishal", 22.6892, 90.3584),
        PolytechnicInstitute(16, "Benapole Polytechnic Institute", "বেনাপোল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Benapole, Jashore", 23.0425, 88.8976),
        PolytechnicInstitute(17, "Bhola Ideal Polytechnic Institute", "ভোলা আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Bhola", 22.6859, 90.6482),
        PolytechnicInstitute(18, "Bhola Polytechnic Institute", "ভোলা পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Bhola Sadar, Bhola", 22.6565, 90.6384),
        PolytechnicInstitute(19, "Bogra Ideal Polytechnic Institute", "বগুড়া আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Bogura", 24.8465, 89.3730),
        PolytechnicInstitute(20, "Bogra Polytechnic Institute", "বগুড়া পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Sherpur Road, Bogura", 24.8236, 89.3671),
        PolytechnicInstitute(21, "Brahmanbaria Ideal Polytechnic Institute", "ব্রাহ্মণবাড়িয়া আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Brahmanbaria", 23.9610, 91.1120),
        PolytechnicInstitute(22, "Brahmanbaria Polytechnic Institute", "ব্রাহ্মণবাড়িয়া পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Brahmanbaria", 23.9961, 91.1105),
        PolytechnicInstitute(23, "Brahmaputra Polytechnic Institute", "ব্রহ্মপুত্র পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Mymensingh", 24.7539, 90.4078),
        PolytechnicInstitute(24, "Buro Technical & Polytechnic Institute", "ব্যুরো টেকনিক্যাল অ্যান্ড পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Tangail", 24.2513, 89.9167),
        PolytechnicInstitute(25, "Central Institute of Science and Technology (CIST)", "সেন্ট্রাল ইনস্টিটিউট অব সায়েন্স অ্যান্ড টেকনোলজি (CIST)", "Private", "বেসরকারি", "Dhaka", 23.7520, 90.3830),
        PolytechnicInstitute(26, "Chandpur Ideal Polytechnic Institute", "চাঁদপুর আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Chandpur", 23.2321, 90.6631),
        PolytechnicInstitute(27, "Chandpur Polytechnic Institute", "চাঁদপুর পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Kachua, Chandpur", 23.3512, 90.8911),
        PolytechnicInstitute(28, "Chapainawabganj Polytechnic Institute", "চাঁপাইনবাবগঞ্জ পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Baroghoria, Chapainawabganj", 24.6033, 88.2911),
        PolytechnicInstitute(29, "Chapainawabganj Technical Institute", "চাঁপাইনবাবগঞ্জ টেকনিক্যাল ইনস্টিটিউট", "Private", "বেসরকারি", "Chapainawabganj", 24.5965, 88.2750),
        PolytechnicInstitute(30, "Chattogram Institute of Technology", "চট্টগ্রাম ইনস্টিটিউট অব টেকনোলজি", "Private", "বেসরকারি", "Agrabad, Chattogram", 22.3255, 91.8123),
        PolytechnicInstitute(31, "Chittagong Mohila Polytechnic Institute", "চট্টগ্রাম মহিলা পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Halishahar, Chattogram", 22.3385, 91.7854),
        PolytechnicInstitute(32, "Chittagong Polytechnic Institute (CPI)", "চট্টগ্রাম পলিটেকনিক ইনস্টিটিউট (CPI)", "Government", "সরকারি", "Nasirabad, Chattogram", 22.3704, 91.8219),
        PolytechnicInstitute(33, "Chuadanga Polytechnic Institute (Private)", "চুয়াডাঙ্গা পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Chuadanga", 23.6425, 88.8521),
        PolytechnicInstitute(34, "City Polytechnic Institute, Chattogram", "সিটি পলিটেকনিক ইনস্টিটিউট, চট্টগ্রাম", "Private", "বেসরকারি", "Muradpur, Chattogram", 22.3654, 91.8312),
        PolytechnicInstitute(35, "City Polytechnic Institute, Gazipur", "সিটি পলিটেকনিক ইনস্টিটিউট, গাজীপুর", "Private", "বেসরকারি", "Joydebpur, Gazipur", 23.9989, 90.4204),
        PolytechnicInstitute(36, "City Polytechnic Institute, Khulna", "সিটি পলিটেকনিক ইনস্টিটিউট, খুলনা", "Private", "বেসরকারি", "Khalishpur, Khulna", 22.8489, 89.5392),
        PolytechnicInstitute(37, "City Polytechnic Institute, Narayanganj", "সিটি পলিটেকনিক ইনস্টিটিউট, নারায়ণগঞ্জ", "Private", "বেসরকারি", "Chashara, Narayanganj", 23.6238, 90.5003),
        PolytechnicInstitute(38, "Coastal Institute of Technology", "কোস্টাল ইনস্টিটিউট অব টেকনোলজি", "Private", "বেসরকারি", "Cox's Bazar", 21.4390, 91.9754),
        PolytechnicInstitute(39, "Comilla Polytechnic Institute", "কুমিল্লা পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Kotbari, Cumilla", 23.4389, 91.1378),
        PolytechnicInstitute(40, "Comilla Private Polytechnic Institute", "কুমিল্লা প্রাইভেট পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Kandirpar, Cumilla", 23.4607, 91.1809),
        PolytechnicInstitute(41, "Cox's Bazar Ideal Polytechnic Institute", "কক্সবাজার আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Cox's Bazar", 21.4312, 91.9823),
        PolytechnicInstitute(42, "Cox's Bazar Polytechnic Institute", "কক্সবাজার পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Link Road, Cox's Bazar", 21.4256, 92.0112),
        PolytechnicInstitute(43, "Daffodil Polytechnic Institute (DPI)", "ড্যাফোডিল পলিটেকনিক ইনস্টিটিউট (DPI)", "Private", "বেসরকারি", "Dhanmondi, Dhaka", 23.7538, 90.3776),
        PolytechnicInstitute(44, "Dhaka Institute of Technology (DIT)", "ঢাকা ইনস্টিটিউট অব টেকনোলজি (DIT)", "Private", "বেসরকারি", "Jatrabari, Dhaka", 23.7104, 90.4342),
        PolytechnicInstitute(45, "Dhaka Mohila Polytechnic Institute", "ঢাকা মহিলা পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Sher-e-Bangla Nagar, Dhaka", 23.7781, 90.3752),
        PolytechnicInstitute(46, "Dhaka Polytechnic Institute (DPI)", "ঢাকা পলিটেকনিক ইনস্টিটিউট (DPI)", "Government", "সরকারি", "Tejgaon, Dhaka", 23.7589, 90.4003),
        PolytechnicInstitute(47, "Dhamrai Polytechnic Institute", "ধামরাই পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Dhamrai, Dhaka", 23.9189, 90.2134),
        PolytechnicInstitute(48, "Dhanbari Polytechnic Institute", "ধনবাড়ী পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Dhanbari, Tangail", 24.6789, 89.8765),
        PolytechnicInstitute(49, "Dhanmondi Ideal Polytechnic Institute", "ধানমন্ডি আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Dhanmondi, Dhaka", 23.7465, 90.3750),
        PolytechnicInstitute(50, "Dinajpur Ideal Polytechnic Institute", "দিনাজপুর আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Dinajpur", 25.6279, 88.6332),
        PolytechnicInstitute(51, "Dinajpur Polytechnic Institute", "দিনাজপুর পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Sujapur, Dinajpur", 25.6367, 88.6534),
        PolytechnicInstitute(52, "Faridpur Ideal Polytechnic Institute", "ফরিদপুর আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Faridpur", 23.6071, 89.8429),
        PolytechnicInstitute(53, "Faridpur Polytechnic Institute", "ফরিদপুর পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Baitul Aman, Faridpur", 23.5932, 89.8256),
        PolytechnicInstitute(54, "Feni Computer Institute", "ফেনী কম্পিউটার ইনস্টিটিউট", "Government", "সরকারি", "Ranirhat, Feni", 23.0234, 91.3912),
        PolytechnicInstitute(55, "Feni Ideal Polytechnic Institute", "ফেনী আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Feni", 23.0189, 91.4010),
        PolytechnicInstitute(56, "Feni National Institute of Technology", "ফেনী ন্যাশনাল ইনস্টিটিউট অব টেকনোলজি", "Private", "বেসরকারি", "Feni", 23.0150, 91.3950),
        PolytechnicInstitute(57, "Feni Polytechnic Institute", "ফেনী পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Feni Sadar, Feni", 23.0178, 91.3985),
        PolytechnicInstitute(58, "Gaibandha Ideal Polytechnic Institute", "গাইবান্ধা আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Gaibandha", 25.3297, 89.5412),
        PolytechnicInstitute(59, "Gazipur Ideal Polytechnic Institute", "গাজীপুর আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Gazipur Sadar, Gazipur", 24.0023, 90.4256),
        PolytechnicInstitute(60, "Gazipur Polytechnic Institute (Private)", "গাজীপুর পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Gazipur", 23.9950, 90.4180),
        PolytechnicInstitute(61, "Global Polytechnic Institute", "গ্লোবাল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Barishal", 22.7050, 90.3610),
        PolytechnicInstitute(62, "Gopalganj Ideal Polytechnic Institute", "গোপালগঞ্জ আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Gopalganj", 23.0089, 89.8276),
        PolytechnicInstitute(63, "Gopalganj Polytechnic Institute", "গোপালগঞ্জ পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Chandradighalia, Gopalganj", 23.0212, 89.8654),
        PolytechnicInstitute(64, "Graphic Arts Institute", "গ্রাফিক আর্টস ইনস্টিটিউট", "Government", "সরকারি", "Mohammadpur, Dhaka", 23.7548, 90.3621),
        PolytechnicInstitute(65, "Green Hill Polytechnic Institute", "গ্রিন হিল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Subidbazar, Sylhet", 24.9045, 91.8621),
        PolytechnicInstitute(66, "Habiganj Ideal Polytechnic Institute", "হবিগঞ্জ আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Habiganj", 24.3821, 91.4150),
        PolytechnicInstitute(67, "Habiganj Polytechnic Institute", "হবিগঞ্জ পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Gopaya, Habiganj", 24.4023, 91.4312),
        PolytechnicInstitute(68, "ITM Polytechnic Institute", "আইটিএম পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Mymensingh", 24.7510, 90.4120),
        PolytechnicInstitute(69, "Imperial Polytechnic Institute", "ইম্পেরিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Mirpur, Dhaka", 23.8050, 90.3680),
        PolytechnicInstitute(70, "Infra Polytechnic Institute", "ইনফ্রা পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Barishal Sadar, Barishal", 22.7082, 90.3541),
        PolytechnicInstitute(71, "Institute of Computer Science & Technology (ICST), Dhaka", "আইসিএসটি পলিটেকনিক, ঢাকা", "Private", "বেসরকারি", "Dhaka", 23.7420, 90.3850),
        PolytechnicInstitute(72, "Institute of Computer Science & Technology (ICST), Feni", "আইসিএসটি পলিটেকনিক, ফেনী", "Private", "বেসরকারি", "Masterpara, Feni", 23.0142, 91.4021),
        PolytechnicInstitute(73, "Institute of Information Technology (IIT), Rajshahi", "আইআইটি রাজশাহী", "Private", "বেসরকারি", "Rajshahi", 24.3705, 88.5980),
        PolytechnicInstitute(74, "International Institute of Technology (IIT)", "ইন্টারন্যাশনাল ইনস্টিটিউট অব টেকনোলজি", "Private", "বেসরকারি", "Motijheel, Dhaka", 23.7315, 90.4190),
        PolytechnicInstitute(75, "Jalalabad Polytechnic Institute", "জালালাবাদ পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Sylhet", 24.8912, 91.8745),
        PolytechnicInstitute(76, "Jamalpur Imperial Polytechnic Institute", "জামালপুর ইম্পেরিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Jamalpur", 24.9210, 89.9450),
        PolytechnicInstitute(77, "Jamalpur Polytechnic Institute", "জামালপুর পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Beltia, Jamalpur", 24.9089, 89.9612),
        PolytechnicInstitute(78, "Jashore Ideal Polytechnic Institute", "যশোর আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Jashore", 23.1689, 89.2134),
        PolytechnicInstitute(79, "Jessore Institute of Technology", "যশোর ইনস্টিটিউট অব টেকনোলজি", "Private", "বেসরকারি", "Jashore", 23.1610, 89.2050),
        PolytechnicInstitute(80, "Jessore Polytechnic Institute", "যশোর পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Sheikhhati, Jashore", 23.1756, 89.1865),
        PolytechnicInstitute(81, "Jhenaidah City Polytechnic Institute", "ঝিনাইদহ সিটি পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Jhenaidah", 23.5412, 89.1789),
        PolytechnicInstitute(82, "Jhenaidah Polytechnic Institute", "ঝিনাইদহ পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Jhenaidah Sadar, Jhenaidah", 23.5321, 89.1623),
        PolytechnicInstitute(83, "Kaliakair Polytechnic Institute", "কালিয়াকৈর পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Kaliakair, Gazipur", 24.0723, 90.2189),
        PolytechnicInstitute(84, "Khan Jahan Ali Polytechnic Institute", "খান জাহান আলী পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Khulna", 22.8312, 89.5421),
        PolytechnicInstitute(85, "Khulna Institute of Technology", "খুলনা ইনস্টিটিউট অব টেকনোলজি", "Private", "বেসরকারি", "Khulna", 22.8250, 89.5510),
        PolytechnicInstitute(86, "Khulna Mohila Polytechnic Institute", "খুলনা মহিলা পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Khalishpur, Khulna", 22.8534, 89.5312),
        PolytechnicInstitute(87, "Khulna Polytechnic Institute (KPI)", "খুলনা পলিটেকনিক ইনস্টিটিউট (KPI)", "Government", "সরকারি", "Khalishpur, Khulna", 22.8589, 89.5345),
        PolytechnicInstitute(88, "Kishoreganj Ideal Polytechnic Institute", "কিশোরগঞ্জ আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Kishoreganj", 24.4389, 90.7780),
        PolytechnicInstitute(89, "Kishoreganj Polytechnic Institute", "কিশোরগঞ্জ পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Karimganj, Kishoreganj", 24.4589, 90.8421),
        PolytechnicInstitute(90, "Kurigram Ideal Polytechnic Institute", "কুড়িগ্রাম আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Kurigram", 25.8110, 89.6420),
        PolytechnicInstitute(91, "Kurigram Polytechnic Institute", "কুড়িগ্রাম পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Kurigram Sadar, Kurigram", 25.8078, 89.6389),
        PolytechnicInstitute(92, "Kushtia City Polytechnic Institute", "কুষ্টিয়া সিটি পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Kushtia", 23.9012, 89.1256),
        PolytechnicInstitute(93, "Kushtia Ideal Polytechnic Institute", "কুষ্টিয়া আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Kushtia", 23.9080, 89.1190),
        PolytechnicInstitute(94, "Kushtia Polytechnic Institute", "কুষ্টিয়া পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Majuampur, Kushtia", 23.9123, 89.1312),
        PolytechnicInstitute(95, "Laksam Polytechnic Institute", "লাকসাম পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Laksam, Cumilla", 23.2412, 91.1245),
        PolytechnicInstitute(96, "Lakshmipur Ideal Polytechnic Institute", "লক্ষ্মীপুর আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Lakshmipur", 22.9465, 90.8410),
        PolytechnicInstitute(97, "Lakshmipur Polytechnic Institute", "লক্ষ্মীপুর পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Baishsree, Lakshmipur", 22.9512, 90.8289),
        PolytechnicInstitute(98, "Magura Ideal Polytechnic Institute", "মাগুরা আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Magura", 23.4890, 89.4210),
        PolytechnicInstitute(99, "Magura Polytechnic Institute", "মাগুরা পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Magura Sadar, Magura", 23.4912, 89.4123),
        PolytechnicInstitute(100, "Mangrove Institute of Science & Technology", "ম্যানগ্রোভ ইনস্টিটিউট অব সায়েন্স অ্যান্ড টেকনোলজি", "Private", "বেসরকারি", "Boira, Khulna", 22.8378, 89.5367),
        PolytechnicInstitute(101, "Manikganj Polytechnic Institute (Private)", "মানিকগঞ্জ পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Manikganj", 23.8612, 90.0045),
        PolytechnicInstitute(102, "Meherpur Technical Institute", "মেহেরপুর টেকনিক্যাল ইনস্টিটিউট", "Private", "বেসরকারি", "Meherpur", 23.7712, 88.6321),
        PolytechnicInstitute(103, "Metropolitan Polytechnic Institute", "মেট্রোপলিটন পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Zindabazar, Sylhet", 24.8965, 91.8712),
        PolytechnicInstitute(104, "Mirpur Polytechnic Institute", "মিরপুর পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Mirpur-10, Dhaka", 23.8067, 90.3689),
        PolytechnicInstitute(105, "Model Polytechnic Institute", "মডেল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Mirpur, Dhaka", 23.8012, 90.3645),
        PolytechnicInstitute(106, "Modern Polytechnic Institute, Cumilla", "মডার্ন পলিটেকনিক ইনস্টিটিউট, কুমিল্লা", "Private", "বেসরকারি", "Cumilla", 23.4620, 91.1750),
        PolytechnicInstitute(107, "Modern Polytechnic Institute, Farmgate", "মডার্ন পলিটেকনিক ইনস্টিটিউট, ফার্মগেট", "Private", "বেসরকারি", "Farmgate, Dhaka", 23.7580, 90.3880),
        PolytechnicInstitute(108, "Moulvibazar Ideal Polytechnic Institute", "মৌলভীবাজার আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Moulvibazar", 24.4850, 91.7710),
        PolytechnicInstitute(109, "Moulvibazar Polytechnic Institute", "মৌলভীবাজার পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Sreemangal Road, Moulvibazar", 24.4723, 91.7634),
        PolytechnicInstitute(110, "Munshiganj Ideal Institute of Technology", "মুন্সীগঞ্জ আইডিয়াল ইনস্টিটিউট অব টেকনোলজি", "Private", "বেসরকারি", "Munshiganj", 23.5489, 90.5312),
        PolytechnicInstitute(111, "Munshiganj Polytechnic Institute", "মুন্সীগঞ্জ পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Mirkadim, Munshiganj", 23.5612, 90.5189),
        PolytechnicInstitute(112, "Mymensingh Ideal Polytechnic Institute", "ময়মনসিংহ আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Mymensingh Sadar, Mymensingh", 24.7565, 90.3980),
        PolytechnicInstitute(113, "Mymensingh Polytechnic Institute", "ময়মনসিংহ পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Maskanda, Mymensingh", 24.7412, 90.4156),
        PolytechnicInstitute(114, "Naogaon Ideal Polytechnic Institute", "নওগাঁ আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Naogaon", 24.8012, 88.9450),
        PolytechnicInstitute(115, "Naogaon Polytechnic Institute", "নওগাঁ পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Dhamoirhat Road, Naogaon", 24.8145, 88.9512),
        PolytechnicInstitute(116, "Narayanganj Ideal Polytechnic Institute", "নারায়ণগঞ্জ আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Narayanganj Sadar", 23.6210, 90.5045),
        PolytechnicInstitute(117, "Narsingdi Ideal Polytechnic Institute", "নরসিংদী আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Narsingdi", 23.9212, 90.7210),
        PolytechnicInstitute(118, "Narsingdi Polytechnic Institute", "নরসিংদী পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Velanagar, Narsingdi", 23.9356, 90.7189),
        PolytechnicInstitute(119, "National Institute of Technology (NIT), Chattogram", "ন্যাশনাল ইনস্টিটিউট অব টেকনোলজি (NIT), চট্টগ্রাম", "Private", "বেসরকারি", "Chawkbazar, Chattogram", 22.3589, 91.8389),
        PolytechnicInstitute(120, "National Institute of Technology (NIT), Dhaka", "ন্যাশনাল ইনস্টিটিউট অব টেকনোলজি (NIT), ঢাকা", "Private", "বেসরকারি", "Panthapath, Dhaka", 23.7512, 90.3867),
        PolytechnicInstitute(121, "National Institute of Technology, Bogura", "ন্যাশনাল ইনস্টিটিউট অব টেকনোলজি, বগুড়া", "Private", "বেসরকারি", "Bogura", 24.8510, 89.3680),
        PolytechnicInstitute(122, "Natore Ideal Polytechnic Institute", "নাটোর আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Natore", 24.4123, 88.9812),
        PolytechnicInstitute(123, "Netrokona Ideal Polytechnic Institute", "নেত্রকোনা আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Netrokona", 24.8812, 90.7256),
        PolytechnicInstitute(124, "Nilphamari Polytechnic Institute (Private)", "নীলফামারী পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Nilphamari", 25.9389, 88.8478),
        PolytechnicInstitute(125, "North Bengal Technical Institute", "নর্থ বেঙ্গল টেকনিক্যাল ইনস্টিটিউট", "Private", "বেসরকারি", "Bogura", 24.8420, 89.3750),
        PolytechnicInstitute(126, "North Western Polytechnic Institute", "নর্থ ওয়েস্টার্ন পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Khulna", 22.8410, 89.5450),
        PolytechnicInstitute(127, "Northbengal Institute of Technology", "নর্থবেঙ্গল ইনস্টিটিউট অব টেকনোলজি", "Private", "বেসরকারি", "Rangpur", 25.7512, 89.2456),
        PolytechnicInstitute(128, "Pabna Ideal Polytechnic Institute", "পাবনা আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Pabna", 24.0112, 89.2489),
        PolytechnicInstitute(129, "Pabna Institute of Engineering & Technology", "পাবনা ইনস্টিটিউট অব ইঞ্জিনিয়ারিং অ্যান্ড টেকনোলজি", "Private", "বেসরকারি", "Pabna", 24.0080, 89.2410),
        PolytechnicInstitute(130, "Pabna Polytechnic Institute", "পাবনা পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Pabna Sadar, Pabna", 24.0156, 89.2312),
        PolytechnicInstitute(131, "Patiya Polytechnic Institute", "পটিয়া পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Patiya, Chattogram", 22.2989, 91.9789),
        PolytechnicInstitute(132, "Patuakhali Ideal Polytechnic Institute", "পটুয়াখালী আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Patuakhali", 22.3610, 90.3340),
        PolytechnicInstitute(133, "Patuakhali Polytechnic Institute", "পটুয়াখালী পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Patuakhali Sadar, Patuakhali", 22.3689, 90.3212),
        PolytechnicInstitute(134, "Pirojpur Polytechnic Institute (Private)", "পিরোজপুর পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Pirojpur", 22.5812, 89.9756),
        PolytechnicInstitute(135, "Port City Polytechnic Institute", "পোর্ট সিটি পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Chattogram", 22.3312, 91.8210),
        PolytechnicInstitute(136, "Premier Institute of Technology", "প্রিমিয়ার ইনস্টিটিউট অব টেকনোলজি", "Private", "বেসরকারি", "Chattogram", 22.3450, 91.8280),
        PolytechnicInstitute(137, "Presidency Polytechnic Institute", "প্রেসিডেন্সি পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Dhaka", 23.7610, 90.3710),
        PolytechnicInstitute(138, "Prime Polytechnic Institute", "প্রাইম পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Rangpur", 25.7489, 89.2389),
        PolytechnicInstitute(139, "Rajshahi Ideal Polytechnic Institute", "রাজশাহী আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Rajshahi Sadar, Rajshahi", 24.3721, 88.6012),
        PolytechnicInstitute(140, "Rajshahi Institute of Technology (RIT)", "রাজশাহী ইনস্টিটিউট অব টেকনোলজি (RIT)", "Private", "বেসরকারি", "Rajshahi", 24.3680, 88.6050),
        PolytechnicInstitute(141, "Rajshahi Mohila Polytechnic Institute", "রাজশাহী মহিলা পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Nawdapara, Rajshahi", 24.3912, 88.6189),
        PolytechnicInstitute(142, "Rajshahi Polytechnic Institute (RPI)", "রাজশাহী পলিটেকনিক ইনস্টিটিউট (RPI)", "Government", "সরকারি", "Sapura, Rajshahi", 24.3845, 88.6123),
        PolytechnicInstitute(143, "Rangpur Ideal Polytechnic Institute", "রংপুর আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Rangpur Sadar, Rangpur", 25.7456, 89.2512),
        PolytechnicInstitute(144, "Rangpur Polytechnic Institute", "রংপুর পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Jail Road, Rangpur", 25.7612, 89.2389),
        PolytechnicInstitute(145, "Royal Polytechnic Institute", "রয়্যাল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Tangail", 24.2580, 89.9210),
        PolytechnicInstitute(146, "Ruposhi Bangla Polytechnic Institute", "রূপসী বাংলা পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Cumilla", 23.4580, 91.1710),
        PolytechnicInstitute(147, "SAIC Institute of Management & Technology (SIMT)", "সাইক ইনস্টিটিউট অব ম্যানেজমেন্ট অ্যান্ড টেকনোলজি (SIMT)", "Private", "বেসরকারি", "Mirpur-14, Dhaka", 23.8112, 90.3789),
        PolytechnicInstitute(148, "Saidpur Polytechnic Institute", "সৈয়দপুর পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Saidpur, Nilphamari", 25.7789, 88.8912),
        PolytechnicInstitute(149, "Satkhira Ideal Polytechnic Institute", "সাতক্ষীরা আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Satkhira", 22.7189, 89.0756),
        PolytechnicInstitute(150, "Satkhira Polytechnic Institute", "সাতক্ষীরা পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Labsa, Satkhira", 22.7245, 89.0689),
        PolytechnicInstitute(151, "Savar Polytechnic Institute", "সাভার পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Savar, Dhaka", 23.8456, 90.2612),
        PolytechnicInstitute(152, "Setabganj Polytechnic Institute", "সেতাবগঞ্জ পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Setabganj, Dinajpur", 25.8210, 88.4689),
        PolytechnicInstitute(153, "Shariatpur Polytechnic Institute", "শরীয়তপুর পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Burirhat, Shariatpur", 23.2289, 90.3412),
        PolytechnicInstitute(154, "Sherpur Ideal Polytechnic Institute", "শেরপুর আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Sherpur", 25.0210, 90.0150),
        PolytechnicInstitute(155, "Sherpur Polytechnic Institute", "শেরপুর পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Sherpur Sadar, Sherpur", 25.0189, 90.0123),
        PolytechnicInstitute(156, "Sherpur Polytechnic Institute (Private)", "শেরপুর পলিটেকনিক ইনস্টিটিউট (বগুড়া)", "Private", "বেসরকারি", "Sherpur, Bogura", 24.6712, 89.4189),
        PolytechnicInstitute(157, "Shyamoli Ideal Polytechnic Institute (SIPI), Chattogram", "শ্যামলী আইডিয়াল পলিটেকনিক (SIPI), চট্টগ্রাম", "Private", "বেসরকারি", "Nasirabad, Chattogram", 22.3680, 91.8245),
        PolytechnicInstitute(158, "Shyamoli Ideal Polytechnic Institute (SIPI), Dhaka", "শ্যামলী আইডিয়াল পলিটেকনিক (SIPI), ঢাকা", "Private", "বেসরকারি", "Shyamoli, Dhaka", 23.7712, 90.3654),
        PolytechnicInstitute(159, "Sirajganj Ideal Polytechnic Institute", "সিরাজগঞ্জ আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Sirajganj", 24.4560, 89.7080),
        PolytechnicInstitute(160, "Sirajganj Polytechnic Institute", "সিরাজগঞ্জ পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Kazipur, Sirajganj", 24.6412, 89.6523),
        PolytechnicInstitute(161, "Sitakunda Polytechnic Institute", "সীতাকুণ্ড পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Sitakunda, Chattogram", 22.6189, 91.6621),
        PolytechnicInstitute(162, "Sonargaon Polytechnic Institute", "সোনারগাঁও পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Sonargaon, Narayanganj", 23.6450, 90.5980),
        PolytechnicInstitute(163, "South Asia Polytechnic Institute", "সাউথ এশিয়া পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Mohammadpur, Dhaka", 23.7615, 90.3605),
        PolytechnicInstitute(164, "Standard Polytechnic Institute", "স্ট্যান্ডার্ড পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Fatullah, Narayanganj", 23.6380, 90.4950),
        PolytechnicInstitute(165, "Sunamganj Polytechnic Institute (Private)", "সুনামগঞ্জ পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Sunamganj", 25.0689, 91.4012),
        PolytechnicInstitute(166, "Surma Valley Polytechnic Institute", "সুরমা ভ্যালি পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Sylhet", 24.8980, 91.8650),
        PolytechnicInstitute(167, "Sylhet Ideal Polytechnic Institute", "সিলেট আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Sylhet Sadar, Sylhet", 24.8923, 91.8689),
        PolytechnicInstitute(168, "Sylhet Polytechnic Institute (SPI)", "সিলেট পলিটেকনিক ইনস্টিটিউট (SPI)", "Government", "সরকারি", "Technical Road, Sylhet", 24.8812, 91.8923),
        PolytechnicInstitute(169, "TMSS Polytechnic Institute", "টিএমএসএস পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Thengamara, Bogura", 24.8892, 89.3621),
        PolytechnicInstitute(170, "Tangail Ideal Polytechnic Institute", "টাঙ্গাইল আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Tangail Sadar, Tangail", 24.2545, 89.9245),
        PolytechnicInstitute(171, "Tangail Polytechnic Institute", "টাঙ্গাইল পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Deotail, Tangail", 24.2689, 89.9123),
        PolytechnicInstitute(172, "Technical Training & Technology Institute", "টেকনিক্যাল ট্রেনিং অ্যান্ড টেকনোলজি ইনস্টিটিউট", "Private", "বেসরকারি", "Savar, Dhaka", 23.8512, 90.2589),
        PolytechnicInstitute(173, "Thakurgaon Ideal Polytechnic Institute", "ঠাকুরগাঁও আইডিয়াল পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Thakurgaon", 26.0312, 88.4621),
        PolytechnicInstitute(174, "Thakurgaon Polytechnic Institute", "ঠাকুরগাঁও পলিটেকনিক ইনস্টিটিউট", "Government", "সরকারি", "Thakurgaon Sadar, Thakurgaon", 26.0412, 88.4523),
        PolytechnicInstitute(175, "Tongi Polytechnic Institute", "টঙ্গী পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Tongi, Gazipur", 23.8989, 90.4012),
        PolytechnicInstitute(176, "Udayan Polytechnic Institute", "উদয়ন পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Rajshahi", 24.3750, 88.6110),
        PolytechnicInstitute(177, "United Polytechnic Institute", "ইউনাইটেড পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Rampura, Dhaka", 23.7620, 90.4180),
        PolytechnicInstitute(178, "Uttara Polytechnic Institute", "উত্তরা পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Uttara, Dhaka", 23.8712, 90.3956),
        PolytechnicInstitute(179, "Vision Polytechnic Institute", "ভিশন পলিটেকনিক ইনস্টিটিউট", "Private", "বেসরকারি", "Dhanmondi, Dhaka", 23.7489, 90.3789)
    )

    fun getInstitutesByType(isGovernment: Boolean): List<PolytechnicInstitute> {
        val targetType = if (isGovernment) "Government" else "Private"
        return institutes.filter { it.type.equals(targetType, ignoreCase = true) }
    }
}
