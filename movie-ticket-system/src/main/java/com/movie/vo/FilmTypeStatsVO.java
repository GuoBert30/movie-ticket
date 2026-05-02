package com.movie.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "影片类型统计")
public class FilmTypeStatsVO {

    @Schema(description = "类型名称")
    private String typeName;

    @Schema(description = "影片数量")
    private Integer filmCount;

    @Schema(description = "占比百分比")
    private Double percentage;

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public Integer getFilmCount() {
        return filmCount;
    }

    public void setFilmCount(Integer filmCount) {
        this.filmCount = filmCount;
    }

    public Double getPercentage() {
        return percentage;
    }

    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }
}
