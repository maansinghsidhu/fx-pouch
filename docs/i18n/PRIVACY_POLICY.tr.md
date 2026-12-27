# Privacy Policy — FXPouch (Turkish Translation)

# Gizlilik Politikası — FXPouch

**Son Güncelleme:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Kayıtlı Adres:** 89 Queens Head Road, Birmingham, Birleşik Krallık  
**Paket Kimliği:** `com.northfield.fxpouch`

## 1. Çevrimdışı Öncelikli Yerel Depolama
FXPouch tamamen çevrimdışı çalışacak şekilde tasarlanmıştır. Tüm seyahatler, para birimi zarfları, kur geçersiz kılmaları, ATM para çekme hesaplamaları ve gider defterleri cihazınızda, bekleme durumunda şifrelenmiş bir Android Room veritabanında ve Jetpack DataStore tercih לי içinde yerel olarak saklanır.

## 2. Kullanılan İzinler
- **Kamera (`android.permission.CAMERA`):** Yalnızca kağıt fişlerin veya ATM belgelerinin fotoğraflarını çekmek için isteğe bağlı Pro Fiş ve ATM Belgesi Tarayıcısını açtığınızda kesinlikle kullanılır. Görüntüler talep üzerine işlenir ve siz Gemini AI çıkarımını tetiklemediğiniz sürece yüklenmez.
- **İnternet (`android.permission.INTERNET`):** Kesinlikle isteğe bağlı Google Play Faturalandırma doğrulaması, isteğe bağlı Gemini 2.5 Flash fiş çıkarımı ve isteğe bağlı Google ile Oturum Açma / Cloud Firestore yedeği için kullanılır.

## 3. İsteğe bağlı Hesap & Bulut Senkronizasyonu
FXPouch'u kullanmak için bir hesaba ihtiyacınız yoktur. **Ayarlar & Bulut Kasası** içinde Google ile Oturum Açma'yı seçerseniz, FXPouch hesabınızı doğrulamak ve kişisel yedeğinizi Cloud Firestore (`fx-pouch`) içinde `/users/{uid}` altında depolamak için Google Credential Manager ve Firebase Kimlik Doğrulaması (`fx-pouch-gikgq` izole kiracısı) kullanır. Başka hiçbir kullanıcı kayıtlarınızı okuyamaz veya yazamaz.

## 4. Yapay Zeka Fiş Çıkarma
Pro kullanıcı olarak açıkça **Fiş Yakala & Tara** veya **Yapılandırılmış Alanları Çıkar** seçeneğine dokunduğunuzda, fiş görüntüsü veya metni yalnızca tüccar, para birimi, toplam, vergi/bahşiş ve ATM ücreti alanlarını çıkarmak için Firebase AI Logic (`gemini-2.5-flash`) adresine gönderilir. FXPouch fişlerinizi reklam hedeflemesi için kullanmaz.

## 5. Veri Dışa Aktarımı, Saklama & Silme
Verilerinizi istediğiniz zaman CSV, JSON veya PDF olarak dışa aktarabilir, bireysel seyahatleri veya giderleri yerel olarak silebilir ya da oturumu kapatıp `maanindersinghsidhu@gmail.com` adresine e-posta göndererek bulut yedeği silme talebinde bulunabilirsiniz.

## 6. İletişim
Gizlilik sorguları veya veri silme talepleri için **Northfield Software LTD** ile `maanindersinghsidhu@gmail.com` adresinden iletişime geçin.
