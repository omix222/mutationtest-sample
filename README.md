# Mutation Testing Sample（ミューテーションテスト学習サンプル）

[PITest](https://pitest.org/) を使ったミューテーションテスト（変異テスト）を体験的に学ぶための Java サンプルプロジェクトです。

## ミューテーションテストとは

プロダクションコードに小さな変更（変異）を自動的に加え、テストがその変異を検出できるかを評価する手法です。
コードカバレッジ 100% でも検出できないテストの弱点を発見できます。

```
ミュータントが殺された（テスト失敗） → テストの品質が高い
ミュータントが生き残った（テスト成功） → テストに改善の余地あり
```

ミューテーションテストの目的
	•	目的の中心は「テストコードの有効性（十分さ）」を測ることです。
	•	その結果として、「どんなテストケースが足りていないか（抜けているか）」が分かる、という位置づけになります。
つまり、
	•	「テスト対象のコードに、意図的に小さなバグ（ミュータント）を埋め込む」
	•	「それを既存のテストがちゃんと失敗させられるかを見る」
	•	「失敗させられない＝その種類のバグを検知できないテストになっている」
という流れで、「テストケースが足りているか」「テストが本当にバグを見つける力を持っているか」をチェックする手法です。
あなたの言葉に対応させると
		既存のテストコードに対してテストケースが足りているかどうかを確認する
	•	✔ 方向性としては正しいです。
	•	ただしもう一歩踏み込むと、「テストが、現実的なバグをどれだけ検出できるか（検出能力・有効性）を測る」手法、と言うとより正確です。
テストケースの不足を見つけることは、その検出能力を評価した結果として「浮き上がってくる副産物」のような位置づけになります。

## 前提条件

- Java 17 以上
- Maven 3.6 以上

## クイックスタート

```bash
# テスト実行
mvn clean test

# ミューテーションテスト実行
mvn org.pitest:pitest-maven:mutationCoverage

# レポート確認
open target/pit-reports/index.html
```

## プロジェクト構成

```
src/main/java/com/example/mutation/
├── Calculator.java          # 算術演算（+→-, >→>= などの変異を学ぶ）
├── PriceCalculator.java     # 割引・税計算（複合条件の変異を学ぶ）
├── PasswordValidator.java   # バリデーション（条件否定・返り値変異を学ぶ）
└── FizzBuzz.java            # 古典的な例（条件境界・返り値変異を学ぶ）

src/test/java/com/example/mutation/
├── CalculatorTest.java              # 強いテスト例
├── PriceCalculatorWeakTest.java     # 弱いテスト例（アンチパターン）
├── PriceCalculatorStrongTest.java   # 強いテスト例（改善版）
├── PasswordValidatorTest.java       # 境界値を意識したテスト
└── FizzBuzzTest.java                # 網羅的なテスト

docs/
└── MUTATION_TESTING_GUIDE.md   # 詳細な解説ドキュメント
```

## 学習の進め方

### 1. 弱いテストと強いテストを比較する

`PriceCalculator` には意図的に2種類のテストが用意されています。

**弱いテスト**でミューテーションテストを実行:

```bash
mvn org.pitest:pitest-maven:mutationCoverage \
  -DtargetClasses="com.example.mutation.PriceCalculator" \
  -DtargetTests="com.example.mutation.PriceCalculatorWeakTest"
```

**強いテスト**でミューテーションテストを実行:

```bash
mvn org.pitest:pitest-maven:mutationCoverage \
  -DtargetClasses="com.example.mutation.PriceCalculator" \
  -DtargetTests="com.example.mutation.PriceCalculatorStrongTest"
```

生き残るミュータントの数を比較してみてください。

### 2. レポートを読む

`target/pit-reports/index.html` を開き、各クラスの詳細を確認します。

| 色  | 意味                                                       |
| --- | ---------------------------------------------------------- |
| 緑  | ミュータントが殺された（テストが変異を検出した）           |
| 赤  | ミュータントが生き残った（テストが変異を検出できなかった） |

### 3. 各クラスで学べるミューテーション

| クラス            | 主なミューテーション                                          |
| ----------------- | ------------------------------------------------------------- |
| Calculator        | 算術演算変異（`+`→`-`）、条件境界変異（`>`→`>=`）、返り値変異 |
| PriceCalculator   | 条件否定変異（`==`→`!=`）、算術変異（`*`→`/`）、複合条件      |
| PasswordValidator | 条件否定、返り値変異（`true`→`false`）、void呼出削除          |
| FizzBuzz          | 条件境界、返り値変異、等価変異                                |

## 詳細ドキュメント

PITest のミューテーター一覧、レポートの読み方、ベストプラクティスについては [docs/MUTATION_TESTING_GUIDE.md](docs/MUTATION_TESTING_GUIDE.md) を参照してください。

## 技術スタック

| 技術                 | バージョン |
| -------------------- | ---------- |
| Java                 | 17         |
| Maven                | 3.6+       |
| JUnit                | 5.10.3     |
| PITest               | 1.15.8     |
| pitest-junit5-plugin | 1.2.1      |
