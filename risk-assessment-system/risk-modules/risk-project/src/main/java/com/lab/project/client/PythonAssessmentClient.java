package com.lab.project.client;


import com.lab.api.dto.AssessmentResultDTO;
import com.lab.project.entity.ExpProject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 🌟 声明这是一个 Feign 客户端
 * name: 随便起个名字标识
 * url: 强制指向我们刚才启动的 Python FastAPI 服务的地址
 */
@FeignClient(name = "python-assessment-service", url = "http://127.0.0.1:8000")
public interface PythonAssessmentClient {

    // 完美映射 Python 里的 @app.post("/api/assess")
    @PostMapping("/api/assess")
    AssessmentResultDTO getRiskAssessment(@RequestBody ExpProject project);
}
