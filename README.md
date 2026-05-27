# Домашка по типам и рантайму Java

Тут четыре задания: boxing/unboxing, контракты equals/hashCode/toString,
бесконечный цикл через переполнение int и численный интеграл.

Весь код в папке `src`, скомпилированные классы кладу в `out`.

## Как запустить

Нужен установленный JDK (я собирал на 17). Из корня репозитория:

```
javac -d out src/*.java
```

Дальше каждое задание — свой main-класс. Где есть assert, запускаю с `-ea`,
иначе проверки молча не сработают.

```
java -ea -cp out BoxingCost
java -cp out BoxingBenchmark
java -ea -cp out UserDemo
java -ea -cp out Homework
java -cp out FunInfinity
```

`FunInfinity` зависнет специально (см. задание 3), останавливать через Ctrl+C.

## 1. Boxing cost

`BoxingCost` — три метода:

- `sumWithBoxing(Integer[])` — суммирует, но перед сложением сам проверяет
  элемент на null и кидает `IllegalArgumentException`. Если бы не проверял,
  то на `sum += values[i]` сработал бы unboxing и упало бы NPE — а по заданию
  null надо ловить явно.
- `sumWithoutBoxing(int[])` — то же, но по примитивам, тут null в принципе
  невозможен.
- `toIntArray(Integer[])` — переводит `Integer[]` в `int[]`, тоже с явной
  проверкой на null.

В `main` проверяю, что после конвертации суммы по обоим методам совпадают,
и что оба «опасных» метода кидают `IllegalArgumentException` на массиве с null.

Вывод `java -ea -cp out BoxingCost`:

```
sumWithBoxing    = 45
sumWithoutBoxing = 45
суммы совпадают: true
toIntArray бросил IllegalArgumentException: null element at index 2
sumWithBoxing бросил IllegalArgumentException: null element at index 2
```

Замер времени вынес в отдельный класс `BoxingBenchmark`. Беру 5 млн чисел,
делаю один прогон на прогрев (его не учитываю), потом гоняю каждое
суммирование по 20 раз и сравниваю. Числа в массиве разные, не `i % 100`, —
иначе все маленькие `Integer` берутся из кэша и разницы почти не видно.

Один из прогонов `java -cp out BoxingBenchmark`:

```
элементов: 5000000, прогонов: 20
с boxing:   sum=12499997500000, time=151.75 ms
без boxing: sum=12499997500000, time=57.90 ms
```

Boxing-версия стабильно медленнее раза в 2.5-3. Причина: `Integer[]` это массив
ссылок на разбросанные по куче объекты, на каждом элементе идёт разыменование
и unboxing, плюс кэш процессора мажет. `int[]` лежит подряд и читается потоком.
Точность тут не важна, цифры от запуска к запуску гуляют, но порядок такой.

## 2. Object: equals / hashCode / toString

Класс `User` — `final`, поля `final`, после создания не меняется.

Инварианты, которые я выбрал:

- `email` — **не null**, не пустой и не из одних пробелов, и должен содержать
  `@`. Проверка простая, полноценный разбор адреса тут не нужен.
- `age` — не отрицательный.
- `id` — любой long, отдельно не проверяю.

Если инвариант нарушен, конструктор кидает своё `InvalidFieldException`
(наследник `RuntimeException`, есть конструкторы `(String)` и `(String, Throwable)`).

Ещё сделал статический `parse(String, String, String)`: парсит id и age из строк,
и если `Long.parseLong`/`Integer.parseInt` упадут с `NumberFormatException`,
я ловлю и пробрасываю дальше как `InvalidFieldException`, передавая исходное
исключение в cause — чтобы первопричина не терялась.

`equals` сравнивает по всем полям (id, email, age), `hashCode` собран через
`Objects.hash` по тем же полям, так что контракт согласован. `toString` отдаёт
`User{id=..., email='...', age=...}`.

Вывод `java -ea -cp out UserDemo`:

```
User{id=1, email='anna@mail.com', age=20}
u1.equals(u1)          = true
u1.equals(null)        = false
u1.equals(new Object) = false
u1.equals(u2)          = true
u1.equals(u3)          = false
hashCode у u1 и u2 равны: true
toString содержит id=: true
поймали на email: плохой email: null
поймали при parse: не получилось распарсить id или age
причина (cause): java.lang.NumberFormatException: For input string: "not_a_number"
```

Видно, что `equals(null)` и `equals(new Object())` дают false, одинаковые
пользователи равны и hashCode у них совпадает, а на битых данных вылетает
`InvalidFieldException` (во втором случае с сохранённой причиной).

## 3. Бесконечный цикл

Класс `FunInfinity`. Условие я поменял на `i <= Integer.MAX_VALUE`, тело цикла
пустое, никаких break/return/while(true).

Почему бесконечный: `i` это `int`, а больше `Integer.MAX_VALUE` int быть не может
в принципе. Значит условие `i <= Integer.MAX_VALUE` всегда истинно. Когда `i`
доходит до `Integer.MAX_VALUE` и выполняется `i++`, происходит переполнение и
`i` становится `Integer.MIN_VALUE` (то есть -2147483648), и всё начинается заново.
Выхода из цикла нет никогда.

Чтобы это показать, я добавил печать до цикла и после него (добавлять код до и
после цикла правила разрешают). Строка после цикла не выполнится никогда.

Запускал через таймаут, чтоб не висло вечно: `timeout 5 java -cp out FunInfinity`.

```
цикл пошёл
```

После этого программа просто висит и через 5 секунд её убивает таймаут
(код возврата 124). Строки «эта строка никогда не выполнится» в выводе нет —
значит из цикла мы так и не вышли.

Воспроизвести: `java -cp out FunInfinity` и остановить Ctrl+C.

## 4. Интегралы

Класс `Homework`, метод `calcIntegral(a, b, function, delta)`. Считаю методом
прямоугольников по левым точкам: иду от `a` с шагом `delta`, на каждом шаге беру
`function.applyAsDouble(x)`, умножаю на ширину шага и складываю.

Проверки входа:

- `delta <= 0` → `IllegalArgumentException`;
- `a > b` → `IllegalArgumentException`;
- если `(b - a)` не делится на `delta` ровно, последний шаг укорачиваю до `b - x`,
  чтобы не выскочить за `b`.

В `main` гоняю на нескольких функциях, double сравниваю с допуском (через
`Math.abs(...) < eps`), потому что в лоб double сравнивать нельзя.

Вывод `java -ea -cp out Homework`:

```
2.899999999999998
интеграл x на [0,1] (~0.5): 0.4999500000000541
интеграл sin на [0,pi] (~2): 1.999999997991902
интеграл 2x на [1,2] (~3): 2.9990000000003305
delta<=0: delta должна быть > 0
a>b: a должно быть <= b
```

Первая строка — пример из задания, интеграл 2x на [1,2] с шагом 0.1. Точное
значение 3, метод левых прямоугольников немного недобирает (2.9), с меньшим шагом
результат ближе к точному. Дальше проверки на x, sin и снова 2x с мелким шагом —
все попадают в нужное значение с допуском. В конце видно, что на `delta<=0` и `a>b`
метод кидает `IllegalArgumentException`.
