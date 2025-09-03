package com.example.jsontoyaml.domain.entity;

import java.util.Objects;

/**
 * 不変オブジェクトとしてJSON to YAML変換リクエストを表現するエンティティ
 * 要件: 1.1, 1.2, 1.3, 1.4, 6.1
 */
public final class ConversionRequest {
    
    private final String inputFilePath;
    private final String outputFilePath;
    private final boolean useStdout;
    private final boolean dryRun;
    
    /**
     * ConversionRequestのコンストラクタ
     * 
     * @param inputFilePath 入力JSONファイルのパス（必須）
     * @param outputFilePath 出力YAMLファイルのパス（オプション）
     * @param useStdout 標準出力フラグ
     * @param dryRun ドライランフラグ
     */
    public ConversionRequest(String inputFilePath, String outputFilePath, boolean useStdout, boolean dryRun) {
        this.inputFilePath = inputFilePath;
        this.outputFilePath = outputFilePath;
        this.useStdout = useStdout;
        this.dryRun = dryRun;
    }
    
    /**
     * 入力ファイルパスのみを指定するコンストラクタ
     * 
     * @param inputFilePath 入力JSONファイルのパス
     */
    public ConversionRequest(String inputFilePath) {
        this(inputFilePath, null, false, false);
    }
    
    public String getInputFilePath() {
        return inputFilePath;
    }
    
    public String getOutputFilePath() {
        return outputFilePath;
    }
    
    public boolean isUseStdout() {
        return useStdout;
    }
    
    public boolean isDryRun() {
        return dryRun;
    }
    
    /**
     * リクエストの基本的なバリデーションを実行
     * 要件: 1.5, 1.6に対応
     * 
     * @return バリデーション結果
     */
    public ValidationResult validate() {
        ValidationResult.Builder builder = new ValidationResult.Builder();
        
        // 入力ファイルパスの必須チェック
        if (inputFilePath == null || inputFilePath.trim().isEmpty()) {
            builder.addError("入力ファイルパスが指定されていません");
        }
        
        // 入力ファイルパスの形式チェック
        if (inputFilePath != null && !inputFilePath.trim().isEmpty()) {
            String trimmedPath = inputFilePath.trim();
            if (trimmedPath.contains("..")) {
                builder.addError("入力ファイルパスに不正な文字が含まれています");
            }
        }
        
        // stdoutとoutputFilePathの競合チェック
        if (useStdout && outputFilePath != null && !outputFilePath.trim().isEmpty()) {
            builder.addError("--stdoutオプションと--outputオプションは同時に指定できません");
        }
        
        return builder.build();
    }
    
    /**
     * 出力ファイルパスが指定されているかチェック
     * 
     * @return 出力ファイルパスが指定されている場合true
     */
    public boolean hasOutputFilePath() {
        return outputFilePath != null && !outputFilePath.trim().isEmpty();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ConversionRequest that = (ConversionRequest) o;
        return useStdout == that.useStdout &&
               dryRun == that.dryRun &&
               Objects.equals(inputFilePath, that.inputFilePath) &&
               Objects.equals(outputFilePath, that.outputFilePath);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(inputFilePath, outputFilePath, useStdout, dryRun);
    }
    
    @Override
    public String toString() {
        return "ConversionRequest{" +
                "inputFilePath='" + inputFilePath + '\'' +
                ", outputFilePath='" + outputFilePath + '\'' +
                ", useStdout=" + useStdout +
                ", dryRun=" + dryRun +
                '}';
    }
}