from pydantic import BaseModel

class FactorLEC(BaseModel):
    factor_name: str
    l_value: float  # 发生事故的可能性
    e_value: float  # 暴露于危险环境的频繁程度
    c_value: float  # 发生事故产生的后果

class AssessmentRequest(BaseModel):
    project_id: int
    factors: list[FactorLEC]
    ahp_matrix: list[float]

class AssessmentResponse(BaseModel):
    project_id: int
    comprehensive_score: float
    risk_level: str
    cr_value: float
    advice: str