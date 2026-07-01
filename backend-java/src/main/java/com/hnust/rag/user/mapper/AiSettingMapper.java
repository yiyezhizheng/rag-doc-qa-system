package com.hnust.rag.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hnust.rag.user.entity.AiSetting;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Optional;

@Mapper
public interface AiSettingMapper extends BaseMapper<AiSetting> {
    @Select("SELECT * FROM ai_setting WHERE user_id = #{userId}")
    Optional<AiSetting> findByUserId(@Param("userId") Long userId);
}