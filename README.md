# Лаборатори №12 — Загварт суурилсан тест ба мини model checker

**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест

**Оюутан:** Батсайхан овогтой Идэрбат

**Оюутны код:** B242270075

## Ажлын орчин

### Java хувилбар

```text
openjdk version "21.0.12.1" 2026-08-18
OpenJDK Runtime Environment (build 21.0.12.1+1-1-deb13u1-Debian)
OpenJDK 64-Bit Server VM (build 21.0.12.1+1-1-deb13u1-Debian, mixed mode, sharing)
```

### Maven хувилбар

```text
Apache Maven 3.9.9
Maven home: /usr/share/maven
Java version: 21.0.12.1, vendor: Debian, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.12.107+deb13-amd64", arch: "amd64", family: "unix"
```

## Ажлын зорилго

Бохь зарагч машины төлөвийн загвараас шилжилтийн
100 хувийн хамралттай тестүүд гаргаж, bounded model
checker ашиглан өгөгдсөн инвариантуудыг шалгах.
Загварт суурилсан тест болон хязгаарлагдмал
баталгаажуулалтын ялгааг практикт судлах.

## Хэсэг A — FSM загвар

### A.1. Төлөвүүд

| Төлөв | Тайлбар |
|---|---|
| IDLE | Бохь байгаа, зоос ороогүй |
| READY | Бохь байгаа, зоос орсон |
| SOLD_OUT | Бохь дууссан |

### A.2. Mermaid state diagram

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0] / hasCoin=false
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0] / hasCoin=false

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / өөрчлөлтгүй (false)
    IDLE --> IDLE : turnCrank / өөрчлөлтгүй (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs нэмэгдэнэ (true)

    READY --> READY : insertCoin / илүү зоос буцаана (false)
    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / сүүлийн бохь гаргана (true)
    READY --> READY : refill(n) [n > 0] / gumballs нэмэгдэнэ (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоос шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / өөрчлөлтгүй (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / өөрчлөлтгүй (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs нэмэгдэнэ (true)
```

### A.3. Шилжилтийн тоо

| Эх төлөв | Шилжилтийн тоо |
|---|---:|
| IDLE | 4 |
| READY | 5 |
| SOLD_OUT | 4 |
| Нийт үндсэн шилжилт | 13 |
| Эхлэлийн шилжилт | 2 |
| Диаграмын нийт шилжилт | 15 |

READY төлөвийн turnCrank event нь бохины
үлдэгдлээс хамааран хоёр өөр шилжилттэй.
Guard нөхцөлийг event ажиллахаас өмнөх
бохины үлдэгдлээр тодорхойлсон.

Нэмэлт нөхцөл: refill(n <= 0) нь бүх төлөвт
false буцааж, төлөв болон талбаруудыг өөрчлөхгүй.
Үүнийг шилжилтийн хүснэгтэд нэмэлт мөрөөр
тусгана. Үндсэн 13 шилжилтийн тоонд оруулахгүй.

### A.4. Инвариантууд

- I1: `gumballs >= 0`
- I2: `(state == SOLD_OUT) == (gumballs == 0)`
- I3: `hasCoin == (state == READY)`

## Хэсэг B — Шилжилтийн 100% хамралттай тест

### B.1. Шилжилтийн хүснэгт

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| T01 | Initial | constructor(n) | n > 0 | IDLE | `initialToIdle` |
| T02 | Initial | constructor(n) | n == 0 | SOLD_OUT | `initialToSoldOut` |
| T03 | IDLE | insertCoin | — | READY | `idleInsertCoinToReady` |
| T04 | IDLE | ejectCoin | — | IDLE | `idleEjectCoinStaysIdle` |
| T05 | IDLE | turnCrank | — | IDLE | `idleTurnCrankStaysIdle` |
| T06 | IDLE | refill(n) | n > 0 | IDLE | `idleRefillStaysIdle` |
| T07 | READY | insertCoin | — | READY | `readyInsertCoinStaysReady` |
| T08 | READY | ejectCoin | — | IDLE | `readyEjectCoinToIdle` |
| T09 | READY | turnCrank | gumballs > 1 | IDLE | `readyTurnCrankMultipleToIdle` |
| T10 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `readyTurnCrankLastToSoldOut` |
| T11 | READY | refill(n) | n > 0 | READY | `readyRefillStaysReady` |
| T12 | SOLD_OUT | insertCoin | — | SOLD_OUT | `soldOutInsertCoinStaysSoldOut` |
| T13 | SOLD_OUT | ejectCoin | — | SOLD_OUT | `soldOutEjectCoinStaysSoldOut` |
| T14 | SOLD_OUT | turnCrank | — | SOLD_OUT | `soldOutTurnCrankStaysSoldOut` |
| T15 | SOLD_OUT | refill(n) | n > 0 | IDLE | `soldOutRefillToIdle` |
| T16 | Дурын төлөв | refill(n) | n <= 0 | Хэвээр | `nonPositiveRefillLeavesAllStatesUnchanged` |

### B.2. Тестийн зохиомж

Үндсэн 13 шилжилт бүрд тусдаа JUnit тест бичсэн.
Эхлэлийн хоёр шилжилтийг мөн тусдаа тестээр шалгасан.
Эдгээр 15 тест нь FSM загварын бүх сумыг хамарна.

Нэмэлт T16 тест нь refill(0) болон refill(-1)
үйлдлийг гурван төлөв тус бүрд шалгаж,
буцаах утга болон талбарууд өөрчлөгдөхгүй
байгааг баталгаажуулна.

### B.3. Тестийн бодит үр дүн

Нотолгоо: [results/mvn-test-B.txt](results/mvn-test-B.txt)

| Үзүүлэлт | Үр дүн |
|---|---:|
| Үндсэн шилжилтийн хамралт | 13/13 (100%) |
| Эхлэлийн шилжилт | 2/2 |
| Нэмэлт тест | 1 |
| Tests run | 16 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Maven exit code | 0 |

BUILD SUCCESS

### B.4. Юуг баталсан, юуг баталж чадаагүй вэ?

Бүх 16 тест амжилттай болсон нь сонгосон оролтуудад
FSM-ийн бүх үндсэн шилжилт, эхлэлийн төлөв,
буцаах утга болон бохины тоо хүлээгдсэн үр дүнтэй
таарч байгааг баталсан.

Гэвч шилжилтийн 100 хувийн хамралт нь бүх боломжит
үйлдлийн дараалал болон дотоод төлөвийн инвариантууд
үргэлж биелэхийг батлахгүй.

Иймээс дараагийн хэсэгт bounded model checker
ашиглан инвариантуудыг системтэйгээр шалгана.

## Хэсэг C — Мини bounded model checker

### C.1. Хайлтын алгоритм

ExplorerTest нь JUnit 5 тест бөгөөд insertCoin,
ejectCoin, turnCrank, refill(2) гэсэн дөрвөн
event-ийн боломжит бүх дарааллыг үүсгэнэ.

Эхний бохины тоог 0, 1, 3 гэж авч, хайлтын
гүнийг 0-ээс 5 хүртэл өсгөсөн.
Дараалал бүрийг шинэ GumballMachine
объект дээр ажиллуулсан.

Дарааллын кодыг дөрөвтийн тооллын зарчмаар
задалж event бүрийг сонгоно.
Дарааллын эцсийн төлөвт I1, I2, I3
инвариантуудыг тус тус шалгана.

Зөрчил илэрсэн ч хайлтыг зогсоохгүй.
Эхний зөрчлийг хадгалах бөгөөд гүнийг өсгөж
хайсан учраас энэ нь хамгийн богино сөрөг
жишээ болно.

| Гүн | Шалгасан дараалал |
|---:|---:|
| 0 | 3 |
| 1 | 12 |
| 2 | 48 |
| 3 | 192 |
| 4 | 768 |
| 5 | 3072 |
| Нийт | 4095 |

Нийт гүйцэтгэл:

3 * (1 + 4 + 16 + 64 + 256 + 1024) = 4095

### C.2. Алдаатай хувилбарын бодит үр дүн

Нотолгоо: [results/checker-bug.txt](results/checker-bug.txt)

```text
Checked sequences: 4095
Violating sequences: 196
Shortest counterexample: initial=1, depth=2, sequence=[insertCoin, turnCrank], invariants=[I3], state=SOLD_OUT, gumballs=0, hasCoin=true, dispensed=1
```

| Үзүүлэлт | Үр дүн |
|---|---:|
| Шалгасан дараалал | 4095 |
| Зөрчилтэй дараалал | 196 |
| Зөрчилгүй дараалал | 3899 |
| Хамгийн богино дарааллын гүн | 2 |
| Tests run | 1 |
| Failures | 1 |
| Errors | 0 |
| Skipped | 0 |
| Maven exit code | 1 |

BUILD FAILURE

### C.3. Хамгийн богино counterexample

Эхний бохь: 1

Дараалал: insertCoin -> turnCrank

| Алхам | Event | State | Gumballs | hasCoin | Dispensed |
|---:|---|---|---:|---|---:|
| 0 | constructor(1) | IDLE | 1 | false | 0 |
| 1 | insertCoin | READY | 1 | true | 0 |
| 2 | turnCrank | SOLD_OUT | 0 | true | 1 |

Зөрчигдсөн инвариант: I3

SOLD_OUT төлөвт hasCoin нь false байх ёстой.
Гэвч сүүлийн бохийг гаргасны дараа hasCoin
true хэвээр үлдсэн.

Гүн 0 болон 1-д зөрчил илрээгүй бөгөөд
гүн 2-т анхны зөрчил илэрсэн учраас
энэ нь хамгийн богино сөрөг жишээ юм.

### C.4. Хэсэг B яагаад алдааг илрүүлээгүй вэ?

Хэсэг B-ийн T10 буюу readyTurnCrankLastToSoldOut
тест нь яг энэ шилжилтийг хамарсан боловч
буцаах утга, SOLD_OUT төлөв, үлдэгдэл 0,
гаргасан бохь 1 гэсэн үзүүлэлтүүдийг шалгасан.

Эдгээр үзүүлэлт зөв байсан тул тест амжилттай
болсон. Харин hasCoin талбар false болсон
эсэхийг уг тест шалгаагүй.

T16 нэмэлт тест нь refill үйлдэл талбаруудыг
өөрчлөхгүй байгааг шалгасан боловч turnCrank
үйлдлийн дараах I3 инвариантыг шалгаагүй.

Иймээс алдааны шалтгаан нь шилжилтийн
хамралт дутуу байсанд биш, тестийн oracle
дотоод төлөвийн бүх нөхцөлийг шалгаагүйд оршино.
ExplorerTest бүх гурван инвариантыг шалгаснаар
энэ алдааг илрүүлсэн.

## Хэсэг D — Алдаа засах ба дахин баталгаажуулах

### D1. Засварын өмнөх регресс тест

Checker-ийн илрүүлсэн хамгийн богино дарааллыг
regressionLastGumballClearsCoin нэртэй
JUnit регресс тест болгож нэмсэн.

Эхний бохины тоо: 1.

Үйлдлийн дараалал: insertCoin -> turnCrank.

Регресс тест нь эхлэлийн төлөв, зоос оруулсны
дараах READY төлөв, бохь гаргасны дараах
SOLD_OUT төлөв болон hasCoin талбарыг шалгана.

Нотолгоо:
[results/mvn-test-regression-red.txt](results/mvn-test-regression-red.txt)

| Үзүүлэлт | Засварын өмнөх үр дүн |
|---|---:|
| Tests run | 17 |
| Failures | 1 |
| Errors | 0 |
| Skipped | 0 |
| Maven exit code | 1 |

BUILD FAILURE

Унасан тест: regressionLastGumballClearsCoin.

Assertion: I3: SOLD_OUT must not retain a coin.

Хүлээгдэж буй hasCoin утга: false.
Бодит hasCoin утга: true.

Энэ шатанд production кодыг өөрчлөөгүй.
Регресс тест нь засвар хийхээс өмнө
алдааг дахин үүсгэж байгааг баталгаажуулсан.

### D2. Алдааны шалтгаан ба засвар

GumballMachine.java файлын turnCrank методод
сүүлийн бохийг гаргах үед SOLD_OUT төлөвт
шилжихдээ hasCoin талбарыг false болгох
үйлдэл орхигдсон байсан.

Үүний улмаас I3 инвариант зөрчигдөж байв.

Засварын diff:

```diff
         if (gumballs > 0) {
             hasCoin = false;
             state = State.IDLE;
         } else {
+            hasCoin = false;
             state = State.SOLD_OUT;
         }
```

Зөвхөн нэг мөр нэмсэн бөгөөд бусад production
код, тест болон Maven тохиргоог өөрчлөөгүй.

### D3. Засварын дараах checker

Нотолгоо: [results/checker-clean.txt](results/checker-clean.txt)

```text
Checked sequences: 4095
Violating sequences: 0
Shortest counterexample: none
```

| Үзүүлэлт | Засварын өмнө | Засварын дараа |
|---|---:|---:|
| Шалгасан дараалал | 4095 | 4095 |
| Зөрчилтэй дараалал | 196 | 0 |
| Хамгийн богино counterexample | 2 алхам | Байхгүй |
| Tests run | 1 | 1 |
| Failures | 1 | 0 |
| Errors | 0 | 0 |
| Skipped | 0 | 0 |
| Maven exit code | 1 | 0 |

BUILD SUCCESS

### D4. Эцсийн тест ба регресс

Нотолгоо: [results/mvn-test-final.txt](results/mvn-test-final.txt)

| Тестийн төрөл | Тоо |
|---|---:|
| Үндсэн шилжилтийн тест | 13 |
| Эхлэлийн шилжилтийн тест | 2 |
| Нэмэлт refill тест | 1 |
| Регресс тест | 1 |
| ExplorerTest | 1 |
| Нийт | 18 |

| Үзүүлэлт | Эцсийн үр дүн |
|---|---:|
| Tests run | 18 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Maven exit code | 0 |

BUILD SUCCESS

regressionLastGumballClearsCoin тест нь
засварын өмнө унаж байсан бол засварын
дараа амжилттай болсон.

### D5. Гүн 5-д зөрчилгүй гэдэг нь бүрэн баталгаа мөн үү?

Үгүй, энэ үр дүн нь зөвхөн 0, 1, 3 гэсэн
эхлэлийн утга, дөрвөн event болон 0-5 гүнтэй
4095 дарааллын хүрээнд I1-I3 инвариант
зөрчөөгүйг батална.

Таваас олон үйлдэлтэй дараалал, бусад
эхлэлийн утга, refill-ийн өөр параметрүүд
болон шалгаагүй шинж чанаруудын хувьд
алдаа байхгүй гэсэн баталгаа болохгүй.

Иймээс bounded model checking нь тодорхой
хязгаарын доторх бүрэн хайлт болохоос
программ бүх нөхцөлд алдаагүй гэсэн
ерөнхий математик баталгаа биш юм.

## Нотолгооны файлуудын нэгдсэн хүснэгт

| Файл | Tests run | Failures | Үр дүн |
|---|---:|---:|---|
| [mvn-test-B.txt](results/mvn-test-B.txt) | 16 | 0 | BUILD SUCCESS |
| [checker-bug.txt](results/checker-bug.txt) | 1 | 1 | BUILD FAILURE |
| [mvn-test-regression-red.txt](results/mvn-test-regression-red.txt) | 17 | 1 | BUILD FAILURE |
| [checker-clean.txt](results/checker-clean.txt) | 1 | 0 | BUILD SUCCESS |
| [mvn-test-final.txt](results/mvn-test-final.txt) | 18 | 0 | BUILD SUCCESS |

## Дүгнэлт

Энэ лабораториор FSM загвараас системтэйгээр
тест гаргаж, үндсэн 13 шилжилтийн 100 хувийн
хамралтыг хангасан.

Загварт суурилсан тест нь event бүрийн
буцаах утга, очих төлөв болон өгөгдлийн
өөрчлөлтийг баталгаажуулдаг давуу талтай.

Гэвч бүх шилжилтийг хамарсан 16 тест
амжилттай болсон ч hasCoin талбарын
I3 инвариантын алдааг илрүүлээгүй.

Bounded model checker нь гүн 0-5 хүртэлх
4095 дарааллыг шалгаж, 196 зөрчилтэй
дараалал болон хамгийн богино хоёр
алхамтай сөрөг жишээг илрүүлсэн.

Уг сөрөг жишээг регресс тест болгон
нэмж, алдааг зассаны дараа бүх 18 тест
амжилттай болж, checker-ийн зөрчил 0 болсон.

Инвариант шалгалт нь олон дараалалд
системийн зөв төлөв хадгалагдаж байгаа
эсэхийг шалгадгаараа шилжилтийн тестийг
нөхөж өгдөг.

TLA+ нь системийн төлөв, шилжилт,
инвариант болон хугацааны шинж чанарыг
формаль байдлаар тодорхойлох боломжтой
бөгөөд TLC model checker ашиглан
энэ лабораторийн C хэсгийн санааг
илүү том төлөвийн загварт өргөжүүлдэг.

Иймээс загварт суурилсан тест болон
формаль баталгаажуулалтыг хослуулах
нь программын чанарыг сайжруулах боловч
хязгаарлагдмал хайлт дангаараа бүх
боломжит алдааг үгүйсгэхгүй.
