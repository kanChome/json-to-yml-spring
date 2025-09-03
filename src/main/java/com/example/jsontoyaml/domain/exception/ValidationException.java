package com.example.jsontoyaml.domain.exception;

import java.util.Collections;
import java.util.List;

/**
 * バリデーション処理に関する例外
 * 要件: 4.2, 4.3, 4.4 - 入力エラー（終了コード1）に対応
 */
public class ValidationException extends Exception {
    
    private final List<String> validationErrors;
    private final ValidationErrorType errorType;
    
    /**
     * ValidationExceptionのコンストラクタ
     * 
     * @param message エラーメッセージ
     */
    public ValidationException(String message) {
        super(message);
        this.validationErrors = Collections.singletonList(message);
        this.errorType = ValidationErrorType.GENERAL;
    }
    
    /**
     * ValidationExceptionのコンストラクタ
     * 
     * @param message エラーメッセージ
     * @param cause 原因となった例外
     */
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
        this.validationErrors = Collections.singletonList(message);
        this.errorType = ValidationErrorType.GENERAL;
    }
    
    /**
     * ValidationExceptionのコンストラクタ（バリデーションエラーリスト付き）
     * 
     * @param message エラーメッセージ
     * @param validationErrors バリデーションエラーのリスト
     * @param errorType エラータイプ
     */
    public ValidationException(String message, List<String> validationErrors, ValidationErrorType errorType) {
        super(message);
        this.validationErrors = validationErrors != null ? 
            Collections.unmodifiableList(validationErrors) : 
            Collections.singletonList(message);
        this.errorType = errorType;
    }
    
    /**
     * ValidationExceptionのコンストラクタ（バリデーションエラーリストと原因付き）
     * 
     * @param message エラーメッセージ
     * @param validationErrors バリデーションエラーのリスト
     * @param errorType エラータイプ
     * @param cause 原因となった例外
     */
    public ValidationException(String message, List<String> validationErrors, ValidationErrorType errorType, Throwable cause) {
        super(message, cause);
        this.validationErrors = validationErrors != null ? 
            Collections.unmodifiableList(validationErrors) : 
            Collections.singletonList(message);
        this.errorType = errorType;
    }
    
    public List<String> getValidationErrors() {
        return validationErrors;
    }
    
    public ValidationErrorType getErrorType() {
        return errorType;
    }
    
    /**
     * 最初のバリデーションエラーを取得
     * 
     * @return 最初のバリデーションエラー
     */
    public String getFirstValidationError() {
        return validationErrors.isEmpty() ? getMessage() : validationErrors.get(0);
    }
    
    /**
     * バリデーションエラー数を取得
     * 
     * @return バリデーションエラー数
     */
    public int getValidationErrorCount() {
        return validationErrors.size();
    }
    
    /**
     * バリデーションエラーのタイプ
     */
    public enum ValidationErrorType {
        GENERAL,                // 一般的なエラー
        MISSING_REQUIRED_FIELD, // 必須フィールドの欠如
        INVALID_ARGUMENT,       // 無効な引数
        CONFLICTING_OPTIONS,    // 競合するオプション
        INVALID_FILE_PATH,      // 無効なファイルパス
        INVALID_JSON_FORMAT     // 無効なJSON形式
    }
}