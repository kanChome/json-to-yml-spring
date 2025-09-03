package com.example.jsontoyaml.domain.exception;

/**
 * JSON to YAML変換処理に関する例外
 * 要件: 4.2, 4.3, 4.4 - 変換エラーに対応
 */
public class ConversionException extends Exception {
    
    private final String inputContent;
    private final ConversionErrorType errorType;
    
    /**
     * ConversionExceptionのコンストラクタ
     * 
     * @param message エラーメッセージ
     */
    public ConversionException(String message) {
        super(message);
        this.inputContent = null;
        this.errorType = ConversionErrorType.GENERAL;
    }
    
    /**
     * ConversionExceptionのコンストラクタ
     * 
     * @param message エラーメッセージ
     * @param cause 原因となった例外
     */
    public ConversionException(String message, Throwable cause) {
        super(message, cause);
        this.inputContent = null;
        this.errorType = ConversionErrorType.GENERAL;
    }
    
    /**
     * ConversionExceptionのコンストラクタ（入力コンテンツ付き）
     * 
     * @param message エラーメッセージ
     * @param inputContent 変換に失敗した入力コンテンツ
     * @param errorType エラータイプ
     */
    public ConversionException(String message, String inputContent, ConversionErrorType errorType) {
        super(message);
        this.inputContent = inputContent;
        this.errorType = errorType;
    }
    
    /**
     * ConversionExceptionのコンストラクタ（入力コンテンツと原因付き）
     * 
     * @param message エラーメッセージ
     * @param inputContent 変換に失敗した入力コンテンツ
     * @param errorType エラータイプ
     * @param cause 原因となった例外
     */
    public ConversionException(String message, String inputContent, ConversionErrorType errorType, Throwable cause) {
        super(message, cause);
        this.inputContent = inputContent;
        this.errorType = errorType;
    }
    
    public String getInputContent() {
        return inputContent;
    }
    
    public ConversionErrorType getErrorType() {
        return errorType;
    }
    
    /**
     * 変換エラーのタイプ
     */
    public enum ConversionErrorType {
        GENERAL,              // 一般的なエラー
        INVALID_JSON,         // 無効なJSON形式
        JSON_PARSE_ERROR,     // JSONパースエラー
        YAML_GENERATION_ERROR,// YAML生成エラー
        ENCODING_ERROR,       // エンコーディングエラー
        MEMORY_ERROR          // メモリ不足エラー
    }
}