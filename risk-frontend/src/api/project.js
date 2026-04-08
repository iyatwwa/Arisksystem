import request from "@/utils/request";

/**
 * @description: 提交实验项目申报并触发智能评估
 * @param {Object} data 项目表单数据
 * @returns {Promise} 返回新增的项目 ID
 */
export function submitProjectApply(data) {
  return request({
    url: "/project/submit", // 对应 risk-project 模块的接口
    method: "post",
    data: data,
  });
}

/**
 * @description: 获取项目详情
 * @param {Number|String} id 项目ID
 */
export function getProjectDetail(id) {
  return request({
    url: `/project/detail/${id}`,
    method: "get",
  });
}
/**
 *
 * @description: 根据查询条件获取项目列表，支持分页
 * @param {*} data 查询参数对象，包含 pageNum, pageSize, projectName, status 等
 * @returns
 */
export function getProjectPageList(data) {
  return request({
    url: "/project/page",
    method: "post",
    data: data,
  });
}
/**
 * 🌟 新增：获取待审批项目列表 (管理员视角)
 * 其实复用的是之前的分页接口，只是为了语义化我们在前端单独封装一个名字
 */
export function getPendingProjects(data) {
  return request({
    url: "/project/page",
    method: "post",
    data: data,
  });
}

/**
 * 🌟 新增：提交审批结果
 */
export function submitAuditResult(data) {
  return request({
    url: "/project/audit",
    method: "post",
    data: data,
  });
}

// 🌟 新增：全量查询实验项目列表
export function queryAllProjects(data) {
  return request({
    url: "/project/queryList",
    method: "post",
    data,
  });
}

// 获取 Dashboard 统计数据
export function getDashboardStat() {
  return request({
    url: "/project/dashboard/stat",
    method: "get",
  });
}
