# Лаб 11 — Мутацийн тест (PIT)

**F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)**

- **Нэр:** Г. Нармандах
- **Код:** B232270057
- **Репозитори:** https://github.com/Narmandah-cyber/F.CSA313-lab11

---

## Орчин

```
=== java -version ===
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment Homebrew (build 17.0.20.1+0)
OpenJDK 64-Bit Server VM Homebrew (build 17.0.20.1+0, mixed mode, sharing)

=== mvn -version ===
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: /opt/homebrew/Cellar/maven/3.9.16/libexec
Java version: 17.0.20.1, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk@17/17.0.20.1/libexec/openjdk.jdk/Contents/Home
Default locale: en_MN, platform encoding: UTF-8
OS name: "mac os x", version: "26.6.2", arch: "aarch64", family: "mac"
```

> **Анхаар:** PIT болон JUnit 5-ийн byte-code агент JDK 17-д тохируулагдсан.
> Системийн анхдагч `mvn` нь JDK 27 авдаг байсан тул дараах мөрийг `~/.zshrc`-д
> нэмсэн:
> `export JAVA_HOME=$(/usr/libexec/java_home -v 17)`

Баримт: `results/env.txt`

---

## Хэмжилтийн явц — 3 цэг

| # | Тестийн багц | JaCoCo Line | PIT мутант | Алагдсан | Mutation score | Баримт |
|---|---|---|---|---|---|---|
| 1 | **Starter** — сул assertion (`assertNotNull`, `assertTrue(муж)`) | 25/25 (100%) | 63 | 17 | **27%** | `results/pit-start.txt`, `results/jacoco-start.csv` |
| 2 | **B1** — assertion-ууд яг утгын (`assertEquals`), **оролт өөрчлөөгүй** | 25/25 (100%) | 63 | 45 | **71%** | `results/pit-B1.txt` |
| 3 | **B2** — зааг утгын тестүүд нэмсэн | 25/25 (100%) | 63 | **63** | **100%** | `results/pit-B2.txt`, `results/jacoco-final.csv` |

JaCoCo Branch: starter **38/41** (JaCoCo-д 92% гэж харагдана) → B2 **41/41 (100%)**. Зааг утгын тестүүд
мутантыг алахын зэрэгцээ starter-т дутуу байсан 3 салааг ч хаасан.

### Эхний хэмжилт — JaCoCo (starter тестийн багц)

![JaCoCo starter: Line 25/25, Branch 38/41](screenshots/jacoco-start-38of41.png)

Баримт: `results/jacoco-start.csv` →
`INSTRUCTION 0/152, BRANCH_MISSED 3, BRANCH_COVERED 38, LINE_MISSED 0, LINE_COVERED 25`

### Эхний ажиглалт — Line Coverage ба Mutation Coverage хоёрын зөрүү

Starter багц JaCoCo-гоор мөрийн хамралт **100% (25/25)** үзүүлж байхад PIT-ийн
мутацийн оноо ердөө **27% (17/63)** гарсан — 73 цэгийн зөрүү. Энэ зөрүү нь
хамралтын метрик зөвхөн код *гүйцэтгэгдсэн* эсэхийг хэмждэг, тест түүний
*үр дүнг шалгаж* байгаа эсэхийг хэмждэггүй гэдгийг нүдэнд харуулж байна:
starter-ийн тестүүд функц бүрийг дуудаж бүх мөрийг дайрдаг боловч
`assertNotNull` эсвэл `assertTrue(0 ≤ g ≤ 4)` гэсэн шалгалт нь буруу хариуг ч
зөвшөөрдөг. Тиймээс 100% хамралт бол «тест бичигдсэн» гэсэн баталгаа, «тест
алдааг барих чадвартай» гэсэн баталгаа биш.

**Нэмэлт ажиглалт:** 1 → 2-ын хооронд оролтын өгөгдөл **огт өөрчлөгдөөгүй** —
зөвхөн `assertNotNull` / `assertTrue(муж)` → `assertEquals` болсон. Энэ нь
онооны 27% → 71% өсөлтийг (44 цэг) бүхэлд тайлбарлана: шинэ тест биш,
**assertion-ийн хүч** нь шийдвэрлэсэн.

---

## Хэсэг A — Эхний хэмжилтэд амьд үлдсэн 46 мутантын шинжилгээ

63 мутантаас 46 нь амьд үлдэв. Доорх хүснэгт мөрөөр бүлэглэсэн. Бүрэн бүртгэл:
`results/pit-start-mutations.csv` (мөр, мутатор, статус, алсан тест). Уг CSV-г
`part-a-survivors.sh` скрипт үүсгэдэг — тэр нь starter тестийн багцыг git-ээс
түр сэргээж PIT-ийг дахин ажиллуулаад B2 багцыг эргүүлж тавьдаг. HTML хувилбар
нь `target/pit-reports/` дор үүсдэг боловч `target/` нь git-д ордоггүй тул
репозиторид байхгүй.

### `letterGrade` — 19 мутант

| Мөр | Код | Мутатор | Тоо | Яагаад амьд үлдсэн | Ангилал |
|---|---|---|---|---|---|
| 20 | `if (score < 0 \|\| score > 100)` | ConditionalsBoundary | 2 | Заагийн яг утга **0** ба **100**-г starter оролтод огт өгөөгүй (хамгийн бага 30, хамгийн их 95). `<` → `<=` ба `>` → `>=` нь зөвхөн тэр хоёр утга дээр л өөр үйлдэнэ. | Тест дутуу |
| 23 | `if (score >= 90) return "A";` | ConditionalsBoundary | 1 | 95 нь `>= 90` ба `> 90` хоёуланд адил үнэн. Яг **90**-ийг тестлээгүй. | Тест дутуу |
| 23 | ″ | RemoveConditional (үнэн) | 1 | Нөхцөл үргэлж үнэн → бүх оноо `"A"` болно. `assertNotNull` нь `"A"`-г зөвшөөрнө. | Тест дутуу |
| 23 | ″ | RemoveConditional (худал) | 1 | Нөхцөл үргэлж худал → 95 нь доош унаж `"B"` болно. `assertNotNull` дахиад зөвшөөрнө. | Тест дутуу |
| 23 | ″ | EmptyObjectReturnVals | 1 | `return "A"` → `return ""`. Хоосон string нь **null биш** тул `assertNotNull` өнгөрнө. | Тест дутуу |
| 24 | `if (score >= 80) return "B";` | CB, RC(үнэн), RC(худал), EmptyObject | 4 | Мөр 23-тай ижил шалтгаан, зааг нь **80** (starter 85 хэрэглэдэг). | Тест дутуу |
| 25 | `if (score >= 70) return "C";` | CB, RC(үнэн), RC(худал), EmptyObject | 4 | Ижил, зааг **70** (starter 75). | Тест дутуу |
| 26 | `if (score >= 60) return "D";` | CB, RC(үнэн), RC(худал), EmptyObject | 4 | Ижил, зааг **60** (starter 65). | Тест дутуу |
| 27 | `return "F";` | EmptyObjectReturnVals | 1 | `""` буцаахад `assertNotNull(calc.letterGrade(30))` өнгөрсөөр. | Тест дутуу |

**Авсан арга хэмжээ (B1 → B2):** `assertNotNull` → `assertEquals("A"/"B"/"C"/"D"/"F", …)`
болгосон нь RemoveConditional болон EmptyObject-ийн 13 мутантыг бүгдийг алав.
Дээр нь `letterGrade_boundaries` параметржүүлсэн тест 10 мөрөөр
`0, 59.99, 60, 69.99, 70, 79.99, 80, 89.99, 90, 100` утгуудыг нэмж
ConditionalsBoundary-ийн 6 мутантыг алав.

### `gpa` — 4 мутант

| Мөр | Код | Мутатор | Тоо | Яагаад амьд үлдсэн | Ангилал |
|---|---|---|---|---|---|
| 36 | `switch (letterGrade(s))` | EXPERIMENTAL_SWITCH | 1 | `default`-ыг эхний case болгоход голч өөрчлөгдөвч **[0, 4] мужид үлдсээр** байна → `assertTrue(g >= 0 && g <= 4)` өнгөрнө. | Тест дутуу |
| 38 | `case "B": total += 3;` | Math (`+` → `−`) | 1 | `gpa([95, 85])` = (4 − 3) / 2 = **0.5** — мужид байна. (Мөр 37 дээрх ижил мутант **алагдсан**: (−4 + 3) / 2 = −0.5 нь мужаас гардаг.) | Тест дутуу |
| 40 | `case "D": total += 1;` | Math (`+` → `−`) | 1 | `gpa([75, 65])` = (2 − 1) / 2 = **0.5** — мужид байна. | Тест дутуу |
| 44 | `return total / scores.length;` | PrimitiveReturns (`return 0.0d`) | 1 | 0.0 нь [0, 4] мужид байна. (Ижил мөрийн `/` → `*` мутант **алагдсан**: 4 · 2 = 8 > 4.) | Тест дутуу |

**Авсан арга хэмжээ:** `assertTrue(муж)` → `assertEquals(3.5, gpa([95,85]), 1e-9)`
зэрэг яг голчийн шалгалт (Math ба PrimitiveReturns-ийг алав);
`gpa_singleScorePerSwitchBranch` (95→4.0, 85→3.0, 75→2.0, 65→1.0, 30→0.0) нь
switch-ийн салаа тус бүрийг яг утгаар бэхлэн SWITCH мутантыг алав;
`gpa_dividesByArrayLength` нь `total / scores.length`-ийг массивын урт
1, 2, 4 дээр шалгана.

### `scholarship` — 23 мутант

| Мөр | Код | Мутатор | Тоо | Яагаад амьд үлдсэн | Ангилал |
|---|---|---|---|---|---|
| 48 | `if (gpa < 0 \|\| gpa > 4 \|\| credits < 0)` | ConditionalsBoundary | 2 | Заагийн яг утга **gpa = 0** ба **credits = 0**-г starter огт оролтод өгөөгүй. (Гурав дахь CB мутант — `gpa > 4` → `>= 4` — нь **алагдсан**, учир нь starter-т `scholarship(4.0, 20, true)` байдаг.) | Тест дутуу |
| 48 | ″ | RemoveConditional | 1 | `gpa < 0` шалгалтыг хүчингүй болгосон мутант: starter-ийн **нэг ч оролтод сөрөг голч байхгүй** (3.9, 3.5, 3.1, 2.0, 4.0, 4.1, 3.0) тул зан төлөв огт өөрчлөгдөхгүй. | Тест дутуу |
| 51 | `if (hasViolation) return 0;` | RemoveConditional EQUAL (үнэн + худал) | 2 | Зөрчилтэй starter оролт нь **цорын ганц** — `(4.0, 20, true)`. Нөхцөлийг аль ч тал болгоход буцах утга 0 эсвэл 100 болох бөгөөд **хоёулаа** `assertTrue(0 <= s <= 100)`-д өнгөрнө. | Тест дутуу |
| 52 | `if (gpa >= 3.8 && credits >= 15) return 100;` | CB 2, RC(үнэн) 2, RC(худал) 2, PrimitiveReturns 1 | 7 | `&&`-ийн **хоёр заагийг (3.8 ба 15)** огт тестлээгүй — starter 3.9/16 хэрэглэдэг бөгөөд энэ нь `>=` ба `>` хоёуланд адил. Салаа яаж ч хувирсан, `return 0` ч гэсэн [0, 100] мужид байна. | Тест дутуу |
| 53 | `if (gpa >= 3.4 && credits >= 12) return 70;` | CB 2, RC(үнэн) 2, RC(худал) 2, PrimitiveReturns 1 | 7 | Ижил шалтгаан, заагууд **3.4 ба 12** (starter 3.5/13 хэрэглэдэг). | Тест дутуу |
| 54 | `if (gpa >= 3.0) return 50;` | CB 1, RC(үнэн) 1, RC(худал) 1, PrimitiveReturns 1 | 4 | Яг **3.0**-г тестлээгүй (starter 3.1 хэрэглэдэг). | Тест дутуу |

**Авсан арга хэмжээ:** `scholarship_boundaries` параметржүүлсэн тест 10 мөрөөр
`(3.8, 15) = 100`, `(3.79, 15) = 70`, `(3.8, 14) = 70`, `(3.4, 12) = 70`,
`(3.39, 12) = 50`, `(3.4, 11) = 50`, `(3.0, 0) = 50`, `(2.99, 20) = 0`,
`(0, 0) = 0`, `(4, 15) = 100` гэсэн заагуудыг бүрэн хамрав;
`scholarship_violationAlwaysZero` нь зөрчлийн дүрэм бусад бүх дүрмээс дээгүүр
гэдгийг гурван өөр оролтоор бэхэлж мөр 51-ийн хоёр мутантыг алав;
`scholarship_invalidInputs_throw`-д `-0.01` ба `4.01` нэмэв.

### Ангиллын нийт дүн

| Ангилал | Тоо |
|---|---|
| **Тест дутуу** — тест нэмснээр алагдсан | **46** |
| **Equivalent** — алах боломжгүй | **0** |

**Equivalent мутант нэг ч байхгүй гэдгийг нотолсон нь:** B2 багцаар PIT
63/63 (100%), Test strength 100% үзүүлэв (`results/pit-B2.txt`). Өөрөөр хэлбэл
46 амьд мутант бүр нь **бодитоор алагдсан** — тиймээс аль нь ч эх кодтой
семантикаар ижил байгаагүй. Энэ нь таамаглал биш, хэмжсэн баримт.

(Equivalent мутант гэж юу болох, яагаад PIT-ийн оноог хэзээ ч 100% болгож
чаддаггүй байж болохыг **Хэсэг C**-д тусад нь үзүүлсэн.)

---

## Хэсэг B — Тестийн багцыг хүчтэй болгосон нь

### B1 — Assertion-уудыг яг утгын болгов (оролт ӨӨРЧЛӨӨГҮЙ)

Starter-ийн оролтууд (95, 85, 75, 65, 30; `[95,85]`, `[75,65]`, `[40]`;
3.9/16, 3.5/13, 3.1/5, 2.0/1, 4.0/20+зөрчил) **яг хэвээр** үлдэж, зөвхөн
шалгалтууд өөрчлөгдсөн:

| Starter | B1 |
|---|---|
| `assertNotNull(calc.letterGrade(95))` | `assertEquals("A", calc.letterGrade(95))` |
| `assertTrue(g >= 0 && g <= 4)` | `assertEquals(3.5, calc.gpa(new double[]{95,85}), 1e-9)` |
| `assertTrue(s >= 0 && s <= 100)` | `assertEquals(100, calc.scholarship(3.9, 16, false))` |

**Үр дүн: 17 → 45 алагдсан (27% → 71%).** Алагдсан 28 мутантын бүрэлдэхүүн:

| Мутатор | Baseline-д амьд | B1 алав | B1-ийн дараа амьд |
|---|---|---|---|
| EmptyObjectReturnVals (`return ""`) | 5 | **5** | 0 |
| PrimitiveReturns (`return 0`) | 4 | **4** | 0 |
| Math (`+` → `−`) | 2 | **2** | 0 |
| EXPERIMENTAL_SWITCH | 1 | **1** | 0 |
| RemoveConditional | 21 | **16** | 5 |
| ConditionalsBoundary | 13 | **0** | 13 |
| **Нийт** | **46** | **28** | **18** |

Ажиглалт: B1 нь **ConditionalsBoundary-ийн 13 мутантаас нэгийг ч алж чадаагүй.**
Шалтгаан нь тодорхой — заагийн утга өөрөө оролтод байхгүй бол `>=` ба `>`
хоёрын ялгааг ямар ч assertion мэдрэхгүй. Үлдсэн 5 RemoveConditional мутант ч
ижил шалтгаантай: `gpa < 0` шалгалтыг хүчингүй болгосон мутант (сөрөг голчийн
оролт байхгүй), мөн мөр 52, 53-ын `&&`-ийн нөхцөлийг **үнэн** болгосон 4 мутант
(нөгөө нөхцөл нь худал тул салаа дайрагддаггүй).

### B2 — Зааг утгын тестүүд нэмэв

Хоёр параметржүүлсэн тест нэмсэн нь гол шийдэл болов:

- `letterGrade_boundaries` — 10 мөр: `0, 59.99, 60, 69.99, 70, 79.99, 80, 89.99, 90, 100`
- `scholarship_boundaries` — 10 мөр: `(3.8,15)`, `(3.79,15)`, `(3.8,14)`, `(3.4,12)`,
  `(3.39,12)`, `(3.4,11)`, `(3.0,0)`, `(2.99,20)`, `(0,0)`, `(4,15)`

Дээр нь `gpa_singleScorePerSwitchBranch` (switch-ийн 5 салаа тус бүрт яг утга),
`gpa_dividesByArrayLength`, `scholarship_violationAlwaysZero`, мөн хязгаарын
`-0.01 / 4.01 / 100.01` онцгой тохиолдлууд.

**Үр дүн: 45 → 63 алагдсан (71% → 100%), Test strength 100%.**
Тестийн тоо 6 → **35** (параметржүүлсэн мөр бүрийг surefire тусад нь тоолно).

### Эцсийн PIT тайлан

![PIT final: 63/63 mutations killed, 100%](screenshots/pit-final-100pct.png)

```
>> Line Coverage (for mutated classes only): 25/25 (100%)
>> Generated 63 mutations Killed 63 (100%)
>> Mutations with no coverage 0. Test strength 100%
```

Баримт: `results/pit-B2.txt`

---

## Хэсэг C — Гараар мутаци (PIT-гүйгээр)

### C1 — Алагдах мутант: `gpa >= 3.8` → `gpa > 3.8`

```java
if (gpa > 3.8 && credits >= 15) return 100;
```

```
[ERROR] Tests run: 35, Failures: 1, Errors: 0, Skipped: 0
[ERROR] mn.edu.must.sqat.ScholarshipCalculatorTest.scholarship_boundaries(double, int, int)[1]
org.opentest4j.AssertionFailedError: expected: <100> but was: <70>
	at mn.edu.must.sqat.ScholarshipCalculatorTest.scholarship_boundaries(ScholarshipCalculatorTest.java:145)
[INFO] BUILD FAILURE
```

- **Унасан тест:** `scholarship_boundaries`, параметрийн **1-р мөр** —
  `@CsvSource({"3.8, 15, 100", …})`
- **Алдааны мөр:** `ScholarshipCalculatorTest.java:145`
  (`assertEquals(expected, calc.scholarship(gpa, credits, false))`)
- **Яагаад:** голч яг `3.8` байхад эх код `>=` тул 100 буцаана, мутант `>` тул
  нөхцөл худал болж доош унаж 70 буцаана. Энэ бол B2-д нэмсэн зааг тест
  бодитоор ажиллаж байгаагийн шууд нотолгоо.

Мутацитай код commit хийгдээгүй — `git restore src/main` ажиллуулсан.
Баримт: `results/mvn-test-manual-mutant.txt`

### C2 — Өөрөө зохиосон EQUIVALENT мутант: `credits >= 15` → `credits > 14`

```java
if (gpa >= 3.8 && credits > 14) return 100;
```

```
[INFO] Tests run: 35, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**Тайлбар (2 өгүүлбэр):** `credits` нь `int` төрөл тул `credits >= 15` ба
`credits > 14` нь бүхэл тооны бүх утганд яг ижил үнэн/худал үр дүн гаргадаг —
хоёрын хооронд ялгаа тогтоох ямар ч оролт байхгүй (14.5 гэх мэт утга `int`-д
оршихгүй). Тиймээс энэ мутант эх кодтой семантикаар бүрэн ижил (equivalent)
бөгөөд ямар ч тестийн багц түүнийг алж чадахгүй — PIT-ийн
ConditionalsBoundary мутатор `>=` → `>` гэж өөрчилдөг тул ийм мутант
үүсгэдэггүй, үүний ачаар бидний 100% оноо хадгалагдаж байна.

Баримт: `results/mvn-test-equivalent-mutant.txt` (35 тест бүгд өнгөрсөн)

---

## Дүгнэлт

Код хамралт ба мутацийн оноо хоёр нь өөр өөр асуулт хэмждэг: хамралт
«тестийг ажиллуулахад энэ мөр гүйцэтгэгдэв үү» гэж асуудаг, мутацийн оноо
«энэ мөрийг эвдвэл тест унах уу» гэж асуудаг. Энэ лабын starter багц тэр
ялгааг хамгийн тод жишээгээр үзүүлэв — Line 100% (25/25) байхад мутацийн оноо
ердөө 27% байсан, учир нь `assertNotNull` болон `assertTrue(муж)` гэсэн
шалгалтууд кодыг гүйцэтгэдэг ч үр дүнг нь шалгадаггүй. Хамгийн сургамжтай нь
B1 шат: оролтын өгөгдлийг огт нэмэлгүй, зөвхөн assertion-уудыг `assertEquals`
болгоход оноо 27%-аас 71% болж өссөн — өөрөөр хэлбэл тестийн чанарын тал
хувь нь *юу шалгаж байгаад* л оршиж байв. Харин үлдсэн 29% нь assertion-аар
шийдэгдэхгүй байсан: 13 ConditionalsBoundary мутантыг алахын тулд заагийн яг
утгыг (`60, 70, 80, 90, 100, 0, 3.8, 3.4, 3.0, 15, 12`) оролтод өгөх шаардлагатай
болсон, учир нь зааг өөрөө оролтод байхгүй бол `>=` ба `>` хоёрын ялгааг ямар ч
шалгалт мэдрэхгүй.

AI-гаар тест бичүүлэхэд mutation score-оор шалгах нь зайлшгүй — AI нь
«бүх функцийг дуудаж, бүх мөрийг дайрсан» тестийг хурдан бичиж чаддаг бөгөөд
тэр нь хамралтын хэрэглүүр дээр 100% болж гялалздаг, гэвч assertion нь сул
эсвэл оролт нь заагаас хол байж болно. Энэ лабын starter багц өөрөө яг тэр
хэлбэртэй: гаднаас харахад «төгс», мутацийн оноогоор харахад 27%. Хамралт нь
AI-ийн бичсэн тестийн **хэмжээг** хэмждэг, мутацийн оноо нь түүний **алдаа
барих чадварыг** хэмждэг — тиймээс AI-ийн тест багцыг хүлээн авахаас өмнө PIT
зэрэг хэрэгслээр мутант үүсгэж, аль нь амьд үлдэж байгааг харах нь тестийн
хоосон assertion болон дутуу зааг утгыг нэг дор илчилдэг цорын ганц
практик арга юм.

---

## AI хэрэглээний тайлбар (шударга бичлэг)

Энэ лабын шинжилгээ, тестийн код, README-г AI туслах (Claude) -тай хамтран
гүйцэтгэсэн. **Бүх команд, хэмжилтийг өөрөө ажиллуулж, `results/` доторх
гаралтууд нь миний машин дээр бодитоор гарсан файлууд.** README-д бичсэн тоо
бүр (27% / 71% / 100%, 46 амьд мутант, Branch 38/41 → 41/41, 35 тест) `results/`
доторх файлуудаас шууд уншигдана. `src/main` доторх багшийн код лабын турш
өөрчлөгдөөгүй (Хэсэг C-ийн гар мутаци нь `git restore`-оор буцаагдсан, commit
хийгдээгүй).

---

## Шалгах заавар

```bash
git clone https://github.com/Narmandah-cyber/F.CSA313-lab11.git
cd F.CSA313-lab11
export JAVA_HOME=$(/usr/libexec/java_home -v 17)   # macOS; Linux-д JDK 17
mvn clean verify                                    # JaCoCo: Line 25/25, Branch 41/41
mvn test-compile org.pitest:pitest-maven:mutationCoverage
# >> Generated 63 mutations Killed 63 (100%)
```

`src/main` өөрчлөгдөөгүйг шалгах:

```bash
git diff $(git log --oneline | tail -1 | cut -d' ' -f1) HEAD -- src/main
# гаралт хоосон байх ёстой
```

### `results/` доторх баримтууд

| Файл | Юу нотлох |
|---|---|
| `env.txt` | JDK 17.0.20.1 / Maven 3.9.16 |
| `mvn-verify-start.txt`, `jacoco-start.csv` | Starter: Line 25/25, Branch 38/41 |
| `pit-start.txt` | Baseline: 63 мутант, Killed 17 (27%) |
| `pit-start-mutations.csv` | 46 амьд мутантын мөр, мутатор, статус |
| `pit-B1.txt` | B1: Killed 45 (71%) |
| `pit-B2.txt` | B2: Killed 63 (100%), Test strength 100% |
| `mvn-verify-final.txt`, `jacoco-final.csv` | B2: Line 25/25, Branch 41/41 |
| `mvn-test-manual-mutant.txt` | Хэсэг C1: 1 тест унасан |
| `mvn-test-equivalent-mutant.txt` | Хэсэг C2: 35 тест бүгд өнгөрсөн |
