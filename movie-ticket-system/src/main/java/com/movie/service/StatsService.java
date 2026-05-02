package com.movie.service;

import com.movie.vo.BoxOfficeStatsVO;
import com.movie.vo.CinemaBoxOfficeVO;
import com.movie.vo.DashboardStatsVO;
import com.movie.vo.FilmTypeStatsVO;
import com.movie.vo.HotFilmVO;
import com.movie.vo.OccupancyStatsVO;
import com.movie.vo.OrderTrendVO;
import com.movie.vo.RecentOrderVO;
import com.movie.vo.UserStatsVO;

import java.time.LocalDate;
import java.util.List;

public interface StatsService {

    List<BoxOfficeStatsVO> getBoxOfficeStats(LocalDate startDate, LocalDate endDate, Long filmId);

    List<OccupancyStatsVO> getOccupancyStats(LocalDate startDate, LocalDate endDate, Long cinemaId);

    List<UserStatsVO> getUserStats(LocalDate startDate, LocalDate endDate);

    DashboardStatsVO getDashboardStats();

    List<OrderTrendVO> getOrderTrend(Integer days);

    List<OrderTrendVO> getOrderTrendByDateRange(LocalDate startDate, LocalDate endDate);

    List<CinemaBoxOfficeVO> getCinemaBoxOfficeRank(LocalDate startDate, LocalDate endDate, Integer limit);

    List<FilmTypeStatsVO> getFilmTypeStats();

    List<RecentOrderVO> getRecentOrders(Integer limit);

    List<HotFilmVO> getHotFilms(Integer limit);
}
