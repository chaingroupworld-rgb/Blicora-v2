package com.example.data.repository

import com.example.data.model.AppNotificationItem
import com.example.data.model.AuraAiModelSpec
import com.example.data.model.AuraMessage
import com.example.data.model.BlipContact
import com.example.data.model.CampusGroup
import com.example.data.model.ChatMessage
import com.example.data.model.ClashGame
import com.example.data.model.RippleComment
import com.example.data.model.RipplePost
import com.example.data.model.TeacherRoutineProfile
import com.example.data.model.TeacherRoutineSlot
import com.example.data.model.TechQuizQuestion

object BlicoraData {

    val rippleCategories = listOf("সব", "ক্যাম্পাস", "প্রজেক্ট ও টেক", "টিপস", "গেমিং")

    val freeGeminiModels = listOf(
        AuraAiModelSpec(
            modelId = "gemini-3.8-flash",
            displayName = "Gemini 3.8 Flash",
            badgeTag = "3.8 Flash • Free",
            accentHex = 0xFF2563EB
        ),
        AuraAiModelSpec(
            modelId = "gemini-3.5-flash-lite",
            displayName = "Gemini 3.5 Flash-Lite",
            badgeTag = "3.5 Lite • Free",
            accentHex = 0xFF10B981
        ),
        AuraAiModelSpec(
            modelId = "gemini-4-hydrogen",
            displayName = "Gemini 4 Hydrogen",
            badgeTag = "4 Hydrogen • Free",
            accentHex = 0xFF7C3AED
        )
    )

    val authors = listOf(
        Pair("তানভীর আহমেদ • ঢাকা পলিটেকনিক", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=120&h=120&q=80"),
        Pair("সাদিয়া ইসলাম • চট্টগ্রাম পলিটেকনিক", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=120&h=120&q=80"),
        Pair("রাফিউজ্জামান • রাজশাহী পলিটেকনিক", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=120&h=120&q=80"),
        Pair("নুসরাত জাহান • খুলনা পলিটেকনিক", "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=120&h=120&q=80"),
        Pair("মেহেদী হাসান • বগুড়া পলিটেকনিক", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=120&h=120&q=80"),
        Pair("ফারহানা আক্তার • ময়মনসিংহ পলিটেকনিক", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=120&h=120&q=80")
    )

    fun createInitialCampusGroups(): List<CampusGroup> = listOf(
        CampusGroup(
            id = "grp_cmt_hub",
            name = "CMT Code & Project Hub",
            description = "কম্পিউটার টেকনোলজির প্রোগ্রামিং, প্রজেক্ট, ল্যাব ও সেমিস্টার নোট শেয়ারিং গ্রুপ।",
            categoryDepartment = "কম্পিউটার টেকনোলজি",
            logoUri = "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=160&h=160&q=80",
            logoColorHex = 0xFF2563EB,
            bannerUri = "https://images.unsplash.com/photo-1555066931-4365d14bab8c?auto=format&fit=crop&w=960&h=540&q=80",
            bannerStartHex = 0xFF1D4ED8,
            bannerEndHex = 0xFF0EA5E9,
            memberCount = 428,
            isJoined = true,
            isCreatedByUser = false
        ),
        CampusGroup(
            id = "grp_bteb_prep",
            name = "BTEB প্রবিধান ২০২২ স্টাডি সার্কেল",
            description = "সব ডিপার্টমেন্টের বোর্ড পরীক্ষার সাজেশন, ফর্মুলা শিট ও সিজিপিএ গাইডলাইন।",
            categoryDepartment = "ইলেকট্রিক্যাল টেকনোলজি",
            logoUri = "https://images.unsplash.com/photo-1456513080510-7bf3a84b82f8?auto=format&fit=crop&w=160&h=160&q=80",
            logoColorHex = 0xFF10B981,
            bannerUri = "https://images.unsplash.com/photo-1523240795612-9a054b0db644?auto=format&fit=crop&w=960&h=540&q=80",
            bannerStartHex = 0xFF059669,
            bannerEndHex = 0xFF10B981,
            memberCount = 612,
            isJoined = true,
            isCreatedByUser = false
        ),
        CampusGroup(
            id = "grp_robotics_iot",
            name = "পলিটেকনিক রোবোটিক্স ও IoT ক্লাব",
            description = "Arduino, ESP32, রোবট কার এবং হার্ডওয়্যার প্রজেক্ট ডেমো ও হেল্প ডেস্ক।",
            categoryDepartment = "ইলেকট্রনিক্স টেকনোলজি",
            logoUri = "https://images.unsplash.com/photo-1581092160607-ee22621dd758?auto=format&fit=crop&w=160&h=160&q=80",
            logoColorHex = 0xFF7C3AED,
            bannerUri = "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=960&h=540&q=80",
            bannerStartHex = 0xFF6D28D9,
            bannerEndHex = 0xFFEC4899,
            memberCount = 294,
            isJoined = true,
            isCreatedByUser = false
        )
    )

    private data class SeedPost(
        val text: String,
        val category: String,
        val imgUrl: String,
        val aspectRatio: Float = 16f / 9f,
        val groupId: String? = null,
        val groupName: String? = null,
        val groupLogoUri: String? = null,
        val groupColorHex: Long? = null
    )

    private val seedPosts = listOf(
        SeedPost(
            text = "বিটিইবি প্রবিধান ২০২২ অনুযায়ী সেমিস্টার ফাইনাল প্রস্তুতি শুরু! ৭ম ও ৮ম পর্বের ওয়েটেজ সবচেয়ে বেশি (২০% + ১৫%), তাই এখন থেকেই প্র্যাকটিক্যাল ও ভাইভা ভালোভাবে গুছিয়ে রাখা জরুরি। কে কোন ডিপার্টমেন্ট থেকে পড়ছো কমেন্টে জানাও!",
            category = "টিপস",
            imgUrl = "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=960&h=540&q=80",
            aspectRatio = 16f / 9f,
            groupId = "grp_bteb_prep",
            groupName = "BTEB প্রবিধান ২০২২ স্টাডি সার্কেল",
            groupLogoUri = "https://images.unsplash.com/photo-1456513080510-7bf3a84b82f8?auto=format&fit=crop&w=160&h=160&q=80",
            groupColorHex = 0xFF10B981
        ),
        SeedPost(
            text = "আমাদের CMT টিম আজ Arduino + ESP32 দিয়ে স্মার্ট ক্যাম্পাস অ্যাটেনডেন্স প্রজেক্টের প্রোটোটাইপ শেষ করলাম! ডেমো কোড ও সার্কিট ডায়াগ্রাম লাগলে Chat-এ মেসেজ দাও বা কমেন্ট করো।",
            category = "প্রজেক্ট ও টেক",
            imgUrl = "https://images.unsplash.com/photo-1550745165-9bc0b252726f?auto=format&fit=crop&w=540&h=960&q=80",
            aspectRatio = 9f / 16f,
            groupId = "grp_robotics_iot",
            groupName = "পলিটেকনিক রোবোটিক্স ও IoT ক্লাব",
            groupLogoUri = "https://images.unsplash.com/photo-1581092160607-ee22621dd758?auto=format&fit=crop&w=160&h=160&q=80",
            groupColorHex = 0xFF7C3AED
        ),
        SeedPost(
            text = "Clash এরিনা Cyber Dodge-এ আজ ৪২০ স্কোর করলাম! কার হাই-স্কোর এর চেয়ে বেশি আছে? রিফ্লেক্স ব্লিটজ মোডটাও দারুণ হয়েছে।",
            category = "গেমিং",
            imgUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&w=720&h=720&q=80",
            aspectRatio = 1f
        ),
        SeedPost(
            text = "ক্যাম্পাস রোবোটিক্স ক্লাবের নতুন ব্যাচ রেজিস্ট্রেশন চলছে! লাইন ফলোয়ার রোবট, আইওটি এবং অ্যান্ড্রয়েড অ্যাপ ডেভেলপমেন্ট ওয়ার্কশপ থাকবে প্রতি বৃহস্পতিবার বিকেলে।",
            category = "ক্যাম্পাস",
            imgUrl = ""
        ),
        SeedPost(
            text = "Aura AI দিয়ে ডেটা স্ট্রাকচারের লিংকড লিস্ট আর বাইনারি ট্রি একদম সহজ বাংলায় সব ফ্রি Gemini মডেল থেকে একসাথে উত্তর মিলিয়ে বুঝে নিলাম!",
            category = "প্রজেক্ট ও টেক",
            imgUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=640&h=800&q=80",
            aspectRatio = 4f / 5f
        ),
        SeedPost(
            text = "ইলেকট্রিক্যাল ডিপার্টমেন্টের ৩য় পর্বের ল্যাব রিপোর্টের সার্কিট সিমুলেশন নিয়ে কারো সাহায্য লাগলে জানাতে পারো। মাল্টিসিম ও প্রোটিয়াস ফাইল শেয়ার করতে পারি।",
            category = "টিপস",
            imgUrl = ""
        ),
        SeedPost(
            text = "আগামী শুক্রবার রাতে পলিটেকনিক ফ্রেন্ডলি টেক কুইজ টুর্নামেন্ট! CMT, Civil, Electrical আর Mechanical—চার ডিপার্টমেন্টের সবাই অংশ নিতে পারবে।",
            category = "গেমিং",
            imgUrl = "https://images.unsplash.com/photo-1511512578047-dfb367046420?auto=format&fit=crop&w=800&h=600&q=80",
            aspectRatio = 4f / 3f
        ),
        SeedPost(
            text = "সিভিল ডিপার্টমেন্টের সার্ভেয়িং ফিল্ড ওয়ার্ক আজ অসাধারণ ছিল! থিওডোলাইট আর টোটাল স্টেশন প্র্যাকটিসের নোট স্টাডি নোটবুকে সেভ করে রেখেছি।",
            category = "ক্যাম্পাস",
            imgUrl = "https://images.unsplash.com/photo-1508739773434-c26b3d09e071?auto=format&fit=crop&w=540&h=960&q=80",
            aspectRatio = 9f / 16f
        ),
        SeedPost(
            text = "ইন্টার্নশিপ ও ইন্ডাস্ট্রিয়াল অ্যাটাচমেন্টের জন্য এখনই গিটহাব পোর্টফোলিও আর ২-৩টা রিয়েল প্রজেক্ট বানিয়ে রাখো। ভাইভা বোর্ডে এটা অনেক এগিয়ে রাখে!",
            category = "টিপস",
            imgUrl = ""
        ),
        SeedPost(
            text = "মেকানিক্যাল ওয়ার্কশপে আজ সিএনসি মেশিন প্রোগ্রামিং ল্যাব শেষ করলাম। G-code ও M-code বেসিকস নিয়ে শর্ট নোট বানাচ্ছি।",
            category = "প্রজেক্ট ও টেক",
            imgUrl = "https://images.unsplash.com/photo-1563089145-599997674d42?auto=format&fit=crop&w=600&h=800&q=80",
            aspectRatio = 3f / 4f
        )
    )

    fun createInitialRipplePosts(): List<RipplePost> {
        return seedPosts.mapIndexed { i, seed ->
            val author = authors[i % authors.size]
            RipplePost(
                id = i,
                author = author.first,
                avatar = author.second,
                time = "${(i + 1) * 7} মি. আগে • ${seed.category}",
                fullText = seed.text,
                category = seed.category,
                imgUrl = seed.imgUrl,
                hasImage = seed.imgUrl.isNotBlank(),
                aspectRatio = seed.aspectRatio,
                groupId = seed.groupId,
                groupName = seed.groupName,
                groupLogoUri = seed.groupLogoUri,
                groupColorHex = seed.groupColorHex,
                likes = 42 + i * 11,
                comments = 2,
                shares = 4 + i,
                isLiked = false,
                isDisliked = false,
                isBookmarked = false,
                commentsList = listOf(
                    RippleComment(
                        name = "সাদিয়া ইসলাম",
                        avatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=120&h=120&q=80",
                        text = "অনেক দরকারি পোস্ট! আমি স্টাডি নোটবুকে সেভ করে রাখলাম।",
                        time = "১২ মি. আগে",
                        likes = 5
                    ),
                    RippleComment(
                        name = "রাফিউজ্জামান",
                        avatar = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=120&h=120&q=80",
                        text = "দারুণ উদ্যোগ! সামনে আরও এমন আপডেট চাই।",
                        time = "৫ মি. আগে",
                        likes = 3
                    )
                )
            )
        }
    }

    fun createInitialBlipContacts(): List<BlipContact> {
        return listOf(
            BlipContact(
                id = 0,
                name = "সাদিয়া ইসলাম",
                role = "CMT • ৬ষ্ঠ পর্ব",
                avatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=120&h=120&q=80",
                msg = "আগামীকালের ডেটা স্ট্রাকচার ল্যাব নোটটা পেয়েছো?",
                time = "এইমাত্র",
                unread = 2,
                isOnline = true,
                history = listOf(
                    ChatMessage(sender = "bot", text = "হ্যালো! ডার্ক মোডটা কি ট্রাই করেছো?", time = "10:15 AM"),
                    ChatMessage(sender = "user", text = "হ্যাঁ, রাতে পড়ার জন্য দারুণ আরামদায়ক!", time = "10:17 AM"),
                    ChatMessage(sender = "bot", text = "আগামীকালের ডেটা স্ট্রাকচার ল্যাব নোটটা পেয়েছো?", time = "10:20 AM")
                )
            ),
            BlipContact(
                id = 1,
                name = "পলিটেকনিক প্রজেক্ট গ্রুপ",
                role = "১২ জন সদস্য • অ্যাক্টিভ",
                avatar = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=120&h=120&q=80",
                msg = "রোবোটিক্স প্রোটোটাইপ মিটিং বিকেল ৪টায় ল্যাব-২ তে।",
                time = "৮ মি. আগে",
                unread = 3,
                isOnline = true,
                history = listOf(
                    ChatMessage(sender = "bot", text = "সবাই ESP32 কোড আর সেন্সর নিয়ে চলে এসো।", time = "09:40 AM"),
                    ChatMessage(sender = "bot", text = "রোবোটিক্স প্রোটোটাইপ মিটিং বিকেল ৪টায় ল্যাব-২ তে।", time = "09:45 AM")
                )
            ),
            BlipContact(
                id = 2,
                name = "তানভীর আহমেদ",
                role = "EET • ৭ম পর্ব",
                avatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=120&h=120&q=80",
                msg = "বিটিইবি সিজিপিএ ক্যালকুলেটরে আমার রেজাল্ট ৩.৮২ এসেছে!",
                time = "১ ঘণ্টা আগে",
                unread = 0,
                isOnline = true,
                history = listOf(
                    ChatMessage(sender = "bot", text = "বিটিইবি সিজিপিএ ক্যালকুলেটরে আমার রেজাল্ট ৩.৮২ এসেছে!", time = "08:30 AM")
                )
            ),
            BlipContact(
                id = 3,
                name = "নুসরাত জাহান",
                role = "Civil • ৫ম পর্ব",
                avatar = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=120&h=120&q=80",
                msg = "সার্ভেয়িং অ্যাসাইনমেন্টের ফরম্যাট পাঠিয়েছি।",
                time = "৩ ঘণ্টা আগে",
                unread = 1,
                isOnline = false,
                history = listOf(
                    ChatMessage(sender = "bot", text = "সার্ভেয়িং অ্যাসাইনমেন্টের ফরম্যাট পাঠিয়েছি।", time = "06:12 AM")
                )
            ),
            BlipContact(
                id = 4,
                name = "মেহেদী হাসান",
                role = "Mechanical • ৪র্থ পর্ব",
                avatar = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=120&h=120&q=80",
                msg = "Clash কুইজে ৮/৮ স্কোর করেছি!",
                time = "গতকাল",
                unread = 0,
                isOnline = true,
                history = listOf(
                    ChatMessage(sender = "bot", text = "Clash কুইজে ৮/৮ স্কোর করেছি!", time = "Yesterday")
                )
            ),
            BlipContact(
                id = 5,
                name = "ফারহানা আক্তার",
                role = "CMT • ৫ম পর্ব",
                avatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=120&h=120&q=80",
                msg = "ল্যাব রিপোর্টের কভার পেজ টেমপ্লেটটা পাঠিয়েছি।",
                time = "২ দিন আগে",
                unread = 0,
                isOnline = true,
                history = listOf(
                    ChatMessage(sender = "bot", text = "ল্যাব রিপোর্টের কভার পেজ টেমপ্লেটটা পাঠিয়েছি।", time = "2d ago")
                )
            ),
            BlipContact(
                id = 6,
                name = "রাফিউজ্জামান",
                role = "EET • ৬ষ্ঠ পর্ব",
                avatar = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=120&h=120&q=80",
                msg = "ফ্রি থাকলে ১-অন-১ ভয়েস কল দিও প্রজেক্ট নিয়ে কথা বলবো।",
                time = "৩ দিন আগে",
                unread = 1,
                isOnline = true,
                history = listOf(
                    ChatMessage(sender = "bot", text = "ফ্রি থাকলে ১-অন-১ ভয়েস কল দিও প্রজেক্ট নিয়ে কথা বলবো।", time = "3d ago")
                )
            ),
            BlipContact(
                id = 7,
                name = "শাকিল মাহমুদ",
                role = "Civil • ৭ম পর্ব",
                avatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=120&h=120&q=80",
                msg = "অটোক্যাড ড্রয়িং ফাইলটা ড্রাইভে আপলোড করেছি।",
                time = "৪ দিন আগে",
                unread = 0,
                isOnline = false,
                history = listOf(
                    ChatMessage(sender = "bot", text = "অটোক্যাড ড্রয়িং ফাইলটা ড্রাইভে আপলোড করেছি।", time = "4d ago")
                )
            )
        )
    }

    fun createInitialNotifications(): List<AppNotificationItem> {
        return listOf(
            AppNotificationItem(
                id = 1,
                title = "BTEB বোর্ড নোটিশ",
                subtitle = "ডিপ্লোমা ইন ইঞ্জিনিয়ারিং সেমিস্টার ফাইনাল ও ফরম পূরণের নতুন আপডেট Board-এ প্রকাশ হয়েছে।",
                time = "১০ মি. আগে",
                category = "বোর্ড",
                isUnread = true
            ),
            AppNotificationItem(
                id = 2,
                title = "নতুন মেসেজ (Chat)",
                subtitle = "সাদিয়া ইসলাম আপনাকে ডেটা স্ট্রাকচার ল্যাব নোট নিয়ে মেসেজ দিয়েছেন।",
                time = "২৫ মি. আগে",
                category = "চ্যাট",
                isUnread = true
            ),
            AppNotificationItem(
                id = 3,
                title = "ক্যাম্পাস প্রজেক্ট গ্রুপ",
                subtitle = "পলিটেকনিক প্রজেক্ট গ্রুপে রোবোটিক্স মিটিংয়ের সময় আপডেট করা হয়েছে।",
                time = "১ ঘণ্টা আগে",
                category = "গ্রুপ",
                isUnread = true
            ),
            AppNotificationItem(
                id = 4,
                title = "Aura AI মাল্টি-মডেল আপডেট",
                subtitle = "এখন একটি প্রশ্নেই Gemini 3.8 Flash, Gemini 3.5 Flash-Lite এবং Gemini 4 Neon একসাথে আলাদা উত্তর দেবে।",
                time = "৩ ঘণ্টা আগে",
                category = "সিস্টেম",
                isUnread = false
            ),
            AppNotificationItem(
                id = 5,
                title = "STUN 1-on-1 কল প্রস্তুত",
                subtitle = "পার্সোনাল চ্যাটে এখন Google STUN সার্ভারের মাধ্যমে 1-on-1 ভয়েস ও ভিডিও কল করা যাবে।",
                time = "গতকাল",
                category = "চ্যাট",
                isUnread = false
            )
        )
    }

    val clashGames = listOf(
        ClashGame("cyber_dodge", "Cyber Dodge", "Arcade Reflex", "https://images.unsplash.com/photo-1511512578047-dfb367046420?auto=format&fit=crop&w=350&q=80"),
        ClashGame("reflex_blitz", "Reflex Blitz", "20s Speed Grid", "https://images.unsplash.com/photo-1563089145-599997674d42?auto=format&fit=crop&w=350&q=80"),
        ClashGame("tech_quiz", "BTEB Tech Quiz", "Engineering Duel", "https://images.unsplash.com/photo-1550745165-9bc0b252726f?auto=format&fit=crop&w=350&q=80")
    )

    val techQuizQuestions = listOf(
        TechQuizQuestion(
            id = 1,
            department = "CMT",
            questionBn = "বাইনারি সার্চ (Binary Search)-এর Worst-Case Time Complexity কত?",
            options = listOf("O(n)", "O(log n)", "O(n²)", "O(1)"),
            correctIndex = 1,
            explanationBn = "প্রতি ধাপে সার্চ স্পেস অর্ধেক হয়ে যায়, তাই বাইনারি সার্চের টাইম কমপ্লেক্সিটি O(log n)।"
        ),
        TechQuizQuestion(
            id = 2,
            department = "EET",
            questionBn = "ওহমের সূত্র (Ohm's Law) অনুযায়ী ভোল্টেজ V-এর সঠিক সমীকরণ কোনটি?",
            options = listOf("V = I / R", "V = I × R", "V = R / I", "V = P × R"),
            correctIndex = 1,
            explanationBn = "স্থির তাপমাত্রায় পরিবাহীর দুই প্রান্তের বিভব পার্থক্য V = I × R (কারেন্ট × রেজিস্ট্যান্স)।"
        ),
        TechQuizQuestion(
            id = 3,
            department = "Civil",
            questionBn = "সাধারণ পোর্টল্যান্ড সিমেন্ট (OPC)-এর ইনিশিয়াল সেটিং টাইম কমপক্ষে কত মিনিট?",
            options = listOf("১০ মিনিট", "৩০ মিনিট", "৯০ মিনিট", "৬০০ মিনিট"),
            correctIndex = 1,
            explanationBn = "স্ট্যান্ডার্ড অনুযায়ী OPC সিমেন্টের Initial Setting Time কমপক্ষে ৩০ মিনিট এবং Final Setting Time সর্বোচ্চ ৬০০ মিনিট।"
        ),
        TechQuizQuestion(
            id = 4,
            department = "Mechanical",
            questionBn = "৪-স্ট্রোক ইঞ্জিনে একটি পাওয়ার সাইকেল সম্পন্ন করতে ক্র্যাঙ্কশ্যাফ্ট কতবার ঘোরে?",
            options = listOf("১ বার (৩৬০°)", "২ বার (৭২০°)", "৩ বার (১০৮০°)", "৪ বার (১৪৪০°)"),
            correctIndex = 1,
            explanationBn = "৪-স্ট্রোক ইঞ্জিনে Intake, Compression, Power ও Exhaust—চারটি স্ট্রোকে ক্র্যাঙ্কশ্যাফ্ট ২ পূর্ণ আবর্তন (৭২০°) সম্পন্ন করে।"
        ),
        TechQuizQuestion(
            id = 5,
            department = "CMT",
            questionBn = "রিলেশনাল ডেটাবেজে প্রতিটি রো-কে ইউনিকভাবে শনাক্ত করতে কোন Key ব্যবহৃত হয়?",
            options = listOf("Foreign Key", "Primary Key", "Check Key", "View Key"),
            correctIndex = 1,
            explanationBn = "Primary Key কখনো NULL বা ডুপ্লিকেট হতে পারে না; এটি প্রতিটি রেকর্ডকে অনন্যভাবে চিহ্নিত করে।"
        ),
        TechQuizQuestion(
            id = 6,
            department = "EET",
            questionBn = "বাংলাদেশে গৃহস্থালি এসি (AC) বিদ্যুৎ সরবরাহের স্ট্যান্ডার্ড ফ্রিকোয়েন্সি কত?",
            options = listOf("50 Hz", "60 Hz", "100 Hz", "220 Hz"),
            correctIndex = 0,
            explanationBn = "বাংলাদেশের জাতীয় গ্রিডের স্ট্যান্ডার্ড এসি ফ্রিকোয়েন্সি ৫০ হার্জ (50 Hz) এবং সিঙ্গেল ফেজ ভোল্টেজ ২২০-২৩০V।"
        ),
        TechQuizQuestion(
            id = 7,
            department = "Civil",
            questionBn = "কংক্রিটের ওয়ার্কএবিলিটি (Workability) মাপার সবচেয়ে প্রচলিত ফিল্ড টেস্ট কোনটি?",
            options = listOf("Slump Test", "Tensile Test", "Impact Test", "Hardness Test"),
            correctIndex = 0,
            explanationBn = "Slump Cone Test দিয়ে তাজা কংক্রিটের তরলতা ও কাজ করার উপযোগিতা (Workability) দ্রুত যাচাই করা হয়।"
        ),
        TechQuizQuestion(
            id = 8,
            department = "CMT",
            questionBn = "HTTPS প্রোটোকলের ডিফল্ট পোর্ট নম্বর কত?",
            options = listOf("21", "80", "443", "8080"),
            correctIndex = 2,
            explanationBn = "HTTP পোর্ট 80 ব্যবহার করে, আর এনক্রিপ্টেড HTTPS ডিফল্টভাবে পোর্ট 443 ব্যবহার করে।"
        )
    )

    fun createInitialAuraMessages(): List<AuraMessage> {
        return listOf(
            AuraMessage(
                sender = "aura",
                modelId = "aura_a17",
                modelDisplayName = "Aura A17",
                text = "হ্যালো! আমি Aura A17 AI। আপনার পলিটেকনিক পড়াশোনা, ডিপ্লোমা প্রবিধান, অ্যাসাইনমেন্ট, ল্যাব রিপোর্ট, প্রোগ্রামিং বা যেকোনো বিষয়ে প্রশ্ন করুন। প্রয়োজনে ক্যামেরা দিয়ে ছবি তুলে বা ফাইল যুক্ত করেও প্রশ্ন পাঠাতে পারেন!",
                time = "এইমাত্র"
            )
        )
    }

    val teacherRoutines: List<TeacherRoutineProfile> = listOf(
        TeacherRoutineProfile(
            id = 1,
            name = "প্রকৌ. শামীম রেজা",
            nameEn = "Engr. Shamim Reza",
            position = "চিফ ইন্সট্রাক্টর ও বিভাগীয় প্রধান (CMT)",
            department = "কম্পিউটার টেকনোলজি",
            avatarUrl = "https://images.unsplash.com/photo-1560250097-0b93528c311a?auto=format&fit=crop&w=160&h=160&q=80",
            slots = listOf(
                TeacherRoutineSlot("শনিবার", "08:30 AM - 10:00 AM", "Data Structure & Algorithm (66631)", "Comp Lab 1", "CMT ৩য়"),
                TeacherRoutineSlot("রবিবার", "08:30 AM - 10:00 AM", "Object Oriented Programming C++ (66621)", "Comp Lab 1", "CMT ২য়"),
                TeacherRoutineSlot("সোমবার", "10:15 AM - 11:45 AM", "Database Management System (66641)", "Room 402", "CMT ৪র্থ"),
                TeacherRoutineSlot("মঙ্গলবার", "12:00 PM - 01:30 PM", "Software Engineering (66652)", "Room 405", "CMT ৫ম"),
                TeacherRoutineSlot("বৃহস্পতিবার", "10:00 AM - 01:00 PM", "C++ OOP Project Lab (66621)", "Comp Lab 3", "CMT ২য়")
            )
        ),
        TeacherRoutineProfile(
            id = 2,
            name = "ড. আমিনুল ইসলাম",
            nameEn = "Dr. Aminul Islam",
            position = "সিনিয়র ইন্সট্রাক্টর (গণিত)",
            department = "নন-টেক ও গণিত",
            avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=160&h=160&q=80",
            slots = listOf(
                TeacherRoutineSlot("শনিবার", "09:15 AM - 10:45 AM", "Mathematics-1 (65911)", "Room 201", "CMT ১ম"),
                TeacherRoutineSlot("রবিবার", "10:15 AM - 11:45 AM", "Mathematics-2 (65921)", "Room 304", "CMT ২য়"),
                TeacherRoutineSlot("সোমবার", "08:30 AM - 10:00 AM", "Mathematics-3 (65931)", "Room 302", "Civil ৩য়"),
                TeacherRoutineSlot("বুধবার", "11:00 AM - 12:30 PM", "Mathematics-2 (65921)", "Room 208", "EET ২য়"),
                TeacherRoutineSlot("বৃহস্পতিবার", "09:00 AM - 10:30 AM", "Mathematics-1 (65911)", "Room 204", "Mech ১ম")
            )
        ),
        TeacherRoutineProfile(
            id = 3,
            name = "প্রকৌ. ফারহানা ইয়াসমিন",
            nameEn = "Engr. Farhana Yeasmin",
            position = "ইন্সট্রাক্টর (ইলেকট্রনিক্স ও ইইটি)",
            department = "ইলেকট্রনিক্স টেকনোলজি",
            avatarUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=160&h=160&q=80",
            slots = listOf(
                TeacherRoutineSlot("শনিবার", "10:15 AM - 12:30 PM", "Basic Electronics Practical (66811)", "Electronics Lab", "CMT ১ম"),
                TeacherRoutineSlot("রবিবার", "12:00 PM - 01:30 PM", "Electronic Devices & Circuits (66821)", "Electronics Lab", "CMT ২য়"),
                TeacherRoutineSlot("মঙ্গলবার", "09:00 AM - 10:30 AM", "Digital Electronics-1 (66831)", "Room 310", "ENT ৩য়"),
                TeacherRoutineSlot("বুধবার", "09:00 AM - 11:30 AM", "Electronic Devices Practical (66821)", "Electronics Lab 2", "CMT ২য়")
            )
        ),
        TeacherRoutineProfile(
            id = 4,
            name = "প্রকৌ. আসিফ মাহমুদ",
            nameEn = "Engr. Asif Mahmud",
            position = "ইন্সট্রাক্টর (কম্পিউটার সায়েন্স)",
            department = "কম্পিউটার টেকনোলজি",
            avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=160&h=160&q=80",
            slots = listOf(
                TeacherRoutineSlot("শনিবার", "11:00 AM - 12:30 PM", "Web Development (66632)", "Web Lab 2", "CMT ৩য়"),
                TeacherRoutineSlot("সোমবার", "11:00 AM - 12:30 PM", "Discrete Mathematics (66622)", "Room 304", "CMT ২য়"),
                TeacherRoutineSlot("মঙ্গলবার", "08:30 AM - 10:45 AM", "Python Programming (66653)", "Comp Lab 2", "CMT ৫ম"),
                TeacherRoutineSlot("বুধবার", "12:00 PM - 01:30 PM", "Computer Network & Switching (66655)", "Network Lab", "CMT ৫ম")
            )
        ),
        TeacherRoutineProfile(
            id = 5,
            name = "অধ্যাপক দিলরুবা বেগম",
            nameEn = "Prof. Dilruba Begum",
            position = "চিফ ইন্সট্রাক্টর (পদার্থবিজ্ঞান)",
            department = "নন-টেক ও সায়েন্স",
            avatarUrl = "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=160&h=160&q=80",
            slots = listOf(
                TeacherRoutineSlot("রবিবার", "08:30 AM - 10:00 AM", "Physics-1 (65912)", "Room 105", "Civil ১ম"),
                TeacherRoutineSlot("সোমবার", "11:00 AM - 12:30 PM", "Physics-2 (65922)", "Room 202", "EET ২য়"),
                TeacherRoutineSlot("মঙ্গলবার", "08:30 AM - 11:00 AM", "Physics-2 Practical (65922)", "Physics Lab", "CMT ২য়"),
                TeacherRoutineSlot("বৃহস্পতিবার", "10:15 AM - 11:45 AM", "Physics-1 Practical (65912)", "Physics Lab", "Mech ১ম")
            )
        ),
        TeacherRoutineProfile(
            id = 6,
            name = "মো. কবির হোসেন",
            nameEn = "Md. Kabir Hossain",
            position = "জুনিয়র ইন্সট্রাক্টর (ইংরেজি)",
            department = "নন-টেক ও ভাষা",
            avatarUrl = "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?auto=format&fit=crop&w=160&h=160&q=80",
            slots = listOf(
                TeacherRoutineSlot("শনিবার", "08:30 AM - 10:00 AM", "Communicative English (65722)", "Room 205", "Civil ২য়"),
                TeacherRoutineSlot("সোমবার", "09:00 AM - 10:30 AM", "Communicative English (65722)", "Room 205", "CMT ২য়"),
                TeacherRoutineSlot("বুধবার", "10:15 AM - 11:45 AM", "Technical Report Writing", "Language Lab", "EET ৩য়"),
                TeacherRoutineSlot("বৃহস্পতিবার", "11:45 AM - 01:15 PM", "Communicative English (65722)", "Room 206", "Mech ২য়")
            )
        ),
        TeacherRoutineProfile(
            id = 7,
            name = "প্রকৌ. মাহবুবুর রহমান",
            nameEn = "Engr. Mahbubur Rahman",
            position = "চিফ ইন্সট্রাক্টর (সিভিল)",
            department = "সিভিল টেকনোলজি",
            avatarUrl = "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?auto=format&fit=crop&w=160&h=160&q=80",
            slots = listOf(
                TeacherRoutineSlot("শনিবার", "09:00 AM - 11:30 AM", "Surveying Field Work (66432)", "Survey Ground", "Civil ৩য়"),
                TeacherRoutineSlot("রবিবার", "11:00 AM - 12:30 PM", "Construction Process-1", "Room 112", "Civil ২য়"),
                TeacherRoutineSlot("মঙ্গলবার", "10:15 AM - 12:30 PM", "Theory of Structures (66452)", "Design Studio", "Civil ৫ম"),
                TeacherRoutineSlot("বৃহস্পতিবার", "08:30 AM - 10:30 AM", "AutoCAD Civil Drawing", "CAD Lab", "Civil ৪র্থ")
            )
        ),
        TeacherRoutineProfile(
            id = 8,
            name = "প্রকৌ. নাজমুল হুদা",
            nameEn = "Engr. Nazmul Huda",
            position = "ইন্সট্রাক্টর (মেকানিক্যাল ও সিএনসি)",
            department = "মেকানিক্যাল টেকনোলজি",
            avatarUrl = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=160&h=160&q=80",
            slots = listOf(
                TeacherRoutineSlot("শনিবার", "10:00 AM - 12:30 PM", "Machine Shop Practice", "Workshop 1", "Mech ৩য়"),
                TeacherRoutineSlot("সোমবার", "09:00 AM - 11:30 AM", "CNC Programming Lab", "CNC Lab", "Mech ৫ম"),
                TeacherRoutineSlot("বুধবার", "08:30 AM - 10:00 AM", "Thermodynamics & Heat Engine", "Room 118", "Mech ৪র্থ"),
                TeacherRoutineSlot("বৃহস্পতিবার", "11:00 AM - 01:00 PM", "Engineering Drawing (61011)", "Drawing Hall", "Mech ১ম")
            )
        )
    )
}
