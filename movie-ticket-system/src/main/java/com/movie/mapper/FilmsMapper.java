package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.entity.Films;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FilmsMapper extends BaseMapper<Films> {
}
