package com.example.data

data class Question(
  val number: Int,
  val text: String,
  val options: List<String>,
  val correctIndex: Int,
)

object QuestionBank {
  val optionPrefixes = listOf("अ", "ब", "स", "द")

  val questions: List<Question> =
    listOf(
      Question(
        number = 1,
        text = "पसलियों के किस जोड़े को 'असत्य पसलियाँ' (False Ribs) कहा जाता है?",
        options = listOf("1, 2 और 3rd जोड़ी", "8, 9 और 10वीं जोड़ी", "11 और 12वीं जोड़ी", "केवल 7वीं जोड़ी"),
        correctIndex = 1,
      ),
      Question(
        number = 2,
        text = "उरोस्थि (Sternum) के सबसे निचले हिस्से या प्रवर्ध (Process) को क्या कहा जाता है?",
        options = listOf("मैनूब्रियम (Manubrium)", "बॉडी (Body)", "ज़िफ़ॉइड प्रोसेस (Xiphoid process)", "क्लेविकल"),
        correctIndex = 2,
      ),
      Question(
        number = 3,
        text = "मानव शरीर में वास्तविक पसलियाँ (True Ribs) कुल कितनी जोड़ी होती हैं?",
        options = listOf("5 जोड़ी", "7 जोड़ी", "3 जोड़ी", "2 जोड़ी"),
        correctIndex = 1,
      ),
      Question(
        number = 4,
        text = "तैरती पसलियाँ (Floating Ribs) पसलियों के किन जोड़ों को कहा जाता है?",
        options = listOf("8वीं और 9वीं", "9वीं और 10वीं", "11वीं और 12वीं", "पहली और दूसरी"),
        correctIndex = 2,
      ),
      Question(
        number = 5,
        text = "उपांगीय कंकाल (Appendicular skeleton) के अंतर्गत कुल कितनी हड्डियाँ आती हैं?",
        options = listOf("80", "120", "126", "206"),
        correctIndex = 2,
      ),
      Question(
        number = 6,
        text = "निम्नलिखित में से किस अस्थि को 'ब्यूटी हड्डी' (Beauty Bone) या 'कॉलर हड्डी' के नाम से जाना जाता है?",
        options = listOf("स्कैपुला (Scapula)", "क्लेविकल (Clavicle)", "ह्यूमरस (Humerus)", "पटेला (Patella)"),
        correctIndex = 1,
      ),
      Question(
        number = 7,
        text = "स्कैपुला (Scapula) हड्डी शरीर में कहाँ पाई जाती है?",
        options = listOf("छाती में", "कंधे में", "जाँघ में", "कूल्हे में"),
        correctIndex = 1,
      ),
      Question(
        number = 8,
        text = "स्कैपुला के पास स्थित वह प्रवर्ध (Process) जिससे क्लेविकल आकर जुड़ती है, क्या कहलाता है?",
        options = listOf("एक्रोमियन प्रोसेस (Acromion process)", "ग्लेनाइड फोसा", "एसीटाबुलम", "ऑब्टूरेटर फोरामेन"),
        correctIndex = 0,
      ),
      Question(
        number = 9,
        text = "ह्यूमरस हड्डी का सिर स्कैपुला की किस गुहा में फिट होकर 'शोल्डर ज्वाइंट' बनाता है?",
        options = listOf("एसीटाबुलम", "ग्लेनाइड फोसा (Glenoid fossa)", "ऑब्टूरेटर फोरामेन", "इलियम"),
        correctIndex = 1,
      ),
      Question(
        number = 10,
        text = "श्रोणि मेखला (Pelvic Girdle) की किस गुहा में फीमर (जाँघ की हड्डी) का सिर आकर जुड़ता है?",
        options = listOf("एसीटाबुलम (Acetabulum)", "ग्लेनाइड कैविटी (Glenoid cavity)", "ऑब्टूरेटर फोरामेन (Obturator foramen)", "इलियम (Ilium)"),
        correctIndex = 0,
      ),
      Question(
        number = 11,
        text = "कूल्हे की हड्डी (Hip bone) मुख्य रूप से कितनी अस्थि-इकाइयों से मिलकर बनती है?",
        options = listOf("2", "3 (इलियम, इस्कियम, प्यूबिस)", "4", "5"),
        correctIndex = 1,
      ),
      Question(
        number = 12,
        text = "श्रोणि मेखला (Pelvic Girdle) में पाए जाने वाले छिद्र को क्या कहते हैं?",
        options = listOf("ऑब्टूरेटर फोरामेन (Obturator foramen)", "ग्लेनाइड कैविटी", "फोरामेन मैग्नम", "सार्कोलेमा"),
        correctIndex = 0,
      ),
      Question(
        number = 13,
        text = "मानव शरीर की सबसे लंबी और मजबूत हड्डी 'फीमर' (Femur) शरीर के किस भाग में पाई जाती है?",
        options = listOf("हाथ", "जाँघ (Thigh)", "पैर का निचला भाग", "कशेरुक दंड"),
        correctIndex = 1,
      ),
      Question(
        number = 14,
        text = "मनुष्य के पैर के निचले हिस्से में 'टिबिया' के साथ दूसरी समानांतर हड्डी कौन सी होती है?",
        options = listOf("रेडियस", "उल्ना", "फिबुला (Fibula)", "ह्यूमरस"),
        correctIndex = 2,
      ),
      Question(
        number = 15,
        text = "मनुष्य के एक पैर (Lower limb) में टार्सल (Tarsal) और मेटाटार्सल (Metatarsal) अस्थियों की संख्या क्रमशः कितनी होती है?",
        options = listOf("8 और 7", "7 और 5", "7 और 6", "6 और 5"),
        correctIndex = 1,
      ),
      Question(
        number = 16,
        text = "मनुष्य के कशेरुक दंड (Vertebral column) में कुल कितनी कशेरुकाएँ (Vertebrae) पाई जाती हैं?",
        options = listOf("33", "26", "12", "7"),
        correctIndex = 1,
      ),
      Question(
        number = 17,
        text = "कशेरुक दंड (Vertebral column) की प्रथम तथा द्वितीय कशेरुका (Vertebrae) को क्रमशः क्या कहा जाता है?",
        options = listOf("एटलस (Atlas) और एक्सिस (Axis)", "सर्वाइकल और थोरैसिक", "सैक्रल और कॉक्सीजियल", "लम्बर और एटलस"),
        correctIndex = 0,
      ),
      Question(
        number = 18,
        text = "कशेरुक दंड के 'सर्वाइकल' (Cervical) भाग में कशेरुकाओं की संख्या कितनी होती है?",
        options = listOf("5", "7", "12", "4"),
        correctIndex = 1,
      ),
      Question(
        number = 19,
        text = "त्रिक (Sacrum) कशेरुकाएँ आपस में मिलकर वयस्क अवस्था में कितनी हड्डी बनाती हैं?",
        options = listOf("5 मिलकर 1", "4 मिलकर 1", "7 मिलकर 2", "कोई नहीं"),
        correctIndex = 0,
      ),
      Question(
        number = 20,
        text = "कपाल की पैराइटल अस्थियों के मध्य पाई जाने वाली फाइब्रस संधि (Fibrous Joint) किस प्रकार की संधि है?",
        options = listOf("अचल संधि (Immovable joint)", "थोड़ा गतिशील संधि (Slightly movable joint)", "फ्री मूवेबल संधि (Free movable joint)", "सायनोवियल संधि (Synovial joint)"),
        correctIndex = 0,
      ),
      Question(
        number = 21,
        text = "खोपड़ी (Skull) की हड्डियों के बीच पाए जाने वाले जोड़ (Sutures) किस प्रकार के जोड़ के उदाहरण हैं?",
        options = listOf("अचल संधि (Immovable joint)", "थोड़ा गतिशील संधि", "सायनोवियल संधि", "कण्डोलायर संधि"),
        correctIndex = 0,
      ),
      Question(
        number = 22,
        text = "दो कशेरुकाओं के बीच पाई जाने वाली 'सिंफाइसिस' (Symphysis) संधि किस प्रकार की संधि होती है?",
        options = listOf("प्राथमिक कार्टिलेगिनस संधि", "द्वितीयक कार्टिलेगिनस संधि (Secondary cartilaginous joint)", "फाइब्रस संधि", "परफेक्ट सायनोवियल संधि"),
        correctIndex = 1,
      ),
      Question(
        number = 23,
        text = "घुटने (Knee) और कोहनी (Elbow) में किस प्रकार की सायनोवियल संधि पाई जाती है?",
        options = listOf("प्लेन संधि (Plane joint)", "हिंज संधि (Hinge joint)", "पाइवोट संधि (Pivot joint)", "सैडिल संधि (Saddle joint)"),
        correctIndex = 1,
      ),
      Question(
        number = 24,
        text = "एटलस और एक्सिस (1st और 2nd कशेरुका) के बीच कौन सी सायनोवियल संधि पाई जाती है?",
        options = listOf("हिंज संधि", "पाइवोट संधि (Pivot joint)", "सैडिल संधि", "प्लेन संधि"),
        correctIndex = 1,
      ),
      Question(
        number = 25,
        text = "कंकाल पेशी और हड्डी को आपस में जोड़ने वाली संरचना को क्या कहते हैं?",
        options = listOf("लिगामेंट", "टेंडन (Tendon)", "कार्टिलाज", "फैसिकिल"),
        correctIndex = 1,
      ),
      Question(
        number = 26,
        text = "कंकालीय मांसपेशियों में कैल्शियम आयनों (Ca++) का संग्रहण किस कोशिकांग में होता है?",
        options = listOf("माइटोकॉन्ड्रिया", "सार्कोप्लाज्मिक रेटिकुलम (Sarcoplasmic reticulum)", "लाइसोसोम", "गोलगी बॉडी"),
        correctIndex = 1,
      ),
      Question(
        number = 27,
        text = "मांसपेशी रेशों के बंडल (Fascicle) को ढकने वाले संयोजी ऊतक के आवरण को क्या कहते हैं?",
        options = listOf("एपिमायसियम (Epimysium)", "पेरिमायसियम (Perimysium)", "एंडोमायसियम (Endomysium)", "सार्कोलेमा (Sarcolemma)"),
        correctIndex = 1,
      ),
      Question(
        number = 28,
        text = "कंकालीय पेशी की सबसे बाहरी आवरण या झिल्ली को क्या कहा जाता है?",
        options = listOf("एपिमायसियम (Epimysium)", "पेरिमायसियम", "एंडोमायसियम", "सार्कोलेमा"),
        correctIndex = 0,
      ),
      Question(
        number = 29,
        text = "मांसपेशी की प्लाज्मा झिल्ली को क्या नाम दिया जाता है?",
        options = listOf("सार्कोलेमा (Sarcolemma)", "सार्कोप्लाज्मा", "मायोफाइब्रिल", "एंडोमायसियम"),
        correctIndex = 0,
      ),
      Question(
        number = 30,
        text = "मायोसिन (Myosin) एक बहुलक (Polymer) है, जो किस एकलक (Monomer) इकाइयों से मिलकर बना होता है?",
        options = listOf("एक्टिन (Actin)", "मीरोमायोसिन (Meromyosin)", "ट्रोपोनिन", "मायोफाइब्रिल"),
        correctIndex = 1,
      ),
    )
}
