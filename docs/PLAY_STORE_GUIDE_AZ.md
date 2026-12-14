# Testbaza — Google Play Console Yükləmə Bələdçisi

Bu sənəddə **Testbaza** (`com.aistudio.testbaza.app`) tətbiqini Google Play Console-a yükləmək üçün tələb olunan bütün mətnlər, qrafik ölçüləri, Data Safety cavabları və `.aab` imzalama addımları hazır şəkildə toplanmışdır.

---

## 1. Məxfilik Siyasəti (Privacy Policy) və `app-ads.txt` (GitHub Pages)

Layihədə hazır fayllar yaradılmışdır:
- `docs/privacy-policy.html` — Azərbaycan və İngilis dillərində Google Play tələblərinə uyğun rəsmi Məxfilik Siyasəti
- `docs/index.html` — Tətbiqin rəsmi GitHub Pages səhifəsi
- `docs/app-ads.txt` — AdMob təsdiq sətiri (`google.com, pub-1165627304413931, DIRECT, f08c47fec0942fa0`)

### GitHub-da linki aktivləşdirmək:
1. Layihəni AI Studio-dan GitHub deponuza (**Push to GitHub**) göndərin.
2. GitHub deponuzda **Settings → Pages → Build and deployment** bölməsini açın.
3. **Source:** `Deploy from a branch` (və ya əlavə edilən `Deploy GitHub Pages` workflow-u), **Branch:** `main`, **Folder:** `/docs` seçin və **Save** basın.
4. 1–2 dəqiqə sonra aktiv olacaq linkləriniz:
   - **Məxfilik Siyasəti linki (Play Console → App content → Privacy policy):**  
     `https://<GITHUB_ISTIFADECI_ADINIZ>.github.io/<REPO_ADINIZ>/privacy-policy.html`
   - **Developer Website (Play Console → Store settings → Website):**  
     `https://<GITHUB_ISTIFADECI_ADINIZ>.github.io/<REPO_ADINIZ>/`  
     *(Bunu əlavə etdikdən sonra AdMob avtomatik olaraq `.../app-ads.txt` faylını tapıb təsdiqləyəcək.)*

---

## 2. Mağaza Məlumatları (Store Listing — Kopyalayıb Yapışdırmaq Üçün)

> Qeyd: Bütün başlıqlar Google Play siyasətinə uyğundur (≤ 30 simvol, emoji yoxdur, reklam şüarları yoxdur).

### Azərbaycan dili (`az-AZ`)
- **Tətbiq adı (App name, max 30):** `Testbaza`
- **Qısa təsvir (Short description, max 80):**  
  `Word, PDF və TXT fayllarından oflayn testlər yaradın və imtahanlara hazırlaşın.`
- **Tam təsvir (Full description, max 4000):**
```text
Testbaza — Word (.docx, .doc), PDF və TXT formatlı sənədlərinizdən sürətli şəkildə oflayn test bazaları yaratmaq və sınaq imtahanları keçirmək üçün hazırlanmış təhsil tətbiqidir.

Əsas imkanlar:
• Word, PDF və TXT sənədlərindən sualların avtomatik tanınması və test bazasına çevrilməsi
• Tam oflayn işləmə — seçdiyiniz sənədlər və testlər yalnız cihazınızda emal olunur və saxlanılır
• Fərdi imtahanların yaradılması: vaxt limiti, sual sayı və sualların qarışdırılması
• Təlim rejimi və real imtahan simulyasiyası, nəticələrin və səhvlərin ətraflı təhlili
• "Suallarla Əylən" bölməsi: maraqlı və düşündürücü 1000 suallıq əyləncəli bilik bazası
• Tətbiq daxilində Azərbaycan, İngilis və Rus dilləri arasında ani keçid

Tələbələr, müəllimlər, abituriyentlər və dövlət qulluğu / sertifikasiya imtahanlarına hazırlaşanlar üçün sadə və sürətli alət.
```

### English (`en-US`)
- **App name:** `Testbaza`
- **Short description:**  
  `Create offline question banks and practice exams from Word, PDF, and TXT files.`
- **Full description:**
```text
Testbaza is an educational Android application that turns your Word (.docx, .doc), PDF, and TXT documents into structured offline question banks and realistic practice exams.

Key features:
• Fast offline parsing of Word, PDF, and TXT test documents directly on your device
• Custom exam builder with configurable timer, question count, and shuffled options
• Practice mode and exam simulation with detailed answer review and progress tracking
• Built-in "Fun Quiz" mode featuring 1,000 engaging general-knowledge questions
• Instant language switching between Azerbaijani, English, and Russian

Built for students, teachers, and exam candidates who want reliable offline study tools anytime, anywhere.
```

### Русский (`ru-RU`)
- **App name:** `Testbaza`
- **Short description:**  
  `Создавайте офлайн-тесты и пробные экзамены из файлов Word, PDF и TXT.`

---

## 3. Qrafik Fayllar (Hazır PNG-lər layihədədir)

`play_store_assets/` qovluğunda ölçüləri Play Console standartına tam uyğun fayllar hazırlanmışdır:
- **App Icon (512 × 512 px):** `play_store_assets/app-icon-512x512.png`
- **Feature Graphic (1024 × 500 px):** `play_store_assets/feature-graphic-1024x500.png`
- **Phone Screenshots (min 2 ədəd):** Emulyatordan və ya telefondan ən azı 2–4 ekran görüntüsü çəkib əlavə edin (16:9 və ya 9:16, min 320 px).

---

## 4. App Content (Play Console Məcburi Bəyannamələr)

1. **Privacy Policy:** Yuxarıdakı GitHub Pages `privacy-policy.html` linki.
2. **App Access:** *All functionality is available without special access* (Giriş / şifrə tələb olunmur).
3. **Ads:** **Yes, my app contains ads** (Google AdMob Banner, Interstitial, Rewarded).
4. **Content Rating (IARC anketi):** *Education / Reference*, zorakılıq/yetkin məzmun yoxdur → adətən `PEGI 3 / Everyone`.
5. **Target Audience:** **13–15, 16–17, 18 and over** seçin (13 yaşdan kiçikləri seçsəniz əlavə Families siyasəti yoxlaması tələb olunacaq).
6. **News Apps:** **No**.
7. **COVID-19 apps:** **No**.
8. **Data Safety (Məlumat Təhlükəsizliyi forması):**
   - *Does your app collect or share any of the required user data types?* → **Yes** (Google AdMob SDK səbəbilə).
   - *Is all user data collected encrypted in transit?* → **Yes** (AdMob HTTPS üzərindən ötürür).
   - *Do you provide a way for users to request that their data is deleted?* → **No** (və ya tətbiq daxilində hesab/şəxsi baza olmadığı izah olunur; lokal data cihazdan silinir).
   - **Data types to declare (AdMob SDK üçün):**
     - **Location → Approximate location:** Collected (Advertising or marketing, Fraud prevention, Analytics).
     - **App activity → App interactions:** Collected (Analytics, Advertising or marketing).
     - **App info and performance → Crash logs / Diagnostics:** Collected (Analytics).
     - **Device or other IDs:** Collected (Advertising or marketing, Analytics, Fraud prevention).
   - *Sənədlər (Word/PDF/TXT):* Cihazdan kənara çıxmadığı üçün Play Data Safety qaydalarına əsasən "Collected/Shared" kimi bəyan edilməsinə ehtiyac yoxdur (yalnız oflayn lokal emal).

---

## 5. AAB (`.aab`) Faylının Əldə Edilməsi və İmzalanması

Google Play yalnız **Android App Bundle (`.aab`)** və **Release Upload Key** ilə imzalanmış fayl qəbul edir.

### Variant A — GitHub Actions ilə avtomatik `.aab` (Ən rahat yol):
`.github/workflows/build-apk.yml` iş axını artıq `:testbaza` üçün `.aab` yaratmağı da dəstəkləyir:
1. Kompüterinizdə bir dəfə upload keystore yaradın:
   ```bash
   keytool -genkeypair -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
   ```
2. `my-upload-key.jks` faylını base64-ə çevirin (`base64 -w 0 my-upload-key.jks`) və GitHub Repo → **Settings → Secrets and variables → Actions** bölməsində 3 secret əlavə edin:
   - `UPLOAD_KEYSTORE_BASE64`: faylın base64 mətni
   - `STORE_PASSWORD`: keystore şifrəsi
   - `KEY_PASSWORD`: alias (`upload`) şifrəsi
3. Push etdikdə GitHub Actions bölməsindən hazır imzalanmış **`Testbaza-Release-AAB`** faylını endirib birbaşa Google Play Console-a yükləyə bilərsiniz. *(Secretlər əlavə olunmasa belə workflow yoxlama üçün `Testbaza-Debug-AAB` faylını yaradır.)*

### Variant B — AI Studio menyusundan ixrac:
AI Studio-da sağ yuxarı parametrlər menyusundan **Generate APK / AAB** seçimini istifadə edə bilərsiniz (qeyd: əsas modul konfiqurasiyası `:app` üçün işləyirsə, `:testbaza` üçün Variant A tövsiyə olunur).
