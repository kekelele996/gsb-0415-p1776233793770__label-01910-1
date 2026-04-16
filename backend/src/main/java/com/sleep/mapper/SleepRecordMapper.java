package com.sleep.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sleep.entity.SleepRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface SleepRecordMapper extends BaseMapper<SleepRecord> {
    
    @Select("SELECT AVG(quality_score) as avgScore, AVG(total_duration) as avgDuration, " +
            "AVG(deep_sleep) as avgDeepSleep, AVG(light_sleep) as avgLightSleep, AVG(rem_sleep) as avgRemSleep " +
            "FROM sleep_record WHERE user_id = #{userId} AND record_date BETWEEN #{startDate} AND #{endDate}")
    Map<String, Object> getAverageStats(@Param("userId") Long userId, 
                                        @Param("startDate") LocalDate startDate, 
                                        @Param("endDate") LocalDate endDate);

    @Select("SELECT record_date as date, quality_score as score FROM sleep_record " +
            "WHERE user_id = #{userId} AND record_date BETWEEN #{startDate} AND #{endDate} " +
            "ORDER BY record_date")
    List<Map<String, Object>> getTrendData(@Param("userId") Long userId,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);
}
