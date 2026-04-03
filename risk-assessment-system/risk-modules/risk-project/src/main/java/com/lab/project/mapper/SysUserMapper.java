package com.lab.project.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab.project.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户数据访问接口
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    // 基础的增删改查已由 BaseMapper 提供
    // 如果后续需要多表联查（比如连表查用户和角色名称），可以在这里定义方法并在 xml 中写 SQL
}