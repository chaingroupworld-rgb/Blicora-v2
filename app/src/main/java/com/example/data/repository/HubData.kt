package com.example.data.repository

import com.example.data.model.BtebQuestionItem
import com.example.data.model.ExamNoticeCountdown
import com.example.data.model.FlashcardItem
import com.example.data.model.IndustrialTrainingGuideItem
import com.example.data.model.LabManualItem
import com.example.data.model.ProjectIdeaItem
import com.example.data.model.VivaQuestionItem

object HubData {

    // -------------------------------------------------------------
    // 1. BTEB Board Question Bank (বিগত সালের বোর্ড প্রশ্ন)
    // -------------------------------------------------------------
    val boardQuestions = listOf(
        BtebQuestionItem(
            id = "q_cst_ds_2024",
            department = "CST",
            semester = 3,
            subjectName = "ডাটা স্ট্রাকচার ও অ্যালগরিদম",
            subjectCode = "66631",
            examYear = "২০২৪ (বোর্ড ফাইনাল)",
            partAQuestions = listOf(
                "১. ডাটা স্ট্রাকচার কাকে বলে? লিনিয়ার ও নন-লিনিয়ার ডাটা স্ট্রাকচারের ২টি পার্থক্য লিখ।",
                "২. স্ট্যাকের LIFO মূলনীতি ব্যাখ্যা কর।",
                "৩. পুশ (Push) এবং পপ (Pop) অপারেশনের মধ্যে পার্থক্য কী?",
                "৪. কিউ (Queue)-এর রিয়ার (Rear) ও ফ্রন্ট (Front) পয়েন্টারের কাজ লিখ।",
                "৫. বাইনারি সার্চের সময় জটিলতা (Time Complexity) কত?"
            ),
            partBQuestions = listOf(
                "৬. ইনফিক্স এক্সপ্রেশন (A + B * C) কে পোস্টফিক্সে রূপান্তর করার অ্যালগরিদম লিখ।",
                "৭. ডাবলি লিংকড লিস্টের নোড ইনসার্ট করার ধাপগুলো চিত্রসহ ব্যাখ্যা কর।",
                "৮. রিকারশন ও ইটারেশনের মধ্যে তুলনামূলক আলোচনা কর।",
                "৯. সার্কুলার কিউ (Circular Queue)-এর সুবিধা উদাহরণসহ লিখ।"
            ),
            partCQuestions = listOf(
                "১০. কুইক সর্ট (Quick Sort) অ্যালগরিদমটি বিস্তারিত লেখ এবং নিম্নের অ্যারেটি সর্ট কর: [45, 12, 89, 34, 70, 23]",
                "১১. বাইনারি সার্চ ট্রি (BST) তৈরি করার পদ্ধতি চিত্রসহ লেখ এবং ইন-অর্ডার, প্রি-অর্ডার ও পোস্ট-অর্ডার ট্রাভার্সাল দেখাও।",
                "১২. বিএফএস (BFS) ও ডিএফএস (DFS) গ্রাফ ট্রাভার্সাল কৌশলের মধ্যে পার্থক্য নিরূপণ কর।"
            ),
            solutionHighlight = "মডেল উত্তর টিপস: পার্ট-সি এর অ্যালগরিদমে সিউডোকোড বা সি++ কোড এবং চিত্র দিলে পূর্ণ ৮ নম্বর পাওয়া যায়।"
        ),
        BtebQuestionItem(
            id = "q_cst_dbms_2024",
            department = "CST",
            semester = 4,
            subjectName = "ডাটাবেজ ম্যানেজমেন্ট সিস্টেম",
            subjectCode = "66642",
            examYear = "২০২৪ (বোর্ড ফাইনাল)",
            partAQuestions = listOf(
                "১. প্রাইমারি কী (Primary Key) ও ফরেন কী (Foreign Key) কী?",
                "২. DDL এবং DML-এর দুটি করে কমান্ড লিখ।",
                "৩. ডেটাবেজ নরমালাইজেশন বলতে কী বোঝায়?",
                "৪. SQL-এ SELECT স্টেটমেন্টের সিনট্যাক্স লিখ।",
                "৫. RDBMS এবং DBMS-এর মূল পার্থক্য কী?"
            ),
            partBQuestions = listOf(
                "৬. 1NF, 2NF এবং 3NF-এর নিয়মাবলী সংক্ষেপে লেখ।",
                "৭. রিলেশনাল ডাটাবেজে Join অপারেশনের প্রকারভেদ উদাহরণসহ লিখ।",
                "৮. ডাটাবেজ ট্রানজেকশনের ACID প্রোপার্টিজ ব্যাখ্যা কর।"
            ),
            partCQuestions = listOf(
                "৯. একটি স্টুডেন্ট ম্যানেজমেন্ট সিস্টেমের জন্য ER ডায়াগ্রাম অঙ্কন কর এবং রিলেশনাল টেবিলে রূপান্তর কর।",
                "১০. SQL কোয়েরি লিখ: সর্বোচ্চ নম্বরপ্রাপ্ত ৩ জন শিক্ষার্থীর নাম ও ডিপার্টমেন্ট বের করার কোয়েরি।"
            ),
            solutionHighlight = "মডেল উত্তর টিপস: ER ডায়াগ্রামে এনটিটি, অ্যাট্রিবিউট ও রিলেশনশিপ সঠিকভাবে নির্দেশ করা আবশ্যক।"
        ),
        BtebQuestionItem(
            id = "q_eee_circuits_2024",
            department = "Electrical",
            semester = 2,
            subjectName = "ইলেকট্রিক্যাল সার্কিটস-১",
            subjectCode = "66721",
            examYear = "২০২৪ (বোর্ড ফাইনাল)",
            partAQuestions = listOf(
                "১. ওহমের সূত্রটি বিবৃতি কর।",
                "২. কার্শফের কারেন্ট সূত্র (KCL) গাণিতিকভাবে প্রকাশ কর।",
                "৩. রোধের সমান্তরাল সংযোগের তুল্য রোধের সূত্র লিখ।",
                "৪. স্পেসিফিক রেজিস্ট্যান্স কাকে বলে?"
            ),
            partBQuestions = listOf(
                "৫. থেভেনিনের উপপাদ্যটি বিবৃতি কর এবং এর সমতুল্য সার্কিট আঁক।",
                "৬. স্টার-ডেল্টা রূপান্তরের সূত্রসমূহ প্রতিপাদন কর।"
            ),
            partCQuestions = listOf(
                "৭. সুপারপজিশন থিওরেমের সাহায্যে একটি ব্রিজের বিভিন্ন শাখায় কারেন্টের মান নির্ণয় কর।",
                "৮. সর্বোচ্চ শক্তি স্থানান্তর উপপাদ্য (Maximum Power Transfer Theorem) প্রমাণ কর।"
            ),
            solutionHighlight = "মডেল উত্তর টিপস: সার্কিট ক্যালকুলেশনে একক (Ω, V, A, W) সঠিকভাবে উল্লেখ করতে হবে।"
        ),
        BtebQuestionItem(
            id = "q_civil_surveying_2024",
            department = "Civil",
            semester = 3,
            subjectName = "সার্ভেইং-১ (জরিপ বিদ্যা)",
            subjectCode = "66431",
            examYear = "২০২৪ (বোর্ড ফাইনাল)",
            partAQuestions = listOf(
                "১. চেইন সার্ভে বলতে কী বোঝায়?",
                "২. লেভেলিং ইন্সট্রুমেন্টের প্রধান অংশগুলোর নাম লিখ।",
                "৩. বেঞ্চ মার্ক (BM) কাকে বলে?",
                "৪. ট্রাভার্সিং কাকে বলে?"
            ),
            partBQuestions = listOf(
                "৫. কম্পাস জরিপে লোকাল অ্যাট্রাকশন (Local Attraction) কীভাবে চিহ্নিত ও দূর করা যায়?",
                "৬. উচ্চতা নির্ধারণের রাইজ অ্যান্ড ফল পদ্ধতি ও কলিমেশন পদ্ধতির তুলনা কর।"
            ),
            partCQuestions = listOf(
                "৭. একটি নির্দিষ্ট ফিল্ডবুকের রিডিং থেকে রাইজ অ্যান্ড ফল পদ্ধতিতে RL হিসাব কর এবং পাটিগণিতীয় চেক দেখাও।"
            ),
            solutionHighlight = "মডেল উত্তর টিপস: ফিল্ডবুকের টেবিল ও Arithmetical Check: ΣBS - ΣFS = Last RL - First RL দেখাতে ভুলবেন না।"
        )
    )

    // -------------------------------------------------------------
    // 2. Lab Practical Manuals (ল্যাব এক্সপেরিমেন্ট)
    // -------------------------------------------------------------
    val labManuals = listOf(
        LabManualItem(
            id = "lab_cst_stack",
            title = "Stack Implementation using Array in C++",
            technology = "CST",
            semester = 3,
            objective = "অ্যারে ব্যবহার করে স্ট্যাকের Push, Pop এবং Display অপারেশন বাস্তবায়ন করা।",
            apparatusRequired = listOf("কম্পিউটার / ল্যাপটপ", "GCC Compiler / CodeBlocks", "C++ রানটাইম"),
            theoryAndFormula = "স্ট্যাক হলো LIFO (Last In First Out) ডাটা স্ট্রাকচার। শীর্ষ উপাদান নির্দেশ করতে Top পয়েন্টার ব্যবহৃত হয়। যখন Top == MAX-1 তখন Stack Overflow ঘটে।",
            procedures = listOf(
                "১. সাইজ ডিফাইন করে একটি স্ট্যাক অ্যারে এবং টপ ভেরিয়েবল (-১ ইনিশিয়ালাইজ) ঘোষণা করুন।",
                "২. পুশ অপারেশনে টপ ১ বৃদ্ধি করে নতুন উপাদান ইনসার্ট করুন।",
                "৩. পপ অপারেশনে টপ উপাদান রিটার্ন করে টপ ১ কমিয়ে দিন।",
                "৪. ডিসপ্লে ফাংশনে টপ থেকে ০ পর্যন্ত প্রিন্ট করুন।"
            ),
            circuitOrCode = """
#include <iostream>
using namespace std;
#define MAX 5
int stackArr[MAX], top = -1;

void push(int val) {
    if (top == MAX - 1) { cout << "Stack Overflow!\n"; return; }
    stackArr[++top] = val;
    cout << val << " pushed successfully.\n";
}

int pop() {
    if (top == -1) { cout << "Stack Underflow!\n"; return -1; }
    return stackArr[top--];
}
            """.trimIndent(),
            precautions = listOf("স্ট্যাক ওভারফ্লো ও আন্ডারফ্লো শর্ত পরীক্ষা করা আবশ্যক।")
        ),
        LabManualItem(
            id = "lab_eee_ohm",
            title = "Verification of Ohm's Law (V = IR)",
            technology = "Electrical",
            semester = 2,
            objective = "সার্কিটে ভোল্টেজ পরিবর্তনের সাথে কারেন্টের সমানুপাতিক পরিবর্তন পর্যবেক্ষণ ও রোধ নির্ণয়।",
            apparatusRequired = listOf("ডিসি পাওয়ার সাপ্লাই (0-30V)", "ডিজিটাল মাল্টিমিটার", "অ্যামিটার", "রেজিস্টর (1kΩ)", "কানেক্টিং ওয়্যার"),
            theoryAndFormula = "স্থির তাপমাত্রায় কোনো পরিবাহীর মধ্য দিয়ে প্রবাহিত কারেন্ট তার দুই প্রান্তের বিভব পার্থক্যের সমানুপাতিক। V = I * R।",
            procedures = listOf(
                "১. রেজিস্টর ও অ্যামিটার সিরিজে এবং ভোল্টমিটার প্যারালালে সংযুক্ত করুন।",
                "২. ভোল্টেজ ২V, ৪V, ৬V, ৮V ও ১০V করে কারেন্টের রিডিং রেকর্ড করুন।",
                "৩. V বনাম I গ্রাফ অঙ্কন করে স্লোপ থেকে রোধের মান নির্ণয় করুন।"
            ),
            circuitOrCode = "পাওয়ার সাপ্লাই (+) ─── [অ্যামিটার] ─── [রেজিস্টর R] ─── পাওয়ার সাপ্লাই (-)\nভোল্টমিটার সরাসরি রেজিস্টরের দুই প্রান্তে প্যারালালে যুক্ত থাকবে।",
            precautions = listOf("অ্যামিটার সর্বদা সিরিজে এবং ভোল্টমিটার প্যারালালে লাগাতে হবে।")
        ),
        LabManualItem(
            id = "lab_civil_slump",
            title = "Concrete Slump Test for Workability",
            technology = "Civil",
            semester = 4,
            objective = "তাজা কংক্রিটের কার্যোপযোগিতা (Workability) ও পানির অনুপাত পরিমাপ করা।",
            apparatusRequired = listOf("স্লাম্প কোণ (Slump Cone)", "ট্যাম্পিং রড (Tamping Rod 16mm)", "স্কেল / ফিতা", "মিক্সিং ট্রেল"),
            theoryAndFormula = "স্লাম্পের উচ্চতা হ্রাসের পরিমাপকে স্লাম্প ভ্যালু বলা হয়। ট্রু স্লাম্প (True Slump) কংক্রিটের গুণগত মান নির্দেশ করে।",
            procedures = listOf(
                "১. স্লাম্প কোণ সমতল ও মসৃণ স্থানে স্থাপন করুন।",
                "২. ৪টি স্তরে কংক্রিট ভরুন এবং প্রতি স্তরে ট্যাম্পিং রড দিয়ে ২৫ বার আঘাত করুন।",
                "৩. কোণটি সাবধানে সোজা উপরের দিকে তুলে নিন।",
                "৪. রডের সাহায্যে কোণের উচ্চতা ও বসে যাওয়া কংক্রিটের উচ্চতার পার্থক্য মাপুন।"
            ),
            circuitOrCode = "আদর্শ রিডিং:\n• কলাম/স্ল্যাব: ৫০-১০০ মিমি (মাঝারি কার্যোপযোগিতা)\n• রাস্তা/প্যাভমেন্ট: ২৫-৫০ মিমি (কম স্লাম্প)",
            precautions = listOf("কোণ তোলার সময় কোনো প্রকার ঝাঁকুনি দেওয়া যাবে না।")
        )
    )

    // -------------------------------------------------------------
    // 3. Technical Viva & Interview Q&A (ভাইভা প্রস্তুতি)
    // -------------------------------------------------------------
    val vivaQuestions = listOf(
        VivaQuestionItem(
            id = "viva_1",
            topic = "মাইক্রোকন্ট্রোলার ও এমবেডেড",
            technology = "CST & Electronics",
            questionBn = "মাইক্রোপ্রসেসর ও মাইক্রোকন্ট্রোলারের মূল পার্থক্য কী?",
            answerBn = "মাইক্রোপ্রসেসরে শুধুমাত্র CPU থাকে; RAM, ROM ও টাইমার বাইরে থেকে সংযুক্ত করতে হয় (যেমন Intel i5)। কিন্তু মাইক্রোকন্ট্রোলারে CPU, RAM, ROM, I/O পোর্ট একই চিপে সমন্বিত থাকে (যেমন Arduino ATmega328)।",
            tips = "এক্সটার্নাল প্রায়ই উদাহরণসহ জানতে চান। আরডুইনো বা রাস্পবেরি পাই উল্লেখ করবেন।"
        ),
        VivaQuestionItem(
            id = "viva_2",
            topic = "ইলেকট্রিক্যাল মেশিন",
            technology = "Electrical",
            questionBn = "ট্রান্সফরমারের রেটিং কেন kW এর পরিবর্তে kVA তে হয়?",
            answerBn = "ট্রান্সফরমারে মূলত দুই ধরণের লস হয়: আয়রন লস (ভোল্টেজের উপর নির্ভরশীল) এবং কপার লস (কারেন্টের উপর নির্ভরশীল)। এই লস পাওয়ার ফ্যাক্টরের উপর নির্ভর করে না। তাই রেটিং kVA-তে প্রকাশ করা হয়।",
            tips = "খুবই কমন বিটিইবি বোর্ড ভাইভা প্রশ্ন।"
        ),
        VivaQuestionItem(
            id = "viva_3",
            topic = "ডাটাবেজ ও ক্লাউড",
            technology = "CST",
            questionBn = "প্রাইমারি কী এবং ইউনিক কী-এর মধ্যে প্রধান পার্থক্য কী?",
            answerBn = "প্রাইমারি কী টেবিলে শুধুমাত্র একটি হতে পারে এবং এটি কখনো NULL গ্রহণ করে না। কিন্তু ইউনিক কী একাধিক হতে পারে এবং এতে একটিমাত্র NULL মান এলাউ করা হয়।",
            tips = "SQL টেবিল ডিজাইনের সময় এই পার্থক্য মাথায় রাখা জরুরি।"
        ),
        VivaQuestionItem(
            id = "viva_4",
            topic = "সিভিল স্ট্রাকচার",
            technology = "Civil",
            questionBn = "RCC স্ল্যাবে ১:১.৫:৩ অনুপাতের অর্থ কী?",
            answerBn = "১ ভাগ সিমেন্ট, ১.৫ ভাগ বালু (সূক্ষ্ম এগ্রিগেট) এবং ৩ ভাগ খোয়া/পাথর (স্থূল এগ্রিগেট)। এটি উচ্চ শক্তির কাঠামোর জন্য আদর্শ মিশ্রণ।",
            tips = "পানি-সিমেন্ট অনুপাত (Water-Cement Ratio) সাধারণত ০.৪৫ থেকে ০.৫ রাখা হয়।"
        ),
        VivaQuestionItem(
            id = "viva_5",
            topic = "ইন্ডাস্ট্রিয়াল ট্রেনিং ডিফেন্স",
            technology = "All Departments",
            questionBn = "৮ম সেমিস্টার ইন্ডাস্ট্রিয়াল এটাচমেন্ট ডিফেন্সে এক্সটার্নালরা কী দেখতে চান?",
            answerBn = "ইন্ডাস্ট্রিতে আপনি বাস্তবে কী কাজ শিখেছেন, ফ্যাক্টরি/প্রতিষ্ঠানের কার্যপদ্ধতি, আপনার তৈরি করা প্রজেক্ট বা রিপোর্ট এবং সুরক্ষাবিধি (Safety protocols) সম্পর্কে সম্যক ধারণা।",
            tips = "ডেইলি লগবুক ও সুপারভাইজারের স্বাক্ষর করা সার্টিফিকেট সাথে রাখা বাধ্যতামূলক।"
        )
    )

    // -------------------------------------------------------------
    // 4. Industrial Training Guide (ইন্ডাস্ট্রিয়াল এটাচমেন্ট গাইড)
    // -------------------------------------------------------------
    val industrialGuides = listOf(
        IndustrialTrainingGuideItem(
            id = "ind_app",
            category = "আবেদন প্রক্রিয়া",
            title = "ইন্ডাস্ট্রিয়াল এটাচমেন্ট আবেদনের নিয়মাবলী ও নমুনা",
            summary = "পলিটেকনিকের ৮ম সেমিস্টারের ৩ মাসের ইন্টার্নশিপের জন্য আবেদন করার ধাপসমূহ।",
            fullContent = """
১. প্রতিষ্ঠান নির্বাচন: আপনার টেকনোলজির সাথে সামঞ্জস্যপূর্ণ স্বনামধন্য সরকারি/বেসরকারি কোম্পানি ও কারখানা বাছাই করুন।
২. নো অবজেকশন সার্টিফিকেট (NOC): নিজ পলিটেকনিকের ট্রেনিং অ্যান্ড প্লেসমেন্ট শাখা থেকে অনুমোদনের চিঠি গ্রহণ করুন।
৩. প্রফেশনাল সিভি: একটি নিখুঁত ১ পাতার সিভি প্রস্তুত করুন যাতে আপনার ডিপ্লোমা রেজাল্ট ও টেকনিক্যাল স্কিল স্পষ্ট থাকে।
৪. কভার লেটার: মানবসম্পদ বিভাগ (HR) বরাবর আনুষ্ঠানিক আবেদনপত্র পেশ করুন।
            """.trimIndent()
        ),
        IndustrialTrainingGuideItem(
            id = "ind_logbook",
            category = "ডেইলি লগবুক নমুনা",
            title = "দৈনিক লগবুক ও সাপ্তাহিক রিপোর্ট লেখার নিয়ম",
            summary = "বোর্ড পরীক্ষায় ৮০% নম্বর নিশ্চিত করার জন্য লগবুক লেখার স্ট্যান্ডার্ড ফরম্যাট।",
            fullContent = """
• তারিখ ও সময়: প্রতিদিনের প্রবেশের ও প্রস্থানের সময় নোট রাখুন।
• সেকশন/ডিপার্টমেন্ট: আজ আপনি কোন ইউনিটে কাজ করেছেন (যেমন: Maintenance, Server room, QC Lab)।
• সম্পাদিত কাজ: বুলেট পয়েন্টে পরিষ্কারভাবে লিখুন কী সরঞ্জাম পরিচালনা করেছেন বা কী সমস্যার সমাধান করেছেন।
• নতুন শিখন: ১-২ লাইনে দিনের মূল টেকনিক্যাল শিখন উল্লেখ করুন।
• সুপারভাইজার স্বাক্ষর: প্রতি সপ্তাহের শেষে সংশ্লিষ্ট ইঞ্জিনিয়ার বা সুপারভাইজারের সিল ও সই সংগ্রহ করুন।
            """.trimIndent()
        ),
        IndustrialTrainingGuideItem(
            id = "ind_defense",
            category = "ডিফেন্স কৌশল",
            title = "বোর্ড ভাইভা ও ফাইনাল প্রেজেন্টেশন টিপস",
            summary = "এক্সটার্নাল বোর্ডের সামনে কনফিডেন্টলি প্রেজেন্ট করার কার্যকারী কৌশল।",
            fullContent = """
১. ফর্মাল পোশাক পরিধান করুন (হোয়াইট শার্ট, ডার্ক প্যান্ট, ফর্মাল জুতো)।
২. ফাইনাল রিপোর্ট সুন্দরভাবে স্পাইরাল বা হার্ড বাইন্ডিং করে ২টি কপি সাথে রাখুন।
৩. ৩ মাসের এটাচমেন্টের মূল ৩টি হাইলাইটস ৩ মিনিটে বলার প্রস্তুতি রাখুন।
৪. কোনো প্রশ্নের উত্তর অজানা থাকলে অস্পষ্ট না বলে বিনয়ের সাথে স্বীকার করুন।
            """.trimIndent()
        )
    )

    // -------------------------------------------------------------
    // 5. Engineering Project Ideas (প্রজেক্ট শোকেস)
    // -------------------------------------------------------------
    val projectIdeas = listOf(
        ProjectIdeaItem(
            id = "proj_esp32_iot",
            title = "Smart Agriculture Monitoring using ESP32 & IoT",
            technology = "CST & Electronics",
            difficulty = "মাঝারি",
            estimatedBudget = "৳ ১,৮০০ - ২,৫০০",
            summary = "মাটির আর্দ্রতা, তাপমাত্রা ও পানি সেচের পাম্প স্বয়ংক্রিয়ভাবে মোবাইল অ্যাপে মনিটর ও নিয়ন্ত্রণ করার প্রজেক্ট।",
            componentsNeeded = listOf("ESP32 Dev Board", "Soil Moisture Sensor", "DHT11 Sensor", "5V Relay Module", "Mini Submersible Pump", "Blynk IoT Cloud App"),
            implementationSteps = listOf(
                "১. সেন্সরগুলোকে ESP32 এর এনালগ ও ডিজিটাল পিনে সংযুক্ত করুন।",
                "২. Arduino IDE তে Blynk লাইব্রেরি ব্যবহার করে কোড আপলোড করুন।",
                "৩. মাটির আর্দ্রতা ৩০%-এর নিচে নামলে রিলে স্বয়ংক্রিয়ভাবে পাম্প চালু করবে।"
            )
        ),
        ProjectIdeaItem(
            id = "proj_solar_tracker",
            title = "Dual Axis Solar Panel Auto-Tracking System",
            technology = "Electrical & Mechanical",
            difficulty = "মাঝারি",
            estimatedBudget = "৳ ২,২০০ - ৩,০০০",
            summary = "সূর্যের আলোর দিকের সাথে সাথে সোলার প্যানেল স্বয়ংক্রিয়ভাবে ঘুরে সর্বাধিক বিদ্যুৎ উৎপাদন নিশ্চিত করে।",
            componentsNeeded = listOf("Arduino Uno", "4x LDR Sensors", "2x SG90 Servo Motors", "Mini Solar Panel 5W", "Acrylic Frame / 3D Printed Joint"),
            implementationSteps = listOf(
                "১. ৪টি এলডিআরকে ৪ কোণে স্থাপন করুন যাতে আলোর তারতম্য মাপতে পারে।",
                "২. অনুভূমিক ও উল্লম্ব দুটি সার্ভো মোটরের সাহায্যে প্যানেলের কোণ নিয়ন্ত্রণ করুন।",
                "৩. সাধারণ স্থির প্যানেলের চেয়ে ৩০-৪০% বেশি কার্যকারিতা পাওয়া যায়।"
            )
        ),
        ProjectIdeaItem(
            id = "proj_civil_bridge",
            title = "Truss Bridge Weight Distribution & Stress Simulator",
            technology = "Civil & Architecture",
            difficulty = "সহজ",
            estimatedBudget = "৳ ৮০০ - ১,২০০",
            summary = "হাওড়া ও ওয়ারেন ট্রাস ব্রিজের শক্তি ও ওজন বহন ক্ষমতার ফিজিক্যাল ও ডিজিটাল সিমুলেশন মডেল।",
            componentsNeeded = listOf("Balsa Wood / Popsicle Sticks", "High-strength adhesive", "Strain Gauge / Digital Scale", "Load weights"),
            implementationSteps = listOf(
                "১. অটোক্যাডে ট্রাসের ডায়াগ্রাম ডিজাইন করে কাঠে চিহ্নিত করুন।",
                "২. ত্রিভুজাকার ট্রাস মেম্বারগুলো সঠিকভাবে আঠা দিয়ে সংযুক্ত করুন।",
                "৩. ভার প্রয়োগ করে সর্বাধিক বহন ক্ষমতা ও ব্যর্থতার বিন্দু পর্যবেক্ষণ করুন।"
            )
        )
    )

    // -------------------------------------------------------------
    // 6. Flashcards & Quick Formulas (কুইক রিভিশন কার্ড)
    // -------------------------------------------------------------
    val flashcards = listOf(
        FlashcardItem(
            id = "fc_1",
            technology = "Electrical",
            category = "সংজ্ঞা ও ল",
            frontText = "ওহমের সূত্র (Ohm's Law)",
            backText = "স্থির তাপমাত্রায় কোনো পরিবাহীর মধ্য দিয়ে প্রবাহিত কারেন্ট (I) পরিবাহীর দুই প্রান্তের বিভব পার্থক্যের (V) সমানুপাতিক।",
            formulaNote = "V = I × R | P = V × I = I²R"
        ),
        FlashcardItem(
            id = "fc_2",
            technology = "Electrical",
            category = "সংজ্ঞা ও ল",
            frontText = "কার্শফের কারেন্ট ও ভোল্টেজ সূত্র (KCL & KVL)",
            backText = "KCL: কোনো জংশনে আগত মোট কারেন্ট = নির্গত মোট কারেন্ট (ΣI = 0)।\nKVL: যেকোনো বদ্ধ লুপে ভোল্টেজ পরিবর্তনের বীজগণিতীয় যোগফল শূন্য (ΣV = 0)।",
            formulaNote = "ΣI_in = ΣI_out | Σ(IR) = ΣE"
        ),
        FlashcardItem(
            id = "fc_3",
            technology = "CST",
            category = "শর্টকাট ফর্মুলা",
            frontText = "কমন সর্টিং অ্যালগরিদমের টাইম কমপ্লেক্সিটি",
            backText = "• Bubble Sort: O(n²)\n• Insertion Sort: O(n²)\n• Merge Sort: O(n log n)\n• Quick Sort: Best/Avg O(n log n), Worst O(n²)",
            formulaNote = "বাছাই পরীক্ষায় স্পেস কমপ্লেক্সিটিও খেয়াল রাখবেন।"
        ),
        FlashcardItem(
            id = "fc_4",
            technology = "Civil",
            category = "শর্টকাট ফর্মুলা",
            frontText = "কংক্রিট তৈরিতে ড্রাই ভলিউম (Dry Volume) হিসাব",
            backText = "ড্রাই ভলিউম = ওয়েট ভলিউম × ১.৫৪।\nসিমেন্ট ব্যাগের সংখ্যা = (সিমেন্টের অনুপাত / মোট অনুপাত) × ড্রাই ভলিউম ÷ ১.২৫ (১ ব্যাগে ১.২৫ cft থাকে)।",
            formulaNote = "১ ব্যাগ সিমেন্ট = ৫০ কেজি = ১.২৫ ঘনফুট (cft)"
        )
    )

    // -------------------------------------------------------------
    // 7. Exam Notice Countdowns (বোর্ড নোটিস ও কাউন্টডাউন)
    // -------------------------------------------------------------
    val examCountdowns = listOf(
        ExamNoticeCountdown(
            id = "notice_final",
            title = "BTEB ডিপ্লোমা ইন ইঞ্জিনিয়ারিং সেমিস্টার ফাইনাল ২০২৬",
            eventDateStr = "১ জুলাই ২০২৬",
            targetTimestamp = 1782864000000L, // future target date
            tag = "বোর্ড পরীক্ষা",
            details = "সকল পলিটেকনিকের জন্য বিটিইবি কর্তৃক নির্ধারিত সেমিস্টার ফাইনাল লিখিত পরীক্ষা।"
        ),
        ExamNoticeCountdown(
            id = "notice_form_fillup",
            title = "সেমিস্টার ফাইনাল ফর্ম ফিলাপ ও ফি জমাদান",
            eventDateStr = "১৫ মে ২০২৬",
            targetTimestamp = 1778803200000L,
            tag = "ফর্ম ফিলাপ",
            details = "বিলম্ব ফি ছাড়া অনলাইনে পরীক্ষার ফরম পূরণের শেষ সময়সীমা।"
        ),
        ExamNoticeCountdown(
            id = "notice_midterm",
            title = "মিড-টার্ম ও ক্লাস টেস্ট মূল্যায়ন সপ্তাহ",
            eventDateStr = "১০ এপ্রিল ২০২৬",
            targetTimestamp = 1775779200000L,
            tag = "মিড-টার্ম",
            details = "প্রতিষ্ঠানভিত্তিক মিড-টার্ম পরীক্ষা ও প্র্যাকটিক্যাল অগ্রগতি মূল্যায়ন।"
        )
    )
}
