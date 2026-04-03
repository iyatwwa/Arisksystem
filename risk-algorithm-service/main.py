from fastapi import FastAPI
from pydantic import BaseModel
from typing import Optional
#接收请求、解析实验字段、执行风险评分和返回结果
app = FastAPI(title="智能风险评估引擎 (AHP-LEC)")


# ==========================================
# 1. 定义与 Java / 前端 对齐的 JSON 数据模型
# ==========================================
class ProjectApplication(BaseModel):
    projectId: Optional[int] = None
    expCycle: Optional[str] = ""
    contactFrequency: Optional[str] = ""  # 暴露频率 (E)

    # 维度一：物质风险
    hasDangerChemical: Optional[bool] = False
    dangerChemicalsDetail: Optional[str] = ""  # e.g., "剧毒品,易制爆"
    bioHazardLevel: Optional[str] = ""  # e.g., "P2/BSL-2"

    # 维度二：设备风险
    specialEquipments: Optional[str] = ""  # e.g., "高压灭菌锅/压力容器,离心机"

    # 维度三：环境风险
    envRiskOps: Optional[str] = ""  # e.g., "持续加热,产生有毒有害气体/粉尘"
    ventilationNeed: Optional[str] = ""  # e.g., "必须在通风橱内进行"

    # 防护与降低风险的手段
    ppeUsed: Optional[str] = ""  # e.g., "护目镜,防毒面具"


# ==========================================
# 2. AHP 权重设定 (总和为 1.0)
# ==========================================
AHP_WEIGHTS = {
    "material": 0.5,  # 物质（危化品/生物）风险最致命，权重最高
    "equipment": 0.3,  # 设备风险次之
    "environment": 0.2  # 环境操作风险
}


# ==========================================
# 3. 核心算法逻辑定义
# ==========================================
def calculate_e_value(frequency: str) -> float:
    """提取 LEC 算法中的 E 值 (暴露频率)"""
    # 🌟 修复：如果 Java 传了 null，这里 fallback 到空字符串
    safe_freq = frequency or ""
    mapping = {
        "连续（每日长时间接触）": 10,
        "频繁（每日工作时间内）": 6,
        "常规（每周1-2次）": 3,
        "偶尔（每月1-2次）": 2,
        "极少（整学期仅1-2次）": 1
    }
    # 模糊匹配，防止前端传的值有细微出入
    for key, val in mapping.items():
        if key[:2] in frequency:
            return val
    return 1.0  # 默认极少


def assess_material_risk(data: ProjectApplication) -> tuple[float, float]:
    """计算物质维度的 L 和 C"""
    L, C = 1.0, 1.0

    # 计算后果 C (取最高危物质)
    if data.hasDangerChemical:
        L = 3.0  # 只要有危化品，发生意外的可能性基础分就提升
        chem_details = data.dangerChemicalsDetail or ""
        if "剧毒品" in chem_details:
            C = max(C, 40)
        elif "易制爆" in chem_details:
            C = max(C, 15)
        elif "易燃液体" in chem_details or "强腐蚀性" in chem_details:
            C = max(C, 7)

    if data.bioHazardLevel:
        if "P3" in data.bioHazardLevel:
            C = max(C, 40)
        elif "P2" in data.bioHazardLevel:
            C = max(C, 15)

    # 计算可能性 L 的抵扣 (PPE防护)
    ppe = data.ppeUsed or ""
    if "剧毒品" in (data.dangerChemicalsDetail or "") and "防毒面具" in ppe:
        L *= 0.5  # 佩戴了对应的防护，事故发生可能性减半
    if "强腐蚀性" in (data.dangerChemicalsDetail or "") and "耐酸碱手套" in ppe:
        L *= 0.6

    return L, C


def assess_equipment_risk(data: ProjectApplication) -> tuple[float, float]:
    """计算设备维度的 L 和 C"""
    L, C = 1.0, 1.0
    equipments = (data.specialEquipments or "").split(",")
    equipments = [e for e in equipments if e.strip()]

    if equipments:
        # 设备越多，操作失误的可能性 L 越大
        L = min(1.0 + len(equipments) * 1.5, 10.0)

        # 找最高危的设备定 C 值
        for eq in equipments:
            if "高压灭菌锅" in eq or "激光设备" in eq:
                C = max(C, 15)
            elif "离心机" in eq or "马弗炉" in eq:
                C = max(C, 7)
    return L, C


def assess_environment_risk(data: ProjectApplication) -> tuple[float, float]:
    """计算环境维度的 L 和 C"""
    L, C = 1.0, 1.0
    ops = (data.envRiskOps or "").split(",")
    ops = [o for o in ops if o.strip()]

    if ops:
        L = min(1.0 + len(ops) * 2.0, 10.0)

        for op in ops:
            if "持续加热" in op or "极低温" in op:
                C = max(C, 7)
            elif "有毒有害气体" in op or "高浓度可燃蒸汽" in op:
                C = max(C, 15)

    # 防护抵扣机制
    if "通风橱内" in (data.ventilationNeed or "") and "有毒有害气体" in (data.envRiskOps or ""):
        L *= 0.4  # 环境控制得当，极大降低风险发生概率

    return L, C


# ==========================================
# 4. 暴露的 API 接口 (供 Java 微服务调用)
# ==========================================
@app.post("/api/assess")
async def process_assessment(data: ProjectApplication):
    # 1. 提取全局 E 值
    e_value = calculate_e_value(data.contactFrequency)

    # 2. 分别计算三个维度的 L 和 C
    l_mat, c_mat = assess_material_risk(data)
    l_eq, c_eq = assess_equipment_risk(data)
    l_env, c_env = assess_environment_risk(data)

    # 3. 计算各个维度的绝对 LEC 得分
    d_mat = l_mat * c_mat * e_value
    d_eq = l_eq * c_eq * e_value
    d_env = l_env * c_env * e_value

    # 4. 应用 AHP 权重，计算最终综合得分 D
    final_score = (
            AHP_WEIGHTS["material"] * d_mat +
            AHP_WEIGHTS["equipment"] * d_eq +
            AHP_WEIGHTS["environment"] * d_env
    )

    # 5. 判定风险等级 (结合国内外实验室风险分级标准)
    if final_score < 20:
        risk_level = "LOW"
        advice = "系统判定为低风险，建议自动通过准入。"
    elif final_score < 70:
        risk_level = "MID"
        advice = "系统判定为中风险，建议由指导教师常规审核。"
    elif final_score < 160:
        risk_level = "HIGH"
        advice = "警告：判定为高风险！请严格检查安全防护措施，需院系安全管理员复核。"
    else:
        risk_level = "EXTREME"
        advice = "严重警告：判定为极高风险（重大危险源）！可能触发生物/化学安全红线，予以系统强行拦截或提交专家组审议。"

    # 6. 返回详细的结构化评估报告给 Java 和 前端雷达图
    return {
        "status": "success",
        "projectId": data.projectId,
        "finalScore": round(final_score, 2),
        "riskLevel": risk_level,
        "advice": advice,
        "dimensionScores": {
            "E_Value": e_value,
            "Material": {"L": round(l_mat, 2), "C": c_mat, "D": round(d_mat, 2), "Weight": AHP_WEIGHTS["material"]},
            "Equipment": {"L": round(l_eq, 2), "C": c_eq, "D": round(d_eq, 2), "Weight": AHP_WEIGHTS["equipment"]},
            "Environment": {"L": round(l_env, 2), "C": c_env, "D": round(d_env, 2),
                            "Weight": AHP_WEIGHTS["environment"]}
        }
    }


if __name__ == "__main__":
    import uvicorn

    # 在 8000 端口启动 Python 算法服务
    uvicorn.run(app, host="127.0.0.1", port=8000)