package com.movie.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("system_configs")
public class SystemConfigs implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField(value = "`key`")
    private String key;

    @TableField(value = "`value`")
    private String value;

    private String description;

    private String type;

    private Integer status;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}
