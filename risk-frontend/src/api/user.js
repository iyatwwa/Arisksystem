import request from "@/utils/request";

// 获取用户分页列表
export function getUserPageList(data) {
  return request({
    url: "/auth/user/page",
    method: "post",
    data,
  });
}

// 更改用户准入资质状态
export function updateQualification(userId, status) {
  return request({
    url: `/auth/user/qualification/${userId}/${status}`,
    method: "put",
  });
}
// 获取当前登录用户详细信息 (包含 qualificationStatus)
export function getCurrentUserInfo() {
  return request({
    url: "/auth/user/info",
    method: "get",
  });
}

/**
 * 🌟 学生端：提交实验室准入资质申请
 * @param {Object} data 包含 reason 字段
 */
export function submitQualApply(data) {
  return request({
    url: "/auth/user/qualification/apply",
    method: "post",
    data,
  });
}

/**
 * 🌟 安全员端：审批学生的资质申请
 * @param {Object} data 包含 id, auditStatus, auditComment 字段
 */
export function auditQualApply(data) {
  return request({
    url: "/auth/user/qualification/audit",
    method: "put",
    data,
  });
}
