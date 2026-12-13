# MovieApp 🎬

<p align="center">
  <img src="https://github.com/user-attachments/assets/452e8954-bff1-4457-b715-80c51b8a79df" width="32%" />
  <img src="https://github.com/user-attachments/assets/1218cc88-0b69-4355-b8db-957f5960840f" width="32%" />
  <img src="https://github.com/user-attachments/assets/630f25c3-8d2d-49bb-9884-d549ead5b904" width="32%" />
</p>
<p align="center">
  <img src="https://github.com/user-attachments/assets/d6678ce8-f143-4896-8b7c-7baf8902ced5" width="32%" />
  <img src="https://github.com/user-attachments/assets/6bf18e15-d95b-4435-9e6e-9640df83ea76" width="32%" />
  <img src="https://github.com/user-attachments/assets/c163b410-8d22-4b46-abe6-525df72b7878" width="32%" />
</p>


# MovieApp

MovieApp — müasir Android inkişaf standartları ilə hazırlanmış, filmlərin və TV şouların kəşf edilməsi və idarə olunması üçün nəzərdə tutulmuş mobil tətbiqdir.

🌟 **Əsas Xüsusiyyət: Offline-First & Cloud Sync**
Tətbiqin ən güclü tərəfi həm oflayn işləmə qabiliyyəti, həm də bulud sinxronizasiyasıdır.

*   **Keşləmə:** API-dan çəkilən məlumatlar yerli bazada (Room) saxlanılır. İnternet olmasa belə, istifadəçi əvvəl yüklənmiş məzmunu görə bilər.
*   **Firebase İnteqrasiyası:** İstifadəçi girişi (Auth) və bəyənilən filmlərin buludda (Firestore) saxlanılması təmin edilir.
*   **Sinxronizasiya:** Məlumat axını hər zaman yerli bazadan (Single Source of Truth) oxunur, bu da tətbiqin sürətli və stabil işləməsini təmin edir.

🛠 **Texnologiyalar və Kitabxanalar**
*   **Dil:** Kotlin
*   **UI:** Jetpack Compose (Deklarativ UI)
*   **Arxitektura:** Clean Architecture + MVI (Model-View-Intent)
*   **Dependency Injection:** Dagger Hilt
*   **Yerli Baza:** Room Persistence Library
*   **Bulud Servisləri:** Firebase Auth & Firestore
*   **Şəbəkə:** Retrofit & OkHttp
*   **Asinxronluq:** Kotlin Coroutines & Flow
*   **Şəkil Yükləmə:** Coil

📂 **Layihə Strukturu**
Layihə Clean Architecture prinsiplərinə uyğun olaraq aşağıdakı qatlara bölünmüşdür:

*   **data:** API sorğuları (Remote), Room DB (Local), Repository implementasiyaları və Mapper-lər.
*   **domain:** Biznes məntiqi (Use Cases), Repository interfeysləri və Domain modelləri.
*   **presentation:** MVI patterni əsasında UI, ViewModel-lər və UI State-lərin idarə olunması (Auth, Home, Search, Detail və s.).
*   **di:** Hilt modulları vasitəsilə asılılıqların inyeksiyası.
*   **core:** Ümumi utilitlər, ortaq komponentlər və mövzu (Theme) tənzimləmələri.

⚙️ **Quraşdırma (Installation)**
1.  Layihəni klonlayın.
2.  TheMovieDB saytından şəxsi **API Key** əldə edin.
3.  Firebase konsolunda layihə yaradın və `google-services.json` faylını `app/` qovluğuna əlavə edin.
4.  Layihənin kök qovluğundakı `local.properties` faylına aşağıdakı sətri əlavə edin: 
    `MOVIE_API_KEY=sizin_api_keyiniz_bura`
5.  Android Studio-da layihəni açın, Gradle sinxronizasiyasını tamamlayın və tətbiqi işə salın.
   
   
   
