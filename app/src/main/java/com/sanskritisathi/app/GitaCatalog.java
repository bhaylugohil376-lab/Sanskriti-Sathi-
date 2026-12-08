package com.sanskritisathi.app;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class GitaCatalog {
    private GitaCatalog() {}

    public static final List<GitaChapter> CHAPTERS = Collections.unmodifiableList(Arrays.asList(
        new GitaChapter(1, "Arjuna Vishada Yoga", "अर्जुनविषादयोग", "અર્જુનવિષાદ યોગ", 47, "अर्जुन का विषाद और धर्मसंकट", "Arjuna's grief and moral dilemma", "અર્જુનનો શોક અને ધર્મસંકટ"),
        new GitaChapter(2, "Sankhya Yoga", "सांख्ययोग", "સાંખ્ય યોગ", 72, "आत्मज्ञान और स्थितप्रज्ञता", "Self-knowledge and steady wisdom", "આત્મજ્ઞાન અને સ્થિતપ્રજ્ઞતા"),
        new GitaChapter(3, "Karma Yoga", "कर्मयोग", "કર્મ યોગ", 43, "निष्काम कर्म का मार्ग", "The path of selfless action", "નિષ્કામ કર્મનો માર્ગ"),
        new GitaChapter(4, "Jnana Karma Sanyasa Yoga", "ज्ञानकर्मसंन्यासयोग", "જ્ઞાનકર્મસંન્યાસ યોગ", 42, "ज्ञान, कर्म और दिव्य अवतार", "Knowledge, action and divine descent", "જ્ઞાન, કર્મ અને દિવ્ય અવતાર"),
        new GitaChapter(5, "Karma Sanyasa Yoga", "कर्मसंन्यासयोग", "કર્મસંન્યાસ યોગ", 29, "कर्मयोग और संन्यास का सामंजस्य", "Harmony of action and renunciation", "કર્મયોગ અને સંન્યાસનો સમન્વય"),
        new GitaChapter(6, "Dhyana Yoga", "ध्यानयोग", "ધ્યાન યોગ", 47, "मन का संयम और ध्यान", "Discipline of the mind and meditation", "મનનું સંયમ અને ધ્યાન"),
        new GitaChapter(7, "Jnana Vijnana Yoga", "ज्ञानविज्ञानयोग", "જ્ઞાનવિજ્ઞાન યોગ", 30, "ज्ञान और अनुभूत विज्ञान", "Knowledge and realised wisdom", "જ્ઞાન અને અનુભવનું વિજ્ઞાન"),
        new GitaChapter(8, "Aksara Brahma Yoga", "अक्षरब्रह्मयोग", "અક્ષરબ્રહ્મ યોગ", 28, "अक्षर ब्रह्म और अंतिम स्मरण", "The imperishable Brahman and remembrance", "અક્ષર બ્રહ્મ અને અંતિમ સ્મરણ"),
        new GitaChapter(9, "Raja Vidya Raja Guhya Yoga", "राजविद्याराजगुह्ययोग", "રાજવિદ્યા રાજગુહ્ય યોગ", 34, "राजविद्या और परम भक्ति", "Royal knowledge and supreme devotion", "રાજવિદ્યા અને પરમ ભક્તિ"),
        new GitaChapter(10, "Vibhuti Yoga", "विभूतियोग", "વિભૂતિ યોગ", 42, "ईश्वर की दिव्य विभूतियाँ", "The divine manifestations", "ઈશ્વરની દિવ્ય વિભૂતિઓ"),
        new GitaChapter(11, "Vishvarupa Darshana Yoga", "विश्वरूपदर्शनयोग", "વિશ્વરૂપદર્શન યોગ", 55, "भगवान का विराट विश्वरूप", "The universal form of the Lord", "ભગવાનનું વિરાટ વિશ્વરૂપ"),
        new GitaChapter(12, "Bhakti Yoga", "भक्तियोग", "ભક્તિ યોગ", 20, "भक्ति और प्रिय भक्त के गुण", "Devotion and the qualities of a dear devotee", "ભક્તિ અને પ્રિય ભક્તના ગુણો"),
        new GitaChapter(13, "Kshetra Kshetrajna Vibhaga Yoga", "क्षेत्रक्षेत्रज्ञविभागयोग", "ક્ષેત્રક્ષેત્રજ્ઞ વિભાગ યોગ", 34, "क्षेत्र और क्षेत्रज्ञ का विवेचन", "The field and its knower", "ક્ષેત્ર અને ક્ષેત્રજ્ઞનું વિવેચન"),
        new GitaChapter(14, "Gunatraya Vibhaga Yoga", "गुणत्रयविभागयोग", "ગુણત્રય વિભાગ યોગ", 27, "तीन गुणों का विवेचन", "The three modes of material nature", "ત્રણ ગુણોનું વિવેચન"),
        new GitaChapter(15, "Purushottama Yoga", "पुरुषोत्तमयोग", "પુરુષોત્તમ યોગ", 20, "पुरुषोत्तम और संसार वृक्ष", "The Supreme Person and the cosmic tree", "પુરુષોત્તમ અને સંસારવૃક્ષ"),
        new GitaChapter(16, "Daivasura Sampad Vibhaga Yoga", "दैवासुरसम्पद्विभागयोग", "દૈવાસુર સંપદ્વિભાગ યોગ", 24, "दैवी और आसुरी स्वभाव", "Divine and demoniac qualities", "દૈવી અને આસુરી સ્વભાવ"),
        new GitaChapter(17, "Shraddhatraya Vibhaga Yoga", "श्रद्धात्रयविभागयोग", "શ્રદ્ધાત્રય વિભાગ યોગ", 28, "तीन प्रकार की श्रद्धा", "The three kinds of faith", "ત્રણ પ્રકારની શ્રદ્ધા"),
        new GitaChapter(18, "Moksha Sanyasa Yoga", "मोक्षसंन्यासयोग", "મોક્ષસંન્યાસ યોગ", 78, "मोक्ष, त्याग और समर्पण का सार", "Liberation, renunciation and surrender", "મોક્ષ, ત્યાગ અને સમર્પણનો સાર")
    ));

    public static int totalVerses() {
        int total = 0;
        for (GitaChapter chapter : CHAPTERS) total += chapter.verseCount;
        return total;
    }
}
