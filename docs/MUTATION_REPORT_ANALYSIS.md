# ミューテーションテスト レポート分析メモ

## 第1回 実行結果（4クラス）

PITest 実行結果: **127 mutations generated, 120 killed (94%)**

## 生き残ったミュータント 7件の分析

### 1. `Calculator.absolute()` 37行目 — 等価ミュータント

```java
if (value < 0) {  // → 「value <= 0」に変異
```

`value == 0` のとき、`-0` も `0` も同じ値。変異前後で振る舞いが同一のため、どんなテストを書いても殺せない。

**対処: 不要（等価ミュータント）**

---

### 2. `Calculator.max()` 48行目 — 等価ミュータント

```java
if (a > b) {  // → 「a >= b」に変異
```

`a == b` のとき、`return a` でも `return b` でも返る値は同じ。

**対処: 不要（等価ミュータント）**

---

### 3-4. `Calculator.factorial()` 70行目 — 等価ミュータント (2件)

```java
if (n <= 1) {  // → 「n < 1」に変異（境界変異）
               // → 条件自体を false に置換（条件削除変異）
```

`n == 1` で条件が変わっても、ループが `i = 2; i <= 1` で0回実行され `result = 1` が返る。結果が同じ。

**対処: 不要（等価ミュータント）**

---

### 5-6. `FizzBuzz.countFizzBuzz()` 72行目 — 短絡評価の問題 (2件)

```java
if (from <= 0 || to <= 0) {  // 「to <= 0」部分が変異対象
```

- `to <= 0` → `to < 0` に変異（境界変異）
- `to <= 0` の条件を削除（条件削除変異）

テストで `countFizzBuzz(1, 0)` を呼んでいるが、`from > to` チェック（75行目）に先に引っかかるため `to <= 0` の分岐を単独で検証できていない。`||` の短絡評価で `from <= 0` が先に評価される問題もあり、等価ミュータントに近い。

**対処: テスト追加で殺せる可能性あり**（ただし実質的には等価に近い）

---

### 7. `PriceCalculator.applyDiscount()` 41行目 — 境界値テスト不足

```java
if (price < 0) {  // → 「price <= 0」に変異
```

`price = 0.0` のとき、例外を投げても投げなくても `0 * (1.0 - discountRate) = 0.0`。テストで `price = 0.0` の正常系を検証していないため生き残る。

**対処: テスト追加**

```java
@Test
@DisplayName("価格0は正常に処理される（例外なし）")
void zeroPriceReturnsZero() {
    assertEquals(0.0, calculator.applyDiscount(0.0, 0.10), 0.01);
}
```

---

## まとめ

| #   | クラス.メソッド               | 行  | 種類             | 対処                         |
| --- | ----------------------------- | --- | ---------------- | ---------------------------- |
| 1   | Calculator.absolute           | 37  | 等価ミュータント | 不要                         |
| 2   | Calculator.max                | 48  | 等価ミュータント | 不要                         |
| 3-4 | Calculator.factorial          | 70  | 等価ミュータント | 不要                         |
| 5-6 | FizzBuzz.countFizzBuzz        | 72  | 短絡評価の問題   | テスト追加で殺せる可能性あり |
| 7   | PriceCalculator.applyDiscount | 41  | 境界値テスト不足 | `price=0.0` のテスト追加     |

## 第1回の所見

- 7件中 5件が等価ミュータント（変異後も振る舞いが同一で殺せない）
- 実質的に改善可能なのは 1〜2件のみ
- 94% は十分に高いスコアであり、100% を無理に目指す必要はない

---
---

## 第2回 実行結果（7クラス — BookingSystem, BankAccount, DateRangeChecker を追加）

PITest 実行結果: **227 mutations generated, 219 killed (96%)**

実行日: 2026-02-11

### 全体サマリー

| 指標                   | 第1回（4クラス） | 第2回（7クラス） | 差分 |
| ---------------------- | ---------------- | ---------------- | ---- |
| 生成ミュータント数     | 127              | 227              | +100 |
| 殺されたミュータント数 | 120              | 219              | +99  |
| 生き残り数             | 7                | 8                | +1   |
| ミューテーションスコア | 94%              | **96%**          | +2pt |
| 行カバレッジ           | —                | 230/230 (100%)   | —    |
| テスト数               | —                | 219              | —    |

新規 100 ミュータント中 99 を殺し、全体スコアが 94% → 96% に向上した。

### クラス別スコア

| クラス            | ミュータント数 | 殺された | 生き残り | スコア   | 区分     |
| ----------------- | -------------- | -------- | -------- | -------- | -------- |
| PasswordValidator | 42             | 42       | 0        | **100%** | 既存     |
| BankAccount       | 39             | 39       | 0        | **100%** | **新規** |
| DateRangeChecker  | 30             | 30       | 0        | **100%** | **新規** |
| BookingSystem     | 31             | 30       | 1        | **96%**  | **新規** |
| PriceCalculator   | 22             | 21       | 1        | **95%**  | 既存     |
| FizzBuzz          | 31             | 29       | 2        | **93%**  | 既存     |
| Calculator        | 32             | 28       | 4        | **87%**  | 既存     |

### ミューテーター別スコア

| ミューテーター                 | 生成数 | 殺された | スコア   |
| ------------------------------ | ------ | -------- | -------- |
| RemoveConditional (EQUAL_ELSE) | 44     | 44       | **100%** |
| NullReturns                    | 26     | 26       | **100%** |
| PrimitiveReturns               | 23     | 23       | **100%** |
| BooleanTrueReturns             | 12     | 12       | **100%** |
| EmptyObjectReturns             | 7      | 7        | **100%** |
| Increments                     | 6      | 6        | **100%** |
| BooleanFalseReturns            | 5      | 5        | **100%** |
| InvertNegs                     | 1      | 1        | **100%** |
| VoidMethodCalls                | 1      | 1        | **100%** |
| Math                           | 24     | 23       | 96%      |
| RemoveConditional (ORDER_ELSE) | 39     | 37       | 95%      |
| ConditionalsBoundary           | 39     | 34       | 87%      |

---

### 新たに生き残ったミュータント（+1件）

第1回の 7件に加えて、新規に 1件が生き残った。

#### 生存 #8: BookingSystem.book() 53行目 — 算術変異（インクリメント）

```java
String bookingId = "BK-" + nextId++;  // → nextId-- に変異
```

**変異内容**: 後置 `++` → `--`（MathMutator）

**生存理由**: テストでは予約 ID を `startsWith("BK-")` と ID 間の一意性でのみ検証しており、具体的な連番値（`"BK-1"`, `"BK-2"` など）を確認していない。`nextId--` でも `"BK-1"`, `"BK-0"`, `"BK--1"` と一意な ID は生成されるため、テストが通ってしまう。

**分類**: テスト不足

**改善案**:
```java
@Test
@DisplayName("予約IDが連番で増加する")
void bookingIdsAreSequential() {
    BookingResult first = system.book("田中", 1, true, false);
    BookingResult second = system.book("鈴木", 1, true, false);
    assertEquals("BK-1", first.bookingId());
    assertEquals("BK-2", second.bookingId());
}
```

---

### 生き残り全 8件の分類（最新）

| #   | クラス.メソッド               | 行  | 変異種別             | 分類             | 対処                     |
| --- | ----------------------------- | --- | -------------------- | ---------------- | ------------------------ |
| 1   | Calculator.absolute           | 37  | ConditionalsBoundary | 等価ミュータント | 不要（`-0 == 0`）        |
| 2   | Calculator.max                | 48  | ConditionalsBoundary | 等価ミュータント | 不要（`a == b` で同値）  |
| 3   | Calculator.factorial          | 70  | ConditionalsBoundary | 等価ミュータント | 不要（ループ0回実行）    |
| 4   | Calculator.factorial          | 70  | RemoveConditional    | 等価ミュータント | 不要（同上）             |
| 5   | FizzBuzz.countFizzBuzz        | 72  | ConditionalsBoundary | テスト不足       | `from=0` のテスト追加    |
| 6   | FizzBuzz.countFizzBuzz        | 72  | RemoveConditional    | テスト不足       | `to=0` のテスト追加      |
| 7   | PriceCalculator.applyDiscount | 41  | ConditionalsBoundary | テスト不足       | `price=0.0` のテスト追加 |
| 8   | BookingSystem.book            | 53  | Math (++)            | テスト不足       | ID 連番の検証追加        |

| 分類             | 件数 | 改善可否               |
| ---------------- | ---- | ---------------------- |
| 等価ミュータント | 4件  | 殺せない（原理的限界） |
| テスト不足       | 4件  | テスト追加で殺せる     |

テスト不足 4件を改善した場合の理論的最大スコア: **223/227 ≒ 98.2%**

---

### 新規クラスで実証できたミューテーションパターン

既存 4 クラスでは十分にカバーできていなかったパターンを、新規 3 クラスで補完した。

| パターン                   | クラス           | 具体例                                                       | 結果 |
| -------------------------- | ---------------- | ------------------------------------------------------------ | ---- |
| 論理演算子変異 `&&`→`\|\|` | BookingSystem    | `!isMember && isPeakSeason` — 4組合せ全テスト                | 全殺 |
| void 呼出削除変異          | BankAccount      | `history.add(...)` — 履歴の件数・内容を検証                  | 全殺 |
| コレクション操作変異       | BookingSystem    | `bookings.put()` / `getActiveBookings()` フィルタ            | 全殺 |
| 状態遷移変異               | BookingSystem    | CONFIRMED → CANCELLED の前後検証                             | 全殺 |
| 複合代入変異 `+=`, `-=`    | BankAccount      | `balance += amount` — 入出金後の残高を厳密検証               | 全殺 |
| enum 返り値変異            | DateRangeChecker | `PeriodCategory` 4区分の全境界値テスト                       | 全殺 |
| 否定条件のネスト           | DateRangeChecker | `!(end1.isBefore(start2) \|\| ...)` — 接触・隣接・離間を網羅 | 全殺 |
| 複雑な境界条件の組合せ     | DateRangeChecker | `categorizePeriod()` — 0,1,3,4,7,8,14,15 の8境界値           | 全殺 |

### テスト設計で効果的だったポイント

1. **副作用の検証**: `deposit()` の後に `getTransactionHistory()` で履歴記録を検証した。void 呼出削除変異（`history.add()` が消える）を確実に検出できる
2. **状態の前後比較**: `cancel()` の前後で `getAvailableCapacity()` と `findBooking().status()` の両方を検証し、状態変更と副作用の両方を捉えた
3. **全境界値の網羅**: `categorizePeriod()` では各区分の上限と次の区分の下限を対にしてテスト（3→SHORT, 4→MEDIUM のように）。1つでも欠けると境界変異が生き残る
4. **AND/OR 全組合せテスト**: `isMember × isPeakSeason` の 4 パターン（TT, TF, FT, FF）を個別にテスト。`&&`→`||` 変異を確実に検出する最も効果的な方法

### 第2回の所見

- 新規 3 クラスで 100 ミュータントを追加し、99 を殺して全体スコアを 94% → 96% に向上
- BankAccount と DateRangeChecker は **100%** を達成 — void 呼出削除・enum 返り値・複合境界条件の変異を網羅的に検出
- BookingSystem の唯一の生き残り（`nextId++`）は ID の具体値を検証すれば殺せる軽微なテスト不足
- ConditionalsBoundary が依然として最も殺しにくいミューテーター（87%）であり、等価ミュータントの大半がこのカテゴリ
- 等価ミュータント 4件を除いた実質スコアは **219/223 ≒ 98.2%**
