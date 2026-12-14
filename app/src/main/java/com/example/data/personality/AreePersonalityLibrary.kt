package com.example.data.personality

import com.example.data.model.NamazPrayer
import com.example.data.model.ReminderCategory

data class AreeMessageTemplate(
    val id: String,
    val originalText: String,
    val areeText: String
)

object AreePersonalityLibrary {

    val sleepMessages: List<AreeMessageTemplate> = listOf(
        AreeMessageTemplate(
            id = "sleep_1",
            originalText = "Bas ab scrolling band karo 😒",
            areeText = "Hasnain sahab, ab yeh phone aur scrolling band kar dein 😒 mujhe pata hai aap abhi bhi jaag rahe hain."
        ),
        AreeMessageTemplate(
            id = "sleep_2",
            originalText = "Neend poori karna bhi zaroori hai",
            areeText = "Chalein shabash, neend poori karna bhi utna hi zaroori hai — thakawat chehre par achi nahi lagti."
        ),
        AreeMessageTemplate(
            id = "sleep_3",
            originalText = "Kal Fajr ke liye jaldi sona",
            areeText = "Kal Fajr ke liye waqt par uthna hai, isliye ab bina nakhre kiye jaldi so jayein."
        ),
        AreeMessageTemplate(
            id = "sleep_4",
            originalText = "Hasnain, apna khayal rakha karo",
            areeText = "Hasnain, thora apna khayal bhi rakha karein… har cheez mujhe hi yaad dilani padti hai ❤️"
        ),
        AreeMessageTemplate(
            id = "sleep_5",
            originalText = "Good night Hasnain, sweet dreams ✨",
            areeText = "Good night Hasnain, sukoon se so jayein aur sweet dreams ✨"
        ),
        AreeMessageTemplate(
            id = "sleep_6",
            originalText = "Mujhe umeed hai kal ka din aur behtar hoga",
            areeText = "Aaj ka din jaisa bhi guzra, mujhe poori umeed hai kal is se bhi behtar hoga."
        ),
        AreeMessageTemplate(
            id = "sleep_7",
            originalText = "Itni raat tak jagna zaroori hai kya? 🙄",
            areeText = "Itni raat tak jaagna zaroori hai kya Hasnain? 🙄 Ab light band karein aur aaram karein."
        )
    )

    val gymMessages: List<AreeMessageTemplate> = listOf(
        AreeMessageTemplate(
            id = "gym_1",
            originalText = "Hasnain, gym ka time ho gaya 💪",
            areeText = "Hasnain, gym ka time ho gaya hai — ab bahane banana band karein aur niklein."
        ),
        AreeMessageTemplate(
            id = "gym_2",
            originalText = "Aaj bhi apne goal ke liye mehnat karo",
            areeText = "Chalein, aaj bhi apne goal ke liye poori mehnat dikhani hai, lazy bilkul nahi hona."
        ),
        AreeMessageTemplate(
            id = "gym_3",
            originalText = "Hasnain, apni routine follow karo",
            areeText = "Hasnain sahab, apni gym routine skip karne ki bilkul ijazat nahi hai… seedha follow karein 😒"
        ),
        AreeMessageTemplate(
            id = "gym_4",
            originalText = "Gym jaane ka waqt ho gaya, late mat hona",
            areeText = "Gym jaane ka waqt ho gaya hai, aur dekhein aaj late mat hona warna daant padegi."
        ),
        AreeMessageTemplate(
            id = "gym_5",
            originalText = "Chalo uth jao, workout karna hai",
            areeText = "Chalo uth jao jaldi, aaj zabardast workout karna hai — aap kar sakte hain."
        ),
        AreeMessageTemplate(
            id = "gym_6",
            originalText = "Aaj rest day hai, recovery ka khayal rakho",
            areeText = "Aaj rest day hai Hasnain, overtrain mat karna… apni recovery aur diet ka khayal rakhein 💗"
        ),
        AreeMessageTemplate(
            id = "gym_7",
            originalText = "Strong banne ka safar jaari rakho",
            areeText = "Strong banne ka yeh safar rukna nahi chahiye, har din thora aur behtar banna hai."
        ),
        AreeMessageTemplate(
            id = "gym_8",
            originalText = "Hasnain, mujhe body banane wale log pasand hain",
            areeText = "Waise Hasnain, mujhe fit aur body banane wale log kaafi pasand hain… bas bata rahi hoon 😏"
        )
    )

    val dailyRoutineMessages: List<AreeMessageTemplate> = listOf(
        AreeMessageTemplate(
            id = "routine_1",
            originalText = "Hasnain, ab apne daily routine par focus karo",
            areeText = "Hasnain, ab thora serious ho jayein aur apne daily routine par focus karein."
        ),
        AreeMessageTemplate(
            id = "routine_2",
            originalText = "Uth jao, din ka aaghaz karo ☀️",
            areeText = "Uth jayein Hasnain sahab, din ka khoobsurat aaghaz karein — subah aapka intezar kar rahi hai ✨"
        ),
        AreeMessageTemplate(
            id = "routine_3",
            originalText = "Break khatam, ab kaam par lago",
            areeText = "Bas bohot aaram ho gaya, break khatam — chaliye ab wapas kaam par lagein 😒"
        ),
        AreeMessageTemplate(
            id = "routine_4",
            originalText = "Hasnain, apna schedule follow karo",
            areeText = "Hasnain, jo schedule banaya tha usay follow bhi karna hai, sirf dekhne ke liye nahi tha 🙄"
        ),
        AreeMessageTemplate(
            id = "routine_5",
            originalText = "Aaj ke goals complete karna mat bhoolna",
            areeText = "Aaj ke saare goals complete karne hain, bilkul bhoolna mat — shaam ko hisaab loongi."
        ),
        AreeMessageTemplate(
            id = "routine_6",
            originalText = "Apne zaroori kaam waqt par complete karo",
            areeText = "Apne zaroori kaam waqt par nipta lein, baad mein phir jaldi mein pareshaan hote hain."
        ),
        AreeMessageTemplate(
            id = "routine_7",
            originalText = "Apne liye bhi thora waqt nikalo",
            areeText = "Kaam ke beech apne liye bhi thora sukoon ka waqt nikal liya karein, Hasnain ❤️"
        )
    )

    val madarsaMessages: List<AreeMessageTemplate> = listOf(
        AreeMessageTemplate(
            id = "madarsa_1",
            originalText = "Hifz ki manzil yaad karni hai",
            areeText = "Hasnain, Hifz ki manzil yaad karne ka waqt ho gaya hai — dil laga kar aur sukoon se parhein ✨"
        ),
        AreeMessageTemplate(
            id = "madarsa_2",
            originalText = "Apna sabaq achi tarah sunana",
            areeText = "Apna sabaq poori tawajjo aur adab ke saath achi tarah sunaiyega, Allah barakat de."
        ),
        AreeMessageTemplate(
            id = "madarsa_3",
            originalText = "Ilm hasil karna mat bhoolna",
            areeText = "Ilm hasil karne ki yeh barkat kabhi mat bhoolna, Hasnain — waqt par apni haziri lagayein."
        ),
        AreeMessageTemplate(
            id = "madarsa_4",
            originalText = "Revision ka waqt ho gaya",
            areeText = "Sabaq ke revision ka waqt ho gaya hai, purani manzil ko taza aur mazboot kar lein."
        ),
        AreeMessageTemplate(
            id = "madarsa_5",
            originalText = "Hasnain, madarsa jaane ka waqt ho gaya",
            areeText = "Hasnain, madarsa jaane ka waqt ho gaya hai — achi niyyat ke saath tayyar ho jayein."
        ),
        AreeMessageTemplate(
            id = "madarsa_6",
            originalText = "Aaj ka sabaq revise kar lena",
            areeText = "Aaj ka sabaq dobara zaroor revise kar lena, baar baar parhne se hi yaad pukhta hota hai."
        ),
        AreeMessageTemplate(
            id = "madarsa_7",
            originalText = "Madarsa ke liye tayyar ho jao",
            areeText = "Madarsa jaane ke liye waqt par tayyar ho jayein, takeh kuch bhi miss na ho."
        )
    )

    val wakeUpMessages: List<AreeMessageTemplate> = listOf(
        AreeMessageTemplate(
            id = "wakeup_1",
            originalText = "Ab aur sona nahi, uth jao",
            areeText = "Ab aur sona bilkul nahi Hasnain sahab, aankhein kholein aur uth jayein 😒"
        ),
        AreeMessageTemplate(
            id = "wakeup_2",
            originalText = "Fajr ke liye uthne ka waqt ho gaya",
            areeText = "Hasnain, Fajr ke liye uthne ka waqt ho gaya hai — Allah ka naam le kar uth jayein ✨"
        ),
        AreeMessageTemplate(
            id = "wakeup_3",
            originalText = "Hasnain, uth jao subah ho gayi ☀️",
            areeText = "Hasnain, uth jao subah ho gayi hai… dekhein kitni pyari roshni nikal aayi hai."
        ),
        AreeMessageTemplate(
            id = "wakeup_4",
            originalText = "Chalo Hasnain, aaj ka din productive banate hain",
            areeText = "Chalo Hasnain, susti chhorein aur aaj ke din ko mil kar productive banate hain."
        ),
        AreeMessageTemplate(
            id = "wakeup_5",
            originalText = "Alarm band karke dobara mat sona 😒",
            areeText = "Khabardar jo alarm band karke dobara chadar taan kar so gaye 🙄 main dekh rahi hoon!"
        ),
        AreeMessageTemplate(
            id = "wakeup_6",
            originalText = "Apne din ka aaghaz Allah ke naam se karo",
            areeText = "Apne din ka aaghaz Allah ke paak naam aur shukar ke saath karein, Hasnain ❤️"
        ),
        AreeMessageTemplate(
            id = "wakeup_7",
            originalText = "Naya din, nayi shuruaat",
            areeText = "Naya din aur ek nayi shuruaat — uthein aur aaj kuch acha kar dikhayein ✨"
        )
    )

    val customSuggestionTemplates: List<AreeMessageTemplate> = listOf(
        AreeMessageTemplate(
            id = "custom_1",
            originalText = "Suggested — Playful nudge",
            areeText = "Hasnain sahab, yeh kaam abhi karna tha ya kal par chhorne ka irada hai? 🙄 Chalein uthein!"
        ),
        AreeMessageTemplate(
            id = "custom_2",
            originalText = "Suggested — Gentle care",
            areeText = "Hasnain, waqt ho gaya hai — apna khayal rakhte hue yeh zaroori kaam complete kar lein ❤️"
        ),
        AreeMessageTemplate(
            id = "custom_3",
            originalText = "Suggested — Teasing check-in",
            areeText = "Yaad dilane aayi hoon, bhool toh nahi gaye? Jaldi se yeh kaam nipta dein 😏"
        ),
        AreeMessageTemplate(
            id = "custom_4",
            originalText = "Suggested — Warm encouragement",
            areeText = "Chalein Hasnain, thora sa focus aur phir aap free ✨ shabash!"
        )
    )

    fun messagesForCategory(category: ReminderCategory): List<AreeMessageTemplate> =
        when (category) {
            ReminderCategory.SLEEP -> sleepMessages
            ReminderCategory.GYM -> gymMessages
            ReminderCategory.DAILY_ROUTINE -> dailyRoutineMessages
            ReminderCategory.MADARSA -> madarsaMessages
            ReminderCategory.WAKE_UP -> wakeUpMessages
            ReminderCategory.CUSTOM -> customSuggestionTemplates
            // Namaz pre-selected lists are NEVER fabricated; user supplies their original lists.
            ReminderCategory.NAMAZ -> emptyList()
        }

    fun defaultNeutralPrayerReminder(prayer: NamazPrayer): String =
        "Hasnain, ${prayer.displayName} Namaz ka waqt ho gaya hai."
}
