package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.entity.Cinemas;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CinemasMapper extends BaseMapper<Cinemas> {

    @Select("SELECT DISTINCT city FROM cinemas WHERE status = 1 ORDER BY city")
    List<String> getAllCities();

    @Select("SELECT DISTINCT district FROM cinemas WHERE city = #{city} AND status = 1 ORDER BY district")
    List<String> getDistrictsByCity(String city);
}
