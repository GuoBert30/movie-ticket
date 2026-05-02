package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.dto.ScheduleDetailDTO;
import com.movie.dto.ScheduleListDTO;
import com.movie.entity.Cinemas;
import com.movie.entity.Films;
import com.movie.entity.Halls;
import com.movie.entity.Schedules;
import com.movie.exception.BusinessException;
import com.movie.mapper.CinemasMapper;
import com.movie.mapper.FilmsMapper;
import com.movie.mapper.HallsMapper;
import com.movie.mapper.SchedulesMapper;
import com.movie.service.SchedulesService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SchedulesServiceImpl extends ServiceImpl<SchedulesMapper, Schedules> implements SchedulesService {

    @Autowired
    private HallsMapper hallsMapper;

    @Autowired
    private FilmsMapper filmsMapper;

    @Autowired
    private CinemasMapper cinemasMapper;

    @Override
    public IPage<Schedules> getSchedulesList(Page<Schedules> page, Long cinemaId, Long filmId, Long hallId, Integer status) {
        LambdaQueryWrapper<Schedules> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(cinemaId != null, Schedules::getCinemaId, cinemaId)
                .eq(filmId != null, Schedules::getFilmId, filmId)
                .eq(hallId != null, Schedules::getHallId, hallId)
                .eq(status != null, Schedules::getStatus, status)
                .orderByDesc(Schedules::getStartTime);
        return page(page, queryWrapper);
    }

    @Override
    public IPage<ScheduleListDTO> getSchedulesList(Page<Schedules> page, Long cinemaId, Long filmId, Long hallId, Integer status, LocalDate date) {
        LambdaQueryWrapper<Schedules> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(cinemaId != null, Schedules::getCinemaId, cinemaId)
                .eq(filmId != null, Schedules::getFilmId, filmId)
                .eq(hallId != null, Schedules::getHallId, hallId)
                .eq(status != null, Schedules::getStatus, status);
        if (date != null) {
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
            queryWrapper.ge(Schedules::getStartTime, startOfDay)
                    .le(Schedules::getStartTime, endOfDay);
        }
        queryWrapper.orderByDesc(Schedules::getStartTime);
        
        IPage<Schedules> schedulePage = page(page, queryWrapper);
        
        List<Long> filmIds = schedulePage.getRecords().stream()
                .map(Schedules::getFilmId)
                .distinct()
                .collect(Collectors.toList());
        List<Long> cinemaIds = schedulePage.getRecords().stream()
                .map(Schedules::getCinemaId)
                .distinct()
                .collect(Collectors.toList());
        List<Long> hallIds = schedulePage.getRecords().stream()
                .map(Schedules::getHallId)
                .distinct()
                .collect(Collectors.toList());
        
        Map<Long, Films> filmMap = new HashMap<>();
        if (!filmIds.isEmpty()) {
            List<Films> films = filmsMapper.selectBatchIds(filmIds);
            filmMap = films.stream().collect(Collectors.toMap(Films::getId, f -> f));
        }
        
        Map<Long, Cinemas> cinemaMap = new HashMap<>();
        if (!cinemaIds.isEmpty()) {
            List<Cinemas> cinemas = cinemasMapper.selectBatchIds(cinemaIds);
            cinemaMap = cinemas.stream().collect(Collectors.toMap(Cinemas::getId, c -> c));
        }
        
        Map<Long, Halls> hallMap = new HashMap<>();
        if (!hallIds.isEmpty()) {
            List<Halls> halls = hallsMapper.selectBatchIds(hallIds);
            hallMap = halls.stream().collect(Collectors.toMap(Halls::getId, h -> h));
        }
        
        final Map<Long, Films> finalFilmMap = filmMap;
        final Map<Long, Cinemas> finalCinemaMap = cinemaMap;
        final Map<Long, Halls> finalHallMap = hallMap;
        
        IPage<ScheduleListDTO> resultPage = new Page<>(schedulePage.getCurrent(), schedulePage.getSize(), schedulePage.getTotal());
        List<ScheduleListDTO> dtoList = schedulePage.getRecords().stream().map(schedule -> {
            ScheduleListDTO dto = new ScheduleListDTO();
            dto.setId(schedule.getId());
            dto.setCinemaId(schedule.getCinemaId());
            dto.setHallId(schedule.getHallId());
            dto.setFilmId(schedule.getFilmId());
            dto.setStartTime(schedule.getStartTime());
            dto.setEndTime(schedule.getEndTime());
            dto.setPrice(schedule.getPrice());
            dto.setBookedSeats(schedule.getBookedSeats());
            dto.setRemainingSeats(schedule.getRemainingSeats());
            dto.setStatus(schedule.getStatus());
            
            Films film = finalFilmMap.get(schedule.getFilmId());
            if (film != null) {
                dto.setFilmTitle(film.getTitle());
                dto.setFilmPoster(film.getPosterUrl());
                dto.setFilmType(film.getType());
                dto.setFilmDuration(film.getDuration());
                dto.setFilmDirector(film.getDirector());
                dto.setFilmActors(film.getActors());
                dto.setFilmRating(film.getRating());
            }
            
            Halls hall = finalHallMap.get(schedule.getHallId());
            if (hall != null) {
                dto.setHallName(hall.getName());
                dto.setHallType(hall.getType());
                dto.setTotalSeats(hall.getTotalSeats());
            }
            
            Cinemas cinema = finalCinemaMap.get(schedule.getCinemaId());
            if (cinema != null) {
                dto.setCinemaName(cinema.getName());
            }
            
            return dto;
        }).collect(Collectors.toList());
        
        resultPage.setRecords(dtoList);
        return resultPage;
    }

    @Override
    public Schedules getScheduleById(Long id) {
        return getById(id);
    }

    @Override
    public ScheduleDetailDTO getScheduleDetail(Long id) {
        Schedules schedule = getById(id);
        if (schedule == null) {
            return null;
        }

        ScheduleDetailDTO dto = new ScheduleDetailDTO();
        dto.setId(schedule.getId());
        dto.setCinemaId(schedule.getCinemaId());
        dto.setHallId(schedule.getHallId());
        dto.setFilmId(schedule.getFilmId());
        dto.setStartTime(schedule.getStartTime());
        dto.setEndTime(schedule.getEndTime());
        dto.setPrice(schedule.getPrice());
        dto.setBookedSeats(schedule.getBookedSeats());
        dto.setRemainingSeats(schedule.getRemainingSeats());
        dto.setStatus(schedule.getStatus());
        dto.setCreatedTime(schedule.getCreatedTime());
        dto.setUpdatedTime(schedule.getUpdatedTime());

        Films film = filmsMapper.selectById(schedule.getFilmId());
        if (film != null) {
            dto.setFilmTitle(film.getTitle());
            dto.setFilmPoster(film.getPosterUrl());
        }

        Cinemas cinema = cinemasMapper.selectById(schedule.getCinemaId());
        if (cinema != null) {
            dto.setCinemaName(cinema.getName());
            dto.setCinemaAddress(cinema.getAddress());
        }

        Halls hall = hallsMapper.selectById(schedule.getHallId());
        if (hall != null) {
            dto.setHallName(hall.getName());
            dto.setHallType(hall.getType());
            dto.setTotalSeats(hall.getTotalSeats());
        }

        return dto;
    }

    @Override
    public List<Schedules> getSchedulesByFilmId(Long filmId) {
        LambdaQueryWrapper<Schedules> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Schedules::getFilmId, filmId)
                .eq(Schedules::getStatus, 1)
                .ge(Schedules::getStartTime, LocalDateTime.now())
                .orderByAsc(Schedules::getStartTime);
        return list(queryWrapper);
    }

    @Override
    public List<Schedules> getSchedulesByCinemaId(Long cinemaId) {
        LambdaQueryWrapper<Schedules> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Schedules::getCinemaId, cinemaId)
                .eq(Schedules::getStatus, 1)
                .ge(Schedules::getStartTime, LocalDateTime.now())
                .orderByAsc(Schedules::getStartTime);
        return list(queryWrapper);
    }

    @Override
    public void addSchedule(Schedules schedule) {
        log.info("开始添加排片: cinemaId={}, hallId={}, filmId={}, startTime={}, endTime={}, price={}, remainingSeats={}",
                schedule.getCinemaId(), schedule.getHallId(), schedule.getFilmId(),
                schedule.getStartTime(), schedule.getEndTime(), schedule.getPrice(), schedule.getRemainingSeats());
        
        try {
            validateSchedule(schedule, null);
            log.info("验证通过");
            
            if (checkScheduleConflict(schedule.getHallId(), schedule.getStartTime(), schedule.getEndTime(), null)) {
                throw new BusinessException("该时间段已有排片，请选择其他时间");
            }
            log.info("时间冲突检查通过");
            
            Halls hall = hallsMapper.selectById(schedule.getHallId());
            log.info("查询影厅: hallId={}, hall={}", schedule.getHallId(), hall);
            
            if (hall == null) {
                throw new BusinessException("影厅不存在");
            }
            if (schedule.getRemainingSeats() == null || schedule.getRemainingSeats() <= 0) {
                schedule.setRemainingSeats(hall.getTotalSeats());
            }
            if (schedule.getRemainingSeats() > hall.getTotalSeats()) {
                throw new BusinessException("剩余座位数不能超过影厅总座位数(" + hall.getTotalSeats() + ")");
            }
            schedule.setCreatedTime(LocalDateTime.now());
            schedule.setUpdatedTime(LocalDateTime.now());
            schedule.setBookedSeats(0);
            schedule.setStatus(1);
            
            log.info("准备保存排片: {}", schedule);
            save(schedule);
            log.info("排片添加成功, id={}", schedule.getId());
        } catch (BusinessException e) {
            log.error("业务异常: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("添加排片异常: ", e);
            throw new BusinessException("添加排片失败: " + e.getMessage());
        }
    }

    @Override
    public void updateSchedule(Schedules schedule) {
        Schedules existing = getById(schedule.getId());
        if (existing == null) {
            throw new BusinessException("排片不存在");
        }
        validateSchedule(schedule, existing);
        if (checkScheduleConflict(schedule.getHallId(), schedule.getStartTime(), schedule.getEndTime(), schedule.getId())) {
            throw new BusinessException("该时间段已有排片，请选择其他时间");
        }
        schedule.setUpdatedTime(LocalDateTime.now());
        updateById(schedule);
    }

    @Override
    public void deleteSchedule(Long id) {
        Schedules schedule = getById(id);
        if (schedule == null) {
            throw new BusinessException("排片不存在");
        }
        if (schedule.getBookedSeats() != null && schedule.getBookedSeats() > 0) {
            throw new BusinessException("该排片已有订单，无法删除");
        }
        removeById(id);
    }

    @Override
    public void updateScheduleStatus(Long id, Integer status) {
        Schedules schedule = new Schedules();
        schedule.setId(id);
        schedule.setStatus(status);
        schedule.setUpdatedTime(LocalDateTime.now());
        updateById(schedule);
    }

    @Override
    public boolean checkScheduleConflict(Long hallId, LocalDateTime startTime, LocalDateTime endTime, Long excludeId) {
        LambdaQueryWrapper<Schedules> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Schedules::getHallId, hallId)
                .eq(Schedules::getStatus, 1)
                .lt(Schedules::getStartTime, endTime)
                .gt(Schedules::getEndTime, startTime);
        if (excludeId != null) {
            queryWrapper.ne(Schedules::getId, excludeId);
        }
        return count(queryWrapper) > 0;
    }

    private void validateSchedule(Schedules schedule, Schedules existing) {
        if (schedule.getStartTime() == null) {
            throw new BusinessException("开始时间不能为空");
        }
        if (schedule.getEndTime() == null) {
            throw new BusinessException("结束时间不能为空");
        }
        if (!schedule.getStartTime().isBefore(schedule.getEndTime())) {
            throw new BusinessException("开始时间必须早于结束时间");
        }
        if (schedule.getPrice() == null) {
            throw new BusinessException("请输入票价");
        }
        if (schedule.getPrice().doubleValue() <= 0) {
            throw new BusinessException("票价必须大于0");
        }
        if (schedule.getCinemaId() == null || schedule.getCinemaId() <= 0) {
            throw new BusinessException("请选择影院");
        }
        if (schedule.getHallId() == null || schedule.getHallId() <= 0) {
            throw new BusinessException("请选择影厅");
        }
        if (schedule.getFilmId() == null || schedule.getFilmId() <= 0) {
            throw new BusinessException("请选择影片");
        }
    }
}
