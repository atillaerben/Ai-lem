package com.example.data

import com.example.domain.ActivityCategory
import com.example.domain.AgeGroup
import com.example.domain.DayOfWeekTr
import com.example.domain.MoodType

object SeedData {

    val allAgesCsv = AgeGroup.entries.joinToString(",") { it.label }
    val kidsAndAdultsCsv = listOf(
        AgeGroup.AGE_6_9.label,
        AgeGroup.AGE_10_13.label,
        AgeGroup.AGE_14_17.label,
        AgeGroup.AGE_18_PLUS.label
    ).joinToString(",")
    val olderKidsAndAdultsCsv = listOf(
        AgeGroup.AGE_10_13.label,
        AgeGroup.AGE_14_17.label,
        AgeGroup.AGE_18_PLUS.label
    ).joinToString(",")

    fun defaultActivities(): List<ActivityItemEntity> = listOf(
        // 1. Prompt Example 1
        ActivityItemEntity(
            title = "Birbirimizi Ne Kadar Tanıyoruz?",
            category = ActivityCategory.SOHBET.label,
            durationMinutes = 20,
            targetValue = "Empati ve Sevgi",
            isIndoor = true,
            materials = "Küçük kâğıtlar ve kalem (isteğe bağlı)",
            howToDo = "1. Herkes en sevdiği renk, en güzel çocukluk anısı veya hayal ettiği bir meslek gibi 3 soru hazırlar.\n2. Sırayla bir aile üyesi seçilir ve diğerleri onun cevabını tahmin eder.\n3. Doğru cevap dinlenirken herkes göz teması kurar ve söz kesmez.",
            communicationBenefit = "Aile bireylerinin birbirlerinin duygularını, hayallerini ve küçük detaylarını fark ederek daha yakından tanımalarını sağlar.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Bugün ailenden birinin daha önce bilmediğin hangi yönünü keşfettin?"
        ),
        // 2. Prompt Example 2
        ActivityItemEntity(
            title = "Bugünün En Güzel Anı",
            category = ActivityCategory.SOHBET.label,
            durationMinutes = 15,
            targetValue = "Şükür, Sevgi ve Paylaşma",
            isIndoor = true,
            materials = "Gerekmiyor (isteğe bağlı bitki çayı)",
            howToDo = "1. Akşam ekranları kapatıp daire şeklinde oturun.\n2. Sırayla herkes gün içinde yüzünü güldüren en güzel anı 2 dakika boyunca anlatır.\n3. Anlatan kişiye diğerleri teşekkür eder ve en çok neyin hoşuna gittiğini söyler.",
            communicationBenefit = "Olumlu duyguların paylaşılmasını, şükür alışkanlığını ve günlük sıcak sohbet rutinini güçlendirir.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Bugün birlikte paylaştığımız anlardan hangisi seni en çok gülümsetti?"
        ),
        // 3. Prompt Example 3
        ActivityItemEntity(
            title = "Birlikte Bir Şey Üretiyoruz",
            category = ActivityCategory.KITAP_SANAT.label,
            durationMinutes = 40,
            targetValue = "İş Birliği ve Sorumluluk",
            isIndoor = true,
            materials = "Karton, boya kalemleri, makas, yapıştırıcı veya geri dönüşüm kutuları",
            howToDo = "1. Ailece ortak bir tema seçin (örneğin hayalimizdeki ağaç ev veya aile arması).\n2. Her bireye tasarımın bir bölümü için sorumluluk verin.\n3. Süre sonunda ortak eserinizi evin görünür bir köşesine yerleştirin.",
            communicationBenefit = "Ortak bir hedef için birlikte plan yapma, iş bölümü ve dayanışma duygusunu geliştirir.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Birlikte üretirken kimin fikri seni en çok şaşırttı veya mutlu etti?"
        ),
        // 4
        ActivityItemEntity(
            title = "Aile Hikâye Zinciri",
            category = ActivityCategory.OYUN.label,
            durationMinutes = 25,
            targetValue = "Dinleme ve Hoşgörü",
            isIndoor = true,
            materials = "Gerekmiyor",
            howToDo = "1. İlk kişi 'Bir zamanlar bulutların üzerinde...' gibi bir cümleyle masalı başlatır.\n2. Sıradaki kişi önceki cümleyi dikkatle dinleyip hikâyeyi kendi hayal gücüyle devam ettirir.\n3. Herkesin fikri yargılanmadan kahkahalarla hikâyeye eklenir.",
            communicationBenefit = "Aktif dinleme becerisini, yaratıcılığı ve farklı fikirlere saygıyı eğlenceli şekilde destekler.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Birbirimizin hayal gücünü dinlerken neler hissettik?"
        ),
        // 5
        ActivityItemEntity(
            title = "Empati Şapkaları Oyunu",
            category = ActivityCategory.SOHBET.label,
            durationMinutes = 25,
            targetValue = "Empati ve Saygı",
            isIndoor = true,
            materials = "Küçük senaryo kartları veya kâğıt",
            howToDo = "1. Günlük hayattan kısa durumlar yazın (örneğin: okulda zor bir gün, işte yorucu bir toplantı).\n2. Roller değişir; çocuklar anne-baba, ebeveynler çocuk rolünde o durumda nasıl hissedeceğini anlatır.\n3. Birbirimize nasıl destek olabileceğimizi konuşuruz.",
            communicationBenefit = "Karşısındakinin bakış açısını anlamayı ve aile içi çatışmaları yumuşatmayı öğretir.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Başka bir aile üyesinin yerine geçmek sana ne fark ettirdi?"
        ),
        // 6
        ActivityItemEntity(
            title = "Mutfakta Aile Şefleri: Meyve Salatası",
            category = ActivityCategory.MUTFAK.label,
            durationMinutes = 30,
            targetValue = "Sorumluluk ve İş Birliği",
            isIndoor = true,
            materials = "Mevsim meyveleri, yoğurt, ceviz, büyük kâse",
            howToDo = "1. Herkes ellerini yıkayıp görev paylaşımı yapar (yıkama, doğrama, süsleme, masa hazırlama).\n2. Çocuklar güvenli görevleri üstlenir, ebeveynler rehberlik eder.\n3. Hazırlanan ikram birlikte afiyetle yenir ve mutfak beraber toplanır.",
            communicationBenefit = "Ev içi sorumluluk paylaşımını keyifli bir deneyime dönüştürür.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Mutfakta iş bölümü yapmak işi nasıl kolaylaştırdı?"
        ),
        // 7
        ActivityItemEntity(
            title = "Doğa Dedektifleri Yürüyüşü",
            category = ActivityCategory.DOGA.label,
            durationMinutes = 45,
            targetValue = "Sabır ve Keşif",
            isIndoor = false,
            materials = "Rahat ayakkabı, su matarası",
            howToDo = "1. Yakındaki bir parka veya mahalle yürüyüş yoluna çıkın.\n2. 5 farklı yaprak şekli, 3 farklı kuş sesi ve ilginç bulut şekilleri arayın.\n3. Yürüyüş boyunca telefonlar cepte kalır, bulunan her detay paylaşılır.",
            communicationBenefit = "Ekranlardan uzaklaşarak doğada ortak keşif ve huzurlu sohbet ortamı oluşturur.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Doğada birlikte fark ettiğimiz en ilginç detay neydi?"
        ),
        // 8
        ActivityItemEntity(
            title = "Sessiz Sinema: Değerler Versiyonu",
            category = ActivityCategory.OYUN.label,
            durationMinutes = 30,
            targetValue = "Empati ve Paylaşma",
            isIndoor = true,
            materials = "Kelime kartları (yardım etmek, özür dilemek, sevinmek vb.)",
            howToDo = "1. Duygu ve değer ifadelerini küçük kâğıtlara yazıp kâseye koyun.\n2. Sırayla bir kişi kelimeyi konuşmadan beden diliyle anlatır.\n3. Tahmin edildikten sonra o duyguyu en son ne zaman yaşadığımızı kısaca konuşuruz.",
            communicationBenefit = "Beden dilini ve duyguları tanımayı eğlenceli bir oyunla pekiştirir.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Duyguları konuşmadan anlatmak kolay mıydı, birbirimizi nasıl anladık?"
        ),
        // 9
        ActivityItemEntity(
            title = "İyilik Kavanozu Hazırlama",
            category = ActivityCategory.YARDIMLASMA.label,
            durationMinutes = 30,
            targetValue = "Yardımlaşma ve Sevgi",
            isIndoor = true,
            materials = "Boş cam kavanoz, renkli kâğıtlar, kalem",
            howToDo = "1. Kavanozu birlikte süsleyip adını 'İyilik Kavanozumuz' koyun.\n2. Her aile üyesi hafta içinde yapabileceği küçük iyilik fikirleri yazar (komşuya selam, ev işine destek, teşekkür notu).\n3. Her akşam kavanozdan bir kâğıt çekilip ertesi gün uygulanır.",
            communicationBenefit = "Aile içinde ve çevrede nezaket, gönüllülük ve karşılıksız yardım kültürünü büyütür.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Yaptığımız küçük bir iyilik başkasının gününü nasıl güzelleştirebilir?"
        ),
        // 10
        ActivityItemEntity(
            title = "Evde Aile Olimpiyatları",
            category = ActivityCategory.SPOR.label,
            durationMinutes = 35,
            targetValue = "Sabır ve İş Birliği",
            isIndoor = true,
            materials = "Yastıklar, kağıt toplar, çamaşır sepeti",
            howToDo = "1. Salonda güvenli 3 eğlenceli parkur kurun (sepete kâğıt top atma, dengede yürüme, ailece balon yere düşürmeme).\n2. Bireysel rekabet yerine tüm aile toplam rekor kırmaya çalışır.\n3. Her denemede birbirimizi alkışlarız.",
            communicationBenefit = "Rekabetsiz hareket, takım ruhu ve birlikte gülme enerjisi kazandırır.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Takım olarak birbirimizi cesaretlendirdiğimizde neler değişti?"
        ),
        // 11
        ActivityItemEntity(
            title = "Kağıttan Köprü Mühendisliği",
            category = ActivityCategory.BILIM.label,
            durationMinutes = 35,
            targetValue = "Sabır ve İş Birliği",
            isIndoor = true,
            materials = "A4 kâğıtlar, bant, iki kitap, küçük oyuncak veya madeni paralar",
            howToDo = "1. İki kitap arasına sadece kâğıt katlayarak en sağlam köprüyü tasarlayın.\n2. Hangi katlama şeklinin (akordeon, silindir) daha çok ağırlık taşıdığını birlikte deneyin.\n3. Deneme yanılma sürecinde sabırla yeni çözümler üretin.",
            communicationBenefit = "Problem çözme, ortak akıl yürütme ve hata yapmaktan korkmama kültürünü geliştirir.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Köprü yıkıldığında yeniden denemek bize ne öğretti?"
        ),
        // 12
        ActivityItemEntity(
            title = "Aile Kitap Kulübü Saati",
            category = ActivityCategory.KITAP_SANAT.label,
            durationMinutes = 30,
            targetValue = "Birbirini Dinleme ve Saygı",
            isIndoor = true,
            materials = "Kısa bir öykü kitabı veya herkesin kendi kitabı",
            howToDo = "1. 15 dakika boyunca kısa bir öyküyü sırayla sesli okuyun.\n2. Sonraki 15 dakikada 'Karakterin yerinde olsan ne yapardın?' sorusunu tartışın.\n3. Her yaş grubunun yorumunu merakla dinleyin.",
            communicationBenefit = "Okuma alışkanlığını destekler ve farklı düşünceleri saygıyla dinleme alanı açar.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Hikâyedeki karakterin hangi kararı seni en çok düşündürdü?"
        ),
        // 13
        ActivityItemEntity(
            title = "Teşekkür Mektupları Gecesi",
            category = ActivityCategory.SOHBET.label,
            durationMinutes = 20,
            targetValue = "Sevgi ve Şükür",
            isIndoor = true,
            materials = "Renkli not kâğıtları ve kalemler",
            howToDo = "1. Her aile üyesi diğer aile üyelerinden biri için kısa bir teşekkür notu yazar.\n2. Notlarda 'Sana şu konuda teşekkür ederim...' ifadesi kullanılır.\n3. Notlar yüksek sesle okunur ve sarılarak paylaşılır.",
            communicationBenefit = "Aile içinde takdir görme, değer verilme ve şefkat bağlarını derinleştirir.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Birbirimize teşekkür etmek kalbinde nasıl bir his bıraktı?"
        ),
        // 14
        ActivityItemEntity(
            title = "Geri Dönüşüm ve Doğa Koruma Görevi",
            category = ActivityCategory.YARDIMLASMA.label,
            durationMinutes = 40,
            targetValue = "Sorumluluk ve Yardımlaşma",
            isIndoor = false,
            materials = "Eldiven, bez çanta, ayırma kutuları",
            howToDo = "1. Evdeki kâğıt, plastik ve pilleri birlikte ayrıştırın veya yakın parkta kısa bir çevre temizliği yapın.\n2. Doğayı korumanın gelecek için önemini sohbet ederek konuşun.\n3. Ev için haftalık tasarruf hedefi belirleyin.",
            communicationBenefit = "Toplumsal sorumluluk ve çevre bilincini birlikte eyleme geçirerek pekiştirir.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Dünyamızı korumak için ailece hangi küçük adımı sürdürebiliriz?"
        ),
        // 15
        ActivityItemEntity(
            title = "Kendi Aile Kutu Oyunumuzu Tasarlıyoruz",
            category = ActivityCategory.OYUN.label,
            durationMinutes = 50,
            targetValue = "İş Birliği ve Hoşgörü",
            isIndoor = true,
            materials = "Büyük karton, boyalar, zar, düğme veya taş piyonlar",
            howToDo = "1. Kartona kıvrımlı bir oyun yolu çizin.\n2. Bazı karelere aile görevleri yazın ('Birine iltifat et', '2 adım ilerle', 'Komik bir anını anlat').\n3. Tasarım bitince ilk turu hep birlikte oynayın.",
            communicationBenefit = "Yaratıcı üretimi ve kurallara adil biçimde uyma alışkanlığını birleştirir.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Kendi kurallarımızı birlikte belirlerken nasıl uzlaştık?"
        ),
        // 16
        ActivityItemEntity(
            title = "Ev Yapımı Pizza Akşamı",
            category = ActivityCategory.MUTFAK.label,
            durationMinutes = 45,
            targetValue = "Paylaşma ve Sorumluluk",
            isIndoor = true,
            materials = "Lavaş veya hamur, domates sosu, peynir, sevilen sebzeler",
            howToDo = "1. Malzemeleri küçük kâselere hazırlayın.\n2. Herkes pizzanın bir dilimini kendi zevkine göre ama başkasına da ikram edecek şekilde süsler.\n3. Fırından çıkarken herkes birbirinin emeğine teşekkür eder.",
            communicationBenefit = "Birlikte yemek hazırlamanın sıcaklığıyla sohbet ve paylaşma kültürü güçlenir.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Birlikte hazırladığımız sofrada en çok ne hoşuna gitti?"
        ),
        // 17
        ActivityItemEntity(
            title = "Aile Fotoğraf Albümü Zaman Yolculuğu",
            category = ActivityCategory.SOHBET.label,
            durationMinutes = 25,
            targetValue = "Sevgi ve Şükür",
            isIndoor = true,
            materials = "Eski fotoğraf albümleri veya seçilmiş aile fotoğrafları",
            howToDo = "1. Geçmiş yıllardan 5-6 fotoğraf seçin.\n2. Anne ve baba o günün hikâyesini anlatır, çocuklar merak ettikleri soruları sorar.\n3. Yeni bir aile hatırası için birlikte neşeli bir poz verin.",
            communicationBenefit = "Kuşaklar arası bağı, aidiyet duygusunu ve ortak aile hafızasını canlandırır.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Ailemizin geçmiş hikâyelerinde seni en çok ne heyecanlandırdı?"
        ),
        // 18
        ActivityItemEntity(
            title = "Sabah veya Akşam Esneme ve Nefes Çemberi",
            category = ActivityCategory.SPOR.label,
            durationMinutes = 15,
            targetValue = "Sabır ve Hoşgörü",
            isIndoor = true,
            materials = "Yumuşak halı veya mat",
            howToDo = "1. Daire şeklinde oturun ve 3 derin nefesle günü yavaşlatın.\n2. Her aile üyesi 1 basit esneme hareketi gösterir, diğerleri onu taklit eder.\n3. Sakin bir müzik eşliğinde günü huzurla kapatın.",
            communicationBenefit = "Stresi azaltır, beden farkındalığı kazandırır ve sakin iletişimi destekler.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Birlikte sakinleşmek ve nefes almak sana nasıl hissettirdi?"
        ),
        // 19
        ActivityItemEntity(
            title = "Yıldız ve Gökyüzü Gözlemi",
            category = ActivityCategory.DOGA.label,
            durationMinutes = 30,
            targetValue = "Sabır ve Empati",
            isIndoor = false,
            materials = "Battaniye, balkon veya açık bahçe alanı",
            howToDo = "1. Akşam balkona ya da bahçeye çıkıp gökyüzünü izleyin.\n2. Takımyıldızları veya ayın evresini birlikte inceleyin.\n3. Herkes geleceğe dair güzel bir hayalini gökyüzüne bakarak paylaşır.",
            communicationBenefit = "Hayret duygusunu, sakin dinlemeyi ve derin aile sohbetlerini besler.",
            ageGroupsCsv = olderKidsAndAdultsCsv,
            reflectionPrompt = "Gökyüzünü birlikte izlerken aklından hangi güzel hayaller geçti?"
        ),
        // 20
        ActivityItemEntity(
            title = "Mutfak Bilimi: Renkli Yoğunluk Deneyi",
            category = ActivityCategory.BILIM.label,
            durationMinutes = 25,
            targetValue = "Merak ve İş Birliği",
            isIndoor = true,
            materials = "Şeffaf bardak, su, sıvı yağ, bal veya pekmez, kaşık",
            howToDo = "1. Hangi sıvının altta kalacağını önce herkes tahmin eder.\n2. Sıvıları yavaşça bardağa döküp katmanların oluşumunu gözlemleyin.\n3. Neden böyle olduğunu birlikte tartışın.",
            communicationBenefit = "Çocukların merakını destekler, birlikte öğrenme ve keşfetme heyecanı yaratır.",
            ageGroupsCsv = kidsAndAdultsCsv,
            reflectionPrompt = "Tahminlerimizden hangisi doğru çıktı, birlikte ne öğrendik?"
        ),
        // 21
        ActivityItemEntity(
            title = "Kuşlar İçin Tohum Besleyici Yapımı",
            category = ActivityCategory.YARDIMLASMA.label,
            durationMinutes = 30,
            targetValue = "Yardımlaşma ve Empati",
            isIndoor = false,
            materials = "Boş süt kutusu veya kozalak, ip, kuş yemi veya ekmek kırıntısı",
            howToDo = "1. Kuşların güvenle konabileceği küçük bir yemlik hazırlayın.\n2. Balkona veya yakın bir ağaca birlikte asın.\n3. Canlılara karşı sorumluluğumuzu ve doğadaki paylaşımı konuşun.",
            communicationBenefit = "Tüm canlılara karşı merhamet, empati ve ortak sorumluluk bilinci kazandırır.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Doğadaki diğer canlılara yardım etmek sana ne hissettirdi?"
        ),
        // 22
        ActivityItemEntity(
            title = "Aile Çizim Bayrak Yarışı",
            category = ActivityCategory.KITAP_SANAT.label,
            durationMinutes = 20,
            targetValue = "Hoşgörü ve İş Birliği",
            isIndoor = true,
            materials = "1 büyük kâğıt, renkli kalemler",
            howToDo = "1. İlk kişi kâğıda 1 dakika boyunca istediği bir şekli çizer.\n2. Kâğıt sıradakine geçer ve o resmi tamamlayıp geliştirir.\n3. 3 tur sonunda ortaya çıkan ortak tabloya birlikte isim verin.",
            communicationBenefit = "Başkalarının katkısını kabullenmeyi, esnekliği ve neşeli iş birliğini geliştirir.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Resmimiz elden ele geçerken nasıl beklenmedik bir güzelliğe dönüştü?"
        ),
        // 23
        ActivityItemEntity(
            title = "Akıl ve Strateji: 20 Soru Bilmecesi",
            category = ActivityCategory.BILIM.label,
            durationMinutes = 20,
            targetValue = "Birbirini Dinleme ve Sabır",
            isIndoor = true,
            materials = "Gerekmiyor",
            howToDo = "1. Bir kişi aklından bir hayvan, şehir veya nesne tutar.\n2. Diğer aile üyeleri sırayla yalnızca 'Evet' veya 'Hayır' ile cevaplanacak sorular sorar.\n3. Herkes önceki soruları dikkatle dinleyerek ortak ipuçlarını birleştirir.",
            communicationBenefit = "Dikkatli dinleme, mantık yürütme ve sırasını sabırla bekleme becerilerini güçlendirir.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Doğru cevaba ulaşırken birbirimizin sorularını dinlemek nasıl yardımcı oldu?"
        ),
        // 24
        ActivityItemEntity(
            title = "Parkta Bisiklet veya İp Atlama Buluşması",
            category = ActivityCategory.SPOR.label,
            durationMinutes = 45,
            targetValue = "Saygı ve Sevgi",
            isIndoor = false,
            materials = "Atlama ipi veya top",
            howToDo = "1. Açık alanda herkesin temposuna uygun küçük bir ısınma yapın.\n2. Birlikte top paslaşın veya grupça ip atlama oyunu oynayın.\n3. Mola verdiğinizde su içip haftanın planlarını keyifle konuşun.",
            communicationBenefit = "Değerler eğitimi kazanımı: Sağlıklı yaşam alışkanlığı kazandırırken her yaşın temposuna saygı göstermeyi ve sevgiyle destek olmayı öğretir.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Birlikte hareket ederken herkesin hızına uyum sağlamak nasıl hissettirdi?"
        ),
        // 25 - Adalet (Değerler Eğitimi)
        ActivityItemEntity(
            title = "Adil Paylaşım ve Aile Meclisi",
            category = ActivityCategory.SOHBET.label,
            durationMinutes = 25,
            targetValue = "Adalet ve Saygı",
            isIndoor = true,
            materials = "Bir kâğıt, kalem ve konuşma sırası için küçük bir nesne (ör. kalem veya taş)",
            howToDo = "1. Haftalık ev işleri veya hafta sonu seçimleri gibi ortak bir konu belirleyin.\n2. Konuşma nesnesi kimdeyse yalnızca o konuşur; çocuk ve yetişkin herkesin söz hakkı eşittir.\n3. Herkesin fikrini dikkate alarak hep birlikte adil bir karar alın ve kâğıda yazın.",
            communicationBenefit = "Değerler eğitimi kazanımı: Aile içinde hakkaniyet, eşit söz hakkı ve demokratik karar alma bilincini yaşayarak öğretir.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Herkesin eşit söz hakkına sahip olması kararımızı nasıl daha adil hâle getirdi?"
        ),
        // 26 - Dürüstlük (Değerler Eğitimi)
        ActivityItemEntity(
            title = "Güven Köprüsü: Dürüstlük Hikâyeleri",
            category = ActivityCategory.KITAP_SANAT.label,
            durationMinutes = 25,
            targetValue = "Dürüstlük ve Hoşgörü",
            isIndoor = true,
            materials = "Kâğıt şeritler ve boya kalemleri",
            howToDo = "1. Her aile üyesi zor olsa da doğruyu söylemenin önemini anlatan kısa bir anısını veya hayali bir hikâye paylaşır.\n2. 'Hata yaptığımızda korkmadan doğruyu söyleyebilmek için ailemizde nasıl bir dil kullanmalıyız?' sorusunu konuşun.\n3. Herkes kâğıt şeritlere bir güven sözü yazıp birbirine ekler ve kâğıttan bir 'Güven Köprüsü' oluşturur.",
            communicationBenefit = "Değerler eğitimi kazanımı: Suçlayıcı olmayan, güvenli bir aile ortamında dürüstlüğün ve açık sözlülüğün değerini pekiştirir.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Doğruyu söylemeyi kolaylaştıran en önemli davranışımız sence hangisi?"
        ),
        // 27 - Özdenetim (Değerler Eğitimi)
        ActivityItemEntity(
            title = "Duygu Trafik Lambası: Özdenetim Oyunu",
            category = ActivityCategory.OYUN.label,
            durationMinutes = 20,
            targetValue = "Özdenetim ve Sabır",
            isIndoor = true,
            materials = "Kırmızı, sarı ve yeşil kâğıt veya kartlar",
            howToDo = "1. Kırmızı 'Dur ve derin nefes al', Sarı 'Düşün ve hissettiğini fark et', Yeşil 'Sakin ve nazikçe ifade et' anlamına gelir.\n2. Günlük küçük zorluklar canlandırılır (ör. oyunda kaybetmek, ödevde zorlanmak, acele etmek).\n3. Her aile üyesi trafik lambası adımlarını uygulayarak sakin çözüm yolunu gösterir.",
            communicationBenefit = "Değerler eğitimi kazanımı: Öfke, acelecilik veya hayal kırıklığı anlarında durup düşünebilme ve sağlıklı özdenetim becerisi kazandırır.",
            ageGroupsCsv = allAgesCsv,
            reflectionPrompt = "Zorlandığın bir anda 'kırmızı ışıkta durup nefes almak' sana nasıl yardımcı olabilir?"
        )
    )

    /**
     * Populates the database with the sample family from Section 12:
     * Anne, Baba, 10-year-old child (Deniz), 13-year-old child (Ece),
     * realistic availability slots (yielding 19.00-20.00 exact overlap on Mon/Wed/Fri,
     * and a deliberate non-overlap on Tue to demonstrate alternative suggestions!),
     * 24 rich activities, sample scheduled events, reflections, and private/shared journal entries.
     */
    suspend fun seedSampleFamily(dao: AilemDao, markOnboardingComplete: Boolean = true) {
        dao.clearReflectionLogs()
        dao.clearAllJournalEntries()
        dao.clearScheduledActivities()
        dao.clearAvailabilitySlots()
        dao.clearMembers()
        dao.clearActivities()

        dao.upsertFamily(
            FamilyEntity(
                id = 1L,
                name = "Yılmaz Ailesi",
                isOnboardingComplete = markOnboardingComplete
            )
        )

        val anneId = dao.insertMember(
            FamilyMemberEntity(
                name = "Ayşe",
                roleLabel = "Anne",
                ageGroup = AgeGroup.AGE_18_PLUS.label,
                avatarColorHex = "#D96846",
                interestsCsv = "Kitap okuma,Yemek ve pasta yapma,Sohbet ve hikâye,Bahçe ve bitki",
                preferredCategoriesCsv = "${ActivityCategory.SOHBET.label},${ActivityCategory.MUTFAK.label},${ActivityCategory.KITAP_SANAT.label}"
            )
        )
        val babaId = dao.insertMember(
            FamilyMemberEntity(
                name = "Mehmet",
                roleLabel = "Baba",
                ageGroup = AgeGroup.AGE_18_PLUS.label,
                avatarColorHex = "#4A8B7C",
                interestsCsv = "Doğa yürüyüşü,Kutu oyunları,Bulmaca ve satranç,Spor ve bisiklet",
                preferredCategoriesCsv = "${ActivityCategory.DOGA.label},${ActivityCategory.OYUN.label},${ActivityCategory.SPOR.label}"
            )
        )
        val denizId = dao.insertMember(
            FamilyMemberEntity(
                name = "Deniz",
                roleLabel = "Çocuk (10 yaş)",
                ageGroup = AgeGroup.AGE_10_13.label,
                avatarColorHex = "#D4912A",
                interestsCsv = "Kutu oyunları,Bilim deneyleri,Resim ve el işi,Spor ve bisiklet",
                preferredCategoriesCsv = "${ActivityCategory.OYUN.label},${ActivityCategory.BILIM.label},${ActivityCategory.KITAP_SANAT.label}"
            )
        )
        val eceId = dao.insertMember(
            FamilyMemberEntity(
                name = "Ece",
                roleLabel = "Çocuk (13 yaş)",
                ageGroup = AgeGroup.AGE_10_13.label,
                avatarColorHex = "#7C6BA8",
                interestsCsv = "Kitap okuma,Müzik,Sohbet ve hikâye,Gönüllülük",
                preferredCategoriesCsv = "${ActivityCategory.SOHBET.label},${ActivityCategory.KITAP_SANAT.label},${ActivityCategory.YARDIMLASMA.label}"
            )
        )

        // Exact prompt example on Mon/Wed/Fri:
        // Anne: 18:00-20:00 (1080-1200)
        // Baba: 19:00-21:00 (1140-1260)
        // Deniz: 18:30-20:30 (1110-1230)
        // Ece: 19:00-20:00 (1140-1200)
        // => Common Free Time = 19:00-20:00 (60 dk)!
        val slots = mutableListOf<AvailabilitySlotEntity>()
        for (day in listOf(DayOfWeekTr.PAZARTESI.index, DayOfWeekTr.CARSAMBA.index, DayOfWeekTr.CUMA.index)) {
            slots.add(AvailabilitySlotEntity(memberId = anneId, dayOfWeek = day, startMinute = 18 * 60, endMinute = 20 * 60))
            slots.add(AvailabilitySlotEntity(memberId = babaId, dayOfWeek = day, startMinute = 19 * 60, endMinute = 21 * 60))
            slots.add(AvailabilitySlotEntity(memberId = denizId, dayOfWeek = day, startMinute = 18 * 60 + 30, endMinute = 20 * 60 + 30))
            slots.add(AvailabilitySlotEntity(memberId = eceId, dayOfWeek = day, startMinute = 19 * 60, endMinute = 20 * 60))
        }

        // Tuesday: Deliberate no full-family overlap to demonstrate Alternative Time Suggestions!
        slots.add(AvailabilitySlotEntity(memberId = anneId, dayOfWeek = DayOfWeekTr.SALI.index, startMinute = 18 * 60, endMinute = 20 * 60))
        slots.add(AvailabilitySlotEntity(memberId = babaId, dayOfWeek = DayOfWeekTr.SALI.index, startMinute = 19 * 60 + 30, endMinute = 21 * 60))
        slots.add(AvailabilitySlotEntity(memberId = denizId, dayOfWeek = DayOfWeekTr.SALI.index, startMinute = 17 * 60, endMinute = 19 * 60))
        slots.add(AvailabilitySlotEntity(memberId = eceId, dayOfWeek = DayOfWeekTr.SALI.index, startMinute = 18 * 60, endMinute = 20 * 60 + 30))

        // Thursday: 19:30-20:30 overlap
        slots.add(AvailabilitySlotEntity(memberId = anneId, dayOfWeek = DayOfWeekTr.PERSEMBE.index, startMinute = 19 * 60, endMinute = 21 * 60))
        slots.add(AvailabilitySlotEntity(memberId = babaId, dayOfWeek = DayOfWeekTr.PERSEMBE.index, startMinute = 19 * 60 + 30, endMinute = 21 * 60))
        slots.add(AvailabilitySlotEntity(memberId = denizId, dayOfWeek = DayOfWeekTr.PERSEMBE.index, startMinute = 18 * 60 + 30, endMinute = 20 * 60 + 30))
        slots.add(AvailabilitySlotEntity(memberId = eceId, dayOfWeek = DayOfWeekTr.PERSEMBE.index, startMinute = 19 * 60, endMinute = 20 * 60 + 30))

        // Saturday: TWO slots per member -> morning (11:00-13:00) AND evening (18:00-20:00)
        slots.add(AvailabilitySlotEntity(memberId = anneId, dayOfWeek = DayOfWeekTr.CUMARTESI.index, startMinute = 10 * 60, endMinute = 13 * 60))
        slots.add(AvailabilitySlotEntity(memberId = anneId, dayOfWeek = DayOfWeekTr.CUMARTESI.index, startMinute = 17 * 60, endMinute = 20 * 60))
        slots.add(AvailabilitySlotEntity(memberId = babaId, dayOfWeek = DayOfWeekTr.CUMARTESI.index, startMinute = 11 * 60, endMinute = 14 * 60))
        slots.add(AvailabilitySlotEntity(memberId = babaId, dayOfWeek = DayOfWeekTr.CUMARTESI.index, startMinute = 18 * 60, endMinute = 21 * 60))
        slots.add(AvailabilitySlotEntity(memberId = denizId, dayOfWeek = DayOfWeekTr.CUMARTESI.index, startMinute = 10 * 60 + 30, endMinute = 13 * 60 + 30))
        slots.add(AvailabilitySlotEntity(memberId = denizId, dayOfWeek = DayOfWeekTr.CUMARTESI.index, startMinute = 17 * 60 + 30, endMinute = 20 * 60))
        slots.add(AvailabilitySlotEntity(memberId = eceId, dayOfWeek = DayOfWeekTr.CUMARTESI.index, startMinute = 10 * 60 + 30, endMinute = 13 * 60))
        slots.add(AvailabilitySlotEntity(memberId = eceId, dayOfWeek = DayOfWeekTr.CUMARTESI.index, startMinute = 18 * 60, endMinute = 20 * 60 + 30))

        // Sunday: 14:30-17:00 overlap
        slots.add(AvailabilitySlotEntity(memberId = anneId, dayOfWeek = DayOfWeekTr.PAZAR.index, startMinute = 14 * 60, endMinute = 18 * 60))
        slots.add(AvailabilitySlotEntity(memberId = babaId, dayOfWeek = DayOfWeekTr.PAZAR.index, startMinute = 14 * 60, endMinute = 17 * 60 + 30))
        slots.add(AvailabilitySlotEntity(memberId = denizId, dayOfWeek = DayOfWeekTr.PAZAR.index, startMinute = 13 * 60, endMinute = 17 * 60))
        slots.add(AvailabilitySlotEntity(memberId = eceId, dayOfWeek = DayOfWeekTr.PAZAR.index, startMinute = 14 * 60 + 30, endMinute = 18 * 60))

        dao.insertSlots(slots)

        val activities = defaultActivities()
        dao.insertActivities(activities)

        val allMemberIdsCsv = "$anneId,$babaId,$denizId,$eceId"
        val now = System.currentTimeMillis()
        val oneDayMs = 24L * 60 * 60 * 1000

        // Seed 2 completed activities & 2 upcoming planned activities so badges, report, and calendar are immediately testable!
        val completed1Id = dao.insertScheduledActivity(
            ScheduledActivityEntity(
                activityId = 1L,
                activityTitle = "Birbirimizi Ne Kadar Tanıyoruz?",
                category = ActivityCategory.SOHBET.label,
                targetValue = "Empati ve Sevgi",
                durationMinutes = 20,
                dayOfWeek = DayOfWeekTr.PAZARTESI.index,
                startMinute = 19 * 60,
                endMinute = 19 * 60 + 20,
                reflectionPrompt = "Bugün ailenden birinin daha önce bilmediğin hangi yönünü keşfettin?",
                isCompleted = true,
                completedAt = now - 2 * oneDayMs,
                pointsAwarded = true,
                participatingMemberIdsCsv = allMemberIdsCsv
            )
        )
        dao.insertScheduledActivity(
            ScheduledActivityEntity(
                activityId = 3L,
                activityTitle = "Birlikte Bir Şey Üretiyoruz",
                category = ActivityCategory.KITAP_SANAT.label,
                targetValue = "İş Birliği ve Sorumluluk",
                durationMinutes = 40,
                dayOfWeek = DayOfWeekTr.CARSAMBA.index,
                startMinute = 19 * 60,
                endMinute = 19 * 60 + 40,
                reflectionPrompt = "Birlikte üretirken kimin fikri seni en çok şaşırttı veya mutlu etti?",
                isCompleted = true,
                completedAt = now - oneDayMs,
                pointsAwarded = true,
                participatingMemberIdsCsv = allMemberIdsCsv
            )
        )
        // Upcoming planned activities ready to be completed by user
        dao.insertScheduledActivity(
            ScheduledActivityEntity(
                activityId = 2L,
                activityTitle = "Bugünün En Güzel Anı",
                category = ActivityCategory.SOHBET.label,
                targetValue = "Şükür, Sevgi ve Paylaşma",
                durationMinutes = 15,
                dayOfWeek = DayOfWeekTr.CUMA.index,
                startMinute = 19 * 60,
                endMinute = 19 * 60 + 15,
                reflectionPrompt = "Bugün birlikte paylaştığımız anlardan hangisi seni en çok gülümsetti?",
                isCompleted = false,
                completedAt = null,
                pointsAwarded = false,
                participatingMemberIdsCsv = allMemberIdsCsv
            )
        )
        dao.insertScheduledActivity(
            ScheduledActivityEntity(
                activityId = 7L,
                activityTitle = "Doğa Dedektifleri Yürüyüşü",
                category = ActivityCategory.DOGA.label,
                targetValue = "Sabır ve Keşif",
                durationMinutes = 45,
                dayOfWeek = DayOfWeekTr.CUMARTESI.index,
                startMinute = 11 * 60,
                endMinute = 11 * 60 + 45,
                reflectionPrompt = "Doğada birlikte fark ettiğimiz en ilginç detay neydi?",
                isCompleted = false,
                completedAt = null,
                pointsAwarded = false,
                participatingMemberIdsCsv = allMemberIdsCsv
            )
        )

        // Seed sample family reflections
        dao.insertReflectionLogs(
            listOf(
                ReflectionLogEntity(
                    scheduledActivityId = completed1Id,
                    activityTitle = "Birbirimizi Ne Kadar Tanıyoruz?",
                    memberId = denizId,
                    memberName = "Deniz",
                    favoritePart = "Babamın çocukken en çok uçurtma yapmayı sevdiğini öğrenmek çok komikti!",
                    howItFelt = "Herkes beni dikkatle dinlediği için çok mutlu hissettim.",
                    learnedNew = "Annemin en sevdiği mevsimin sonbahar olduğunu öğrendim.",
                    nextWish = "Hafta sonu birlikte parkta doğa yürüyüşü yapalım.",
                    thinkingQuestion = "Bugün birbirimizi daha iyi anlamak için ne yaptık?",
                    createdAt = now - 2 * oneDayMs
                ),
                ReflectionLogEntity(
                    scheduledActivityId = completed1Id,
                    activityTitle = "Birbirimizi Ne Kadar Tanıyoruz?",
                    memberId = anneId,
                    memberName = "Ayşe",
                    favoritePart = "Telefonları bırakıp göz göze kahkaha atmamız çok değerliydi.",
                    howItFelt = "Huzurlu ve sevgi dolu hissettim.",
                    learnedNew = "Ece'nin yeni bir gitar şarkısı öğrenmek istediğini fark ettim.",
                    nextWish = "Mutfakta birlikte meyve salatası hazırlayalım.",
                    thinkingQuestion = "Bugün birbirimizi daha iyi anlamak için ne yaptık?",
                    createdAt = now - 2 * oneDayMs + 10_000L
                )
            )
        )

        // Seed strictly isolated private journal entries + 2 shared family entries
        dao.insertJournalEntries(
            listOf(
                JournalEntryEntity(
                    memberId = anneId,
                    memberName = "Ayşe",
                    mood = MoodType.HUZURLU.name,
                    feelingToday = "Sakin ve umutlu hissediyorum.",
                    happyMoment = "Akşam çayında çocuklarla günün en güzel anını paylaşmak.",
                    sadMoment = "İş yerinde biraz yoğun bir gün oldu.",
                    familyThought = "Her akşam 20 dakika bile olsa birlikte oturmak evin enerjisini değiştiriyor.",
                    kindActForFamily = "Deniz'in sevdiği mercimek çorbasını hazırladım.",
                    tomorrowWish = "Birlikte kısa bir akşam yürüyüşü yapalım.",
                    freeNote = "Bu not yalnızca bana özel; dinlenmeye biraz daha özen göstereceğim.",
                    isSharedWithFamily = false,
                    createdAt = now - oneDayMs
                ),
                JournalEntryEntity(
                    memberId = denizId,
                    memberName = "Deniz",
                    mood = MoodType.MUTLU.name,
                    feelingToday = "Çok enerjik ve meraklıyım!",
                    happyMoment = "Ailece kartondan ağaç ev maketi yapmamız.",
                    sadMoment = "Matematik ödevinde bir soruda zorlandım ama sonra çözdüm.",
                    familyThought = "Hafta sonu aile olimpiyatları oynarsak harika olur!",
                    kindActForFamily = "Ece'nin masasını toplamasına yardım ettim.",
                    tomorrowWish = "Kağıttan köprü deneyi yapmak istiyorum.",
                    freeNote = "Ailemle bu fikri paylaşmak istedim.",
                    isSharedWithFamily = true,
                    createdAt = now - 12 * 60 * 60 * 1000L
                ),
                JournalEntryEntity(
                    memberId = eceId,
                    memberName = "Ece",
                    mood = MoodType.SEVGI_DOLU.name,
                    feelingToday = "Biraz yorgun ama ailemle konuşunca rahatladım.",
                    happyMoment = "Müzik dinlerken annemle sohbet etmek.",
                    sadMoment = "Arkadaşımla ufak bir yanlış anlaşılma oldu.",
                    familyThought = "Kimse beni yargılamadan dinlediğinde çok rahatlıyorum.",
                    kindActForFamily = "Deniz'e ödevinde ipucu verdim.",
                    tomorrowWish = "Birlikte kitap okuyup çay içelim.",
                    freeNote = "Kendi özel düşüncem: yarın arkadaşımla sakince konuşacağım.",
                    isSharedWithFamily = false,
                    createdAt = now - 6 * 60 * 60 * 1000L
                ),
                JournalEntryEntity(
                    memberId = babaId,
                    memberName = "Mehmet",
                    mood = MoodType.SEVGI_DOLU.name,
                    feelingToday = "Şükür dolu ve neşeliyim.",
                    happyMoment = "Akşam 19.00'da hepimizin aynı masada buluşabilmesi.",
                    sadMoment = "Trafikte biraz bekledim.",
                    familyThought = "Cumartesi sabahı hep birlikte parka gidelim mi?",
                    kindActForFamily = "Akşam yemeğinden sonra mutfağı ben topladım.",
                    tomorrowWish = "Doğa Dedektifleri yürüyüşü!",
                    freeNote = "Tüm aileme kocaman sevgiler.",
                    isSharedWithFamily = true,
                    createdAt = now - 3 * 60 * 60 * 1000L
                )
            )
        )
    }
}
