package com.example.jsontoyaml.domain.entity;

import java.util.Objects;

/**
 * JSON to YAML変換結果を表現する不変エンティティ
 * 要件: 1.1, 1.2, 1.3, 1.4
 */
public final class ConversionResult {
    
    private final String yamlContent;
    private final String outputPath;
    private final boolean success;
    private final String errorMessage;
    
    /**
     * ConversionResultのコンストラクタ
     * 
     * @param yamlContent 変換されたYAMLコンテンツ
     * @param outputPath 出力ファイルパス
     * @param success 変換成功フラグ
     * @param errorMessage エラーメッセージ
     */
    private ConversionResult(String yamlContent, String outputPath, boolean success, String errorMessage) {
        this.yamlContent = yamlContent;
        this.outputPath = outputPath;
        this.success = success;
        this.errorMessage = errorMessage;
    }
    
    /**
     * 成功した変換結果を作成
     * 
     * @param yamlContent 変換されたYAMLコンテンツ
     * @param outputPath 出力ファイルパス
     * @return 成功を表すConversionResult
     */
    public static ConversionResult success(String yamlContent, String outputPath) {
        return new ConversionResult(yamlContent, outputPath, true, null);
    }
    
    /**
     * 失敗した変換結果を作成
     * 
     * @param errorMessage エラーメッセージ
     * @return 失敗を表すConversionResult
     */
    public static ConversionResult failure(String errorMessage) {
        return new ConversionResult(null, null, false, errorMessage);
    }
    
    /**
     * 失敗した変換結果を作成（出力パス付き）
     * 
     * @param errorMessage エラーメッセージ
     * @param outputPath 出力予定だったファイルパス
     * @return 失敗を表すConversionResult
     */
    public static ConversionResult failure(String errorMessage, String outputPath) {
        return new ConversionResult(null, outputPath, false, errorMessage);
    }
    
    public String getYamlContent() {
        return yamlContent;
    }
    
    public String getOutputPath() {
        return outputPath;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    /**
     * YAMLコンテンツが存在するかチェック
     * 
     * @return YAMLコンテンツが存在する場合true
     */
    public boolean hasYamlContent() {
        return yamlContent != null && !yamlContent.trim().isEmpty();
    }
    
    /**
     * エラーメッセージが存在するかチェック
     * 
     * @return エラーメッセージが存在する場合true
     */
    public boolean hasErrorMessage() {
        return errorMessage != null && !errorMessage.trim().isEmpty();
    }
    
    /**
     * 出力パスが指定されているかチェック
     * 
     * @return 出力パスが指定されている場合true
     */
    public boolean hasOutputPath() {
        return outputPath != null && !outputPath.trim().isEmpty();
    }
    
    /**
     * 変換が失敗したかチェック
     * 
     * @return 変換が失敗した場合true
     */
    public boolean isFailure() {
        return !success;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ConversionResult that = (ConversionResult) o;
        return success == that.success &&
               Objects.equals(yamlContent, that.yamlContent) &&
               Objects.equals(outputPath, that.outputPath) &&
               Objects.equals(errorMessage, that.errorMessage);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(yamlContent, outputPath, success, errorMessage);
    }
    
    @Override
    public String toString() {
        return "ConversionResult{" +
                "yamlContent='" + (yamlContent != null ? yamlContent.substring(0, Math.min(50, yamlContent.length())) + "..." : null) + '\'' +
                ", outputPath='" + outputPath + '\'' +
                ", success=" + success +
                ", errorMessage='" + errorMessage + '\'' +
                '}';
    }
}