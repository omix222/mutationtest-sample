# ミューテーションテスト（変異テスト）ガイド

## 目次
1. [ミューテーションテストとは](#1-ミューテーションテストとは)
2. [なぜ必要か − コードカバレッジの限界](#2-なぜ必要か)
3. [PITestのミューテーター一覧](#3-pitestのミューテーター一覧)
4. [実行方法](#4-実行方法)
5. [レポートの読み方](#5-レポートの読み方)
6. [弱いテスト vs 強いテスト](#6-弱いテスト-vs-強いテスト)
7. [ベストプラクティスとアンチパターン](#7-ベストプラクティスとアンチパターン)

---

## 1. ミューテーションテストとは

ミューテーションテスト（変異テスト）は、**テストの品質**を評価する手法です。

### 基本的な考え方

1. プロダクションコードに小さな変更（**ミューテーション / 変異**）を自動的に加える
2. 変異されたコード（**ミュータント**）に対してテストスイートを実行する
3. テストが失敗すれば、そのミュータントは「**殺された (killed)**」
4. テストが通過すれば、そのミュータントは「**生き残った (survived)**」

```
ミュータントが殺された → テストがその変異を検出できた → テストの品質が高い
ミュータントが生き残った → テストがその変異を検出できなかった → テストの品質に問題あり
```

### ミューテーションスコア

```
ミューテーションスコア = 殺されたミュータント数 / 生成された総ミュータント数 × 100%
```

スコアが高いほど、テストの品質が高いことを意味します。

---

## 2. なぜ必要か

### コードカバレッジ100%でもバグが漏れる例

以下のコードを考えます。

```java
public int calculateShippingFee(double totalPrice) {
    if (totalPrice >= 5000) {
        return 0;
    } else if (totalPrice >= 3000) {
        return 300;
    }
    return 500;
}
```

以下のテストはコードカバレッジ100%を達成しますが、品質が低いです。

```java
@Test
void testShipping() {
    assertEquals(0, calculator.calculateShippingFee(10000));    // >= 5000
    assertEquals(300, calculator.calculateShippingFee(4000));   // >= 3000
    assertEquals(500, calculator.calculateShippingFee(1000));   // else
}
```

**問題**: `>= 5000` が `> 5000` に変異しても、テストは通過します。
なぜなら10000を使っているため、境界値（5000ちょうど）の挙動を検証していないからです。

**改善版**:

```java
@Test
void freeShippingAtExactly5000() {
    assertEquals(0, calculator.calculateShippingFee(5000));   // 境界値
}

@Test
void notFreeAt4999() {
    assertEquals(300, calculator.calculateShippingFee(4999));  // 境界値の直下
}
```

このように、ミューテーションテストは **行カバレッジでは見つからないテストの弱点** を発見できます。

---

## 3. PITestのミューテーター一覧

PITestがデフォルト（`DEFAULTS`グループ）で使用する主要なミューテーターです。

### 3.1 Conditionals Boundary Mutator（条件境界変異）

関係演算子の境界を変更します。

| 元のコード | 変異後 |
|-----------|--------|
| `<`       | `<=`   |
| `<=`      | `<`    |
| `>`       | `>=`   |
| `>=`      | `>`    |

**例**: `if (value < 0)` → `if (value <= 0)`

### 3.2 Negate Conditionals Mutator（条件否定変異）

条件式を否定します。

| 元のコード | 変異後 |
|-----------|--------|
| `==`      | `!=`   |
| `!=`      | `==`   |
| `<`       | `>=`   |
| `>=`      | `<`    |
| `>`       | `<=`   |
| `<=`      | `>`    |

**例**: `if (b == 0)` → `if (b != 0)`

### 3.3 Math Mutator（算術演算変異）

算術演算子を置き換えます。

| 元のコード | 変異後 |
|-----------|--------|
| `+`       | `-`    |
| `-`       | `+`    |
| `*`       | `/`    |
| `/`       | `*`    |
| `%`       | `*`    |

**例**: `return a + b;` → `return a - b;`

### 3.4 Increments Mutator（インクリメント変異）

インクリメント/デクリメントを反転します。

| 元のコード | 変異後 |
|-----------|--------|
| `++`      | `--`   |
| `--`      | `++`   |

**例**: `i++` → `i--`

### 3.5 Invert Negatives Mutator（符号反転変異）

数値の符号を反転します。

| 元のコード | 変異後 |
|-----------|--------|
| `-value`  | `value`|

**例**: `return -value;` → `return value;`

### 3.6 Empty Returns Mutator（空返り値変異）

メソッドの返り値を空/デフォルト値に置き換えます。

| 返り値の型 | 変異後の値 |
|-----------|-----------|
| `String`  | `""`      |
| `List`    | `Collections.emptyList()` |
| `Optional`| `Optional.empty()` |

### 3.7 False/True Returns Mutator（真偽値返り値変異）

boolean の返り値を反転します。

| 元のコード | 変異後 |
|-----------|--------|
| `return true;`  | `return false;` |
| `return false;` | `return true;`  |

---

## 4. 実行方法

### 前提条件

- Java 17 以上
- Maven 3.6 以上

### テストの実行

```bash
# 通常のテスト実行
mvn clean test

# ミューテーションテスト実行
mvn org.pitest:pitest-maven:mutationCoverage

# レポートの確認（macOS）
open target/pit-reports/index.html

# レポートの確認（Linux）
xdg-open target/pit-reports/index.html

# レポートの確認（Windows）
start target/pit-reports/index.html
```

### よく使うオプション

```bash
# 特定のクラスのみ対象にする
mvn org.pitest:pitest-maven:mutationCoverage \
  -DtargetClasses="com.example.mutation.Calculator"

# 特定のテストのみ使用する
mvn org.pitest:pitest-maven:mutationCoverage \
  -DtargetTests="com.example.mutation.CalculatorTest"

# スレッド数を指定して高速化
mvn org.pitest:pitest-maven:mutationCoverage \
  -Dthreads=4

# 追加のミューテーターを有効にする
mvn org.pitest:pitest-maven:mutationCoverage \
  -Dmutators="STRONGER"
```

### pom.xml の設定（本プロジェクト）

```xml
<plugin>
    <groupId>org.pitest</groupId>
    <artifactId>pitest-maven</artifactId>
    <version>1.15.8</version>
    <dependencies>
        <dependency>
            <groupId>org.pitest</groupId>
            <artifactId>pitest-junit5-plugin</artifactId>
            <version>1.2.1</version>
        </dependency>
    </dependencies>
    <configuration>
        <targetClasses>
            <param>com.example.mutation.*</param>
        </targetClasses>
        <targetTests>
            <param>com.example.mutation.*</param>
        </targetTests>
        <mutators>
            <mutator>DEFAULTS</mutator>
        </mutators>
        <outputFormats>
            <outputFormat>HTML</outputFormat>
            <outputFormat>XML</outputFormat>
        </outputFormats>
        <timestampedReports>false</timestampedReports>
    </configuration>
</plugin>
```

---

## 5. レポートの読み方

PITestはHTMLレポートを `target/pit-reports/` に生成します。

### レポートの構成

```
target/pit-reports/
├── index.html                    # 全体サマリー
└── com.example.mutation/
    ├── index.html                # パッケージレベルのサマリー
    ├── Calculator.java.html      # クラスレベルの詳細
    ├── PriceCalculator.java.html
    ├── PasswordValidator.java.html
    └── FizzBuzz.java.html
```

### 色の意味

| 色 | 行の背景 | 意味 |
|----|---------|------|
| 🟢 緑 | ライトグリーン | ミュータントが殺された（テストが変異を検出した） |
| 🔴 赤 | ライトピンク | ミュータントが生き残った（テストが変異を検出できなかった） |
| ⬜ なし | 白 | ミューテーションの対象外の行 |

### 各行の詳細

コードの各行をクリックすると、その行に対して生成されたミューテーションの詳細が表示されます。

```
1. negated conditional → KILLED   ← テストが条件否定を検出した
2. replaced return value → SURVIVED ← テストが返り値変異を検出できなかった
```

### 指標の読み方

- **Line Coverage**: 行カバレッジ（従来のカバレッジ）
- **Mutation Coverage**: ミューテーションカバレッジ（殺されたミュータントの割合）
- **Test Strength**: テスト強度（カバーされた行のミュータントのうち殺された割合）

---

## 6. 弱いテスト vs 強いテスト

本プロジェクトの `PriceCalculator` には、意図的に2種類のテストを用意しています。

### 弱いテスト（PriceCalculatorWeakTest）

```java
// 弱い: 具体的な割引率を検証していない
double rate = calculator.getDiscountRate("gold");
assertTrue(rate > 0);  // 0.20 であることを検証すべき
```

**問題点**:
- `assertTrue(rate > 0)` は `0.20` が `0.10` に変異しても通過する
- 具体的な計算結果を検証していない
- 境界値をテストしていない

### 強いテスト（PriceCalculatorStrongTest）

```java
// 強い: 具体的な割引率を検証
assertEquals(0.20, calculator.getDiscountRate("gold"));
assertEquals(0.10, calculator.getDiscountRate("silver"));
assertEquals(0.05, calculator.getDiscountRate("bronze"));
```

**改善ポイント**:
- 具体的な期待値で assert する
- すべての分岐パターンを網羅する
- 境界値（5000, 4999, 3000, 2999）を明示的にテストする

### 比較実験の方法

弱いテストのみでミューテーションテストを実行してみましょう。

```bash
mvn org.pitest:pitest-maven:mutationCoverage \
  -DtargetClasses="com.example.mutation.PriceCalculator" \
  -DtargetTests="com.example.mutation.PriceCalculatorWeakTest"
```

次に、強いテストで実行します。

```bash
mvn org.pitest:pitest-maven:mutationCoverage \
  -DtargetClasses="com.example.mutation.PriceCalculator" \
  -DtargetTests="com.example.mutation.PriceCalculatorStrongTest"
```

生き残るミュータントの数が大きく異なることを確認できます。

---

## 7. ベストプラクティスとアンチパターン

### ベストプラクティス

#### 1. 境界値をテストする
```java
// Good: 境界値を明示的にテスト
assertEquals(0, calculator.calculateShippingFee(5000));    // 境界上
assertEquals(300, calculator.calculateShippingFee(4999));   // 境界直下
```

#### 2. 具体的な値で検証する
```java
// Good: 具体的な期待値
assertEquals(900.0, calculator.applyDiscount(1000, 0.10), 0.01);

// Bad: 曖昧な検証
assertTrue(calculator.applyDiscount(1000, 0.10) < 1000);
```

#### 3. すべての分岐パターンを網羅する
```java
// Good: 全ケースを個別に検証
assertEquals(0.20, calculator.getDiscountRate("gold"));
assertEquals(0.10, calculator.getDiscountRate("silver"));
assertEquals(0.05, calculator.getDiscountRate("bronze"));
assertEquals(0.0, calculator.getDiscountRate("regular"));
assertEquals(0.0, calculator.getDiscountRate(null));
```

#### 4. 例外の発生と非発生の両方をテストする
```java
// 例外が発生するケース
assertThrows(ArithmeticException.class, () -> calculator.divide(6, 0));

// 例外が発生しないケース
assertDoesNotThrow(() -> calculator.divide(6, 1));
```

#### 5. 等しい場合の挙動を確認する
```java
// a > b が a >= b に変異した場合を検出するために
// a == b のケースをテストする
assertEquals(3, calculator.max(3, 3));
```

### アンチパターン

#### 1. assertNotNull だけのテスト
```java
// Bad: 値の正しさを検証していない
assertNotNull(calculator.getDiscountRate("gold"));
```

#### 2. 境界から遠い値だけのテスト
```java
// Bad: 5000の境界をテストしていない
assertEquals(0, calculator.calculateShippingFee(10000));
```

#### 3. 副作用のみのテスト
```java
// Bad: 呼び出しが成功することだけ確認している
calculator.applyDiscount(1000, 0.1);
// 戻り値を検証していない
```

#### 4. 一つの大きなテストメソッド
```java
// Bad: 何が失敗したか分かりにくい
@Test
void testEverything() {
    assertEquals(5, calculator.add(2, 3));
    assertEquals(-1, calculator.subtract(2, 3));
    assertEquals(6, calculator.multiply(2, 3));
    // ... 数十行のアサーション
}
```

### ミューテーションスコアの目標値

| レベル | スコア | 説明 |
|--------|--------|------|
| 最低限 | 60%以上 | 基本的なテストが存在 |
| 推奨 | 80%以上 | ビジネスロジックが十分テストされている |
| 理想 | 90%以上 | 高品質なテストスイート |

> **注意**: 100%を目指す必要はありません。等価ミュータント（意味的に同じ変異）は殺せない場合があり、
> それを無理に殺そうとすると脆いテストが増えます。

### 等価ミュータント（Equivalent Mutant）

等価ミュータントとは、変異後のコードが元のコードと意味的に同じ振る舞いをするミュータントです。
これはテストでは殺せません。

```java
// 元のコード
int i = 0;
while (i < 10) {
    // ...
    i++;
}

// 等価ミュータント（振る舞いは同じ）
int i = 0;
while (i != 10) {
    // ...
    i++;
}
```

等価ミュータントはミューテーションスコアの上限を下げますが、これは正常です。

---

## 参考リンク

- [PITest 公式サイト](https://pitest.org/)
- [PITest Maven Quick Start](https://pitest.org/quickstart/maven/)
- [PITest Mutators](https://pitest.org/quickstart/mutators/)
- [JUnit 5 ユーザーガイド](https://junit.org/junit5/docs/current/user-guide/)
