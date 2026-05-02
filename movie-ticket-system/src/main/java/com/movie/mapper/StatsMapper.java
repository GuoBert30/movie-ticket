package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.entity.Orders;
import com.movie.vo.BoxOfficeStatsVO;
import com.movie.vo.CinemaBoxOfficeVO;
import com.movie.vo.FilmTypeStatsVO;
import com.movie.vo.HotFilmVO;
import com.movie.vo.OccupancyStatsVO;
import com.movie.vo.OrderTrendVO;
import com.movie.vo.RecentOrderVO;
import com.movie.vo.UserStatsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface StatsMapper extends BaseMapper<Orders> {

    List<BoxOfficeStatsVO> getBoxOfficeStats(@Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate,
                                               @Param("filmId") Long filmId);

    List<OccupancyStatsVO> getOccupancyStats(@Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate,
                                               @Param("cinemaId") Long cinemaId);

    List<UserStatsVO> getUserStats(@Param("startDate") LocalDate startDate,
                                     @Param("endDate") LocalDate endDate);

    Integer getFilmCount();

    Integer getCinemaCount();

    Integer getOrderCount();

    Integer getUserCount();

    Integer getTodayOrderCount();

    java.math.BigDecimal getTodayBoxOffice();

    Integer getWeekOrderCount(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    java.math.BigDecimal getWeekBoxOffice(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    List<OrderTrendVO> getOrderTrend(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    List<CinemaBoxOfficeVO> getCinemaBoxOfficeRank(@Param("startDate") LocalDate startDate, 
                                                     @Param("endDate") LocalDate endDate, 
                                                     @Param("limit") Integer limit);

    List<FilmTypeStatsVO> getFilmTypeStats();

    List<RecentOrderVO> getRecentOrders(@Param("limit") Integer limit);

    List<HotFilmVO> getHotFilms(@Param("limit") Integer limit);
}
