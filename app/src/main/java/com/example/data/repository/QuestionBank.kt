package com.example.data.repository

data class BankQuestion(
    val grade: String,         // "grade1", "grade2", "grade3", "grade4", "grade5", "grade6"
    val subject: String,       // "science" (علوم), "math" (ریاضی), "farsi" (فارسی), "dictation" (املا), "social" (مطالعات), "gifts" (هدیه ها), "quran" (قرآن)
    val type: String,          // "tf" (صحیح/غلط), "blank" (جای خالی), "mc" (چهارگزینه), "short" (کوتاه), "long" (تشریحی)
    val difficulty: String,    // "easy", "medium", "hard"
    val page: Int,
    val text: String,
    val answer: String
)

object QuestionBank {
    val questions = listOf(
        // ===================================
        // GRADE 6 (پایه ششم)
        // ===================================
        
        // SCIENCE (علوم تجربی - ششم)
        BankQuestion(
            grade = "grade6",
            subject = "science",
            type = "tf",
            difficulty = "easy",
            page = 12,
            text = "لایه گوشته زمین از سنگ ساخته شده و تمام شباهت‌های ساختاری آن نرم است.",
            answer = "غلط. گوشته پایین‌تر از پوسته است و دارای بخش‌های خمیر مانند و جامد است."
        ),
        BankQuestion(
            grade = "grade6",
            subject = "science",
            type = "tf",
            difficulty = "medium",
            page = 34,
            text = "آتشفشان‌ها زمانی رخ می‌دهند که فشار گازهای زیرزمینی باعث خروج ماگما از زمین شود.",
            answer = "صحیح. آتشفشان به دلیل انباشت گازها و فشار ماگما به وجود می‌آید."
        ),
        BankQuestion(
            grade = "grade6",
            subject = "science",
            type = "tf",
            difficulty = "hard",
            page = 56,
            text = "سرعت انتشار امواج لرزه‌ای در سنگ‌های متراکم‌تر و سخت‌تر، کمتر از سنگ‌های سست است.",
            answer = "غلط. سرعت انتشار امواج در سنگ‌های متراکم‌تر و جامدتر همواره بیشتر است."
        ),
        BankQuestion(
            grade = "grade6",
            subject = "science",
            type = "blank",
            difficulty = "easy",
            page = 15,
            text = "مهم‌ترین وسیله‌ای که با آن امواج لرزه‌ای و ساختار درونی زمین را مطالعه می‌کنند، ...... نام دارد.",
            answer = "لرزه نگار"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "science",
            type = "blank",
            difficulty = "medium",
            page = 75,
            text = "فلز آلومینیوم سبک است و برای ساخت هواپیما استفاده می‌شود اما برای استحکام بیشتر، فلز ...... به آن افزوده می‌شود.",
            answer = "مس یا روی (آلیاژهای آلومینیوم)"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "science",
            type = "blank",
            difficulty = "hard",
            page = 98,
            text = "اسیدهای صنعتی ترش‌مزه هستند و کاغذ لیتموس را به رنگ ...... در می‌آورند.",
            answer = "قرمز"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "science",
            type = "mc",
            difficulty = "easy",
            page = 22,
            text = "کدام لایه زمین صلب و کاملاً جامد است و قاره‌ها روی آن قرار دارند؟\nالف) پوسته\nب) هسته خارجی\nج) خمیرکره\nد) گوشته زیرین",
            answer = "الف) پوسته"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "science",
            type = "mc",
            difficulty = "medium",
            page = 64,
            text = "کدام یک از اسیدهای زیر اسید طبیعی خوراکی است؟\nالف) جوهر نمک\nب) اسید لیموترش (سیتریک اسید)\nج) اسید باتری خودرو\nد) اسید سولفوریک",
            answer = "ب) اسید لیموترش (سیتریک اسید)"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "science",
            type = "mc",
            difficulty = "hard",
            page = 110,
            text = "از کدام فلز به علت رسانایی بسیار بالا و قیمت به‌صرفه در تولید سیم‌های انتقال برق در حجم کلان استفاده می‌شود؟\nالف) طلا\nب) آهن\nج) مس\nد) آلومینیوم",
            answer = "ج) مس"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "science",
            type = "short",
            difficulty = "easy",
            page = 40,
            text = "یک فایده مهم آتشفشان‌ها برای طبیعت چیست؟",
            answer = "تشکیل چشمه‌های آب گرم معدنی، تشکیل خاک‌های بسیار حاصلخیز از خاکستر آتشفشانی و تشکیل کوه‌ها."
        ),
        BankQuestion(
            grade = "grade6",
            subject = "science",
            type = "short",
            difficulty = "medium",
            page = 82,
            text = "چرا آهن در هوای مرطوب سریع‌تر زنگ می‌زند تا هوا خشک؟",
            answer = "زیرا رطوبت هوا (اکسیژن و آب) سرعت واکنش اکسایش آهن را دوچندان می‌کند."
        ),
        BankQuestion(
            grade = "grade6",
            subject = "science",
            type = "long",
            difficulty = "medium",
            page = 50,
            text = "نحوه کارکرد کاغذ پی‌اچ (pH) برای تشخیص اسیدی یا بازی بودن مواد را شرح دهید.",
            answer = "کاغذ پی‌اچ را داخل مایع فرو می‌بریم. رنگ کاغذ تغییر می‌کند. اگر رنگ متمایل به قرمز یا نارنجی شود یعنی ماده اسیدی است (پی‌اچ کمتر از ۷). اگر متمایل به آبی یا سبز تیره شود بازی است (پی‌اچ بیشتر از ۷). اگر سبز روشن یا بدون تغییر بماند خنثی است (پی‌اچ حدود ۷)."
        ),
        BankQuestion(
            grade = "grade6",
            subject = "science",
            type = "long",
            difficulty = "hard",
            page = 135,
            text = "پدیده زمین‌لرزه چگونه رخ می‌دهد؟ نقش گسل‌ها و تجمع انرژی در بروز لرزش را تحلیل کنید.",
            answer = "حرکت ورقه‌های سنگ‌کره زمین باعث انباشت انرژی در بخش‌های مرزی یا درون‌ورقه‌ای می‌شود. وقتی فشار به حد نهایی خود برسد، گسل‌ها ناگهان شکسته یا جابه‌جا می‌شوند، در نتیجه انرژی ذخیره‌شده به شکل امواج لرزه‌ای ساطع شده و باعث تکان خوردن سطح زمین می‌گردد."
        ),

        // MATHEMATICS (ریاضی - ششم)
        BankQuestion(
            grade = "grade6",
            subject = "math",
            type = "tf",
            difficulty = "easy",
            page = 8,
            text = "عدد صفـر نه مثبت است و نه منفی.",
            answer = "صحیح. صفر مبدا اعداد صحیح است و علامت مثبت یا منفی ندارد."
        ),
        BankQuestion(
            grade = "grade6",
            subject = "math",
            type = "tf",
            difficulty = "medium",
            page = 26,
            text = "نسبت کسر دو سوم به چهار ششم، ساده‌ترین شکل آن برابر ۲ می‌باشد.",
            answer = "غلط. دو سوم تقسیم بر چهار ششم برابر با ۱ است."
        ),
        BankQuestion(
            grade = "grade6",
            subject = "math",
            type = "tf",
            difficulty = "hard",
            page = 89,
            text = "اگر قطر دایره‌ای را ۳ برابر کنیم، مساحت آن نیز ۳ برابر خواهد شد.",
            answer = "غلط. مساحت دایره با مجذور شعاع رابطه دارد، بنابراین اگر قطر ۳ برابر شود مساحت آن ۹ برابر خواهد شد."
        ),
        BankQuestion(
            grade = "grade6",
            subject = "math",
            type = "blank",
            difficulty = "easy",
            page = 14,
            text = "عددی که فقط بر خودش و بر ۱ بخش‌پذیر باشد را عدد ...... می‌نامند.",
            answer = "اول"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "math",
            type = "blank",
            difficulty = "medium",
            page = 45,
            text = "حاصل‌ضرب هر کسر بزرگتر از صفر در کسر معکوسش، همواره برابر با عدد ...... است.",
            answer = "۱"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "math",
            type = "blank",
            difficulty = "hard",
            page = 112,
            text = "مجموع زوایای داخلی یک ۶ ضلعی منتظم برابر با ...... درجه است.",
            answer = "۷۲۰ درجه (فرمول: (n-2)*180)"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "math",
            type = "mc",
            difficulty = "easy",
            page = 15,
            text = "کدام یک از اعداد زیر یک عدد اول است؟\nالف) ۹\nب) ۱۵\nج) ۲۳\nد) ۳۳",
            answer = "ج) ۲۳"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "math",
            type = "mc",
            difficulty = "medium",
            page = 72,
            text = "قرینه قرینه عدد (۱۵-) کدام گزینه است؟\nالف) ۱۵+\nب) ۱۵-\nج) صفر\nد) ۳۰-",
            answer = "ب) ۱۵- (قرینه قرینه هر عدد برابر خود عدد است)"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "math",
            type = "mc",
            difficulty = "hard",
            page = 104,
            text = "اگر میانگین ۵ درس علی ۱۸ باشد و نمره درس ششم او ۲۰ شود، میانگین جدید او چقدر است؟\nالف) ۱۸.۵\nب) ۱۹\nج) ۱۸.۳۳\nد) ۱۹.۲",
            answer = "ج) ۱۸.۳۳ (مجموع قبلی ۹۰ بوده، به علاوه ۲۰ می‌شود ۱۱۰ تقسیم بر ۶)"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "math",
            type = "short",
            difficulty = "medium",
            page = 38,
            text = "کسر ۷/۸ بزرگ‌تر است یا کسر ۵/۶؟ چرا؟",
            answer = "کسر ۷/۸ بزرگتر است. با مخرج مشترک‌گیری (۲۴)، کسرها می‌شوند ۲۱/۲۴ و ۲۰/۲۴."
        ),
        BankQuestion(
            grade = "grade6",
            subject = "math",
            type = "long",
            difficulty = "medium",
            page = 65,
            text = "زمینی داریم به شکل مستطیل به طول ۱۲۰ متر و عرض ۸۰ متر. اگر دور تا دور این زمین را بخواهیم سه ردیف سیم خاردار بکشیم، چند متر سیم خاردار نیاز داریم؟",
            answer = "محیط مستطیل = (طول + عرض) * ۲ -> (۱۲۰ + ۸۰) * ۲ = ۴۰۰ متر.\nمیزان سیم خاردار برای سه دور = ۴۰۰ * ۳ = ۱۲۰۰ متر سیم خاردار."
        ),
        BankQuestion(
            grade = "grade6",
            subject = "math",
            type = "long",
            difficulty = "hard",
            page = 130,
            text = "معادله روبرو را حل کنید و مقدار x را به دست آورید: \n 3x - 7 = 2x + 8",
            answer = "مجهول‌ها را به یک طرف و معلومات را به طرف دیگر می‌بریم:\n3x - 2x = 8 + 7\nx = 15"
        ),

        // FARSI (فارسی - ششم)
        BankQuestion(
            grade = "grade6",
            subject = "farsi",
            type = "tf",
            difficulty = "easy",
            page = 10,
            text = "شعر معروف 'ای ایران' سروده محمدتقی بهار است.",
            answer = "غلط. سروده حسین گل‌گلاب است."
        ),
        BankQuestion(
            grade = "grade6",
            subject = "farsi",
            type = "blank",
            difficulty = "easy",
            page = 24,
            text = "به کلمه‌ای که به آخر کلمات می‌چسبد و معنی جدید می‌سازد، ...... می‌گویند.",
            answer = "پسوند"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "farsi",
            type = "mc",
            difficulty = "medium",
            page = 42,
            text = "کدام واژه با بقیه مترادف نیست؟\nالف) خرد\nب) دانش\nج) جهل\nد) آگاهی",
            answer = "ج) جهل"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "farsi",
            type = "long",
            difficulty = "medium",
            page = 58,
            text = "معنی بیت زیر را بنویسید:\n'توانا بود هر که دانا بود / ز دانش دل پیر برنا بود'",
            answer = "کسی که عاقل و دانشمند باشد، توانایی انجام هر کاری را دارد. به خاطر علم و دانش، دل انسان‌های کهنسال هم جوان و پرانرژی باقی می‌ماند."
        ),

        // DICTATION (املا و نگارش - ششم)
        BankQuestion(
            grade = "grade6",
            subject = "dictation",
            type = "blank",
            difficulty = "easy",
            page = 18,
            text = "شکل درست واژه را در جمله پر کنید:\nاو انسان بسیار با ...... (وقار / وغار) و مهربانی بود.",
            answer = "وقار"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "dictation",
            type = "mc",
            difficulty = "easy",
            page = 36,
            text = "کدام یک از کلمات زیر غلط املایی دارد؟\nالف) اضطراب\nب) مصلحت\nج) قیافه\nد) صرع و صداقت",
            answer = "د) صرع و صداقت (املای صحیح: صداقت)"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "dictation",
            type = "long",
            difficulty = "medium",
            page = 64,
            text = "یک بند کوتاه در مورد زیبایی‌های فصل پاییز بنویسید (حداقل ۳ جمله مسجع یا روان).",
            answer = "پاییز برگریزان، فصلی زیبا و دیدنی است. برگ‌های رنگارنگ بر روی زمین فرشی طلایی می‌چینند. صدای خِش‌خِش برگ‌ها زیر قدم‌های عابران، موسیقی دلنشین طبیعت پاییزی است."
        ),

        // SOCIAL (مطالعات اجتماعی - ششم)
        BankQuestion(
            grade = "grade6",
            subject = "social",
            type = "tf",
            difficulty = "medium",
            page = 12,
            text = "تصمیم‌گیری‌های گروهی در مدرسه نمونه‌ای از دموکراسی و مشورت اجتماعی است.",
            answer = "صحیح. تصمیم‌گیری شورایی به مشارکت و تبادل نظر افراد کمک می‌کند."
        ),
        BankQuestion(
            grade = "grade6",
            subject = "social",
            type = "blank",
            difficulty = "medium",
            page = 88,
            text = "مهم‌ترین رود کشور ایران که به خلیج فارس می‌ریزد و قابلیت کشتیرانی محدودی دارد، رود ...... است.",
            answer = "کارون"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "social",
            type = "long",
            difficulty = "easy",
            page = 44,
            text = "چرا قوانین در جامعه وضع می‌شوند؟ سه پیامد قانون‌گریزی را بنویسید.",
            answer = "قوانین برای حفظ امنیت، برقراری عدالت و نظم در روابط مردم وضع می‌شوند. پیامدهای قانون‌گریزی شامل ناامنی، پایمال شدن حقوق ضعیفان و هرج و مرج در جامعه است."
        ),

        // GIFTS OF HEAVEN (هدیه‌های آسمان - ششم)
        BankQuestion(
            grade = "grade6",
            subject = "gifts",
            type = "tf",
            difficulty = "easy",
            page = 20,
            text = "قرآن کریم پیامبر اسلام را اسوه حسنه و بهترین الگو برای انسان‌ها معرفی کرده است.",
            answer = "صحیح"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "gifts",
            type = "long",
            difficulty = "easy",
            page = 38,
            text = "معاد به چه معناست؟ اعتقاد به جهان آخرت چه اثری بر زندگی روزمره مسلمان دارد؟",
            answer = "معاد به معنی بازگشت دوباره انسان‌ها پس از مرگ برای حسابرسی اعمال است. اعتقاد به معاد باعث می‌شود فرد کارهای نیک انجام دهد، از گناهان دوری کند و خود را مسئول کارهایش بداند."
        ),

        // QURAN (قرآن - ششم)
        BankQuestion(
            grade = "grade6",
            subject = "quran",
            type = "blank",
            difficulty = "easy",
            page = 15,
            text = "سوره با عظمت حمد، آغازی بر کتاب مبارک قرآن است و بدان ...... می‌گویند.",
            answer = "فاتحه الکتاب"
        ),
        BankQuestion(
            grade = "grade6",
            subject = "quran",
            type = "long",
            difficulty = "medium",
            page = 40,
            text = "ترجمه آیه شریفه 'وَ بِالوالِدَینِ إِحساناً' را به زبان فارسی روان بنویسید.",
            answer = "و به پدر و مادر خود نیکی کنید."
        ),

        // ===================================
        // OTHER GRADES (پایه‌های دیگر برای تنوع)
        // ===================================
        
        // GRADE 5 (پایه پنجم)
        BankQuestion(
            grade = "grade5",
            subject = "science",
            type = "tf",
            difficulty = "easy",
            page = 25,
            text = "ذره‌بین‌ها نور خورشید را در کانون خود متراکم می‌کنند که می‌تواند گرمای شدیدی ایجاد کند.",
            answer = "صحیح. ذره‌بین نور را متمرکز می‌کند."
        ),
        BankQuestion(
            grade = "grade5",
            subject = "math",
            type = "blank",
            difficulty = "easy",
            page = 30,
            text = "حاصل جمع دو عدد فرد، همواره عددی ...... است.",
            answer = "زوج"
        ),
        BankQuestion(
            grade = "grade5",
            subject = "math",
            type = "mc",
            difficulty = "medium",
            page = 44,
            text = "کدام کسر برابر با ۳/۵ است؟\nالف) ۶/۱۰\nب) ۹/۱۶\nج) ۶/۱۵\nد) ۵/۳",
            answer = "الف) ۶/۱۰"
        ),

        // GRADE 4 (پایه چهارم)
        BankQuestion(
            grade = "grade4",
            subject = "science",
            type = "blank",
            difficulty = "easy",
            page = 40,
            text = "برای جابجا کردن اجسام صلب از اهرم‌ها استفاده می‌کنیم. تکیه‌گاه، وزنه و ...... سه بخش اهرم هستند.",
            answer = "نیرو"
        ),

        // GRADE 3 (پایه سوم)
        BankQuestion(
            grade = "grade3",
            subject = "math",
            type = "mc",
            difficulty = "easy",
            page = 22,
            text = "حاصل‌ضرب عددهای ۴ و ۷ در جدول ضرب کدام است؟\nالف) ۲۴\nب) ۲۸\nج) ۳۲\nد) ۲۱",
            answer = "ب) ۲۸"
        ),

        // GRADE 2 (پایه دوم)
        BankQuestion(
            grade = "grade2",
            subject = "math",
            type = "short",
            difficulty = "easy",
            page = 10,
            text = "حاصل جمع دو عدد ۸ و ۷ چند می‌شود؟",
            answer = "۱۵"
        ),

        // GRADE 1 (پایه اول)
        BankQuestion(
            grade = "grade1",
            subject = "farsi",
            type = "blank",
            difficulty = "easy",
            page = 5,
            text = "حرف اول صدای کلمه 'بادبادک' حرف ...... است.",
            answer = "ب"
        )
    )
    
    // Helper filter function
    fun filter(
        grade: String,
        subject: String,
        type: String,
        pageFrom: Int,
        pageTo: Int,
        difficulty: String,
        count: Int
    ): List<BankQuestion> {
        val filtered = questions.filter { q ->
            (grade == "all" || q.grade == grade) &&
            (subject == "all" || q.subject == subject) &&
            (type == "all" || q.type == type) &&
            (q.page in pageFrom..pageTo) &&
            (difficulty == "all" || q.difficulty == difficulty)
        }
        return filtered.shuffled().take(count)
    }
}
