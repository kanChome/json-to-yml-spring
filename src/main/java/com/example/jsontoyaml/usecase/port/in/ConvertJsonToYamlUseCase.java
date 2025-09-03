package com.example.jsontoyaml.usecase.port.in;

import com.example.jsontoyaml.domain.entity.ConversionRequest;
import com.example.jsontoyaml.domain.entity.ConversionResult;

/**
 * JSON to YAML変換ユースケースの入力ポート。
 * JSONファイルをYAML形式に変換するための契約を定義します。
 */
public interface ConvertJsonToYamlUseCase {
    
    /**
     * 提供されたリクエストに基づいてJSONファイルをYAML形式に変換します。
     * 
     * @param request 入力ファイルパス、出力オプション、フラグを含む変換リクエスト
     * @return YAMLコンテンツと操作ステータスを含む変換結果
     */
    ConversionResult convert(ConversionRequest request);
}
