# Cvičení 4.1 – Dekompilační protokol

## 1. Analýza pěti konstrukcí Kotlinu

| Konstrukce | Co jsem napsal v Kotlinu | Generovaný člen | Odhad řádků Javy, které bych psal ručně |
|---|---|---|-----------------------------------------|
| data class Zapis | Datová třída se třemi vlastnostmi | getMesto(), getTeplota(), getPoznamka(), component1(), component2(), component3(), copy(), copy$default(), equals(), hashCode(), toString() | cca 50                                  |
| object Prevody | Objekt s konstantou a metodou pro převod teploty | Statické pole INSTANCE, privátní konstruktor a statický inicializátor | cca 15                                  |
| Extension funkce | fun Double.zaokrouhlenoNaDesetiny(): Double | Statická metoda zaokrouhlenoNaDesetiny(double $this$zaokrouhlenoNaDesetiny) v PitvaKt | cca 5                                   |
| Funkce jako parametr | fun prumer(zapisy: List<Zapis>, vyber: (Zapis) -> Double): Double | Statická metoda prumer(List, Function1), která volá Function1.invoke() | cca 20                                  |
| Suspend funkce | suspend fun nactiPoZdrzeni(zapisy: List<Zapis>): List<Zapis> | Metoda s parametrem Continuation, návratovým typem Object a stavovým automatem | cca 20                                  |

## 2. Odpovědi

### 1. Kolik metod má dekompilovaná třída Zapis a které z nich nemají ve zdrojovém kódu Kotlinu ani náznak?

Třída Zapis obsahuje 11 metod, pokud počítáme také pomocnou metodu copy$default(), ale nepočítáme konstruktory. Tři gettery odpovídají vlastnostem deklarovaným v Kotlinu, zatímco metody component1(), component2(), component3(), copy(), equals(), hashCode() a toString() generuje konstrukce data class. Pomocná metoda copy$default() zajišťuje podporu výchozích argumentů při volání copy().

### 2. Proč má Zapis v dekompilované podobě konstruktor navíc?

Konstruktor navíc souvisí s výchozí hodnotou parametru poznamka: String = "". Kotlin umožňuje vytvořit objekt bez zadání tohoto argumentu, ale JVM tuto jazykovou vlastnost přímo nepodporuje. Kompilátor proto vytváří pomocný konstruktor s parametry navíc, včetně masky určující, které argumenty mají použít výchozí hodnoty.

### 3. Jaký je první parametr metody zaokrouhlenoNaDesetiny a co z toho plyne pro polymorfismus?

Prvním parametrem statické metody je hodnota typu double, nad kterou extension funkci voláme. Kotlin ji zpřístupňuje jako příjemce funkce, ale při překladu ji předává jako běžný parametr statické metody. Proto nejde o virtuální metodu třídy Double a nelze ji přepisovat pomocí běžného polymorfismu.

### 4. Jaký typ má druhý parametr funkce prumer a co to prozrazuje o reprezentaci funkce na JVM?

Druhý parametr má typ kotlin.jvm.functions.Function1. Toto rozhraní reprezentuje funkci, která přijímá jeden argument a vrací výsledek. Kompilátor vyvolává předanou funkci prostřednictvím metody invoke(), což ukazuje, že funkce se na JVM může reprezentovat jako objekt implementující funkční rozhraní.

### 5. Co se stalo s návratovým typem funkce nactiPoZdrzeni a proč se v ní objevil switch?

Původní návratový typ List<Zapis> se při překladu suspend funkce změní na Object a přibude parametr Continuation. Kompilátor vytváří stavový automat, který umožňuje funkci pozastavit a později pokračovat. Pole label spolu s instrukcí TABLESWITCH určuje, ve které fázi se má provádění obnovit.