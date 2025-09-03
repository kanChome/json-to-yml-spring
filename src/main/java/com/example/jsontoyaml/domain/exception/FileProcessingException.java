package com.example.jsontoyaml.domain.exception;

/**
 * ファイル処理に関する例外
 * 要件: 4.2, 4.3, 4.4 - ファイルI/Oエラー（終了コード2）に対応
 */
public class FileProcessingException extends Exception {
    
    private final String filePath;
    private final FileProcessingErrorType errorType;
    
    /**
     * FileProcessingExceptionのコンストラクタ
     * 
     * @param message エラーメッセージ
     */
    public FileProcessingException(String message) {
        super(message);
        this.filePath = null;
        this.errorType = FileProcessingErrorType.GENERAL;
    }
    
    /**
     * FileProcessingExceptionのコンストラクタ
     * 
     * @param message エラーメッセージ
     * @param cause 原因となった例外
     */
    public FileProcessingException(String message, Throwable cause) {
        super(message, cause);
        this.filePath = null;
        this.errorType = FileProcessingErrorType.GENERAL;
    }
    
    /**
     * FileProcessingExceptionのコンストラクタ（ファイルパス付き）
     * 
     * @param message エラーメッセージ
     * @param filePath 問題が発生したファイルパス
     * @param errorType エラータイプ
     */
    public FileProcessingException(String message, String filePath, FileProcessingErrorType errorType) {
        super(message);
        this.filePath = filePath;
        this.errorType = errorType;
    }
    
    /**
     * FileProcessingExceptionのコンストラクタ（ファイルパスと原因付き）
     * 
     * @param message エラーメッセージ
     * @param filePath 問題が発生したファイルパス
     * @param errorType エラータイプ
     * @param cause 原因となった例外
     */
    public FileProcessingException(String message, String filePath, FileProcessingErrorType errorType, Throwable cause) {
        super(message, cause);
        this.filePath = filePath;
        this.errorType = errorType;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public FileProcessingErrorType getErrorType() {
        return errorType;
    }
    
    /**
     * ファイル処理エラーのタイプ
     */
    public enum FileProcessingErrorType {
        GENERAL,           // 一般的なエラー
        FILE_NOT_FOUND,    // ファイルが見つからない
        PERMISSION_DENIED, // 権限エラー
        READ_ERROR,        // 読み込みエラー
        WRITE_ERROR,       // 書き込みエラー
        INVALID_PATH       // 無効なパス
    }
}