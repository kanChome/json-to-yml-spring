package com.example.jsontoyaml.domain.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * バリデーション結果を表現する不変エンティティ
 * 要件: 1.5, 1.6, 2.3
 */
public final class ValidationResult {
    
    private final boolean valid;
    private final List<String> errors;
    
    /**
     * ValidationResultのコンストラクタ
     * 
     * @param valid バリデーション結果
     * @param errors エラーメッセージのリスト
     */
    private ValidationResult(boolean valid, List<String> errors) {
        this.valid = valid;
        this.errors = Collections.unmodifiableList(new ArrayList<>(errors));
    }
    
    /**
     * バリデーション成功の結果を作成
     * 
     * @return 成功を表すValidationResult
     */
    public static ValidationResult success() {
        return new ValidationResult(true, Collections.emptyList());
    }
    
    /**
     * バリデーション失敗の結果を作成
     * 
     * @param errors エラーメッセージのリスト
     * @return 失敗を表すValidationResult
     */
    public static ValidationResult failure(List<String> errors) {
        return new ValidationResult(false, errors);
    }
    
    /**
     * 単一エラーでバリデーション失敗の結果を作成
     * 
     * @param error エラーメッセージ
     * @return 失敗を表すValidationResult
     */
    public static ValidationResult failure(String error) {
        List<String> errors = new ArrayList<>();
        errors.add(error);
        return new ValidationResult(false, errors);
    }
    
    public boolean isValid() {
        return valid;
    }
    
    public List<String> getErrors() {
        return errors;
    }
    
    /**
     * エラーが存在するかチェック
     * 
     * @return エラーが存在する場合true
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }
    
    /**
     * エラー数を取得
     * 
     * @return エラー数
     */
    public int getErrorCount() {
        return errors.size();
    }
    
    /**
     * 最初のエラーメッセージを取得
     * 
     * @return 最初のエラーメッセージ、エラーがない場合はnull
     */
    public String getFirstError() {
        return errors.isEmpty() ? null : errors.get(0);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValidationResult that = (ValidationResult) o;
        return valid == that.valid && Objects.equals(errors, that.errors);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(valid, errors);
    }
    
    @Override
    public String toString() {
        return "ValidationResult{" +
                "valid=" + valid +
                ", errors=" + errors +
                '}';
    }
    
    /**
     * ValidationResultを構築するためのBuilderクラス
     */
    public static class Builder {
        private final List<String> errors = new ArrayList<>();
        
        /**
         * エラーメッセージを追加
         * 
         * @param error エラーメッセージ
         * @return このBuilder
         */
        public Builder addError(String error) {
            if (error != null && !error.trim().isEmpty()) {
                errors.add(error.trim());
            }
            return this;
        }
        
        /**
         * 複数のエラーメッセージを追加
         * 
         * @param errors エラーメッセージのリスト
         * @return このBuilder
         */
        public Builder addErrors(List<String> errors) {
            if (errors != null) {
                for (String error : errors) {
                    addError(error);
                }
            }
            return this;
        }
        
        /**
         * ValidationResultを構築
         * 
         * @return 構築されたValidationResult
         */
        public ValidationResult build() {
            return new ValidationResult(errors.isEmpty(), errors);
        }
    }
}