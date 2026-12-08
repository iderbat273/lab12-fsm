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

