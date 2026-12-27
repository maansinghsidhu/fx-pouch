# README — FXPouch (Turkish Translation)

# FXPouch — Çevrimdışı Çoklu Para Birimli Nakit/Kart Zarfı Bütçesi & ATM Ücreti Seyahat Defteri

**FXPouch** (`com.northfield.fxpouch`), Kotlin ve Jetpack Compose ile oluşturulmuş çevrimdışı öncelikli bir Android seyahat bütçesi ve döviz defteridir. Fiziksel nakit keselerini kart zarflarından ayırır, ATM sabit ve yüzde ücretlerini gerçek yerel harcama kurunuza amorti eder ve havaalanı terminallerinde ile ATM'lerde gizli Dinamik Para Birimi Dönüşümü (DCC) marjlarını ortaya çıkarır.

## Temel Özellikler

### Sonsuza Kadar Ücretsiz (%100 Çevrimdışı, Sıfır Reklam, Sıfır Zorunlu Oturum Açma)
- **Sınırsız Seyahat & Çoklu Para Birimi Zarfı:** 20+ para biriminde kart zarflarının yanında fiziksel nakit keselerini takip edin.
- **ATM Ücret Amortizasyonu:** ATM sabit ücretlerini ve banka FX yüzdelerini doğrudan nakit kesenizin efektif döviz kuruna dahil edin.
- **Canlı DCC Marj Kadranı:** **Yerel Para Biriminde Öde** seçeneğine dokunmadan önce gizli makasları tespit etmek için bir ödeme terminalinin ana para birimi teklifini orta piyasa kuruyla karşılaştırın.
- **Zaman Dilimi Duyarlı Günlük Bütçe Süresi:** Gideceğiniz yerin zaman diliminde günlük yerel para birimi ödeneklerini ve kalan bütçe günlerini hesaplayın.
- **Android Yerel Özellikleri:** Bugünkü yerel ödenek için Glance Ana Ekran Widget'ı + Hızlı Ayarlar Kutucuğu (**Hızlı FX Günlüğü**) + Uygulama Kısayolları.
- **Ücretsiz CSV & JSON Taşınabilirliği:** Formül güvenli CSV defterlerini ve JSON yedeklerini istediğiniz zaman dışa aktarın.

### FXPouch Pro (İsteğe Bağlı Yükseltme)
- **Gemini 2.5 Flash Çok Dilli Fiş & ATM Belgesi OCR:** Yabancı kağıt fişleri ve ATM belgelerini CameraX aracılığıyla yapılandırılmış para birimi, işyeri, vergi/bahşiş ve ATM ücreti alanlarına tarayın.
- **Şifreli Çoklu Cihaz Bulut Senkronizasyonu:** İsteğe bağlı Google ile Oturum Açma ve kiracı yalıtımlı Cloud Firestore yedeği.
- **Markalı PDF Denetim & Masraf Beyanı Raporları:** Müşteri veya işveren geri ödemesi için çok sayfalı PDF FX denetim raporları oluşturun.

## Gizlilik Garantisi

| Garanti | Detaylar |
| :--- | :--- |
| Çevrimdışı Öncelikli Çekirdek | Uçaklarda ve mobil dolaşım olmadan çalışır |
| Sıfır Reklam & Takipçi | Üçüncü taraf reklam ağları veya davranışsal profilleme yoktur |
| İsteğe Bağlı Bulut Senkronizasyonu | Oturum açma kesinlikle isteğe bağlıdır; veriler varsayılan olarak yerel kalır |
| CSV Formül Güvenliği | Başlangıç hücrelerini korur `=`, `+`, `-`, `@`, `\t`, `\r` |

## Kaynaktan Derleme

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

[Apache License 2.0](LICENSE) altında lisanslanmıştır.
