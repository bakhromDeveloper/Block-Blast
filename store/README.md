# Play Market uchun materiallar

| Fayl | Play Console'da qayerga |
|---|---|
| `play/icon-512.png` | Store listing → App icon (512×512) |
| `play/feature-graphic-1024x500.png` | Store listing → Feature graphic |
| `privacy-policy.md` | Ommaviy URL'ga joylang → App content → Privacy policy |

Ikonka va grafikalarni qayta yaratish: `python store/generate_icons.py` (dizayn shu skriptda).

Skrinshotlar (kamida 2 ta, telefon uchun 1080×1920 yoki 1080×2400) — emulatorda o'yinni o'ynab, `Ctrl+S` bilan oling.

---

## Store listing matnlari

### English (en-US) — asosiy til

**App name** (≤30): `Kubik: Block Puzzle`

**Short description** (≤80):
> Drag blocks, fill rows and columns, chain combos. A calm puzzle with no timer.

**Full description:**
> Kubik is a simple, relaxing block puzzle you can play anytime.
>
> Drag colorful pieces onto the 8×8 board. Fill a whole row or column to clear it. Clear several lines at once — or several moves in a row — to build combos and multiply your score.
>
> • Easy to learn, hard to master
> • No timer, no pressure — think as long as you like
> • Combo system for big scores
> • See exactly which lines will clear before you drop a piece
> • Your game is saved automatically — continue anytime
> • Works offline, small download
> • No ads, no data collection
>
> How long can you keep the board alive? Beat your best score!

### O'zbekcha (uz)

**App name**: `Kubik: Blok boshqotirma`

**Short description**:
> Bloklarni joylashtiring, qator va ustunlarni to'ldiring, combo yig'ing!

**Full description:**
> Kubik — istalgan vaqtda o'ynash mumkin bo'lgan oddiy va tinchlantiruvchi blok boshqotirmasi.
>
> Rangli figuralarni 8×8 taxtaga sudrab qo'ying. Butun qator yoki ustunni to'ldirsangiz, u tozalanadi. Bir yo'la bir nechta qatorni tozalang yoki ketma-ket yurishlarda tozalab boring — combo ochkolaringizni ko'paytiradi.
>
> • O'rganish oson, ustasi bo'lish qiyin
> • Taymer yo'q — xohlagancha o'ylang
> • Katta ochkolar uchun combo tizimi
> • Figurani qo'yishdan oldin qaysi qatorlar tozalanishini ko'rasiz
> • O'yin avtomatik saqlanadi — istalgan vaqtda davom ettiring
> • Internetsiz ishlaydi, hajmi kichik
> • Reklama yo'q, hech qanday ma'lumot yig'ilmaydi
>
> Taxtani qancha uzoq saqlay olasiz? O'z rekordingizni yangilang!

### Русский (ru-RU)

**App name**: `Kubik: Блок-головоломка`

**Short description**:
> Ставьте блоки, заполняйте ряды и столбцы, собирайте комбо!

**Full description:**
> Kubik — простая и спокойная блок-головоломка, в которую можно играть в любое время.
>
> Перетаскивайте цветные фигуры на поле 8×8. Заполните ряд или столбец целиком — и он исчезнет. Очищайте несколько линий сразу или подряд, чтобы собрать комбо и умножить очки.
>
> • Просто научиться, сложно стать мастером
> • Без таймера — думайте сколько угодно
> • Система комбо для больших очков
> • Видно заранее, какие линии очистятся
> • Игра сохраняется автоматически — продолжайте в любой момент
> • Работает без интернета, небольшой размер
> • Без рекламы и без сбора данных
>
> Как долго вы продержитесь? Побейте свой рекорд!

---

## Play Console "App content" javoblari

- **Ads:** No, my app does not contain ads
- **Data safety:** No data collected, no data shared (rekord va o'yin holati faqat qurilmada, SharedPreferences'da saqlanadi)
- **Content rating (IARC):** Puzzle o'yin, zo'ravonlik/qimor/chat yo'q → odatda "Everyone / 3+"
- **Target audience:** 13+ tavsiya etiladi (bolalar uchun deb belgilansa, "Families" siyosati qo'shimcha talablar qo'yadi)
- **Category:** Games → Puzzle
