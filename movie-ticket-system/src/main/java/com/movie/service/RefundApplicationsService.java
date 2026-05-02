package com.movie.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.dto.CreateRefundRequest;
import com.movie.entity.RefundApplications;
import com.movie.vo.RefundVO;

import java.util.List;

public interface RefundApplicationsService {

    IPage<RefundVO> getRefundList(Page<RefundVO> page, String username, String orderNo, Integer status);

    RefundVO getRefundById(Long id);

    List<RefundVO> getRefundsByUserId(Long userId);

    List<RefundVO> getRefundsByOrderId(Long orderId);

    RefundApplications createRefund(CreateRefundRequest request);

    void processRefund(Long id, Integer status, Long processorId, String remark);

    void updateRefundStatus(Long id, Integer status);
}
