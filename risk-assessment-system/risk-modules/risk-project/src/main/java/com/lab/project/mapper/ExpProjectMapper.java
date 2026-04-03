package com.lab.project.mapper;



import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab.project.entity.ExpProject;
import org.apache.ibatis.annotations.Mapper;

/**
 * 实验项目数据访问接口
 */
@Mapper
public interface ExpProjectMapper extends BaseMapper<ExpProject> {
}
