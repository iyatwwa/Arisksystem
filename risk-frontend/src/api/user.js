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
