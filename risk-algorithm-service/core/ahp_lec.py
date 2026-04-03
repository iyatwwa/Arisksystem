import numpy as np

# 随机一致性指标 RI 字典 (n=1~9)
RI_DICT = {1: 0, 2: 0, 3: 0.58, 4: 0.90, 5: 1.12, 6: 1.24, 7: 1.32, 8: 1.41, 9: 1.45}


def calculate_ahp_weight(matrix_1d: list[float], n: int) -> tuple[list[float], float]:
    """
    计算 AHP 权重及一致性检验
    """
    # 还原为 n*n 矩阵
    matrix = np.array(matrix_1d).reshape((n, n))

    # 计算特征值和特征向量
    eigenvalues, eigenvectors = np.linalg.eig(matrix)

    # 提取最大特征值及其对应的特征向量
    max_eigen_idx = np.argmax(np.real(eigenvalues))
    max_eigenvalue = np.real(eigenvalues[max_eigen_idx])
    eigenvector = np.real(eigenvectors[:, max_eigen_idx])

    # 归一化处理得到权重向量
    weights = eigenvector / np.sum(eigenvector)

    # 一致性检验
    ci = (max_eigenvalue - n) / (n - 1) if n > 1 else 0
    ri = RI_DICT.get(n, 1.49)
    cr = ci / ri if ri > 0 else 0

    return weights.tolist(), cr


def determine_risk_level(score):
    """
    根据最终得分划分风险等级 (阈值可根据具体业务调整)
    """
    if score >= 320:
        return "EXTREME", "极度危险，必须立即停止实验整改！"
    elif score >= 160:
        return "HIGH", "高度危险，需采取严密的安全防范措施，并经过专家审批。"
    elif score >= 70:
        return "MID", "显著危险，需要引起注意，落实常规安全措施。"
    else:
        return "LOW", "低度危险，处于可接受范围，注意日常防护。"


def process_assessment(factors, ahp_matrix):
    n = len(factors)
    # 1. 计算 AHP 权重
    weights, cr = calculate_ahp_weight(ahp_matrix, n)

    if cr >= 0.1:
        raise ValueError(f"AHP 判断矩阵未通过一致性检验 (CR={cr:.4f} >= 0.1)，请重新调整矩阵打分。")

    # 2. 计算各因子的 LEC 得分 (D = L * E * C)
    lec_scores = [f.l_value * f.e_value * f.c_value for f in factors]

    # 3. 结合权重计算综合风险得分
    comprehensive_score = sum(w * score for w, score in zip(weights, lec_scores))

    # 4. 定级
    risk_level, advice = determine_risk_level(comprehensive_score)

    return comprehensive_score, risk_level, cr, advice