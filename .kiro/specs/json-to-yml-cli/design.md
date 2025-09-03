# 設計書

## 概要

JSON to YAML CLI ツールは、クリーンアーキテクチャの原則に従って設計されます。Spring Framework を使用し、TDD アプローチで開発します。システムは明確に分離された層を持ち、各層は単一責任を持ちます。

## アーキテクチャ

### レイヤー構成

```
┌─────────────────────────────────────┐
│        フレームワーク・ドライバー層        │
│  - CLI インターフェース                │
│  - ファイルシステムアクセス              │
│  - Spring Boot 設定                 │
└─────────────────────────────────────┘
┌─────────────────────────────────────┐
│      インターフェースアダプター層         │
│  - コマンドラインパーサー               │
│  - ファイル入出力アダプター              │
│  - プレゼンテーション層                │
└─────────────────────────────────────┘
┌─────────────────────────────────────┐
│           ユースケース層              │
│  - JSON to YAML 変換ユースケース      │
│  - ファイル処理ユースケース             │
│  - バリデーションユースケース           │
└─────────────────────────────────────┘
┌─────────────────────────────────────┐
│            エンティティ層             │
│  - ConversionRequest               │
│  - ConversionResult                │
│  - ValidationResult                │
└─────────────────────────────────────┘
```

### 依存性の方向

- フレームワーク・ドライバー層 → インターフェースアダプター層
- インターフェースアダプター層 → ユースケース層
- ユースケース層 → エンティティ層
- 各層は抽象（インターフェース）を通じて通信

## パッケージ構成

```
com.example.jsontoyaml
├── domain/                          # エンティティ層
│   ├── entity/
│   │   ├── ConversionRequest.java
│   │   ├── ConversionResult.java
│   │   └── ValidationResult.java
│   └── exception/
│       ├── ConversionException.java
│       ├── FileProcessingException.java
│       └── ValidationException.java
├── usecase/                         # ユースケース層
│   ├── port/
│   │   ├── in/                      # Input Ports (ユースケースへの入力)
│   │   │   ├── ConvertJsonToYamlUseCase.java
│   │   │   └── ValidateRequestUseCase.java
│   │   └── out/                     # Output Ports (ユースケースからの出力)
│   │       ├── FileReaderPort.java
│   │       ├── FileWriterPort.java
│   │       └── OutputPresenterPort.java
│   └── service/                     # ユースケース実装
│       ├── ConvertJsonToYamlService.java
│       └── ValidateRequestService.java
├── adapter/                         # インターフェースアダプター層
│   ├── in/                          # Driving Adapters (外部からの入力)
│   │   ├── cli/
│   │   │   ├── CliController.java
│   │   │   └── CommandLineParser.java
│   │   └── web/                     # 将来の拡張用
│   └── out/                         # Driven Adapters (外部への出力)
│       ├── file/
│       │   ├── FileReaderAdapter.java
│       │   └── FileWriterAdapter.java
│       └── console/
│           └── ConsolePresenterAdapter.java
└── config/                          # 設定・DI
    ├── ApplicationConfig.java
    └── JsonToYamlCliApplication.java
```

## コンポーネントとインターフェース

### エンティティ層 (domain/)

#### ConversionRequest

```java
package com.example.jsontoyaml.domain.entity;

public class ConversionRequest {
    private final String inputFilePath;
    private final String outputFilePath;
    private final boolean useStdout;
    private final boolean dryRun;

    // コンストラクタ、ゲッター、バリデーションメソッド
}
```

#### ConversionResult

```java
package com.example.jsontoyaml.domain.entity;

public class ConversionResult {
    private final String yamlContent;
    private final String outputPath;
    private final boolean success;
    private final String errorMessage;

    // コンストラクタ、ゲッター
}
```

#### ValidationResult

```java
package com.example.jsontoyaml.domain.entity;

public class ValidationResult {
    private final boolean valid;
    private final List<String> errors;

    // コンストラクタ、ゲッター
}
```

### ユースケース層 (usecase/)

#### Input Ports (usecase/port/in/)

```java
package com.example.jsontoyaml.usecase.port.in;

// ユースケースへの入力ポート
public interface ConvertJsonToYamlUseCase {
    ConversionResult convert(ConversionRequest request);
}

public interface ValidateRequestUseCase {
    ValidationResult validate(ConversionRequest request);
}
```

#### Output Ports (usecase/port/out/)

```java
package com.example.jsontoyaml.usecase.port.out;

// ユースケースからの出力ポート（外部システムへの依存を抽象化）
public interface FileReaderPort {
    String readFile(String filePath) throws FileProcessingException;
    boolean fileExists(String filePath);
}

public interface FileWriterPort {
    void writeFile(String filePath, String content) throws FileProcessingException;
    String generateOutputPath(String inputPath);
}

public interface OutputPresenterPort {
    void presentResult(ConversionResult result, boolean dryRun);
    void presentError(String errorMessage);
    void presentValidationErrors(List<String> errors);
}
```

#### ユースケース実装 (usecase/service/)

```java
package com.example.jsontoyaml.usecase.service;

@Service
public class ConvertJsonToYamlService implements ConvertJsonToYamlUseCase {

    private final FileReaderPort fileReaderPort;
    private final FileWriterPort fileWriterPort;
    private final ValidateRequestUseCase validateRequestUseCase;

    // 依存性注入とビジネスロジック実装
}

@Service
public class ValidateRequestService implements ValidateRequestUseCase {

    private final FileReaderPort fileReaderPort;

    // バリデーションロジック実装
}
```

### インターフェースアダプター層 (adapter/)

#### Driving Adapters (adapter/in/)

```java
package com.example.jsontoyaml.adapter.in.cli;

@Component
public class CliController {

    private final ConvertJsonToYamlUseCase convertUseCase;
    private final ValidateRequestUseCase validateUseCase;
    private final OutputPresenterPort outputPresenter;

    public void execute(String[] args) {
        // CLI実行制御ロジック
    }
}

@Component
public class CommandLineParser {
    public ConversionRequest parseArguments(String[] args);
    public void printUsage();
    public void printHelp();
}
```

#### Driven Adapters (adapter/out/)

```java
package com.example.jsontoyaml.adapter.out.file;

@Component
public class FileReaderAdapter implements FileReaderPort {
    // ファイル読み込みの実装
}

@Component
public class FileWriterAdapter implements FileWriterPort {
    // ファイル書き込みの実装
}

package com.example.jsontoyaml.adapter.out.console;

@Component
public class ConsolePresenterAdapter implements OutputPresenterPort {
    // コンソール出力の実装
}
```

}

### フレームワーク・ドライバー層 (config/)

#### JsonToYamlCliApplication

```java
package com.example.jsontoyaml.config;

@SpringBootApplication
public class JsonToYamlCliApplication implements CommandLineRunner {

    private final CliController cliController;

    @Override
    public void run(String... args) throws Exception {
        cliController.execute(args);
    }
}
```

#### ApplicationConfig

```java
package com.example.jsontoyaml.config;

@Configuration
public class ApplicationConfig {

    @Bean
    public ConvertJsonToYamlUseCase convertJsonToYamlUseCase(
            FileReaderPort fileReaderPort,
            FileWriterPort fileWriterPort,
            ValidateRequestUseCase validateRequestUseCase) {
        return new ConvertJsonToYamlService(fileReaderPort, fileWriterPort, validateRequestUseCase);
    }

    @Bean
    public ValidateRequestUseCase validateRequestUseCase(FileReaderPort fileReaderPort) {
        return new ValidateRequestService(fileReaderPort);
    }

    @Bean
    public FileReaderPort fileReaderPort() {
        return new FileReaderAdapter();
    }

    @Bean
    public FileWriterPort fileWriterPort() {
        return new FileWriterAdapter();
    }

    @Bean
    public OutputPresenterPort outputPresenterPort() {
        return new ConsolePresenterAdapter();
    }
}
```

## データモデル

### JSON 処理

- Jackson ライブラリを使用して JSON をパース
- JsonNode を使用して構造を保持
- 型安全性を保つためのバリデーション

### YAML 生成

- SnakeYAML ライブラリを使用
- 適切なインデントとフォーマット
- Unicode 文字の正しい処理

### ファイルパス処理

- Path クラスを使用した安全なパス操作
- 相対パスと絶対パスの適切な処理
- 拡張子の変換ロジック

## エラーハンドリング

### エラー分類

1. **入力エラー（終了コード 1）**

   - 無効なコマンドライン引数
   - 不正な JSON 形式
   - ファイルが見つからない

2. **I/O エラー（終了コード 2）**

   - ファイル読み込み失敗
   - ファイル書き込み失敗
   - 権限エラー

3. **システムエラー（終了コード 3）**
   - 予期しない例外
   - メモリ不足

### エラーハンドリング戦略

```java
public class ErrorHandler {
    public void handleValidationError(ValidationResult result);
    public void handleFileProcessingError(FileProcessingException e);
    public void handleConversionError(ConversionException e);
    public void handleUnexpectedError(Exception e);
}
```

### カスタム例外

```java
public class FileProcessingException extends Exception { }
public class ConversionException extends Exception { }
public class ValidationException extends Exception { }
```

## テスト戦略

### テストピラミッド

1. **ユニットテスト（70%）**

   - エンティティのバリデーション
   - ユースケースのビジネスロジック
   - 各コンポーネントの単体機能

2. **統合テスト（20%）**

   - レイヤー間の連携
   - ファイル I/O を含む処理
   - Spring コンテキストでの動作

3. **エンドツーエンドテスト（10%）**
   - CLI としての完全な動作
   - 実際のファイルを使用した変換
   - エラーケースの確認

### TDD アプローチ

1. **Red**: 失敗するテストを書く
2. **Green**: 最小限のコードでテストを通す
3. **Refactor**: コードを改善する

### テスト命名規則

```java
// Given_When_Then パターン
public void givenValidJsonFile_whenConvert_thenReturnsValidYaml()
public void givenInvalidJsonFile_whenConvert_thenThrowsConversionException()
public void givenDryRunMode_whenConvert_thenDoesNotCreateFile()
```

### モックとスタブ

- Mockito を使用してユニットテストでの依存関係をモック
- テスト用のファイルシステムスタブ
- 外部依存関係の分離

## 実装詳細

### ポートとアダプターの接続

- Input Ports は ユースケース実装クラスによって実装される
- Output Ports は アダプタークラスによって実装される
- 依存性注入により、ユースケース層は具象クラスを知らずに動作する
- テスト時は Output Ports をモックに置き換え可能

### コマンドライン引数処理

- Spring Boot の ApplicationArguments を使用
- Apache Commons CLI ライブラリでオプション解析
- バリデーションとエラーメッセージの統一

### ファイル処理

- NIO.2 (java.nio.file) を使用した効率的なファイル操作
- UTF-8 エンコーディングの明示的な指定
- リソースの適切なクローズ処理

### 変換処理

- Jackson ObjectMapper での JSON パース
- SnakeYAML Yaml クラスでの YAML 生成
- データ型の保持（文字列、数値、ブール値、null）

## セキュリティ考慮事項

### ファイルアクセス制御

- パストラバーサル攻撃の防止
- 読み書き権限の事前チェック
- 安全なファイルパス正規化

### 入力検証

- JSON ペイロードサイズの制限
- 悪意のある JSON 構造の検出
- メモリ使用量の監視

### エラー情報の漏洩防止

- システム内部情報の隠蔽
- 適切なログレベルの設定
- ユーザーフレンドリーなエラーメッセージ
