/**
 * @description: 获取待审批项目列表 (管理员视角)
 * @param {Object} data 查询条件 (可以复用 ProjectQueryDTO)
 */
export function getPendingProjects(data) {
  return request({
    url: "/project/page", // 实际开发中，这里可以复用之前的分页接口，只是后端根据当前登录人角色强制加上 auditStatus = 'PENDING' 的过滤条件
    method: "post",
    data: data,
  });
}

/**
 * @description: 提交审批结果
 * @param {Object} data 包含 projectId, isPass (布尔值), auditComment (审批意见)
 */
export function submitAuditResult(data) {
  return request({
    url: "/project/audit", // 对应后端的审批接口 (待开发)
    method: "post",
    data: data,
  });
}
