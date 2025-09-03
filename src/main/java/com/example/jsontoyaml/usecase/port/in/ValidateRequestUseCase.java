package com.example.jsontoyaml.usecase.port.in;

import com.example.jsontoyaml.domain.entity.ConversionRequest;
import com.example.jsontoyaml.domain.entity.ValidationResult;

/**
 * リクエスト検証ユースケースの入力ポート。
 * 処理前に変換リクエストを検証するための契約を定義します。
 */
public interface ValidateRequestUseCase {
    
    /**
     * 変換リクエストがすべての要件を満たしていることを検証します。
     * 
     * @param request 検証する変換リクエスト
     * @return 成功ステータスとエラーメッセージを含む検証結果
     */
    ValidationResult validate(ConversionRequest request);
}
