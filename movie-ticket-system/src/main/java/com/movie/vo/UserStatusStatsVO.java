package com.movie.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "用户状态统计信息")
public class UserStatusStatsVO {

    @Schema(description = "正常用户数")
    private Long normalCount;

    @Schema(description = "禁用用户数")
    private Long disabledCount;

    @Schema(description = "从未登录用户数")
    private Long neverLoginCount;

    @Schema(description = "用户总数")
    private Long totalCount;

    public Long getNormalCount() {
        return normalCount;
    }

    public void setNormalCount(Long normalCount) {
        this.normalCount = normalCount;
    }

    public Long getDisabledCount() {
        return disabledCount;
    }

    public void setDisabledCount(Long disabledCount) {
        this.disabledCount = disabledCount;
    }

    public Long getNeverLoginCount() {
        return neverLoginCount;
    }

    public void setNeverLoginCount(Long neverLoginCount) {
        this.neverLoginCount = neverLoginCount;
    }

    public Long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Long totalCount) {
        this.totalCount = totalCount;
    }
}
