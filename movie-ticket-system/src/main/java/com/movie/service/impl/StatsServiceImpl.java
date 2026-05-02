package com.movie.service.impl;

import com.movie.mapper.StatsMapper;
import com.movie.service.StatsService;
import com.movie.vo.BoxOfficeStatsVO;
import com.movie.vo.CinemaBoxOfficeVO;
import com.movie.vo.DashboardStatsVO;
import com.movie.vo.FilmTypeStatsVO;
import com.movie.vo.HotFilmVO;
import com.movie.vo.OccupancyStatsVO;
import com.movie.vo.OrderTrendVO;
import com.movie.vo.RecentOrderVO;
import com.movie.vo.UserStatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
public class StatsServiceImpl implements StatsService {

    @Autowired
    private StatsMapper statsMapper;

    @Override
    public List<BoxOfficeStatsVO> getBoxOfficeStats(LocalDate startDate, LocalDate endDate, Long filmId) {
        return statsMapper.getBoxOfficeStats(startDate, endDate, filmId);
    }

    @Override
    public List<OccupancyStatsVO> getOccupancyStats(LocalDate startDate, LocalDate endDate, Long cinemaId) {
        return statsMapper.getOccupancyStats(startDate, endDate, cinemaId);
    }

    @Override
    public List<UserStatsVO> getUserStats(LocalDate startDate, LocalDate endDate) {
        return statsMapper.getUserStats(startDate, endDate);
    }

    @Override
    public DashboardStatsVO getDashboardStats() {
        DashboardStatsVO stats = new DashboardStatsVO();
        
        stats.setFilmCount(statsMapper.getFilmCount());
        stats.setCinemaCount(statsMapper.getCinemaCount());
        stats.setOrderCount(statsMapper.getOrderCount());
        stats.setUserCount(statsMapper.getUserCount());
        
        stats.setTodayOrderCount(statsMapper.getTodayOrderCount());
        stats.setTodayBoxOffice(statsMapper.getTodayBoxOffice());
        
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        stats.setWeekOrderCount(statsMapper.getWeekOrderCount(weekStart, today));
        stats.setWeekBoxOffice(statsMapper.getWeekBoxOffice(weekStart, today));
        
        LocalDate lastMonthStart = today.minusMonths(1).withDayOfMonth(1);
        LocalDate lastMonthEnd = today.minusMonths(1).withDayOfMonth(today.minusMonths(1).lengthOfMonth());
        LocalDate thisMonthStart = today.withDayOfMonth(1);
        
        Integer lastMonthOrders = statsMapper.getWeekOrderCount(lastMonthStart, lastMonthEnd);
        Integer thisMonthOrders = statsMapper.getWeekOrderCount(thisMonthStart, today);
        
        if (lastMonthOrders != null && lastMonthOrders > 0) {
            BigDecimal growth = BigDecimal.valueOf(thisMonthOrders - lastMonthOrders)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(lastMonthOrders), 2, RoundingMode.HALF_UP);
            stats.setOrderGrowthRate(growth);
        } else {
            stats.setOrderGrowthRate(BigDecimal.ZERO);
        }
        
        stats.setUserGrowthRate(BigDecimal.valueOf(5.0));
        
        return stats;
    }

    @Override
    public List<OrderTrendVO> getOrderTrend(Integer days) {
        if (days == null || days <= 0) {
            days = 7;
        }
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);
        return statsMapper.getOrderTrend(startDate, endDate);
    }

    @Override
    public List<OrderTrendVO> getOrderTrendByDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            LocalDate today = LocalDate.now();
            startDate = today.minusDays(6);
            endDate = today;
        }
        return statsMapper.getOrderTrend(startDate, endDate);
    }

    @Override
    public List<CinemaBoxOfficeVO> getCinemaBoxOfficeRank(LocalDate startDate, LocalDate endDate, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 5;
        }
        List<CinemaBoxOfficeVO> list = statsMapper.getCinemaBoxOfficeRank(startDate, endDate, limit);
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setRank(i + 1);
        }
        return list;
    }

    @Override
    public List<FilmTypeStatsVO> getFilmTypeStats() {
        return statsMapper.getFilmTypeStats();
    }

    @Override
    public List<RecentOrderVO> getRecentOrders(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 5;
        }
        return statsMapper.getRecentOrders(limit);
    }

    @Override
    public List<HotFilmVO> getHotFilms(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 5;
        }
        List<HotFilmVO> list = statsMapper.getHotFilms(limit);
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setRank(i + 1);
        }
        return list;
    }
}
