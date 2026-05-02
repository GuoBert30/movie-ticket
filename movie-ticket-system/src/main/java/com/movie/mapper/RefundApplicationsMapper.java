package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.entity.RefundApplications;
import com.movie.vo.RefundVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RefundApplicationsMapper extends BaseMapper<RefundApplications> {

    @Select("<script>" +
            "SELECT r.*, o.order_no, u.username as username, a.real_name as processor_name " +
            "FROM refund_applications r " +
            "LEFT JOIN orders o ON r.order_id = o.id " +
            "LEFT JOIN users u ON r.user_id = u.id " +
            "LEFT JOIN administrators a ON r.processor_id = a.id " +
            "WHERE 1=1 " +
            "<if test='username != null and username != \"\"'>" +
            "AND u.username LIKE CONCAT('%', #{username}, '%') " +
            "</if>" +
            "<if test='orderNo != null and orderNo != \"\"'>" +
            "AND o.order_no LIKE CONCAT('%', #{orderNo}, '%') " +
            "</if>" +
            "<if test='status != null'>" +
            "AND r.status = #{status} " +
            "</if>" +
            "ORDER BY r.created_time DESC " +
            "</script>")
    IPage<RefundVO> selectRefundVOPage(Page<RefundVO> page, 
                                        @Param("username") String username, 
                                        @Param("orderNo") String orderNo, 
                                        @Param("status") Integer status);

    @Select("SELECT r.*, o.order_no, u.username as username, a.real_name as processor_name " +
            "FROM refund_applications r " +
            "LEFT JOIN orders o ON r.order_id = o.id " +
            "LEFT JOIN users u ON r.user_id = u.id " +
            "LEFT JOIN administrators a ON r.processor_id = a.id " +
            "WHERE r.id = #{id}")
    RefundVO selectRefundVOById(@Param("id") Long id);

    @Select("SELECT r.*, o.order_no, u.username as username, a.real_name as processor_name " +
            "FROM refund_applications r " +
            "LEFT JOIN orders o ON r.order_id = o.id " +
            "LEFT JOIN users u ON r.user_id = u.id " +
            "LEFT JOIN administrators a ON r.processor_id = a.id " +
            "WHERE r.user_id = #{userId} " +
            "ORDER BY r.created_time DESC")
    List<RefundVO> selectRefundVOByUserId(@Param("userId") Long userId);

    @Select("SELECT r.*, o.order_no, u.username as username, a.real_name as processor_name " +
            "FROM refund_applications r " +
            "LEFT JOIN orders o ON r.order_id = o.id " +
            "LEFT JOIN users u ON r.user_id = u.id " +
            "LEFT JOIN administrators a ON r.processor_id = a.id " +
            "WHERE r.order_id = #{orderId} " +
            "ORDER BY r.created_time DESC")
    List<RefundVO> selectRefundVOByOrderId(@Param("orderId") Long orderId);
}
