package com.diarycircle.module.diary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.diarycircle.module.diary.entity.Diary;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DiaryMapper extends BaseMapper<Diary> {
}
