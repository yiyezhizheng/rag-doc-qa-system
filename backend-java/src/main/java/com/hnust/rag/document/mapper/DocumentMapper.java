package com.hnust.rag.document.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hnust.rag.document.entity.Document;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DocumentMapper extends BaseMapper<Document> {
}