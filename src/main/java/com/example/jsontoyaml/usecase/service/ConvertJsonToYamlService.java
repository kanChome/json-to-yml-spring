package com.example.jsontoyaml.usecase.service;

import com.example.jsontoyaml.domain.entity.ConversionRequest;
import com.example.jsontoyaml.domain.entity.ConversionResult;
import com.example.jsontoyaml.domain.entity.ValidationResult;
import com.example.jsontoyaml.domain.exception.FileProcessingException;
import com.example.jsontoyaml.usecase.port.in.ConvertJsonToYamlUseCase;
import com.example.jsontoyaml.usecase.port.in.ValidateRequestUseCase;
import com.example.jsontoyaml.usecase.port.out.FileReaderPort;
import com.example.jsontoyaml.usecase.port.out.FileWriterPort;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.util.Map;

/**
 * JSON to YAML変換ユースケースの実装
 * 要件: 1.1, 1.2, 1.3, 1.4, 6.1, 6.2, 6.3, 3.1, 3.2, 3.3, 3.4, 3.5
 */
@Service
public class ConvertJsonToYamlService implements ConvertJsonToYamlUseCase {

    private final FileReaderPort fileReaderPort;
    private final FileWriterPort fileWriterPort;
    private final ValidateRequestUseCase validateRequestUseCase;
    private final ObjectMapper objectMapper;
    private final Yaml yaml;

    public ConvertJsonToYamlService(FileReaderPort fileReaderPort, 
                                   FileWriterPort fileWriterPort,
                                   ValidateRequestUseCase validateRequestUseCase) {
        this.fileReaderPort = fileReaderPort;
        this.fileWriterPort = fileWriterPort;
        this.validateRequestUseCase = validateRequestUseCase;
        this.objectMapper = new ObjectMapper();
        
        // YAML出力設定
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setPrettyFlow(true);
        this.yaml = new Yaml(options);
    }

    @Override
    public ConversionResult convert(ConversionRequest request) {
        try {
            // 1. リクエストのバリデーション
            ValidationResult validationResult = validateRequestUseCase.validate(request);
            if (!validationResult.isValid()) {
                return ConversionResult.failure(
                    String.join(", ", validationResult.getErrors())
                );
            }

            // 2. JSONファイルの読み込み
            String jsonContent = fileReaderPort.readFile(request.getInputFilePath());

            // 3. JSONからYAMLへの変換
            String yamlContent = convertJsonToYaml(jsonContent);

            // 4. 出力パスの決定
            String outputPath = determineOutputPath(request);

            // 5. ファイル書き込み（dry-runまたはstdoutの場合はスキップ）
            if (!request.isDryRun() && !request.isUseStdout()) {
                fileWriterPort.writeFile(outputPath, yamlContent);
            }

            return ConversionResult.success(yamlContent, outputPath);

        } catch (FileProcessingException e) {
            return ConversionResult.failure("ファイル処理エラー: " + e.getMessage());
        } catch (Exception e) {
            return ConversionResult.failure("JSON解析エラー: " + e.getMessage());
        }
    }

    /**
     * JSONコンテンツをYAML形式に変換
     * 
     * @param jsonContent JSON文字列
     * @return YAML文字列
     * @throws Exception JSON解析エラーの場合
     */
    private String convertJsonToYaml(String jsonContent) throws Exception {
        // JSONをパース
        JsonNode jsonNode = objectMapper.readTree(jsonContent);
        
        // JsonNodeをMapに変換（SnakeYAMLで処理するため）
        Map<String, Object> map = objectMapper.convertValue(jsonNode, Map.class);
        
        // YAMLに変換
        return yaml.dump(map);
    }

    /**
     * 出力パスを決定
     * 
     * @param request 変換リクエスト
     * @return 出力パス（stdoutの場合はnull）
     */
    private String determineOutputPath(ConversionRequest request) {
        if (request.isUseStdout()) {
            return null;
        }
        
        if (request.hasOutputFilePath()) {
            return request.getOutputFilePath();
        }
        
        return fileWriterPort.generateOutputPath(request.getInputFilePath());
    }
}